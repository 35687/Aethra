package com.app.nosatmosphereeffect.island

import android.content.Context
import androidx.core.content.edit

/** Persists preferences only; notification titles, bodies and actions are never stored. */
class IslandSettingsStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun load(): IslandSettings = IslandSettings(
        enabled = preferences.getBoolean(KEY_ENABLED, false),
        sourceDiscoveryEnabled = preferences.getBoolean(KEY_DISCOVERY, false),
        selectedPackages = preferences.getStringSet(KEY_PACKAGES, emptySet()).orEmpty().toSet(),
        showNotificationText = preferences.getBoolean(KEY_TEXT, false),
        widthDp = preferences.getInt(KEY_WIDTH, 126),
        heightDp = preferences.getInt(KEY_HEIGHT, 42),
        horizontalOffsetDp = preferences.getInt(KEY_X, 0),
        verticalOffsetDp = preferences.getInt(KEY_Y, 0),
        cornerRadiusDp = preferences.getInt(KEY_CORNER, 28),
        fontScale = preferences.getFloat(KEY_FONT_SCALE, IslandSettings.DEFAULT_FONT_SCALE),
        fontFamily = IslandFontFamily.fromStorage(preferences.getString(KEY_FONT_FAMILY, null)),
        palette = IslandPalette.fromStorage(preferences.getString(KEY_PALETTE, null)),
        opacity = preferences.getFloat(KEY_OPACITY, IslandSettings.DEFAULT_OPACITY),
        glassIntensity = preferences.getFloat(KEY_GLASS, IslandSettings.DEFAULT_GLASS_INTENSITY),
        animateTransitions = preferences.getBoolean(KEY_ANIMATION, true),
        hideOnFullscreen = preferences.getBoolean(KEY_FULLSCREEN, true)
    ).normalized()

    fun save(settings: IslandSettings) {
        val safe = settings.normalized()
        preferences.edit {
            putBoolean(KEY_ENABLED, safe.enabled)
            putBoolean(KEY_DISCOVERY, safe.sourceDiscoveryEnabled)
            putStringSet(KEY_PACKAGES, safe.selectedPackages)
            putBoolean(KEY_TEXT, safe.showNotificationText)
            putInt(KEY_WIDTH, safe.widthDp)
            putInt(KEY_HEIGHT, safe.heightDp)
            putInt(KEY_X, safe.horizontalOffsetDp)
            putInt(KEY_Y, safe.verticalOffsetDp)
            putInt(KEY_CORNER, safe.cornerRadiusDp)
            putFloat(KEY_FONT_SCALE, safe.fontScale)
            putString(KEY_FONT_FAMILY, safe.fontFamily.name)
            putString(KEY_PALETTE, safe.palette.name)
            putFloat(KEY_OPACITY, safe.opacity)
            putFloat(KEY_GLASS, safe.glassIntensity)
            putBoolean(KEY_ANIMATION, safe.animateTransitions)
            putBoolean(KEY_FULLSCREEN, safe.hideOnFullscreen)
        }
    }

    private companion object {
        const val FILE_NAME = "atmo_island_preferences"
        const val KEY_ENABLED = "enabled"
        const val KEY_DISCOVERY = "source_discovery_enabled"
        const val KEY_PACKAGES = "selected_packages"
        const val KEY_TEXT = "show_notification_text"
        const val KEY_WIDTH = "width_dp"
        const val KEY_HEIGHT = "height_dp"
        const val KEY_X = "horizontal_offset_dp"
        const val KEY_Y = "vertical_offset_dp"
        const val KEY_CORNER = "corner_radius_dp"
        const val KEY_FONT_SCALE = "font_scale"
        const val KEY_FONT_FAMILY = "font_family"
        const val KEY_PALETTE = "palette"
        const val KEY_OPACITY = "opacity"
        const val KEY_GLASS = "glass_intensity"
        const val KEY_ANIMATION = "animate_transitions"
        const val KEY_FULLSCREEN = "hide_on_fullscreen"
    }
}
