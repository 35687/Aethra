package com.ajit.dynamicisland.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandMotionPolicyTest {
    @Test fun `animation progress stays bounded and monotonic`() {
        val samples = (0..100).map { IslandMotionPolicy.progress(it / 100f) }
        assertEquals(0f, samples.first(), 0f)
        assertEquals(1f, samples.last(), 0f)
        assertTrue(samples.all { it in 0f..1f })
        assertTrue(samples.zipWithNext().all { (a, b) -> a <= b })
        assertEquals(0f, IslandMotionPolicy.progress(-1f), 0f)
        assertEquals(1f, IslandMotionPolicy.progress(2f), 0f)
    }

    @Test fun `window offset keeps the island anchored to camera while width changes`() {
        val screenWidth = 1080
        val cameraCenter = 540
        val offset = 12
        val windowOffset = IslandMotionPolicy.windowCenterOffset(screenWidth, cameraCenter, offset)
        listOf(180, 420, 900).forEach { width ->
            val windowLeft = screenWidth / 2 + windowOffset - width / 2
            val islandCenter = windowLeft + width / 2
            assertEquals(cameraCenter + offset, islandCenter)
        }
    }

    @Test fun `lock screen visibility follows the user setting`() {
        assertFalse(IslandMotionPolicy.hideOnLockScreen(false, true))
        assertFalse(IslandMotionPolicy.hideOnLockScreen(true, false))
        assertTrue(IslandMotionPolicy.hideOnLockScreen(true, true))
    }
}
