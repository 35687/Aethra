package com.app.nosatmosphereeffect.island

object IslandVisibilityPolicy {
    fun shouldShow(
        settings: IslandSettings,
        accessibilityEnabled: Boolean,
        notificationAccessEnabled: Boolean,
        screenInteractive: Boolean,
        keyguardLocked: Boolean,
        fullscreenWindow: Boolean,
        hasActiveEvents: Boolean
    ): Boolean =
        settings.enabled &&
            settings.selectedPackages.isNotEmpty() &&
            accessibilityEnabled &&
            notificationAccessEnabled &&
            screenInteractive &&
            !keyguardLocked &&
            hasActiveEvents &&
            !(settings.hideOnFullscreen && fullscreenWindow)
}
