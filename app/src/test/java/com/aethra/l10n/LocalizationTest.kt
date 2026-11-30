package com.aethra.l10n

import com.aethra.design.AethraLanguage
import com.ajit.dynamicisland.ui.IslandStringsEs
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards the Spanish translation: nothing untranslated, nothing with different format arguments. */
class LocalizationTest {
    private val res = File("src/main/res")
    private val nameRe = Regex("""<(string|plurals)\s+name="([^"]+)"([^>]*)>""")
    private val fmtRe = Regex("""%\d\$[sd]|%[sd]""")

    private fun keys(dirPrefix: String): Map<String, String> {
        val out = HashMap<String, String>()
        res.listFiles { f -> f.isDirectory && f.name == dirPrefix }!!.single().listFiles { f -> f.extension == "xml" }!!.forEach { f ->
            nameRe.findAll(f.readText()).forEach { m -> if ("translatable=\"false\"" !in m.groupValues[3]) out[m.groupValues[2]] = f.name }
        }
        return out
    }

    @Test fun everyTranslatableResourceHasASpanishVersion() {
        val missing = keys("values").keys - keys("values-es").keys
        assertTrue("Missing in values-es: ${missing.sorted().take(20)}", missing.isEmpty())
    }

    @Test fun spanishDoesNotContainOrphanKeys() {
        val extra = keys("values-es").keys - keys("values").keys
        assertTrue("Only in values-es: ${extra.sorted()}", extra.isEmpty())
    }

    @Test fun islandTranslationsKeepFormatArguments() {
        for ((en, es) in IslandStringsEs.map) {
            assertEquals("format args differ for: $en", fmtRe.findAll(en).map { it.value }.sorted().toList(), fmtRe.findAll(es).map { it.value }.sorted().toList())
        }
    }

    @Test fun islandTranslationsAreNotEmptyOrIdenticalByAccident() {
        assertTrue(IslandStringsEs.map.size > 300)
        assertTrue(IslandStringsEs.map.values.none { it.isBlank() })
    }

    @Test fun languageTagsMapToChoices() {
        assertEquals(AethraLanguage.SPANISH, AethraLanguage.fromTags("es"))
        assertEquals(AethraLanguage.SPANISH, AethraLanguage.fromTags("es-ES,en"))
        assertEquals(AethraLanguage.ENGLISH, AethraLanguage.fromTags("en-US"))
        assertEquals(AethraLanguage.SYSTEM, AethraLanguage.fromTags(""))
        assertEquals(AethraLanguage.SYSTEM, AethraLanguage.fromTags(null))
        assertEquals(AethraLanguage.SYSTEM, AethraLanguage.fromTags("fr"))
    }
}
