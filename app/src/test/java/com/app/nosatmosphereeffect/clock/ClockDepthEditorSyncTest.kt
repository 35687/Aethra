package com.app.nosatmosphereeffect.clock

import org.junit.Assert.*
import org.junit.Test

class ClockDepthEditorSyncTest {
    @Test fun `returning from Home preserves the unsaved local selection`() {
        val sync = ClockDepthEditorSync()
        assertFalse(sync.onResume(false) { error("Unrelated resume must not reread storage") })
    }
    @Test fun `returning from editor imports its persisted selection once`() {
        val sync = ClockDepthEditorSync()
        sync.markEditorOpened()
        assertFalse(sync.onResume(true) { false })
        assertTrue(sync.onResume(true) { error("Already consumed editor return") })
    }
    @Test fun `a second editor visit imports the new choice`() {
        val sync = ClockDepthEditorSync()
        sync.markEditorOpened()
        assertFalse(sync.onResume(true) { false })
        sync.markEditorOpened()
        assertTrue(sync.onResume(false) { true })
    }
}
