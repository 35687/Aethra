package com.ajit.dynamicisland.core

/** Small deterministic rules used by the overlay so Android window resizing stays camera-anchored. */
object IslandMotionPolicy {
    /** Smoothstep stays monotonic and never overshoots the target bounds. */
    fun progress(fraction: Float): Float {
        val t = fraction.coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    /** X offset for a CENTER_HORIZONTAL window, independent of its animated width. */
    fun windowCenterOffset(screenWidthPx: Int, cameraCenterPx: Int, userOffsetPx: Int): Int =
        cameraCenterPx - screenWidthPx / 2 + userOffsetPx

    fun hideOnLockScreen(enabled: Boolean, keyguardLocked: Boolean): Boolean = enabled && keyguardLocked
}
