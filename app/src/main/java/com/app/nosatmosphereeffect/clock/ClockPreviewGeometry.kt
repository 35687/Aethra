package com.app.nosatmosphereeffect.clock

import kotlin.math.max

data class ClockMaskTransform(
    val scaleX: Float, val scaleY: Float,
    val translateX: Float, val translateY: Float
)

/** The model mask is in normalized PHOTO coordinates, even if its bitmap is square. */
object ClockPreviewGeometry {
    fun maskTransform(
        photoWidth: Int, photoHeight: Int, maskWidth: Int, maskHeight: Int,
        viewWidth: Float, viewHeight: Float
    ): ClockMaskTransform? {
        if (photoWidth <= 0 || photoHeight <= 0 || maskWidth <= 0 || maskHeight <= 0 ||
            !viewWidth.isFinite() || !viewHeight.isFinite() || viewWidth <= 0f || viewHeight <= 0f
        ) return null
        val scale = max(viewWidth / photoWidth, viewHeight / photoHeight)
        return ClockMaskTransform(
            scale * photoWidth / maskWidth,
            scale * photoHeight / maskHeight,
            (viewWidth - photoWidth * scale) / 2f,
            (viewHeight - photoHeight * scale) / 2f
        )
    }
}
