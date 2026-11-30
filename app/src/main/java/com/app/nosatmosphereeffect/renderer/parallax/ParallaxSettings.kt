package com.app.nosatmosphereeffect.renderer.parallax

import android.content.SharedPreferences

/** What drives the movement of the layers. */
enum class ParallaxMode(val id: Int) {
    /** Follows the phone's tilt. No battery cost while the phone is still. */
    TILT(0),
    /** A slow loop that needs no sensor and runs whenever the wallpaper is visible. */
    DRIFT(1),
    /** Tilt, plus the drift while the phone rests. */
    BOTH(2);

    companion object {
        fun fromId(id: Int) = entries.firstOrNull { it.id == id } ?: TILT
    }
}

/** User settings of the layered wallpaper. Everything is clamped, so a bad preference can never break rendering. */
data class ParallaxSettings(
    /** How far the layers travel, 0..1. */
    val strength: Float = 0.6f,
    val mode: ParallaxMode = ParallaxMode.TILT,
    /** How smoothly the layers follow, 0 (immediate) .. 1 (floaty). */
    val smoothing: Float = 0.6f,
    /** Frame cap while the layers move. 30 saves battery, 60 is smoother. */
    val maxFps: Int = 60,
    /** Darkens the far layer a little so the subject stands out, 0..1. */
    val depthShade: Float = 0.25f,
    /** Flips the tilt direction, for people who expect the layers to move the other way. */
    val invert: Boolean = false
) {
    fun sanitized() = copy(
        strength = strength.finiteOr(0.6f).coerceIn(0f, 1f),
        smoothing = smoothing.finiteOr(0.6f).coerceIn(0f, 1f),
        maxFps = if (maxFps <= 30) 30 else 60,
        depthShade = depthShade.finiteOr(0.25f).coerceIn(0f, 1f)
    )

    /** Largest shift of a layer as a fraction of the screen. Never zero, so the layers never leave their frame. */
    val maxShift: Float get() = 0.006f + 0.03f * strength

    val frameIntervalNanos: Long get() = 1_000_000_000L / maxFps

    companion object {
        const val KEY_STRENGTH = "parallax_strength"
        const val KEY_MODE = "parallax_mode"
        const val KEY_SMOOTHING = "parallax_smoothing"
        const val KEY_MAX_FPS = "parallax_max_fps"
        const val KEY_DEPTH_SHADE = "parallax_depth_shade"
        const val KEY_INVERT = "parallax_invert"
        /** The layers switch itself: it applies on top of whichever effect is active. */
        const val KEY_ENABLED = "layers_enabled"

        fun read(prefs: SharedPreferences): ParallaxSettings = ParallaxSettings(
            strength = prefs.getFloat(KEY_STRENGTH, 0.6f),
            mode = ParallaxMode.fromId(prefs.getInt(KEY_MODE, ParallaxMode.TILT.id)),
            smoothing = prefs.getFloat(KEY_SMOOTHING, 0.6f),
            maxFps = prefs.getInt(KEY_MAX_FPS, 60),
            depthShade = prefs.getFloat(KEY_DEPTH_SHADE, 0.25f),
            invert = prefs.getBoolean(KEY_INVERT, false)
        ).sanitized()

        private fun Float.finiteOr(fallback: Float) = if (isFinite()) this else fallback
    }
}

private fun Float.finiteOr(fallback: Float) = if (isFinite()) this else fallback
