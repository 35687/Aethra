package com.app.nosatmosphereeffect.profiles

import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileIconPackNameTest {
    @Test fun `empty icon pack association clears profile value`() {
        assertEquals(null, ProfileIconPackName.normalize("  "))
    }

    @Test fun `icon pack association is trimmed and bounded`() {
        assertEquals("Blanco", ProfileIconPackName.normalize("  Blanco  "))
        assertEquals(100, ProfileIconPackName.normalize("x".repeat(130))?.length)
    }
}
