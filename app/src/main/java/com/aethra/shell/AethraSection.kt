package com.aethra.shell

import com.ajit.dynamicisland.core.AppNavigation

/** The five top-level sections of Aethra. Order defines the bottom bar. */
enum class AethraSection(val id: Int) {
    HOME(0), WALLPAPERS(1), ISLAND(2), CUSTOMIZE(3), SETTINGS(4);

    companion object {
        /** What opens first and where Back returns to: the wallpaper library. */
        val START = WALLPAPERS

        const val EXTRA_SECTION = "com.aethra.extra.SECTION"

        fun fromId(id: Int): AethraSection = entries.firstOrNull { it.id == id } ?: HOME

        /** Maps the legacy Atmo tab indices (wallpapers, island, modules, island settings) used by existing intents. */
        fun fromLegacyTab(tab: Int): AethraSection = when (tab) {
            AppNavigation.TAB_WALLPAPERS -> WALLPAPERS
            AppNavigation.TAB_ISLAND, AppNavigation.TAB_MODULES, AppNavigation.TAB_SETTINGS -> ISLAND
            else -> HOME
        }

        /** Sub page of the Island section for a legacy tab index; Overview unless Modules or Configuration were asked for. */
        fun islandPageForLegacyTab(tab: Int): IslandPage = when (tab) {
            AppNavigation.TAB_MODULES -> IslandPage.MODULES
            AppNavigation.TAB_SETTINGS -> IslandPage.CONFIGURATION
            else -> IslandPage.OVERVIEW
        }
    }
}

/** Pages inside the Island section. They host the island screens that used to live in separate tabs. */
enum class IslandPage(val id: Int) {
    OVERVIEW(0), MODULES(1), CONFIGURATION(2);

    companion object { fun fromId(id: Int) = entries.firstOrNull { it.id == id } ?: OVERVIEW }
}
