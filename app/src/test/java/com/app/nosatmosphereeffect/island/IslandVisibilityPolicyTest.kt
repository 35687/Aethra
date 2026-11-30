package com.app.nosatmosphereeffect.island

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandVisibilityPolicyTest {
    @Test
    fun overlayOnlyShowsWhenEnabledPermittedInteractiveAndUnlocked() {
        val enabled = IslandSettings(enabled = true, selectedPackages = setOf("com.example.app"))
        assertTrue(IslandVisibilityPolicy.shouldShow(enabled, true, true, true, false, false, true))
        assertFalse(IslandVisibilityPolicy.shouldShow(enabled, false, true, true, false, false, true))
        assertFalse(IslandVisibilityPolicy.shouldShow(enabled, true, false, true, false, false, true))
        assertFalse(IslandVisibilityPolicy.shouldShow(enabled, true, true, false, false, false, true))
        assertFalse(IslandVisibilityPolicy.shouldShow(enabled, true, true, true, true, false, true))
        assertFalse(IslandVisibilityPolicy.shouldShow(enabled, true, true, true, false, false, false))
        assertFalse(IslandVisibilityPolicy.shouldShow(enabled.copy(enabled = false), true, true, true, false, false, true))
        assertFalse(IslandVisibilityPolicy.shouldShow(enabled.copy(selectedPackages = emptySet()), true, true, true, false, false, true))
    }

    @Test
    fun fullscreenSuppressionCanBeTurnedOffByTheUser() {
        val enabled = IslandSettings(enabled = true, selectedPackages = setOf("com.example.app"))
        assertFalse(IslandVisibilityPolicy.shouldShow(enabled, true, true, true, false, true, true))
        assertTrue(IslandVisibilityPolicy.shouldShow(enabled.copy(hideOnFullscreen = false), true, true, true, false, true, true))
    }
}
