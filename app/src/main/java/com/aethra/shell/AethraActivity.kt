package com.aethra.shell

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.lifecycleScope
import com.aethra.data.WallpaperRepo
import com.aethra.data.WallpaperState
import com.aethra.design.*
import com.ajit.dynamicisland.screens.Setup
import com.app.nosatmosphereeffect.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Aethra host: one Compose activity with five sections. Existing activities (editor, profiles, island pages)
 * stay reachable and keep their intents; this shell only replaces the entry point and navigation.
 */
class AethraActivity : ComponentActivity() {
    private var section by mutableStateOf(AethraSection.HOME)
    private var resumeTick by mutableIntStateOf(0)
    private var wallpaper by mutableStateOf(WallpaperState.Empty)
    private var mode by mutableStateOf(AethraThemeMode.DARK)
    private var adaptiveAccent by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mode = AethraPrefs.themeMode(this)
        adaptiveAccent = AethraPrefs.adaptiveAccent(this)
        section = savedInstanceState?.getInt(STATE_SECTION)?.let(AethraSection::fromId) ?: sectionFrom(intent)
        setContent { AethraApp() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        section = sectionFrom(intent)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_SECTION, section.id)
    }

    override fun onResume() {
        super.onResume()
        resumeTick++
        lifecycleScope.launch { wallpaper = withContext(Dispatchers.IO) { WallpaperRepo.load(applicationContext) } }
    }

    private fun sectionFrom(i: Intent?): AethraSection = when {
        i == null -> AethraSection.HOME
        i.hasExtra(AethraSection.EXTRA_SECTION) -> AethraSection.fromId(i.getIntExtra(AethraSection.EXTRA_SECTION, 0))
        else -> AethraSection.HOME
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
            BackHandler(enabled = section != AethraSection.HOME) { section = AethraSection.HOME }
            val items = listOf(
                AethraNavItem(stringResource(R.string.aethra_nav_home), AethraIcons.Home),
                AethraNavItem(stringResource(R.string.aethra_nav_wallpapers), AethraIcons.Wallpapers),
                AethraNavItem(stringResource(R.string.aethra_nav_island), AethraIcons.Island),
                AethraNavItem(stringResource(R.string.aethra_nav_customize), AethraIcons.Customize),
                AethraNavItem(stringResource(R.string.aethra_nav_settings), AethraIcons.Settings),
            )
            Column(Modifier.fillMaxSize().background(c.background)) {
                Box(Modifier.weight(1f)) {
                    Crossfade(section, animationSpec = tween(AethraMotion.MEDIUM), label = "section") { s ->
                        when (s) {
                            AethraSection.HOME -> HomeScreen(this@AethraActivity, wallpaper, remember(resumeTick) { Setup.ready(this@AethraActivity) }) { section = it }
                            AethraSection.WALLPAPERS -> WallpapersScreen(this@AethraActivity, wallpaper)
                            AethraSection.ISLAND -> IslandScreen(this@AethraActivity, resumeTick)
                            AethraSection.CUSTOMIZE -> CustomizeScreen(this@AethraActivity)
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

    private companion object { const val STATE_SECTION = "aethra_section" }
}
