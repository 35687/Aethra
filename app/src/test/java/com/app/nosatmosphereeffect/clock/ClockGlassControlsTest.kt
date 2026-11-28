package com.app.nosatmosphereeffect.clock

import org.junit.Assert.*
import org.junit.Test

class ClockGlassControlsTest {
    @Test fun `refraction is finite and bounded including damaged preferences`() {
        assertEquals(0f, ClockGlassControls.sanitizeRefraction(-1f), 0f)
        assertEquals(0f, ClockGlassControls.sanitizeRefraction(0f), 0f)
        assertEquals(0.75f, ClockGlassControls.sanitizeRefraction(0.75f), 0f)
        assertEquals(2f, ClockGlassControls.sanitizeRefraction(99f), 0f)
        for (v in listOf(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY)) {
            assertEquals(1f, ClockGlassControls.sanitizeRefraction(v), 0f)
        }
    }
    @Test fun `fallback reconstructs the contour without the distance field halo`() {
        val rgb = 0x00336699
        assertEquals(rgb, ClockGlassControls.coveragePixel((80 shl 24) or rgb))
        assertEquals((255 shl 24) or rgb, ClockGlassControls.coveragePixel((200 shl 24) or rgb))
        val atEdge = ClockGlassControls.coveragePixel((128 shl 24) or rgb)
        assertTrue((atEdge ushr 24) in 120..140)
        assertEquals(rgb, atEdge and 0x00ffffff)
    }
}
