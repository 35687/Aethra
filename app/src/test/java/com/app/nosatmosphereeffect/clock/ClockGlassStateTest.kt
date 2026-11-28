package com.app.nosatmosphereeffect.clock

import org.junit.Assert.*
import org.junit.Test

class ClockGlassStateTest {
    @Test fun `sanitized overlay keeps valid intensity and repairs nonfinite values`() {
        assertEquals(0f, ClockOverlayState(refraction = 0f).sanitized().refraction, 0f)
        assertEquals(2f, ClockOverlayState(refraction = 12f).sanitized().refraction, 0f)
        assertEquals(1f, ClockOverlayState(refraction = Float.NaN).sanitized().refraction, 0f)
    }
    @Test fun `atmosphere bridge preserves intensity in both directions`() {
        val state = ClockOverlayState(refraction = 0.25f)
        val atmosphere = com.app.nosatmosphereeffect.renderer.atmosphere.AtmosphereRenderState()
            .withClock(state)
        assertEquals(0.25f, atmosphere.clockOverlay().refraction, 0f)
    }
}
