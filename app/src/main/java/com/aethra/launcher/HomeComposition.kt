package com.aethra.launcher

import org.json.JSONObject

internal fun LauncherHomeState.withLegacyDock(pinned: List<String>): LauncherHomeState {
    val previous = pinned.take(5)
    return copy(dock = previous, pages = pages.map { it - previous.toSet() })
}

internal fun LauncherHomeState.toggleTile(key: String): LauncherHomeState = copy(
    pages = pages.mapIndexed { i, page ->
        when {
            i != mainPage -> page
            key in page -> page - key
            else -> page + key
        }
    },
)

internal fun LauncherHomeState.toggleDock(key: String): LauncherHomeState = when {
    key in dock -> copy(dock = dock - key)
    dock.size >= 5 -> this
    else -> copy(dock = dock + key, showDock = true)
}

// Position is a fraction of available travel. Corner clipping never changes the frame.
data class HomePhoto(
    val id: String,
    val page: Int,
    val x: Float = .5f,
    val y: Float = .75f,
    val width: Float = .38f,
    val aspect: Float = 2f,
    val angle: Float = 0f,
    val radius: Int = 25,
) {
    fun moved(dx: Float, dy: Float) = copy(x = (x + dx).coerceIn(0f, 1f), y = (y + dy).coerceIn(0f, 1f))

    fun encode() = JSONObject().put("id", id).put("page", page)
        .put("x", x.toDouble()).put("y", y.toDouble()).put("width", width.toDouble())
        .put("aspect", aspect.toDouble()).put("angle", angle.toDouble()).put("radius", radius)

    companion object {
        fun decode(json: JSONObject): HomePhoto? {
            val id = json.optString("id")
            if (!id.matches(Regex("[a-f0-9-]{36}"))) return null
            return HomePhoto(
                id, json.optInt("page"),
                json.optDouble("x", .5).toFloat().coerceIn(0f, 1f),
                json.optDouble("y", .75).toFloat().coerceIn(0f, 1f),
                json.optDouble("width", .38).toFloat().coerceIn(.18f, .85f),
                json.optDouble("aspect", 2.0).toFloat().coerceIn(.6f, 3f),
                json.optDouble("angle", 0.0).toFloat().coerceIn(-45f, 45f),
                json.optInt("radius", 25).coerceIn(0, 50),
            )
        }
    }
}

// Relative to the free area between the player and the page indicator.
// Width and aspect determine the crop. Radius only clips its outline.
internal fun HomePhoto.galaxyFrame(index: Int) = when (index) {
    0 -> copy(x = .02f, y = .52f, width = .35f, aspect = 2.18f, angle = -16f, radius = 50)
    1 -> copy(x = .90f, y = .575f, width = .375f, aspect = 2.15f, angle = 27f, radius = 50)
    2 -> copy(x = .135f, y = .918f, width = .23f, aspect = .76f, angle = 18f, radius = 0)
    3 -> copy(x = .72f, y = .91f, width = .31f, aspect = 2.12f, angle = 15f, radius = 50)
    else -> this
}

internal fun LauncherHomeState.galaxyStyle(): LauncherHomeState {
    return copy(
        galaxyPages = galaxyPages + mainPage,
        gridColumns = 6,
        iconSizeDp = 52,
        showLabels = false,
        monochrome = true,
        showDock = true,
        playerPages = playerPages + mainPage,
        diy = diy - mainPage,
        badges = true,
    )
}

internal val LauncherHomeState.needsDiyPage: Boolean
    get() = !widgetsByPage.getOrNull(mainPage).isNullOrEmpty()

internal fun LauncherHomeState.enterDiy(): LauncherHomeState {
    if (!needsDiyPage) return copy(galaxyPages = galaxyPages + mainPage)
    val next = pages.size
    return copy(
        mainPage = next,
        pages = pages + listOf(emptyList<String>()),
        widgetsByPage = List(next) { widgetsByPage.getOrNull(it).orEmpty() } + listOf(emptyList<Int>()),
        galaxyPages = galaxyPages + next,
    )
}
