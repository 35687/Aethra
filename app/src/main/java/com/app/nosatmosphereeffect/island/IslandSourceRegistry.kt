package com.app.nosatmosphereeffect.island

import java.io.Closeable

/** Package name and label only; never contains notification content or history. */
data class IslandSource(val packageName: String, val label: String)

class IslandSourceRegistry(private val maxSources: Int = DEFAULT_MAX_SOURCES) {
    init {
        require(maxSources in 1..MAX_ALLOWED_SOURCES)
    }

    private val lock = Any()
    private val sources = linkedMapOf<String, IslandSource>()
    private val observers = linkedSetOf<(List<IslandSource>) -> Unit>()

    fun record(packageName: String, label: String) {
        val safePackage = packageName.trim().take(MAX_PACKAGE_LENGTH)
        if (safePackage.isEmpty()) return
        val safeLabel = label.trim().take(MAX_LABEL_LENGTH).ifEmpty { safePackage }
        val snapshot: List<IslandSource>
        val callbacks: List<(List<IslandSource>) -> Unit>
        synchronized(lock) {
            sources.remove(safePackage)
            sources[safePackage] = IslandSource(safePackage, safeLabel)
            while (sources.size > maxSources) {
                sources.remove(sources.keys.first())
            }
            snapshot = sortedSnapshotLocked()
            callbacks = observers.toList()
        }
        callbacks.forEach { it(snapshot) }
    }

    fun snapshot(): List<IslandSource> = synchronized(lock) {
        sortedSnapshotLocked()
    }

    fun clear() {
        val callbacks: List<(List<IslandSource>) -> Unit>
        synchronized(lock) {
            if (sources.isEmpty()) return
            sources.clear()
            callbacks = observers.toList()
        }
        callbacks.forEach { it(emptyList()) }
    }

    fun observe(observer: (List<IslandSource>) -> Unit): Closeable {
        val initial: List<IslandSource>
        synchronized(lock) {
            observers += observer
            initial = sortedSnapshotLocked()
        }
        observer(initial)
        return Closeable { synchronized(lock) { observers -= observer } }
    }

    private fun sortedSnapshotLocked(): List<IslandSource> = sources.values.toList().asReversed()

    companion object {
        const val DEFAULT_MAX_SOURCES = 30
        const val MAX_ALLOWED_SOURCES = 100
        const val MAX_PACKAGE_LENGTH = 255
        const val MAX_LABEL_LENGTH = 80
    }
}

object IslandRuntime {
    val events = IslandEventStore()
    val availableSources = IslandSourceRegistry()
}
