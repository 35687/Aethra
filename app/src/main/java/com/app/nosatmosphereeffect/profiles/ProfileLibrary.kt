package com.app.nosatmosphereeffect.profiles

import android.content.Context
import android.content.Intent
import com.app.nosatmosphereeffect.clock.AtmosphereClockPolicy
import com.app.nosatmosphereeffect.image.WallpaperFitHelper
import com.app.nosatmosphereeffect.playlist.PlaylistModeManager
import com.app.nosatmosphereeffect.storage.FileTransactions
import com.app.nosatmosphereeffect.storage.WallpaperStorageCoordinator
import java.io.File
import java.io.IOException
import java.util.UUID

internal data class ProfileSummary(
    val id: String,
    val name: String,
    val image: File,
    val iconPackName: String? = null,
    val iconRoutineUri: String? = null,
    val iconRoutineName: String? = null
)

/** Private, single-image snapshots. Call file operations off the main thread. */
internal object ProfileLibrary {
    private val idPattern = Regex("[a-f0-9-]{36}")
    private fun root(context: Context) = File(context.filesDir, "wallpaper_profiles")
    private fun directory(context: Context, id: String): File {
        require(idPattern.matches(id))
        return File(root(context), id)
    }
    private fun prefs(context: Context) = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    private fun display(context: Context) = context.getSharedPreferences("display_prefs", Context.MODE_PRIVATE)
    private fun meta(context: Context) = context.getSharedPreferences("wallpaper_profiles", Context.MODE_PRIVATE)
    fun activeId(context: Context): String? = meta(context).getString("active", null)
    fun list(context: Context): List<ProfileSummary> = root(context).listFiles().orEmpty()
        .filter { it.isDirectory && idPattern.matches(it.name) && File(it, "wallpaper.jpg").isFile }
        .map {
            ProfileSummary(
                it.name,
                File(it, "name.txt").takeIf(File::isFile)?.readText()?.take(100) ?: "Fondo",
                File(it, "wallpaper.jpg"),
                File(it, "theme-park-icon-pack.txt").takeIf(File::isFile)?.readText()?.let(ProfileIconPackName::normalize),
                File(it, "theme-park-routine.intent").takeIf(File::isFile)?.readText()?.take(16_384),
                File(it, "theme-park-routine.name").takeIf(File::isFile)?.readText()?.take(100)
            )
        }
        .sortedBy { it.name.lowercase() }

    /** Preserve the currently selected single image on first gallery use. */
    fun ensureInitialProfile(context: Context): String? = WallpaperStorageCoordinator.runExclusive {
        activeId(context)?.takeIf { directory(context, it).isDirectory }?.let { return@runExclusive it }
        list(context).firstOrNull()?.let { existing ->
            check(meta(context).edit().putString("active", existing.id).commit())
            return@runExclusive existing.id
        }
        val source = File(context.filesDir, WallpaperFitHelper.ACTIVE_WALLPAPER_FILE)
        if (!source.isFile) return@runExclusive null
        saveCurrentLocked(context, "Mi fondo", null).also {
            check(meta(context).edit().putString("active", it).commit())
        }
    }

    fun saveCurrent(context: Context, name: String, replaceId: String? = null): String =
        WallpaperStorageCoordinator.runExclusive { saveCurrentLocked(context, name, replaceId) }

    private fun saveCurrentLocked(context: Context, name: String, replaceId: String?): String {
        val source = File(context.filesDir, WallpaperFitHelper.ACTIVE_WALLPAPER_FILE)
        if (!source.isFile) throw IOException("Primero elegí una imagen")
        val id = replaceId ?: UUID.randomUUID().toString()
        directory(context, id)
        val parent = root(context).apply { if (!mkdirs() && !isDirectory) throw IOException("No se pudo crear la galería") }
        val staged = File(parent, ".$id.staged")
        val target = directory(context, id)
        return try {
            FileTransactions.prepareEmptyDirectory(staged)
            source.copyTo(File(staged, "wallpaper.jpg"))
            File(context.filesDir, WallpaperFitHelper.ACTIVE_SOURCE_FILE).takeIf(File::isFile)
                ?.copyTo(File(staged, "wallpaper_src.jpg"))
            val all = prefs(context).all
            val values = AtmosphereClockPolicy.ALL_KEYS.mapNotNull { key -> all[key]?.let { "clock:$key" to it } }.toMap().toMutableMap()
            val d = display(context).all
            listOf(WallpaperFitHelper.KEY_ACTIVE_FIT, WallpaperFitHelper.KEY_ACTIVE_FILL).forEach { key ->
                d[key]?.let { values["display:$key"] = it }
            }
            File(staged, "settings.txt").writeText(ProfileSnapshot(values).encode())
            File(staged, "name.txt").writeText(name.trim().take(100).ifEmpty { "Fondo" })
            listOf("theme-park-icon-pack.txt", "theme-park-routine.intent", "theme-park-routine.name")
                .forEach { fileName -> File(target, fileName).takeIf(File::isFile)?.copyTo(File(staged, fileName)) }
            FileTransactions.replaceDirectories(listOf(staged to target))
            id
        } finally { staged.deleteRecursively() }
    }

    fun rename(context: Context, id: String, name: String) = WallpaperStorageCoordinator.runExclusive {
        val target = directory(context, id)
        if (!File(target, "wallpaper.jpg").isFile) throw IOException("Perfil inexistente")
        FileTransactions.writeTextAtomically(File(target, "name.txt"), name.trim().take(100).ifEmpty { "Fondo" })
    }

    fun setIconPackName(context: Context, id: String, value: String?) = WallpaperStorageCoordinator.runExclusive {
        val target = directory(context, id)
        if (!File(target, "wallpaper.jpg").isFile) throw IOException("Perfil inexistente")
        val metadata = File(target, "theme-park-icon-pack.txt")
        val normalized = ProfileIconPackName.normalize(value)
        if (normalized == null) {
            if (metadata.exists() && !metadata.delete()) throw IOException("No se pudo quitar el paquete asociado")
        } else {
            FileTransactions.writeTextAtomically(metadata, normalized)
        }
    }

    fun setIconRoutine(context: Context, id: String, shortcutUri: String?, shortcutName: String? = null) = WallpaperStorageCoordinator.runExclusive {
        val target = directory(context, id)
        if (!File(target, "wallpaper.jpg").isFile) throw IOException("Perfil inexistente")
        val intentFile = File(target, "theme-park-routine.intent")
        val nameFile = File(target, "theme-park-routine.name")
        if (shortcutUri.isNullOrBlank()) {
            listOf(intentFile, nameFile).forEach { if (it.exists() && !it.delete()) throw IOException("No se pudo quitar la rutina") }
        } else {
            if (shortcutUri.length > 16_384 || !shortcutUri.startsWith("intent:")) throw IOException("Acceso directo de rutina inválido")
            FileTransactions.writeTextAtomically(intentFile, shortcutUri)
            val name = shortcutName?.trim()?.take(100).orEmpty()
            if (name.isEmpty()) nameFile.delete() else FileTransactions.writeTextAtomically(nameFile, name)
        }
    }

    fun duplicate(context: Context, id: String, name: String): String = WallpaperStorageCoordinator.runExclusive {
        val source = directory(context, id)
        if (!File(source, "wallpaper.jpg").isFile || !File(source, "settings.txt").isFile) throw IOException("Perfil incompleto")
        val newId = UUID.randomUUID().toString()
        val parent = root(context)
        val staged = File(parent, ".$newId.staged")
        try {
            FileTransactions.prepareEmptyDirectory(staged)
            source.listFiles().orEmpty().forEach { file -> if (file.isFile && file.name != "name.txt") file.copyTo(File(staged, file.name)) }
            FileTransactions.writeTextAtomically(File(staged, "name.txt"), name.trim().take(100).ifEmpty { "Copia" })
            FileTransactions.replaceDirectories(listOf(staged to directory(context, newId)))
            newId
        } finally { staged.deleteRecursively() }
    }

    fun delete(context: Context, id: String) = WallpaperStorageCoordinator.runExclusive {
        if (activeId(context) == id) throw IOException("No se puede borrar el perfil activo")
        val dir = directory(context, id)
        if (dir.exists() && !dir.deleteRecursively()) throw IOException("No se pudo borrar el perfil")
    }

    fun activate(context: Context, id: String) = WallpaperStorageCoordinator.runExclusive {
        val dir = directory(context, id)
        val image = File(dir, "wallpaper.jpg")
        val settings = File(dir, "settings.txt")
        if (!image.isFile || image.length() == 0L || !settings.isFile) throw IOException("El perfil está incompleto")
        val snapshot = ProfileSnapshot.decode(settings.readText())
        require(snapshot.values.keys.all { it.startsWith("clock:") || it.startsWith("display:") })
        val staged = mutableListOf<File>()
        var transaction: FileTransactions.ReplacementTransaction? = null
        var beforeClock: Map<String, *>? = null
        var beforeDisplay: Map<String, *>? = null
        var beforeMode: String? = null
        var beforeActive: String? = null
        var modeWasRead = false
        var activeWasRead = false
        try {
            val pairs = mutableListOf<Pair<File, File>>()
            val original = File(dir, "wallpaper_src.jpg").takeIf(File::isFile) ?: image
            for ((from, name) in listOf(image to WallpaperFitHelper.ACTIVE_WALLPAPER_FILE, original to WallpaperFitHelper.ACTIVE_SOURCE_FILE)) {
                val temp = File.createTempFile(".atmo-profile-", ".tmp", context.filesDir)
                staged += temp
                from.copyTo(temp, overwrite = true)
                pairs += temp to File(context.filesDir, name)
            }
            beforeClock = prefs(context).all
            beforeDisplay = display(context).all
            val modePrefs = context.getSharedPreferences("wallpaper_prefs", Context.MODE_PRIVATE)
            beforeMode = modePrefs.getString(PlaylistModeManager.KEY_MODE, null)
            modeWasRead = true
            beforeActive = activeId(context)
            activeWasRead = true
            transaction = FileTransactions.beginReplacingFiles(pairs)
            val editClock = prefs(context).edit()
            AtmosphereClockPolicy.ALL_KEYS.forEach(editClock::remove)
            val editDisplay = display(context).edit()
            listOf(WallpaperFitHelper.KEY_ACTIVE_FIT, WallpaperFitHelper.KEY_ACTIVE_FILL).forEach(editDisplay::remove)
            snapshot.values.forEach { (key, value) ->
                val editor = if (key.startsWith("clock:")) editClock else editDisplay
                put(editor, key.substringAfter(':'), value)
            }
            check(editClock.commit() && editDisplay.commit()) { "No se pudieron guardar los ajustes" }
            check(modePrefs.edit().putString(PlaylistModeManager.KEY_MODE, PlaylistModeManager.MODE_SINGLE).commit())
            check(meta(context).edit().putString("active", id).commit())
            transaction.commit()
        } catch (failure: Exception) {
            runCatching { transaction?.rollback() }.exceptionOrNull()?.let(failure::addSuppressed)
            beforeClock?.let { runCatching { restoreKeys(prefs(context), AtmosphereClockPolicy.ALL_KEYS.toSet(), it) }.exceptionOrNull()?.let(failure::addSuppressed) }
            beforeDisplay?.let { runCatching { restoreKeys(display(context), setOf(WallpaperFitHelper.KEY_ACTIVE_FIT, WallpaperFitHelper.KEY_ACTIVE_FILL), it) }.exceptionOrNull()?.let(failure::addSuppressed) }
            if (modeWasRead) runCatching {
                context.getSharedPreferences("wallpaper_prefs", Context.MODE_PRIVATE).edit().apply {
                    beforeMode?.let { putString(PlaylistModeManager.KEY_MODE, it) } ?: remove(PlaylistModeManager.KEY_MODE)
                }.commit()
            }.exceptionOrNull()?.let(failure::addSuppressed)
            if (activeWasRead) runCatching { meta(context).edit().apply {
                beforeActive?.let { putString("active", it) } ?: remove("active")
            }.commit() }
                .exceptionOrNull()?.let(failure::addSuppressed)
            throw failure
        } finally { staged.forEach(File::delete) }
        context.sendBroadcast(Intent("com.app.nosatmosphereeffect.RELOAD_WALLPAPER").setPackage(context.packageName))
    }
    private fun put(editor: android.content.SharedPreferences.Editor, key: String, value: Any) {
        when (value) {
            is String -> editor.putString(key, value)
            is Boolean -> editor.putBoolean(key, value)
            is Int -> editor.putInt(key, value)
            is Long -> editor.putLong(key, value)
            is Float -> editor.putFloat(key, value)
            else -> throw IllegalArgumentException("Tipo de ajuste no compatible")
        }
    }
    private fun restoreKeys(prefs: android.content.SharedPreferences, keys: Set<String>, values: Map<String, *>) {
        val edit = prefs.edit()
        keys.forEach { key ->
            val value = values[key]
            if (value == null) edit.remove(key) else if (value is Set<*>) {
                @Suppress("UNCHECKED_CAST") edit.putStringSet(key, value as Set<String>)
            } else put(edit, key, value)
        }
        edit.commit()
    }
}
