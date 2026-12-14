package com.aethra.launcher

import android.media.session.PlaybackState
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class HomeCompositionTest {
    private fun roundTrip(state: LauncherHomeState) =
        LauncherLayoutStore.decode(JSONObject(LauncherLayoutStore.encode(state)))

    @Test fun migrationKeepsGridAndDockOrderSeparate() {
        val pins = listOf("e", "d", "c", "b", "a", "f")
        val migrated = LauncherHomeState(pages = listOf(pins)).withLegacyDock(pins)
        assertEquals(pins.take(5), migrated.dock)
        assertEquals(listOf("f"), migrated.pages.single())
        val four = migrated.toggleDock("c")
        assertEquals(listOf("e", "d", "b", "a"), four.dock)
        assertEquals(migrated.pages, four.pages)
        assertEquals(four, roundTrip(four.copy(showDock = false)).copy(showDock = true))
    }

    @Test fun addingToSecondPageDoesNotChangeFirstOrDock() {
        val initial = LauncherHomeState(pages = listOf(listOf("a"), emptyList()), mainPage = 1, dock = listOf("b"))
        val added = initial.toggleTile("c")
        assertEquals(listOf(listOf("a"), listOf("c")), added.pages)
        assertEquals(initial, added.toggleTile("c"))
        assertEquals(listOf("b"), added.dock)
    }

    @Test fun photoMaskLeavesFrameIntactAfterReload() {
        val photo = HomePhoto("063abcdd-8901-4321-baaa-d22222222222", 0, .4f, .75f, .35f, .8f, -17f, 0)
        val state = LauncherHomeState(
            gridColumns = 6, showLabels = false, monochrome = true, playerPages = setOf(0),
            photos = listOf(photo.copy(radius = 50)), pages = listOf(emptyList(), emptyList()),
        )
        assertEquals(state, roundTrip(state))
        assertEquals(photo, roundTrip(state).photos.single().copy(radius = 0))
        assertEquals(photo.copy(x = 1f, y = 0f), photo.moved(5f, -5f))
    }

    @Test fun legacyLayoutDefaultsAndInvalidFiles() {
        val layout = LauncherLayoutStore.decode(JSONObject("""{"photos":[{"id":"../other"}]}"""))
        assertTrue(layout.showDock)
        assertTrue(layout.photos.isEmpty())
        assertFalse(layout.monochrome)
        assertTrue(layout.playerPages.isEmpty())
    }

    @Test fun onlyAdvertisedTransportActionsAreVisible() {
        assertTrue(supportedControls(0, true).isEmpty())
        assertTrue(supportedControls(PlaybackState.ACTION_PLAY, true).isEmpty())
        val actions = PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_SKIP_TO_NEXT
        assertEquals(listOf(HomeControl.Play, HomeControl.Next), supportedControls(actions, false))
        assertEquals(listOf(HomeControl.Pause, HomeControl.Next), supportedControls(actions, true))
        assertEquals(listOf(HomeControl.Previous), supportedControls(PlaybackState.ACTION_SKIP_TO_PREVIOUS, false))
    }
}
