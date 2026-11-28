package com.app.nosatmosphereeffect.clock

import android.content.SharedPreferences
import java.lang.reflect.Proxy
import org.junit.Assert.*
import org.junit.Test

class ClockDepthPreferencesTest {
    private fun preferences(vararg entries: Pair<String, Any>): SharedPreferences {
        val values = entries.toMap()
        return Proxy.newProxyInstance(
            SharedPreferences::class.java.classLoader,
            arrayOf(SharedPreferences::class.java)
        ) { _, method, args ->
            when (method.name) {
                "contains" -> values.containsKey(args!![0])
                "getBoolean", "getFloat", "getInt", "getString" -> values[args!![0]] ?: args[1]
                else -> throw UnsupportedOperationException(method.name)
            }
        } as SharedPreferences
    }

    @Test fun `fresh editor enables depth by default`() {
        assertTrue(ClockPreferences.readDepth(preferences()))
    }
    @Test fun `editor preserves an explicitly disabled depth setting`() {
        assertFalse(ClockPreferences.readDepth(preferences(AtmosphereClockPolicy.DEPTH_KEY to false)))
    }
    @Test fun `editor and live wallpaper use the same persisted depth setting`() {
        for (enabled in listOf(false, true)) {
            val prefs = preferences(AtmosphereClockPolicy.DEPTH_KEY to enabled)
            val live = ClockPreferences.read(prefs, "FROSTED", true, 0f, 1f)
            assertEquals(enabled, ClockPreferences.readDepth(prefs))
            assertEquals(enabled, live.depthEnabled)
            assertEquals(enabled, live.adaptToSubject)
        }
    }
}
