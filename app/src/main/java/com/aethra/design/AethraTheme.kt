package com.aethra.design

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** How the Aethra surfaces are coloured. ADAPTIVE follows the system light/dark setting. */
enum class AethraThemeMode(val id: String) {
    ADAPTIVE("adaptive"), DARK("dark"), AMOLED("amoled"), LIGHT("light");

    companion object {
        fun fromId(id: String?) = entries.firstOrNull { it.id == id } ?: DARK
    }
}

object AethraSpacing {
    val xs = 4.dp; val s = 8.dp; val m = 12.dp; val l = 16.dp; val xl = 24.dp; val xxl = 32.dp
    /** Horizontal page margin. */
    val page = 20.dp
}

object AethraShapes {
    val chip = RoundedCornerShape(12.dp)
    val control = RoundedCornerShape(16.dp)
    val card = RoundedCornerShape(22.dp)
    val hero = RoundedCornerShape(30.dp)
    val pill = RoundedCornerShape(percent = 50)
}

object AethraMotion {
    /** Slow-out ease for entrances; Aethra animations settle rather than bounce. */
    val settle: Easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    const val FAST = 160
    const val MEDIUM = 280
    const val SLOW = 420
}

data class AethraTypography(
    val display: TextStyle, val title: TextStyle, val heading: TextStyle,
    val body: TextStyle, val bodyStrong: TextStyle, val caption: TextStyle, val label: TextStyle,
)

private fun typography(): AethraTypography = AethraTypography(
    display = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Light, letterSpacing = (-0.6).sp),
    title = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium, letterSpacing = (-0.2).sp),
    heading = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    body = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodyStrong = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    caption = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.2.sp),
    label = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp),
)

val LocalAethraColors = staticCompositionLocalOf { AethraPalettes.Dark }
val LocalAethraTypography = staticCompositionLocalOf { typography() }

/** Entry point to the tokens: `Aethra.colors.accent`, `Aethra.type.title`. */
object Aethra {
    val colors: AethraColors @Composable @ReadOnlyComposable get() = LocalAethraColors.current
    val type: AethraTypography @Composable @ReadOnlyComposable get() = LocalAethraTypography.current
}

/** Resolves the base palette for a mode, with the system dark setting used by ADAPTIVE. */
fun aethraBasePalette(mode: AethraThemeMode, systemDark: Boolean): AethraColors = when (mode) {
    AethraThemeMode.DARK -> AethraPalettes.Dark
    AethraThemeMode.AMOLED -> AethraPalettes.Amoled
    AethraThemeMode.LIGHT -> AethraPalettes.Light
    AethraThemeMode.ADAPTIVE -> if (systemDark) AethraPalettes.Dark else AethraPalettes.Light
}

/**
 * @param accentSeed colour sampled from the active wallpaper; when non-null the accent pair adapts to it
 * while keeping at least 4.5:1 contrast.
 */
@Composable
fun AethraTheme(
    mode: AethraThemeMode,
    accentSeed: Color? = null,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val colors = remember(mode, systemDark, accentSeed) {
        val base = aethraBasePalette(mode, systemDark)
        if (accentSeed != null) AethraAdaptive.apply(base, accentSeed) else base
    }
    val scheme = remember(colors) { colors.toMaterialColorScheme() }
    CompositionLocalProvider(
        LocalAethraColors provides colors,
        LocalAethraTypography provides remember { typography() },
    ) {
        // Material components (sheets, dialogs, text fields) inside the shell use the same palette.
        androidx.compose.material3.MaterialTheme(colorScheme = scheme, typography = remember { aethraMaterialTypography() }, shapes = AethraMaterialShapes, content = content)
    }
}
