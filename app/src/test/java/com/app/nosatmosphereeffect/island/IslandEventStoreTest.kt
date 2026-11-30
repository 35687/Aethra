package com.app.nosatmosphereeffect.island

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandEventStoreTest {
    @Test
    fun publishingSameNotificationKeyReplacesItsTransientSummary() {
        val store = IslandEventStore()
        store.publish(event("music", "First", at = 1))
        store.publish(event("music", "Updated", at = 2))

        assertEquals(1, store.snapshot().size)
        assertEquals("Updated", store.snapshot().single().title)
    }

    @Test
    fun storeBoundsEventsAndRemovesOrClearsThem() {
        val store = IslandEventStore(maxEvents = 2)
        store.publish(event("one", "One", at = 1))
        store.publish(event("two", "Two", at = 2))
        store.publish(event("three", "Three", at = 3))
        assertEquals(listOf("three", "two"), store.snapshot().map { it.key })

        store.remove("two")
        assertEquals(listOf("three"), store.snapshot().map { it.key })
        store.clear()
        assertTrue(store.snapshot().isEmpty())
    }

    @Test
    fun unselectedSourcesAreImmediatelyRemovedFromTheStore() {
        val store = IslandEventStore()
        store.publish(event("music", "Music", at = 1))
        store.publish(event("chat", "Chat", at = 2))

        store.retainPackages(setOf("com.example.music"))

        assertEquals(listOf("music"), store.snapshot().map { it.key })
    }

    private fun event(key: String, title: String, at: Long) = IslandEvent(
        key = key,
        packageName = "com.example.$key",
        appLabel = key,
        title = title,
        text = null,
        postedAtMillis = at
    )
}
