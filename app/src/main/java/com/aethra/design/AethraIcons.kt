package com.aethra.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Aethra's own icon set: 24dp grid, 1.75dp rounded stroke, no fills. Every glyph is built from the same
 * primitives (arcs, horizons, points of light) so the set reads as one family with the logo.
 */
object AethraIcons {
    private fun icon(name: String, vararg paths: String): ImageVector {
        val b = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        for (p in paths) {
            b.addPath(
                pathData = PathParser().parsePathString(p).toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        return b.build()
    }

    val Home = icon("home", "M4 10.5 12 4l8 6.5V19a1 1 0 0 1-1 1h-4v-5.5H9V20H5a1 1 0 0 1-1-1z")
    val Wallpapers = icon("wallpapers", "M6 5h12a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z", "M4 15.5l4.2-4.2 3.3 3.3 2.2-2.2L20 17", "M15.5 9h.01")
    val Island = icon("island", "M8 9h8a3 3 0 0 1 0 6H8a3 3 0 0 1 0-6z", "M16 12h.01", "M12 18.5v1.5")
    val Customize = icon("customize", "M4 8h10M18 8h2M4 16h2M10 16h10", "M14 5.5v5M6 13.5v5")
    val Settings = icon("settings", "M12 8.5a3.5 3.5 0 1 0 0 7 3.5 3.5 0 0 0 0-7z", "M12 3.5v2M12 18.5v2M3.5 12h2M18.5 12h2M6 6l1.4 1.4M16.6 16.6 18 18M6 18l1.4-1.4M16.6 7.4 18 6")
    val Chevron = icon("chevron", "M9.5 6.5 15 12l-5.5 5.5")
    val Check = icon("check", "M5 12.5l4.5 4.5L19 7.5")
    val Open = icon("open", "M8 16 16 8", "M9 8h7v7")
    val Layers = icon("layers", "M12 4 4 8.5l8 4.5 8-4.5z", "M4 12.5l8 4.5 8-4.5", "M4 16.5l8 4.5 8-4.5")
    val Shield = icon("shield", "M12 4l7 2.5v5.2c0 4-2.8 7.2-7 8.8-4.2-1.6-7-4.8-7-8.8V6.5z", "M9 12l2.2 2.2L15.5 10")
    val Modules = icon("modules", "M5 5h5v5H5zM14 5h5v5h-5zM5 14h5v5H5z", "M16.5 14v5M14 16.5h5")
    val Search = icon("search", "M10.8 4.5a6.3 6.3 0 1 0 0 12.6 6.3 6.3 0 0 0 0-12.6z", "M15.4 15.4 20 20")
}
