package com.aethra.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Lets the Material3 based screens of the wallpaper engine (editor, effect selector, playlists, clock) render with the
 * Aethra palette, shapes and type. Aethra components remain the target; this bridge is what keeps the legacy screens
 * on the same identity until each one is rebuilt.
 */
fun AethraColors.toMaterialColorScheme(): ColorScheme {
    val wash = surfaceRaised.let { accent.copy(alpha = if (isLight) 0.16f else 0.20f).compositeOver(it) }
    val wash2 = surfaceRaised.let { accentSecondary.copy(alpha = if (isLight) 0.14f else 0.18f).compositeOver(it) }
    val highest = if (isLight) Color(0xFFDDE2EC) else surfaceRaised.copy(alpha = 1f).compositeOver(Color(0x0DFFFFFF).compositeOver(surfaceRaised))
    val base = if (isLight) androidx.compose.material3.lightColorScheme() else androidx.compose.material3.darkColorScheme()
    return base.copy(
        primary = accent, onPrimary = onAccent,
        primaryContainer = wash, onPrimaryContainer = textPrimary,
        secondary = accentSecondary, onSecondary = onAccent,
        secondaryContainer = surfaceRaised, onSecondaryContainer = textPrimary,
        tertiary = accentSecondary, onTertiary = onAccent,
        tertiaryContainer = wash2, onTertiaryContainer = textPrimary,
        background = background, onBackground = textPrimary,
        surface = surface, onSurface = textPrimary,
        surfaceVariant = surfaceRaised, onSurfaceVariant = textSecondary,
        surfaceDim = background, surfaceBright = surfaceRaised,
        surfaceContainerLowest = background, surfaceContainerLow = surface, surfaceContainer = surface,
        surfaceContainerHigh = surfaceRaised, surfaceContainerHighest = highest,
        surfaceTint = accent,
        outline = textTertiary, outlineVariant = outline,
        error = danger, onError = background,
        inverseSurface = textPrimary, inverseOnSurface = background, inversePrimary = accent,
        scrim = Color.Black,
    )
}

val AethraMaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

fun aethraMaterialTypography(): Typography {
    fun s(size: Int, line: Int, w: FontWeight, track: Float = 0f) =
        TextStyle(fontSize = size.sp, lineHeight = line.sp, fontWeight = w, letterSpacing = track.sp)
    return Typography(
        displayLarge = s(44, 50, FontWeight.Light, -1f), displayMedium = s(36, 42, FontWeight.Light, -0.8f), displaySmall = s(30, 36, FontWeight.Light, -0.6f),
        headlineLarge = s(28, 34, FontWeight.Light, -0.4f), headlineMedium = s(24, 30, FontWeight.Normal, -0.3f), headlineSmall = s(22, 28, FontWeight.Medium, -0.2f),
        titleLarge = s(20, 26, FontWeight.Medium), titleMedium = s(16, 22, FontWeight.SemiBold), titleSmall = s(14, 20, FontWeight.SemiBold),
        bodyLarge = s(15, 22, FontWeight.Normal), bodyMedium = s(14, 20, FontWeight.Normal), bodySmall = s(12, 16, FontWeight.Normal, 0.2f),
        labelLarge = s(14, 20, FontWeight.Medium), labelMedium = s(12, 16, FontWeight.Medium, 0.2f), labelSmall = s(11, 14, FontWeight.SemiBold, 1.1f),
    )
}
