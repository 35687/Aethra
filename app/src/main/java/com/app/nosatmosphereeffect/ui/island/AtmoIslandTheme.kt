package com.app.nosatmosphereeffect.ui.island

import androidx.compose.runtime.Composable
import com.app.nosatmosphereeffect.ui.theme.AtmoEngineTheme

/** Kept for existing call sites; the gallery now uses the same Aethra theme as every other screen. */
@Composable
fun AtmoIslandTheme(content: @Composable () -> Unit) = AtmoEngineTheme(content = content)
