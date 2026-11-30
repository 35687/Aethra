package com.app.nosatmosphereeffect.island

import org.junit.Assert.assertEquals
import org.junit.Test

class IslandSourceRegistryTest {
    @Test
    fun remembersOnlyARecentBoundedListOfPackagesInMemory() {
        val sources = IslandSourceRegistry(maxSources = 2)
        sources.record("com.example.one", "One")
        sources.record("com.example.two", "Two")
        sources.record("com.example.three", "Three")
        sources.record("com.example.three", "Three updated")

        assertEquals(
            listOf("com.example.three", "com.example.two"),
            sources.snapshot().map(IslandSource::packageName)
        )
        assertEquals("Three updated", sources.snapshot().first().label)
    }

    @Test
    fun rejectsBlankPackageNames() {
        val sources = IslandSourceRegistry()
        sources.record(" ", "Unknown")
        assertEquals(emptyList<IslandSource>(), sources.snapshot())
    }
}
