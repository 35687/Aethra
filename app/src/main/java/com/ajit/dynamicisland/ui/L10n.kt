package com.ajit.dynamicisland.ui

import android.content.Context
import java.util.Locale

/**
 * Display translation for the island screens. Their texts are written in English in code; when the app language is
 * Spanish they are looked up in [IslandStringsEs] by their exact English text. Unknown texts stay in English, so a
 * missing entry never breaks a screen. Only display text goes through here, never keys, comparisons or logic.
 */
object L10n {
    fun isSpanish(ctx: Context): Boolean = ctx.resources.configuration.locales.let { it.size() > 0 && it[0].language == "es" }

    fun tr(ctx: Context, text: CharSequence?): CharSequence? {
        if (text == null || !isSpanish(ctx)) return text
        return IslandStringsEs.map[text.toString()] ?: text
    }

    /** Formats a template that has a Spanish counterpart, e.g. `f(ctx, "Page %d", 2)`. */
    fun f(ctx: Context, template: String, vararg args: Any?): String {
        val t = if (isSpanish(ctx)) IslandStringsEs.map[template] ?: template else template
        return String.format(Locale.getDefault(), t, *args)
    }
}
