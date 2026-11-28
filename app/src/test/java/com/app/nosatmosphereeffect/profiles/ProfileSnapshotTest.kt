package com.app.nosatmosphereeffect.profiles

import org.junit.Assert.*
import org.junit.Test

class ProfileSnapshotTest {
    @Test fun `round trip preserves clock and crop values including negative colours`() {
        val snapshot = ProfileSnapshot(mapOf("style" to "glass", "opacity" to 0.4f,
            "colour" to -123456, "enabled" to true, "count" to 4L))
        assertEquals(snapshot, ProfileSnapshot.decode(snapshot.encode()))
    }
    @Test fun `rejects malformed or unknown types rather than applying partial preferences`() {
        assertThrows(IllegalArgumentException::class.java) {
            ProfileSnapshot.decode("bad")
        }
        assertThrows(IllegalArgumentException::class.java) {
            ProfileSnapshot.decode("unknown\tkey\tvalue")
        }
    }
}
