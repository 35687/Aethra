package com.app.nosatmosphereeffect.renderer.layers

import android.content.SharedPreferences
import com.app.nosatmosphereeffect.renderer.parallax.ParallaxSettings

/** Which effects the layers can sit on top of. */
object LayersPolicy {
    /**
     * Zoom moves the photo's geometry, so the subject mask would stop lining up with the picture while it plays.
     * Every other effect keeps the photo in place, so the mask still fits what is drawn.
     */
    fun supports(effectId: String?): Boolean = effectId?.contains("ZOOM") != true
}

/** The layers switch and its settings, as one value the renderer can read without locking. */
data class LayersState(
    val enabled: Boolean = false,
    val settings: ParallaxSettings = ParallaxSettings()
) {
    companion object {
        fun read(prefs: SharedPreferences, effectId: String?): LayersState = LayersState(
            enabled = prefs.getBoolean(ParallaxSettings.KEY_ENABLED, false) && LayersPolicy.supports(effectId),
            settings = ParallaxSettings.read(prefs)
        )
    }
}

/**
 * The state the live wallpaper's renderers read. Written by the wallpaper service each time it configures its renderer,
 * the same way the wake transition is shared. An in-app preview does not write here: it reads its own.
 */
object LayersConfig {
    @Volatile var state: LayersState = LayersState()
        private set

    fun update(prefs: SharedPreferences, effectId: String?) {
        state = LayersState.read(prefs, effectId)
    }
}
