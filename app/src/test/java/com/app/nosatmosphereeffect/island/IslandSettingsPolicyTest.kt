package com.app.nosatmosphereeffect.island

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandSettingsPolicyTest {
    @Test
    fun notificationsAreOffAndSourcesEmptyByDefault() {
        val settings = IslandSettings()
        assertFalse(settings.enabled)
        assertFalse(settings.sourceDiscoveryEnabled)
        assertTrue(settings.selectedPackages.isEmpty())
        assertFalse(settings.showNotificationText)
    }

    @Test
    fun notificationIsAcceptedOnlyForAnEnabledSelectedPackage() {
        val settings = IslandSettings(
            enabled = true,
            selectedPackages = setOf("com.example.music")
        )
        assertTrue(IslandEventPolicy.shouldAccept("com.example.music", settings))
        assertFalse(IslandEventPolicy.shouldAccept("com.example.chat", settings))
        assertFalse(IslandEventPolicy.shouldAccept("com.example.music", settings.copy(enabled = false)))
    }

    @Test
    fun boundedDisplayTextIsHiddenByDefaultAndClampedWhenEnabled() {
        val settings = IslandSettings()
        assertEquals(null, IslandEventPolicy.displayText("Private title", "Private body", settings))

        val visible = IslandEventPolicy.displayText(
            title = "A".repeat(100),
            body = null,
            settings = settings.copy(showNotificationText = true)
        )
        assertEquals(80, visible?.length)
    }

    @Test
    fun visualSettingsAreClampedToSafeBounds() {
        val normalized = IslandSettings(
            widthDp = 1,
            heightDp = 500,
            opacity = Float.NaN,
            glassIntensity = 4f,
            horizontalOffsetDp = -500,
            verticalOffsetDp = 500
        ).normalized()

        assertEquals(96, normalized.widthDp)
        assertEquals(80, normalized.heightDp)
        assertEquals(0.92f, normalized.opacity, 0.001f)
        assertEquals(1f, normalized.glassIntensity, 0.001f)
        assertEquals(-80, normalized.horizontalOffsetDp)
        assertEquals(80, normalized.verticalOffsetDp)
    }
}
