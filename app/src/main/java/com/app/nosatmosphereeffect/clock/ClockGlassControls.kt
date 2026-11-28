package com.app.nosatmosphereeffect.clock

/** Shared settings and distance-field reconstruction for the glass editor. */
object ClockGlassControls {
    const val REFRACTION_KEY = "clock_glass_refraction"
    const val DEFAULT_REFRACTION = 1f
    const val MAX_REFRACTION = 2f

    fun sanitizeRefraction(value: Float): Float =
        if (value.isFinite()) value.coerceIn(0f, MAX_REFRACTION) else DEFAULT_REFRACTION

    /** A field is not coverage: reconstruct its edge before drawing without AGSL. */
    fun coveragePixel(argb: Int): Int {
        val field = (argb ushr 24) / 255f
        val coverage = ((field - 0.5f) / 0.08f + 0.5f).coerceIn(0f, 1f)
        return ((coverage * 255f).toInt() shl 24) or (argb and 0x00ffffff)
    }
}
