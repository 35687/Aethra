package com.ajit.dynamicisland.core

/** Shared navigation indices for the wallpaper screen and the three island configuration pages. */
object AppNavigation {
    const val TAB_WALLPAPERS = 0
    const val TAB_ISLAND = 1
    const val TAB_MODULES = 2
    const val TAB_SETTINGS = 3

    /** Returns the page index used by MainActivity, or null for the wallpaper activity. */
    fun pageFor(tab: Int): Int? = when (tab) {
        TAB_WALLPAPERS -> null
        TAB_ISLAND -> 0
        TAB_MODULES -> 1
        TAB_SETTINGS -> 2
        else -> 0
    }

    fun tabForPage(page: Int): Int = when (page.coerceIn(0, 2)) {
        0 -> TAB_ISLAND
        1 -> TAB_MODULES
        else -> TAB_SETTINGS
    }
}
