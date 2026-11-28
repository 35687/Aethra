package com.app.nosatmosphereeffect.profiles

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileSelectionPolicyTest {
    @Test fun `only active profile accepts current wallpaper settings`() {
        assertTrue(ProfileSelectionPolicy.canSaveCurrentInto("active-id", "active-id"))
        assertFalse(ProfileSelectionPolicy.canSaveCurrentInto("preview-id", "active-id"))
        assertFalse(ProfileSelectionPolicy.canSaveCurrentInto("active-id", null))
    }

    @Test fun `customizing active profile does not reload its older snapshot`() {
        assertFalse(ProfileSelectionPolicy.needsActivation("active-id", "active-id"))
        assertTrue(ProfileSelectionPolicy.needsActivation("preview-id", "active-id"))
        assertTrue(ProfileSelectionPolicy.needsActivation("active-id", null))
    }
}
