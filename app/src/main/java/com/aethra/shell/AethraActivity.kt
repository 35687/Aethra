package com.aethra.shell

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.app.role.RoleManager
import android.provider.Settings
import androidx.activity.SystemBarStyle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.lifecycleScope
import com.aethra.data.WallpaperRepo
import com.aethra.data.WallpaperState
import com.aethra.design.*
import com.aethra.launcher.AethraLauncherActivity
import com.aethra.launcher.LauncherPreferences
import com.ajit.dynamicisland.MainActivity as LegacyIslandMain
import com.ajit.dynamicisland.OnboardingActivity
import com.ajit.dynamicisland.core.Prefs
import com.ajit.dynamicisland.core.modules.ModuleRegistry
import com.ajit.dynamicisland.screens.Setup
import com.app.nosatmosphereeffect.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Aethra host: one Compose activity with five sections. The island screens live inside the Island section;
 * detail screens (editor, gallery, island sub pages, inbox) are still separate activities and keep their intents.
 */
class AethraActivity : AppCompatActivity() {
    private var section by mutableStateOf(AethraSection.START)
    private var islandPage by mutableStateOf(IslandPage.OVERVIEW)
    private var focusPkg by mutableStateOf<String?>(null)
    private var islandBadge by mutableStateOf<String?>(null)
    private var resumeTick by mutableIntStateOf(0)
    private var wallpaper by mutableStateOf(WallpaperState.Empty)
    private var mode by mutableStateOf(AethraThemeMode.DARK)
    private var adaptiveAccent by mutableStateOf(true)
    private var isDefaultLauncher by mutableStateOf(false)
    private var launcherIconTint by mutableIntStateOf(LauncherPreferences.ORIGINAL_COLORS)
    internal val library = WallpaperLibrary(this) { reloadWallpapers(ensureInitial = true) }

    private val homeRoleRequest = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        refreshHomeRole()
        if (result.resultCode == RESULT_OK && isDefaultLauncher) openLauncherHome()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mode = AethraPrefs.themeMode(this)
        adaptiveAccent = AethraPrefs.adaptiveAccent(this)
        // First run: existing users who already granted everything skip onboarding.
        if (!OnboardingActivity.done(this)) {
            if (Setup.ready(this)) Prefs(this).set(OnboardingActivity.PREF_DONE, true)
            else startActivity(Intent(this, OnboardingActivity::class.java))
        }
        ModuleRegistry.start(this)
        if (savedInstanceState != null) {
            section = AethraSection.fromId(savedInstanceState.getInt(STATE_SECTION))
            islandPage = IslandPage.fromId(savedInstanceState.getInt(STATE_PAGE))
        } else apply(intent)
        setContent { AethraApp() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        apply(intent)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_SECTION, section.id)
        outState.putInt(STATE_PAGE, islandPage.id)
    }

    override fun onResume() {
        super.onResume()
        // Pick up modules installed, removed or changed while we were away (publishes only real changes).
        ModuleRegistry.rescan()
        resumeTick++
        refreshHomeRole()
        launcherIconTint = LauncherPreferences.iconTint(this)
        reloadWallpapers(ensureInitial = section == AethraSection.WALLPAPERS)
    }

    override fun onDestroy() {
        library.close()
        super.onDestroy()
    }

    /** Reloads the wallpaper profiles. The library creates the first profile from the current wallpaper if none exists. */
    internal fun reloadWallpapers(ensureInitial: Boolean = false) {
        lifecycleScope.launch {
            val loaded = withContext(Dispatchers.IO) { WallpaperRepo.load(applicationContext, ensureInitial) }
            wallpaper = loaded
            AethraPrefs.setAccentSeed(this@AethraActivity, loaded.seed?.toArgb() ?: 0)
        }
    }

    private fun apply(i: Intent?) {
        if (i == null) return
        if (i.hasExtra(AethraSection.EXTRA_SECTION)) section = AethraSection.fromId(i.getIntExtra(AethraSection.EXTRA_SECTION, 0))
        if (i.hasExtra(EXTRA_ISLAND_PAGE)) islandPage = IslandPage.fromId(i.getIntExtra(EXTRA_ISLAND_PAGE, 0))
        i.getStringExtra(LegacyIslandMain.EXTRA_MODULE)?.let { focusPkg = it }
    }

    @Composable
    private fun AethraApp() {
        val seed = if (adaptiveAccent) wallpaper.seed else null
        AethraTheme(mode, seed) {
            val c = Aethra.colors
            LaunchedEffect(c.isLight) {
                val bar = if (c.isLight) SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT) else SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = bar, navigationBarStyle = bar)
            }
            LaunchedEffect(section) { if (section == AethraSection.WALLPAPERS) reloadWallpapers(ensureInitial = true) }
            BackHandler(enabled = section != AethraSection.START) { section = AethraSection.START }
            val items = listOf(
                AethraNavItem(stringResource(R.string.aethra_nav_home), AethraIcons.Home),
                AethraNavItem(stringResource(R.string.aethra_nav_wallpapers), AethraIcons.Wallpapers),
                AethraNavItem(stringResource(R.string.aethra_nav_island), AethraIcons.Island, islandBadge),
                AethraNavItem(stringResource(R.string.aethra_nav_customize), AethraIcons.Customize),
                AethraNavItem(stringResource(R.string.aethra_nav_settings), AethraIcons.Settings),
            )
            Column(Modifier.fillMaxSize().background(c.background)) {
                Box(Modifier.weight(1f)) {
                    Crossfade(section, animationSpec = tween(AethraMotion.MEDIUM), label = "section") { s ->
                        when (s) {
                            AethraSection.HOME -> HomeScreen(this@AethraActivity, wallpaper, remember(resumeTick) { Setup.ready(this@AethraActivity) }, { library.openEditor() }) { sec, page -> section = sec; islandPage = page }
                            AethraSection.WALLPAPERS -> WallpaperLibraryScreen(this@AethraActivity, wallpaper, library)
                            AethraSection.ISLAND -> IslandSection(
                                this@AethraActivity, islandPage, { islandPage = it }, resumeTick, focusPkg,
                                { unread -> islandBadge = if (!Setup.ready(this@AethraActivity)) "!" else unread?.takeIf { it > 0 }?.let { n -> if (n > 99) "99+" else n.toString() } },
                                { focusPkg = null },
                            )
                            AethraSection.CUSTOMIZE -> CustomizeScreen(
                                activity = this@AethraActivity,
                                goWallpapers = { section = AethraSection.WALLPAPERS },
                                isDefaultLauncher = isDefaultLauncher,
                                launcherIconTint = launcherIconTint,
                                onMakeDefaultLauncher = { if (isDefaultLauncher) openLauncherHome() else requestDefaultLauncher() },
                                onLauncherIconTintChange = {
                                    launcherIconTint = it
                                    LauncherPreferences.setIconTint(this@AethraActivity, it)
                                },
                            )
                            AethraSection.SETTINGS -> SettingsScreen(
                                this@AethraActivity, resumeTick, mode,
                                { mode = it; AethraPrefs.setThemeMode(this@AethraActivity, it) },
                                adaptiveAccent,
                                { adaptiveAccent = it; AethraPrefs.setAdaptiveAccent(this@AethraActivity, it) },
                            )
                        }
                    }
                }
                AethraNavBar(items, section.ordinal, { section = AethraSection.entries[it] })
            }
        }
    }

    private fun refreshHomeRole() {
        isDefaultLauncher = runCatching {
            getSystemService(RoleManager::class.java)?.isRoleHeld(RoleManager.ROLE_HOME) == true
        }.getOrDefault(false)
    }

    private fun requestDefaultLauncher() {
        val roleManager = getSystemService(RoleManager::class.java)
        val request = if (roleManager?.isRoleAvailable(RoleManager.ROLE_HOME) == true) {
            roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
        } else {
            Intent(Settings.ACTION_HOME_SETTINGS)
        }
        homeRoleRequest.launch(request)
    }

    private fun openLauncherHome() {
        startActivity(Intent(this, AethraLauncherActivity::class.java))
    }

    companion object {
        const val EXTRA_ISLAND_PAGE = "com.aethra.extra.ISLAND_PAGE"
        private const val STATE_SECTION = "aethra_section"
        private const val STATE_PAGE = "aethra_island_page"

        /** Translates an intent aimed at the legacy island MainActivity into one for the shell. */
        fun forwardLegacy(ctx: Context, src: Intent): Intent {
            val out = Intent(ctx, AethraActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            if (src.hasExtra(LegacyIslandMain.EXTRA_NAV)) {
                val nav = src.getIntExtra(LegacyIslandMain.EXTRA_NAV, LegacyIslandMain.NAV_ISLAND)
                out.putExtra(AethraSection.EXTRA_SECTION, AethraSection.fromLegacyTab(nav).id)
                out.putExtra(EXTRA_ISLAND_PAGE, AethraSection.islandPageForLegacyTab(nav).id)
            } else {
                out.putExtra(AethraSection.EXTRA_SECTION, AethraSection.ISLAND.id)
                out.putExtra(EXTRA_ISLAND_PAGE, IslandPage.fromId(src.getIntExtra(LegacyIslandMain.EXTRA_TAB, LegacyIslandMain.TAB_ISLAND)).id)
            }
            src.getStringExtra(LegacyIslandMain.EXTRA_MODULE)?.let { out.putExtra(LegacyIslandMain.EXTRA_MODULE, it) }
            return out
        }
    }
}
