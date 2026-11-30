package com.aethra.design

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.abs

/** Semantic colour roles of the Aethra Design System. No Material roles: these are Aethra's own. */
data class AethraColors(
    val isLight: Boolean,
    /** Window background. */
    val background: Color,
    /** Cards and panels. */
    val surface: Color,
    /** Elevated surface: controls, selected rows, pills. */
    val surfaceRaised: Color,
    /** 1dp hairline around surfaces. */
    val outline: Color,
    val accent: Color,
    val accentSecondary: Color,
    val onAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
) {
    /** Soft wash of the accent used behind selected items, never as a decoration on its own. */
    val accentWash: Color get() = accent.copy(alpha = if (isLight) 0.12f else 0.14f)
}

object AethraPalettes {
    // Initial palette defined for Aethra.
    val Dark = AethraColors(
        isLight = false,
        background = Color(0xFF0B0D10),
        surface = Color(0xFF151922),
        surfaceRaised = Color(0xFF1D2330),
        outline = Color(0x1AFFFFFF),
        accent = Color(0xFF8DB8FF),
        accentSecondary = Color(0xFFB89CFF),
        onAccent = Color(0xFF0B0D10),
        textPrimary = Color(0xFFF4F7FB),
        textSecondary = Color(0xFFA8B0C0),
        textTertiary = Color(0xFF7C8598),
        success = Color(0xFF7FD6A6),
        warning = Color(0xFFF2C46D),
        danger = Color(0xFFFF8F8F),
    )

    /** True black for OLED panels; surfaces stay barely above black so cards remain readable. */
    val Amoled = Dark.copy(
        background = Color(0xFF000000),
        surface = Color(0xFF0B0D11),
        surfaceRaised = Color(0xFF14181F),
        outline = Color(0x1FFFFFFF),
    )

    val Light = AethraColors(
        isLight = true,
        background = Color(0xFFF4F6FA),
        surface = Color(0xFFFFFFFF),
        surfaceRaised = Color(0xFFEBEEF5),
        outline = Color(0x1A0B0D10),
        accent = Color(0xFF2D5BBE),
        accentSecondary = Color(0xFF6445C4),
        onAccent = Color(0xFFFFFFFF),
        textPrimary = Color(0xFF0E1218),
        textSecondary = Color(0xFF4A5366),
        textTertiary = Color(0xFF6A7387),
        success = Color(0xFF1F7A4D),
        warning = Color(0xFF8A5A00),
        danger = Color(0xFFB3261E),
    )
}

/** WCAG relative luminance and contrast, used to keep adaptive accents readable. */
object AethraContrast {
    private fun channel(v: Float): Double {
        val c = v.toDouble()
        return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
    }

    fun luminance(c: Color): Double = 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)

    fun ratio(a: Color, b: Color): Double {
        val la = luminance(a); val lb = luminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }
}

/** Derives the accent pair from a wallpaper colour while guaranteeing contrast against the theme background. */
object AethraAdaptive {
    private const val MIN_RATIO = 4.5

    fun apply(base: AethraColors, seed: Color): AethraColors {
        val hsl = toHsl(seed)
        val accent = fit(base, hsl[0], hsl[1].coerceIn(0.45f, 0.9f))
        val accent2 = fit(base, (hsl[0] + 42f) % 360f, hsl[1].coerceIn(0.4f, 0.85f))
        return base.copy(
            accent = accent,
            accentSecondary = accent2,
            onAccent = if (AethraContrast.ratio(accent, base.background) >= AethraContrast.ratio(accent, Color.White)) base.background else Color.White,
        )
    }

    /** Moves lightness until the colour reaches MIN_RATIO against the background (lighter on dark themes, darker on light). */
    private fun fit(base: AethraColors, hue: Float, sat: Float): Color {
        var l = if (base.isLight) 0.42f else 0.68f
        var c = fromHsl(hue, sat, l)
        var guard = 0
        while (AethraContrast.ratio(c, base.surface) < MIN_RATIO || AethraContrast.ratio(c, base.background) < MIN_RATIO) {
            l += if (base.isLight) -0.02f else 0.02f
            c = fromHsl(hue, sat, l.coerceIn(0f, 1f))
            if (++guard > 50) break
        }
        return c
    }

    internal fun toHsl(c: Color): FloatArray {
        val r = c.red; val g = c.green; val b = c.blue
        val mx = max(r, max(g, b)); val mn = min(r, min(g, b))
        val l = (mx + mn) / 2f
        val d = mx - mn
        if (d == 0f) return floatArrayOf(0f, 0f, l)
        val s = d / (1f - abs(2f * l - 1f))
        val h = when (mx) {
            r -> ((g - b) / d) % 6f
            g -> (b - r) / d + 2f
            else -> (r - g) / d + 4f
        } * 60f
        return floatArrayOf(if (h < 0f) h + 360f else h, s, l)
    }

    internal fun fromHsl(h: Float, s: Float, l: Float): Color {
        val c = (1f - abs(2f * l - 1f)) * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = l - c / 2f
        val (r, g, b) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return Color(r + m, g + m, b + m)
    }
}
