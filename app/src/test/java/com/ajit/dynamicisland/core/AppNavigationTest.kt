package com.ajit.dynamicisland.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AppNavigationTest {
    @Test fun `all four destinations map to the correct island page`() {
        assertEquals(null, AppNavigation.pageFor(AppNavigation.TAB_WALLPAPERS))
        assertEquals(0, AppNavigation.pageFor(AppNavigation.TAB_ISLAND))
        assertEquals(1, AppNavigation.pageFor(AppNavigation.TAB_MODULES))
        assertEquals(2, AppNavigation.pageFor(AppNavigation.TAB_SETTINGS))
    }

    @Test fun `internal page selection keeps the wallpapers tab at index zero`() {
        assertEquals(AppNavigation.TAB_ISLAND, AppNavigation.tabForPage(0))
        assertEquals(AppNavigation.TAB_MODULES, AppNavigation.tabForPage(1))
        assertEquals(AppNavigation.TAB_SETTINGS, AppNavigation.tabForPage(2))
    }
}
