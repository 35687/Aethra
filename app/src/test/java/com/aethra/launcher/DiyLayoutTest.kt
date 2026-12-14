package com.aethra.launcher

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class DiyLayoutTest {
    private val icons = List(18) { "app$it" }
    private val photos = List(4) { HomePhoto(java.util.UUID.randomUUID().toString(), 0) }
    private val page = LauncherHomeState(pages = listOf(icons), photos = photos, dock = icons.take(4)).galaxyStyle()

    @Test fun presetHasTwoDensitiesAndIndependentPhotos() {
        val items = page.canvasItems(0)
        assertEquals(22, items.size)
        assertTrue(items[0].width > items[3].width)
        assertTrue(items[12].y > items[15].y)
        assertEquals(listOf(-16f, 27f, 18f, 15f), items.takeLast(4).map { it.angle })
        assertEquals(icons.take(4), page.dock)
        assertEquals(photos, page.photos)
    }

    @Test fun groupRotationIsRigidInScreenSpaceAndSurvivesReload() {
        val items = page.canvasItems(0).mapIndexed { i, item -> if (i == 7 || i == 8) item.copy(group = "duo") else item }
        val selected = items.members("app7")
        val result = items.transform(selected, 400f, 720f, rotation = 90f, scale = 1.25f)
        assertEquals(result[7].x, result[8].x, .0001f)
        assertEquals((items[8].x - items[7].x) * 400f * 1.25f, (result[8].y - result[7].y) * 720f, .001f)
        assertEquals(items[4], result[4])
        val saved = page.copy(diy = mapOf(0 to result))
        val loaded = LauncherLayoutStore.decode(JSONObject(LauncherLayoutStore.encode(saved)))
        assertEquals(saved, loaded)
        assertEquals(selected, loaded.canvasItems(0).members("app8"))
    }

    @Test fun mixedSelectionStopsAtEdgeTogether() {
        val items = page.canvasItems(0)
        val moved = items.transform(setOf(items[0].key, items[18].key), 400f, 710f, -900f, 90f)
        assertEquals(.035f, moved[0].x, .0001f)
        assertEquals(items[18].x - items[0].x, moved[18].x - moved[0].x, .0001f)
        assertEquals(items[18].aspect, moved[18].aspect)
        assertTrue(moved[18].contains(moved[18].x * 400f, moved[18].y * 710f, 400f, 710f))
        assertFalse(moved[18].contains(400f, 0f, 400f, 710f))
    }

    @Test fun widgetPageIsPreservedWhenEnteringDiy() {
        val original = page.copy(galaxyPages = emptySet(), widgetsByPage = listOf(listOf(7)))
        assertTrue(original.needsDiyPage)
        val result = original.enterDiy()
        assertEquals(listOf(icons, emptyList<String>()), result.pages)
        assertEquals(listOf(listOf(7), emptyList<Int>()), result.widgetsByPage)
        assertEquals(1, result.mainPage)
        assertEquals(setOf(1), result.galaxyPages)
        assertEquals(original.photos, result.photos)
        assertEquals(original.dock, result.dock)
        assertEquals(result, result.enterDiy())
        assertEquals(result, LauncherLayoutStore.decode(JSONObject(LauncherLayoutStore.encode(result))))
    }

    @Test fun directEntryKeepsExistingLayout() {
        val current = page.copy(galaxyPages = emptySet(), diy = mapOf(0 to page.canvasItems(0)))
        val result = current.enterDiy()
        assertEquals(current.copy(galaxyPages = setOf(0)), result)
        assertFalse(result.needsDiyPage)
    }
}
