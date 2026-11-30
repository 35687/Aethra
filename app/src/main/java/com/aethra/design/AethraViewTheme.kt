package com.aethra.design

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color

/** Resolves the same colours the Compose shell uses, for View based screens that run in their own activity. */
object AethraViewTheme {
    fun colors(ctx: Context): AethraColors {
        val systemDark = (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val base = aethraBasePalette(AethraPrefs.themeMode(ctx), systemDark)
        val seed = AethraPrefs.accentSeed(ctx)
        return if (AethraPrefs.adaptiveAccent(ctx) && seed != 0) AethraAdaptive.apply(base, Color(seed)) else base
    }
}
