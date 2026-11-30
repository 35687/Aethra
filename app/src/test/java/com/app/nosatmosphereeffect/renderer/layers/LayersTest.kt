package com.app.nosatmosphereeffect.renderer.layers

import com.app.nosatmosphereeffect.renderer.parallax.ParallaxMode
import com.app.nosatmosphereeffect.renderer.parallax.ParallaxSettings
import com.app.nosatmosphereeffect.ui.model.EffectCatalog
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LayersTest {
    private fun shader(name: String) = File("src/main/assets/shaders/layers/$name").readText()
    private fun declares(src: String, name: String) =
        Regex("""uniform\s+\w+\s+$name\b""").containsMatchIn(src)

    @Test fun layersWorkWithEveryEffectExceptTheOnesThatMoveThePhoto() {
        val unsupported = EffectCatalog.items.map { it.id }.filterNot(LayersPolicy::supports)
        assertEquals(listOf("ZOOM", "ZOOM_REVERSE"), unsupported)
        assertTrue(LayersPolicy.supports(null))
    }

    @Test fun compositeShaderDeclaresWhatTheRendererSets() {
        val src = shader("composite.frag")
        listOf("uFrame", "uFill", "uMask", "uOffset", "uMax", "uShade", "uMaskReady", "uWindowX", "uOffsetX")
            .forEach { assertTrue("composite is missing $it", declares(src, it)) }
    }

    @Test fun fillShaderDeclaresWhatTheRendererSets() {
        val src = shader("fill.frag")
        listOf("uSrc", "uMask", "uStep", "uPass", "uWindowX", "uOffsetX", "uMaskReady")
            .forEach { assertTrue("fill is missing $it", declares(src, it)) }
    }

    @Test fun backgroundBehindTheSubjectComesFromTheFillNotTheBlurredPhoto() {
        // The ring of blur around the subject came from mixing in a blurred copy of the photo.
        val src = shader("composite.frag")
        assertTrue("uFill" in src)
        assertFalse("uTextureBlur" in src)
    }

    @Test fun settingsAreClampedAndNeverFreezeTheLayers() {
        val s = ParallaxSettings(strength = 9f, smoothing = -3f, maxFps = 144, depthShade = Float.NaN).sanitized()
        assertEquals(1f, s.strength, 0f)
        assertEquals(0f, s.smoothing, 0f)
        assertEquals(60, s.maxFps)
        assertEquals(0.25f, s.depthShade, 0f)
        assertTrue(ParallaxSettings(strength = 0f).maxShift > 0f)
        assertTrue(ParallaxSettings(strength = 1f).maxShift < 0.05f)
    }

    @Test fun frameCapMapsToNanoseconds() {
        assertEquals(33_333_333L, ParallaxSettings(maxFps = 30).frameIntervalNanos)
        assertEquals(16_666_666L, ParallaxSettings(maxFps = 60).frameIntervalNanos)
    }

    @Test fun modeIdsRoundTripAndUnknownMeansTilt() {
        ParallaxMode.entries.forEach { assertEquals(it, ParallaxMode.fromId(it.id)) }
        assertEquals(ParallaxMode.TILT, ParallaxMode.fromId(42))
    }

    @Test fun disabledByDefault() {
        assertFalse(LayersState().enabled)
        assertFalse(LayersConfig.state.enabled)
    }
}
