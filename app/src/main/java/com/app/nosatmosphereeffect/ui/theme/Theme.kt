package com.app.nosatmosphereeffect.ui.theme

import android.app.Activity
import android.os.SystemClock
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import com.aethra.design.AethraAdaptive
import com.aethra.design.AethraPalettes
import com.aethra.design.AethraPrefs
import com.aethra.design.AethraThemeMode
import com.aethra.design.AethraMaterialShapes
import com.aethra.design.LocalAethraColors
import com.aethra.design.aethraBasePalette
import com.aethra.design.aethraMaterialTypography
import com.aethra.design.toMaterialColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalAtmoExpressive = staticCompositionLocalOf { true }

/** When this screen's content was first composed; entrance animations only play just after it. */
val LocalAtmoEntranceStart = staticCompositionLocalOf { 0L }

@Composable
fun AtmoEngineTheme(
    /** Legacy parameters, ignored: appearance now comes from the shared Aethra settings. */
    expressive: Boolean? = null,
    themeMode: AppThemeMode? = null,
    pitchBlack: Boolean? = null,
    /** Aethra appearance. When null the saved settings are used. */
    aethraMode: AethraThemeMode? = null,
    adaptiveAccent: Boolean? = null,
    /** Editors drawn over a wallpaper preview stay dark whatever the app theme is. */
    forceDark: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val mode = aethraMode ?: AethraPrefs.themeMode(context)
    val adaptive = adaptiveAccent ?: AethraPrefs.adaptiveAccent(context)
    val seed = AethraPrefs.accentSeed(context)
    val aethra = remember(mode, systemDark, adaptive, seed, forceDark) {
        val base = when {
            forceDark && (mode == AethraThemeMode.LIGHT || (mode == AethraThemeMode.ADAPTIVE && !systemDark)) -> AethraPalettes.Dark
            else -> aethraBasePalette(mode, systemDark)
        }
        if (adaptive && seed != 0) AethraAdaptive.apply(base, Color(seed)) else base
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = aethra.isLight
            controller.isAppearanceLightNavigationBars = aethra.isLight
        }
    }
    val entranceStart = remember { SystemClock.uptimeMillis() }
    val scheme = remember(aethra) { aethra.toMaterialColorScheme() }
    val type = remember { aethraMaterialTypography() }
    CompositionLocalProvider(
        // Haptics and press feedback stay on; the shape-morphing "expressive" visuals are gone.
        LocalAtmoExpressive provides true,
        LocalAtmoEntranceStart provides entranceStart,
        LocalAethraColors provides aethra,
    ) {
        MaterialTheme(colorScheme = scheme, typography = type, shapes = AethraMaterialShapes, content = content)
    }
}
