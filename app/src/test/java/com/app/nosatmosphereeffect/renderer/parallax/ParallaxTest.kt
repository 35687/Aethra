package com.app.nosatmosphereeffect.renderer.parallax

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ParallaxTest {
    private val frag = File("src/main/assets/shaders/parallax/parallax.frag").readText()

    @Test fun shaderDeclaresEveryUniformTheRendererSets() {
        listOf(
            "uParallaxOffset", "uParallaxMax", "uLayered", "uDepthShade",
            "uScrollOffsetX", "uScrollWindowX", "uClockSubjectMask", "uTextureSharp", "uTextureBlur", "uDimLevel"
        ).forEach { name -> assertTrue("missing $name", Regex("""uniform\s+\w+\s+$name\b""").containsMatchIn(frag)) }
    }

    @Test fun shaderKeepsTheClockAndDepthPipeline() {
        assertTrue("compositeClock(" in frag)
        assertTrue("applyClockDepth(" in frag)
    }

    @Test fun settingsAreClampedAndNeverFreezeTheLayers() {
        val s = ParallaxSettings(strength = 9f, smoothing = -3f, maxFps = 144, depthShade = Float.NaN).sanitized()
        assertEquals(1f, s.strength, 0f)
        assertEquals(0f, s.smoothing, 0f)
        assertEquals(60, s.maxFps)
        assertEquals(0.25f, s.depthShade, 0f)
        assertTrue(ParallaxSettings(strength = 0f).maxShift > 0f)
        assertTrue(ParallaxSettings(strength = 1f).maxShift < 0.1f)
    }

    @Test fun frameCapMapsToNanoseconds() {
        assertEquals(33_333_333L, ParallaxSettings(maxFps = 30).frameIntervalNanos)
        assertEquals(16_666_666L, ParallaxSettings(maxFps = 60).frameIntervalNanos)
    }

    @Test fun modeIdsRoundTripAndUnknownMeansTilt() {
        ParallaxMode.entries.forEach { assertEquals(it, ParallaxMode.fromId(it.id)) }
        assertEquals(ParallaxMode.TILT, ParallaxMode.fromId(42))
    }
}
