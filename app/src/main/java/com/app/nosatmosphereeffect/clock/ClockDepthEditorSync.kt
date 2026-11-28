package com.app.nosatmosphereeffect.clock

/** Import the editor's saved choice without discarding unrelated unsaved settings. */
class ClockDepthEditorSync {
    private var awaitingEditorReturn = false

    fun markEditorOpened() { awaitingEditorReturn = true }

    fun onResume(current: Boolean, readStored: () -> Boolean): Boolean {
        if (!awaitingEditorReturn) return current
        awaitingEditorReturn = false
        return readStored()
    }
}
