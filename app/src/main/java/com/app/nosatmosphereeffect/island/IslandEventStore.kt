package com.app.nosatmosphereeffect.island

import java.io.Closeable

/**
 * Process-local, bounded store for currently active notification activities.
 * It must never be serialized or connected to a persistence layer.
 */
class IslandEventStore(private val maxEvents: Int = DEFAULT_MAX_EVENTS) {
    init {
        require(maxEvents in 1..MAX_ALLOWED_EVENTS)
    }

    private val lock = Any()
    private val events = linkedMapOf<String, IslandEvent>()
    private val observers = linkedSetOf<(List<IslandEvent>) -> Unit>()

    fun snapshot(): List<IslandEvent> = synchronized(lock) { sortedSnapshotLocked() }

    fun publish(event: IslandEvent) {
        val snapshot: List<IslandEvent>
        val callbacks: List<(List<IslandEvent>) -> Unit>
        synchronized(lock) {
            events[event.key] = event
            while (events.size > maxEvents) {
                val oldest = events.values.minByOrNull(IslandEvent::postedAtMillis) ?: break
                events.remove(oldest.key)
            }
            snapshot = sortedSnapshotLocked()
            callbacks = observers.toList()
        }
        callbacks.forEach { it(snapshot) }
    }

    fun remove(key: String) {
        val snapshot: List<IslandEvent>
        val callbacks: List<(List<IslandEvent>) -> Unit>
        synchronized(lock) {
            if (events.remove(key) == null) return
            snapshot = sortedSnapshotLocked()
            callbacks = observers.toList()
        }
        callbacks.forEach { it(snapshot) }
    }

    fun clear() {
        val callbacks: List<(List<IslandEvent>) -> Unit>
        synchronized(lock) {
            if (events.isEmpty()) return
            events.clear()
            callbacks = observers.toList()
        }
        callbacks.forEach { it(emptyList()) }
    }

    fun retainPackages(selectedPackages: Set<String>) {
        val snapshot: List<IslandEvent>
        val callbacks: List<(List<IslandEvent>) -> Unit>
        synchronized(lock) {
            val changed = events.entries.removeAll { it.value.packageName !in selectedPackages }
            if (!changed) return
            snapshot = sortedSnapshotLocked()
            callbacks = observers.toList()
        }
        callbacks.forEach { it(snapshot) }
    }

    fun observe(observer: (List<IslandEvent>) -> Unit): Closeable {
        val initial: List<IslandEvent>
        synchronized(lock) {
            observers += observer
            initial = sortedSnapshotLocked()
        }
        observer(initial)
        return Closeable { synchronized(lock) { observers -= observer } }
    }

    private fun sortedSnapshotLocked(): List<IslandEvent> =
        events.values.sortedByDescending(IslandEvent::postedAtMillis)

    companion object {
        const val DEFAULT_MAX_EVENTS = 3
        const val MAX_ALLOWED_EVENTS = 8
    }
}
