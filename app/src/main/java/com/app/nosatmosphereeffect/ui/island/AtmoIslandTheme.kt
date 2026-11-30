package com.app.nosatmosphereeffect.ui.island

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.app.nosatmosphereeffect.ui.theme.AtmoTypography

private val IslandColors = darkColorScheme(
    primary = Color(0xFF8EEBFF),
    onPrimary = Color(0xFF00242B),
    primaryContainer = Color(0xFF123C48),
    onPrimaryContainer = Color(0xFFD3F7FF),
    secondary = Color(0xFFB4C7FF),
    onSecondary = Color(0xFF1A2A48),
    tertiary = Color(0xFF8CF2D5),
    onTertiary = Color(0xFF00382D),
    background = Color(0xFF070B10),
    onBackground = Color(0xFFF3F7FA),
    surface = Color(0xFF10161D),
    onSurface = Color(0xFFF3F7FA),
    surfaceVariant = Color(0xFF202933),
    onSurfaceVariant = Color(0xFFB3C0CA),
    outline = Color(0xFF586672),
    error = Color(0xFFFFB4AB)
)

@Composable
fun AtmoIslandTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = IslandColors,
        typography = AtmoTypography,
        content = content
    )
}
