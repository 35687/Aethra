package com.aethra.shell

import com.ajit.dynamicisland.core.AppNavigation

/** The five top-level sections of Aethra. Order defines the bottom bar. */
enum class AethraSection(val id: Int) {
    HOME(0), WALLPAPERS(1), ISLAND(2), CUSTOMIZE(3), SETTINGS(4);

    companion object {
        const val EXTRA_SECTION = "com.aethra.extra.SECTION"

        fun fromId(id: Int): AethraSection = entries.firstOrNull { it.id == id } ?: HOME

        /** Maps the legacy Atmo tab indices (wallpapers, island, modules, settings) used by existing intents. */
        fun fromLegacyTab(tab: Int): AethraSection = when (tab) {
            AppNavigation.TAB_WALLPAPERS -> WALLPAPERS
            AppNavigation.TAB_ISLAND, AppNavigation.TAB_MODULES -> ISLAND
            AppNavigation.TAB_SETTINGS -> SETTINGS
            else -> HOME
        }
    }
}
