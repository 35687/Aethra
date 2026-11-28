package com.app.nosatmosphereeffect.clock

import org.junit.Assert.*
import org.junit.Test

class ClockPreviewGeometryTest {
    @Test fun `square model mask stretches back onto the portrait photo`() {
        val t = ClockPreviewGeometry.maskTransform(1000, 2000, 320, 320, 500f, 1000f)!!
        assertEquals(1.5625f, t.scaleX, 0f)
        assertEquals(3.125f, t.scaleY, 0f)
        assertEquals(0f, t.translateX, 0f)
        assertEquals(0f, t.translateY, 0f)
        assertEquals(125f, 80f * t.scaleX + t.translateX, 0f)
    }
    @Test fun `wide photo and its mask share the same crop offset`() {
        val t = ClockPreviewGeometry.maskTransform(2000, 1000, 320, 320, 500f, 1000f)!!
        assertEquals(6.25f, t.scaleX, 0f)
        assertEquals(3.125f, t.scaleY, 0f)
        assertEquals(-750f, t.translateX, 0f)
        assertEquals(0f, t.translateY, 0f)
    }
    @Test fun `empty or invalid geometry never reaches a shader matrix`() {
        assertNull(ClockPreviewGeometry.maskTransform(0, 2000, 320, 320, 500f, 1000f))
        assertNull(ClockPreviewGeometry.maskTransform(1000, 2000, 0, 320, 500f, 1000f))
        assertNull(ClockPreviewGeometry.maskTransform(1000, 2000, 320, 320, Float.NaN, 1000f))
    }
}
