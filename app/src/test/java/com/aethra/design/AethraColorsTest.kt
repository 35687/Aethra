package com.aethra.design

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AethraColorsTest {
    private val all = mapOf("dark" to AethraPalettes.Dark, "amoled" to AethraPalettes.Amoled, "light" to AethraPalettes.Light)

    @Test fun initialPaletteMatchesTheDesignSpec() {
        val d = AethraPalettes.Dark
        assertEquals(Color(0xFF0B0D10), d.background)
        assertEquals(Color(0xFF151922), d.surface)
        assertEquals(Color(0xFF8DB8FF), d.accent)
        assertEquals(Color(0xFFB89CFF), d.accentSecondary)
        assertEquals(Color(0xFFF4F7FB), d.textPrimary)
        assertEquals(Color(0xFFA8B0C0), d.textSecondary)
    }

    @Test fun textAndAccentReachAaContrastOnEverySurface() {
        for ((name, p) in all) for (bg in listOf(p.background, p.surface)) {
            assertTrue("$name primary on $bg", AethraContrast.ratio(p.textPrimary, bg) >= 7.0)
            assertTrue("$name secondary on $bg", AethraContrast.ratio(p.textSecondary, bg) >= 4.5)
            assertTrue("$name accent on $bg", AethraContrast.ratio(p.accent, bg) >= 4.5)
            assertTrue("$name accent2 on $bg", AethraContrast.ratio(p.accentSecondary, bg) >= 4.5)
        }
    }

    @Test fun textOnAccentIsReadable() {
        for ((name, p) in all) assertTrue(name, AethraContrast.ratio(p.onAccent, p.accent) >= 4.5)
    }

    @Test fun amoledUsesTrueBlack() {
        assertEquals(Color.Black, AethraPalettes.Amoled.background)
    }

    @Test fun adaptiveAccentKeepsContrastForAnyWallpaperColour() {
        val seeds = listOf(Color.Red, Color.Green, Color.Blue, Color.Yellow, Color.Magenta, Color.Cyan, Color.White, Color.Black, Color.Gray, Color(0xFF123456), Color(0xFFFFE0B0))
        for (base in listOf(AethraPalettes.Dark, AethraPalettes.Amoled, AethraPalettes.Light)) for (seed in seeds) {
            val a = AethraAdaptive.apply(base, seed)
            assertTrue("accent $seed on ${base.background}", AethraContrast.ratio(a.accent, base.background) >= 4.5)
            assertTrue("accent $seed on ${base.surface}", AethraContrast.ratio(a.accent, base.surface) >= 4.5)
            assertTrue("accent2 $seed", AethraContrast.ratio(a.accentSecondary, base.surface) >= 4.5)
            assertTrue("onAccent $seed", AethraContrast.ratio(a.onAccent, a.accent) >= 4.5)
            assertEquals(base.background, a.background)
            assertEquals(base.textPrimary, a.textPrimary)
        }
    }

    @Test fun adaptiveAccentFollowsTheWallpaperHue() {
        val warm = AethraAdaptive.apply(AethraPalettes.Dark, Color(0xFFE8863A))
        val hue = AethraAdaptive.toHsl(warm.accent)[0]
        assertTrue("hue $hue", hue in 15f..45f)
    }

    @Test fun themeModeRoundTripsAndFallsBackToDark() {
        for (m in AethraThemeMode.entries) assertEquals(m, AethraThemeMode.fromId(m.id))
        assertEquals(AethraThemeMode.DARK, AethraThemeMode.fromId(null))
        assertEquals(AethraThemeMode.DARK, AethraThemeMode.fromId("unknown"))
    }

    @Test fun adaptiveModeFollowsTheSystem() {
        assertEquals(AethraPalettes.Dark, aethraBasePalette(AethraThemeMode.ADAPTIVE, systemDark = true))
        assertEquals(AethraPalettes.Light, aethraBasePalette(AethraThemeMode.ADAPTIVE, systemDark = false))
        assertEquals(AethraPalettes.Amoled, aethraBasePalette(AethraThemeMode.AMOLED, systemDark = false))
    }
}
