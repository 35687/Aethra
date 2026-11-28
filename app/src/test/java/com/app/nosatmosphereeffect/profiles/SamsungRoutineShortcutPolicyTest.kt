package com.app.nosatmosphereeffect.profiles

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SamsungRoutineShortcutPolicyTest {
    @Test fun `only Samsung routine shortcut launch intents can be linked`() {
        assertTrue(SamsungRoutineShortcutPolicy.canLink(
            "com.samsung.android.app.routines",
            "com.samsung.android.app.routines.ui.shortcut.ShortcutLaunchActivity"
        ))
        assertFalse(SamsungRoutineShortcutPolicy.canLink(
            "com.example.other",
            "com.samsung.android.app.routines.ui.shortcut.ShortcutLaunchActivity"
        ))
        assertFalse(SamsungRoutineShortcutPolicy.canLink(
            "com.samsung.android.app.routines",
            "com.samsung.android.app.routines.ui.MainActivity"
        ))
    }

    @Test fun `routine shortcut UUID accepts Samsung string or numeric identifiers only`() {
        assertTrue(SamsungRoutineShortcutPolicy.hasRoutineUuid(2685203732681411731L))
        assertTrue(SamsungRoutineShortcutPolicy.hasRoutineUuid("routine-123"))
        assertFalse(SamsungRoutineShortcutPolicy.hasRoutineUuid(0L))
        assertFalse(SamsungRoutineShortcutPolicy.hasRoutineUuid(" "))
        assertFalse(SamsungRoutineShortcutPolicy.hasRoutineUuid(Any()))
    }
}
