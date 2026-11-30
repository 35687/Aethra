package com.aethra.shell

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ajit.dynamicisland.MainActivity as LegacyIslandMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Existing notifications, tiles and module cards target the legacy island activity; they must land in the right place. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class AethraForwardTest {
    private val ctx = ApplicationProvider.getApplicationContext<Context>()
    private fun forward(build: Intent.() -> Unit) = AethraActivity.forwardLegacy(ctx, Intent().apply(build))
    private fun Intent.section() = getIntExtra(AethraSection.EXTRA_SECTION, -1)
    private fun Intent.page() = getIntExtra(AethraActivity.EXTRA_ISLAND_PAGE, -1)

    @Test fun navWallpapersOpensTheWallpapersSection() {
        val i = forward { putExtra(LegacyIslandMain.EXTRA_NAV, LegacyIslandMain.NAV_WALLPAPERS) }
        assertEquals(AethraSection.WALLPAPERS.id, i.section())
    }

    @Test fun navModulesOpensTheModulesPageOfIsland() {
        val i = forward { putExtra(LegacyIslandMain.EXTRA_NAV, LegacyIslandMain.NAV_MODULES) }
        assertEquals(AethraSection.ISLAND.id, i.section()); assertEquals(IslandPage.MODULES.id, i.page())
    }

    @Test fun navSettingsOpensIslandConfiguration() {
        val i = forward { putExtra(LegacyIslandMain.EXTRA_NAV, LegacyIslandMain.NAV_SETTINGS) }
        assertEquals(AethraSection.ISLAND.id, i.section()); assertEquals(IslandPage.CONFIGURATION.id, i.page())
    }

    @Test fun legacyTabIndicesMapToIslandPages() {
        assertEquals(IslandPage.OVERVIEW.id, forward { putExtra(LegacyIslandMain.EXTRA_TAB, LegacyIslandMain.TAB_ISLAND) }.page())
        assertEquals(IslandPage.MODULES.id, forward { putExtra(LegacyIslandMain.EXTRA_TAB, LegacyIslandMain.TAB_MODULES) }.page())
        assertEquals(IslandPage.CONFIGURATION.id, forward { putExtra(LegacyIslandMain.EXTRA_TAB, LegacyIslandMain.TAB_SETTINGS) }.page())
    }

    @Test fun noExtrasOpensIslandOverview() {
        val i = forward { }
        assertEquals(AethraSection.ISLAND.id, i.section()); assertEquals(IslandPage.OVERVIEW.id, i.page())
    }

    @Test fun moduleFocusIsKept() {
        assertEquals("com.example.mod", forward { putExtra(LegacyIslandMain.EXTRA_MODULE, "com.example.mod") }.getStringExtra(LegacyIslandMain.EXTRA_MODULE))
        assertNull(forward { }.getStringExtra(LegacyIslandMain.EXTRA_MODULE))
    }
}
