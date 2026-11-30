package com.app.nosatmosphereeffect.island

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandMotionPolicyTest {
    @Test
    fun motionRequiresUserPreferenceAndPositiveSystemAnimationScales() {
        assertTrue(IslandMotionPolicy.shouldAnimate(true, 1f, 1f))
        assertFalse(IslandMotionPolicy.shouldAnimate(false, 1f, 1f))
        assertFalse(IslandMotionPolicy.shouldAnimate(true, 0f, 1f))
        assertFalse(IslandMotionPolicy.shouldAnimate(true, 1f, 0f))
        assertFalse(IslandMotionPolicy.shouldAnimate(true, Float.NaN, 1f))
    }
}
