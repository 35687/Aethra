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
