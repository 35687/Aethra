package com.aethra.design

import androidx.compose.ui.graphics.toArgb

/**
 * Bridge for View-based screens (the island overlay and legacy settings pages). Exposes the same
 * tokens as ARGB ints so Views can adopt the palette without depending on Compose.
 */
object AethraViewBridge {
    class Palette(
        val background: Int, val surface: Int, val surfaceRaised: Int, val outline: Int,
        val accent: Int, val accentSecondary: Int, val onAccent: Int,
        val textPrimary: Int, val textSecondary: Int, val textTertiary: Int,
    )

    fun palette(mode: AethraThemeMode, systemDark: Boolean): Palette = of(aethraBasePalette(mode, systemDark))

    fun of(c: AethraColors) = Palette(
        c.background.toArgb(), c.surface.toArgb(), c.surfaceRaised.toArgb(), c.outline.toArgb(),
        c.accent.toArgb(), c.accentSecondary.toArgb(), c.onAccent.toArgb(),
        c.textPrimary.toArgb(), c.textSecondary.toArgb(), c.textTertiary.toArgb(),
    )

    const val RADIUS_CONTROL_DP = 16
    const val RADIUS_CARD_DP = 22
}
