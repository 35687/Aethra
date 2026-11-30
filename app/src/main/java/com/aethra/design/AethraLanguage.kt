package com.aethra.design

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/** App language. SYSTEM follows the device; the other two override it for this app only. */
enum class AethraLanguage(val tag: String) {
    SYSTEM(""), SPANISH("es"), ENGLISH("en");

    companion object {
        /** Maps a language tag list such as "es-ES" or "en" to a choice; anything else counts as SYSTEM. */
        fun fromTags(tags: String?): AethraLanguage {
            val first = tags?.substringBefore(',')?.substringBefore('-')?.lowercase().orEmpty()
            return entries.firstOrNull { it.tag.isNotEmpty() && it.tag == first } ?: SYSTEM
        }

        fun current(): AethraLanguage = fromTags(AppCompatDelegate.getApplicationLocales().toLanguageTags())

        /** Applies the language. AppCompat recreates visible activities and persists the choice. */
        fun apply(language: AethraLanguage) {
            AppCompatDelegate.setApplicationLocales(
                if (language == SYSTEM) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(language.tag)
            )
        }
    }
}
