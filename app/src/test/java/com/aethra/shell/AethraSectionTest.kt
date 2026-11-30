package com.aethra.shell

import com.ajit.dynamicisland.core.AppNavigation
import org.junit.Assert.assertEquals
import org.junit.Test

class AethraSectionTest {
    @Test fun fiveSectionsInBarOrder() {
        assertEquals(listOf("HOME", "WALLPAPERS", "ISLAND", "CUSTOMIZE", "SETTINGS"), AethraSection.entries.map { it.name })
        AethraSection.entries.forEachIndexed { i, s -> assertEquals(i, s.ordinal); assertEquals(s, AethraSection.fromId(s.id)) }
    }

    @Test fun appOpensOnTheWallpaperLibrary() {
        assertEquals(AethraSection.WALLPAPERS, AethraSection.START)
    }

    @Test fun unknownIdFallsBackToHome() {
        assertEquals(AethraSection.HOME, AethraSection.fromId(99))
        assertEquals(AethraSection.HOME, AethraSection.fromId(-1))
    }

    @Test fun legacyTabsKeepTheirMeaning() {
        assertEquals(AethraSection.WALLPAPERS, AethraSection.fromLegacyTab(AppNavigation.TAB_WALLPAPERS))
        assertEquals(AethraSection.ISLAND, AethraSection.fromLegacyTab(AppNavigation.TAB_ISLAND))
        assertEquals(AethraSection.ISLAND, AethraSection.fromLegacyTab(AppNavigation.TAB_MODULES))
        assertEquals(AethraSection.ISLAND, AethraSection.fromLegacyTab(AppNavigation.TAB_SETTINGS))
        assertEquals(AethraSection.HOME, AethraSection.fromLegacyTab(42))
    }

    @Test fun legacyTabsPickTheRightIslandPage() {
        assertEquals(IslandPage.OVERVIEW, AethraSection.islandPageForLegacyTab(AppNavigation.TAB_ISLAND))
        assertEquals(IslandPage.MODULES, AethraSection.islandPageForLegacyTab(AppNavigation.TAB_MODULES))
        assertEquals(IslandPage.CONFIGURATION, AethraSection.islandPageForLegacyTab(AppNavigation.TAB_SETTINGS))
        assertEquals(IslandPage.OVERVIEW, IslandPage.fromId(77))
    }
}
