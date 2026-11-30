package com.app.nosatmosphereeffect.island

enum class IslandPalette(val argb: Int, val label: String) {
    ICE(0xFF8EEBFF.toInt(), "Hielo"),
    MINT(0xFF8CF2D5.toInt(), "Menta"),
    VIOLET(0xFFC6B5FF.toInt(), "Violeta"),
    SUNSET(0xFFFFC09A.toInt(), "Atardecer");

    companion object {
        fun fromStorage(value: String?): IslandPalette =
            entries.firstOrNull { it.name == value } ?: ICE
    }
}

enum class IslandFontFamily {
    SYSTEM,
    SERIF,
    MONOSPACE;

    companion object {
        fun fromStorage(value: String?): IslandFontFamily =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

/**
 * Settings that are safe to persist. This type deliberately has no notification
 * payload fields: live notification text and PendingIntents belong to IslandEvent only.
 */
data class IslandSettings(
    val enabled: Boolean = false,
    val sourceDiscoveryEnabled: Boolean = false,
    val selectedPackages: Set<String> = emptySet(),
    val showNotificationText: Boolean = false,
    val widthDp: Int = 126,
    val heightDp: Int = 42,
    val horizontalOffsetDp: Int = 0,
    val verticalOffsetDp: Int = 0,
    val cornerRadiusDp: Int = 28,
    val fontScale: Float = 1f,
    val fontFamily: IslandFontFamily = IslandFontFamily.SYSTEM,
    val palette: IslandPalette = IslandPalette.ICE,
    val opacity: Float = 0.92f,
    val glassIntensity: Float = 0.55f,
    val animateTransitions: Boolean = true,
    val hideOnFullscreen: Boolean = true
) {
    fun normalized(): IslandSettings = copy(
        selectedPackages = selectedPackages
            .asSequence()
            .map(String::trim)
            .filter { it.isNotEmpty() && it.length <= MAX_PACKAGE_LENGTH }
            .toSet(),
        widthDp = widthDp.coerceIn(MIN_WIDTH_DP, MAX_WIDTH_DP),
        heightDp = heightDp.coerceIn(MIN_HEIGHT_DP, MAX_HEIGHT_DP),
        horizontalOffsetDp = horizontalOffsetDp.coerceIn(-MAX_OFFSET_DP, MAX_OFFSET_DP),
        verticalOffsetDp = verticalOffsetDp.coerceIn(-MAX_OFFSET_DP, MAX_OFFSET_DP),
        cornerRadiusDp = cornerRadiusDp.coerceIn(MIN_CORNER_DP, MAX_CORNER_DP),
        fontScale = fontScale.normalizedFloat(DEFAULT_FONT_SCALE, MIN_FONT_SCALE, MAX_FONT_SCALE),
        opacity = opacity.normalizedFloat(DEFAULT_OPACITY),
        glassIntensity = glassIntensity.normalizedFloat(DEFAULT_GLASS_INTENSITY)
    )

    private fun Float.normalizedFloat(fallback: Float, minimum: Float = 0f, maximum: Float = 1f): Float =
        if (isFinite()) coerceIn(minimum, maximum) else fallback

    companion object {
        const val MIN_WIDTH_DP = 96
        const val MAX_WIDTH_DP = 240
        const val MIN_HEIGHT_DP = 34
        const val MAX_HEIGHT_DP = 80
        const val MAX_OFFSET_DP = 80
        const val MAX_PACKAGE_LENGTH = 255
        const val MIN_CORNER_DP = 12
        const val MAX_CORNER_DP = 40
        const val MIN_FONT_SCALE = 0.75f
        const val MAX_FONT_SCALE = 1.25f
        const val DEFAULT_FONT_SCALE = 1f
        const val DEFAULT_OPACITY = 0.92f
        const val DEFAULT_GLASS_INTENSITY = 0.55f
    }
}

/** Only user-selected packages may be parsed for notification content. */
object IslandEventPolicy {
    fun shouldAccept(packageName: String, settings: IslandSettings): Boolean =
        settings.enabled && packageName in settings.selectedPackages

    /** Text is opt-in, trimmed, and bounded before it enters the in-memory event store. */
    fun displayText(title: CharSequence?, body: CharSequence?, settings: IslandSettings): String? {
        if (!settings.showNotificationText) return null
        val text = sequenceOf(title, body)
            .mapNotNull { it?.toString()?.trim()?.takeIf(String::isNotEmpty) }
            .joinToString(" · ")
            .take(MAX_DISPLAY_TEXT)
        return text.ifEmpty { null }
    }

    const val MAX_DISPLAY_TEXT = 80
}
