package com.aethra.shell

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import com.aethra.data.ProfileCard
import com.app.nosatmosphereeffect.MainActivity as WallpaperEditor
import com.app.nosatmosphereeffect.R
import com.app.nosatmosphereeffect.profiles.ProfileLibrary
import com.app.nosatmosphereeffect.profiles.ProfileSelectionPolicy
import com.app.nosatmosphereeffect.profiles.SamsungRoutineShortcutPolicy
import com.app.nosatmosphereeffect.storage.WallpaperStorageCoordinator
import java.util.concurrent.Executors

internal data class NameDialogState(val title: String, val initial: String, val labelRes: Int = R.string.aethra_lib_name, val save: (String) -> Unit)

/**
 * Profile operations of the wallpaper library: switch, customize, rename, duplicate, delete, save the current design,
 * link a Theme Park icon pack or a Samsung routine. This is the logic of the old gallery screen moved as is; only
 * the interface changed. All storage work goes through [WallpaperStorageCoordinator] off the main thread.
 */
internal class WallpaperLibrary(private val a: AethraActivity, private val reload: () -> Unit) {
    private val io = Executors.newSingleThreadExecutor()
    var busy by mutableStateOf(false); private set
    var dialog by mutableStateOf<NameDialogState?>(null)
    var iconPackPrompt by mutableStateOf<String?>(null)
    var routineSetupProfileId by mutableStateOf<String?>(null)
    var menuFor by mutableStateOf<String?>(null)
    private var pendingRoutineProfileId: String? = null
    private var knownProfiles: List<ProfileCard> = emptyList()

    fun onProfiles(list: List<ProfileCard>) { knownProfiles = list }
    fun close() { io.shutdownNow() }

    private val routineShortcutPicker = a.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val profileId = pendingRoutineProfileId
        pendingRoutineProfileId = null
        if (profileId == null || result.resultCode != android.app.Activity.RESULT_OK) return@registerForActivityResult
        val resultData = result.data
        val shortcut = resultData?.getParcelableExtra(SHORTCUT_INTENT_EXTRA, Intent::class.java)
        val component = shortcut?.component
        val routineUuid = readRoutineUuid(shortcut)
        if (component == null ||
            !SamsungRoutineShortcutPolicy.canLink(component.packageName, component.className) ||
            !SamsungRoutineShortcutPolicy.hasRoutineUuid(routineUuid)
        ) {
            toast(R.string.aethra_lib_err_routine_invalid, long = true)
            return@registerForActivityResult
        }
        val safeShortcut = Intent().setComponent(component).apply {
            when (routineUuid) {
                is Long -> putExtra(SamsungRoutineShortcutPolicy.ROUTINE_UUID_EXTRA, routineUuid)
                is Int -> putExtra(SamsungRoutineShortcutPolicy.ROUTINE_UUID_EXTRA, routineUuid)
                is String -> putExtra(SamsungRoutineShortcutPolicy.ROUTINE_UUID_EXTRA, routineUuid)
            }
        }
        saveRoutineLink(profileId, safeShortcut.toUri(Intent.URI_INTENT_SCHEME), resultData.getStringExtra(SHORTCUT_NAME_EXTRA)?.take(100))
    }

    private fun toast(res: Int, long: Boolean = false) = Toast.makeText(a, res, if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT).show()

    fun runTask(errorRes: Int, onSuccess: () -> Unit = {}, task: () -> Unit) {
        if (busy) return
        busy = true
        io.execute {
            val error = runCatching { WallpaperStorageCoordinator.runExclusive(task) }.exceptionOrNull()
            a.runOnUiThread {
                if (a.isDestroyed) return@runOnUiThread
                busy = false
                if (error != null) { Log.e(TAG, a.getString(errorRes), error); toast(errorRes, long = true) } else onSuccess()
                reload()
            }
        }
    }

    fun openEditor() = a.startActivity(Intent(a, WallpaperEditor::class.java))

    fun activate(p: ProfileCard) = runTask(R.string.aethra_lib_err_activate, onSuccess = {
        if (p.iconRoutineUri != null) runIconRoutine(p) else p.iconPackName?.let { iconPackPrompt = it }
    }) { ProfileLibrary.activate(a, p.id) }

    fun customize(p: ProfileCard, activeId: String?) {
        val wasActive = p.id == activeId
        runTask(R.string.aethra_lib_err_open, onSuccess = {
            if (!wasActive && p.iconRoutineUri != null) runIconRoutine(p)
            openEditor()
        }) { if (ProfileSelectionPolicy.needsActivation(p.id, ProfileLibrary.activeId(a))) ProfileLibrary.activate(a, p.id) }
    }

    fun askAddCurrent() {
        dialog = NameDialogState(a.getString(R.string.aethra_lib_dlg_add), a.getString(R.string.aethra_lib_dlg_new_name)) { name ->
            runTask(R.string.aethra_lib_err_save) { ProfileLibrary.saveCurrent(a, name) }
        }
    }

    fun askSaveInto(p: ProfileCard) {
        dialog = NameDialogState(a.getString(R.string.aethra_lib_dlg_save_into, p.name), p.name) { name ->
            runTask(R.string.aethra_lib_err_save_changes) { ProfileLibrary.saveCurrent(a, name, p.id) }
        }
    }

    fun askDuplicate(p: ProfileCard) {
        dialog = NameDialogState(a.getString(R.string.aethra_lib_dlg_duplicate), a.getString(R.string.aethra_lib_dlg_copy, p.name)) { name ->
            runTask(R.string.aethra_lib_err_duplicate) { ProfileLibrary.duplicate(a, p.id, name) }
        }
    }

    fun askRename(p: ProfileCard) {
        dialog = NameDialogState(a.getString(R.string.aethra_lib_dlg_rename), p.name) { name ->
            runTask(R.string.aethra_lib_err_rename) { ProfileLibrary.rename(a, p.id, name) }
        }
    }

    fun askIconPack(p: ProfileCard) {
        dialog = NameDialogState(a.getString(R.string.aethra_lib_dlg_pack_title, p.name), p.iconPackName.orEmpty(), R.string.aethra_lib_dlg_pack_label) { value ->
            runTask(R.string.aethra_lib_err_pack) { ProfileLibrary.setIconPackName(a, p.id, value) }
        }
    }

    fun delete(p: ProfileCard, activeId: String?) {
        if (p.id != activeId) runTask(R.string.aethra_lib_err_delete) { ProfileLibrary.delete(a, p.id) }
    }

    fun unlinkRoutine(p: ProfileCard) = runTask(R.string.aethra_lib_err_unlink) { ProfileLibrary.setIconRoutine(a, p.id, null) }

    fun pickRoutine(p: ProfileCard) {
        if (a.packageManager.getLaunchIntentForPackage(SamsungRoutineShortcutPolicy.PACKAGE) == null) { toast(R.string.aethra_lib_err_routines_missing, long = true); return }
        pendingRoutineProfileId = p.id
        routineShortcutPicker.launch(Intent(SamsungRoutineShortcutPolicy.CREATE_SHORTCUT_ACTION).setPackage(SamsungRoutineShortcutPolicy.PACKAGE))
    }

    private fun saveRoutineLink(profileId: String, uri: String, label: String?) {
        busy = true
        io.execute {
            val error = runCatching { WallpaperStorageCoordinator.runExclusive { ProfileLibrary.setIconRoutine(a, profileId, uri, label) } }.exceptionOrNull()
            a.runOnUiThread {
                if (a.isDestroyed) return@runOnUiThread
                busy = false
                if (error != null) { Log.e(TAG, "Could not save linked Samsung routine", error); toast(R.string.aethra_lib_err_link, long = true) }
                else Toast.makeText(a, a.getString(R.string.aethra_lib_linked, knownProfiles.firstOrNull { it.id == profileId }?.name ?: ""), Toast.LENGTH_SHORT).show()
                reload()
            }
        }
    }

    private fun runIconRoutine(p: ProfileCard) {
        val launched = runCatching {
            val shortcut = Intent.parseUri(p.iconRoutineUri, Intent.URI_INTENT_SCHEME)
            val component = shortcut.component
            if (component == null ||
                !SamsungRoutineShortcutPolicy.canLink(component.packageName, component.className) ||
                !SamsungRoutineShortcutPolicy.hasRoutineUuid(readRoutineUuid(shortcut))
            ) throw IllegalArgumentException("Invalid Samsung shortcut")
            a.startActivity(shortcut)
        }.onFailure { Log.w(TAG, "Could not run linked Samsung icon routine", it) }.isSuccess
        if (!launched) {
            iconPackPrompt = p.iconPackName ?: p.iconRoutineName ?: "Theme Park"
            toast(R.string.aethra_lib_err_routine_run, long = true)
        }
    }

    fun openThemePark() {
        val launch = a.packageManager.getLaunchIntentForPackage(THEME_PARK_PACKAGE)
        if (launch != null) { a.startActivity(launch); return }
        runCatching { a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(THEME_PARK_STORE_URL))) }
            .onFailure { toast(R.string.aethra_lib_err_themepark, long = true) }
    }

    private fun readRoutineUuid(intent: Intent?): Any? {
        val extras = intent?.extras ?: return null
        val key = SamsungRoutineShortcutPolicy.ROUTINE_UUID_EXTRA
        return runCatching { extras.getLong(key) }.getOrNull()?.takeIf { it != 0L }
            ?: runCatching { extras.getInt(key) }.getOrNull()?.takeIf { it != 0 }
            ?: runCatching { extras.getString(key) }.getOrNull()?.takeIf(String::isNotBlank)
    }

    private companion object {
        const val TAG = "AethraLibrary"
        const val SHORTCUT_INTENT_EXTRA = "android.intent.extra.shortcut.INTENT"
        const val SHORTCUT_NAME_EXTRA = "android.intent.extra.shortcut.NAME"
        const val THEME_PARK_PACKAGE = "com.samsung.android.themedesigner"
        const val THEME_PARK_STORE_URL = "https://galaxystore.samsung.com/detail/com.samsung.android.themedesigner"
    }
}
