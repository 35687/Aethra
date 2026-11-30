package com.ajit.dynamicisland.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Test
import com.ajit.dynamicisland.ui.Themes

class PrefsPrivacyDefaultsTest {
    @Test
    fun notificationInboxIsOffByDefault() {
        assertFalse(Prefs.DEFAULT_INBOX_ENABLED)
    }

    @Test
    fun islandThemeIsAlwaysBlack() {
        assertEquals("black", Prefs.DEFAULT_THEME)
        assertEquals(listOf("black"), Themes.all.map { it.id })
    }

    @Test
    fun hideIslandOnLockScreenIsAnExplicitChoice() {
        assertFalse(Prefs.DEFAULT_HIDE_ON_LOCK_SCREEN)
    }
}
