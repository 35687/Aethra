package com.aethra.launcher

import org.json.JSONObject
import kotlin.math.*

/** Centers are fractions of the usable page. Width is relative to its shorter side. */
data class DiyItem(
    val key: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val angle: Float = 0f,
    val group: String? = null,
    val aspect: Float = 1f,
    val radius: Int = 0,
) {
    val photo get() = key.startsWith("photo:")
    fun json() = JSONObject().put("key", key).put("x", x.toDouble()).put("y", y.toDouble())
        .put("width", width.toDouble()).put("angle", angle.toDouble()).put("group", group)
        .put("aspect", aspect.toDouble()).put("radius", radius)

    companion object {
        fun read(o: JSONObject): DiyItem? {
            fun number(name: String, default: Double) = o.optDouble(name, default).toFloat().takeIf { it.isFinite() } ?: default.toFloat()
            val key = o.optString("key").takeIf { it.isNotBlank() } ?: return null
            return DiyItem(key, number("x", .5).coerceIn(0f, 1f), number("y", .5).coerceIn(0f, 1f),
                number("width", .14).coerceIn(.06f, .95f), number("angle", 0.0) % 360f,
                o.optString("group").takeIf { it.isNotBlank() }, number("aspect", 1.0).coerceIn(.6f, 3f),
                o.optInt("radius").coerceIn(0, 50))
        }
    }
}

internal fun galaxyIcon(key: String, index: Int): DiyItem {
    val col = index % 6
    val row = index / 6
    if (row >= 3) return DiyItem(key, .09f + col * .164f, .59f + (row - 3) % 5 * .09f, .105f)
    return if (col < 3) DiyItem(key, .133f + col * .165f, .264f + row * .112f, .131f)
    else DiyItem(key, .62f + (col - 3) * .134f, .264f + row * .092f, .108f)
}

internal fun LauncherHomeState.canvasItems(page: Int): List<DiyItem> {
    val defaults = pages[page].mapIndexed { i, key -> galaxyIcon(key, i) } +
        photos.filter { it.page == page }.mapIndexed { i, photo ->
            val f = photo.galaxyFrame(i)
            DiyItem("photo:" + f.id, listOf(.185f, .75f, .216f, .655f).getOrNull(i) ?: f.x,
                listOf(.618f, .658f, .845f, .88f).getOrNull(i) ?: f.y, f.width, f.angle,
                aspect = f.aspect, radius = f.radius)
        }
    val keys = defaults.map { it.key }.toSet()
    val saved = diy[page].orEmpty().filter { it.key in keys }.distinctBy { it.key }
    val existing = saved.map { it.key }.toSet()
    return saved + defaults.filterNot { it.key in existing }
}

internal fun List<DiyItem>.members(key: String): Set<String> {
    val group = firstOrNull { it.key == key }?.group ?: return setOf(key)
    return filter { it.group == group }.map { it.key }.toSet()
}

/** Transform in pixels so that a quarter turn preserves distances on a tall phone. */
internal fun List<DiyItem>.transform(
    keys: Set<String>, w: Float, h: Float,
    dx: Float = 0f, dy: Float = 0f, scale: Float = 1f, rotation: Float = 0f,
): List<DiyItem> {
    val chosen = filter { it.key in keys }
    if (chosen.isEmpty() || w <= 0 || h <= 0) return this
    val cx = chosen.sumOf { it.x.toDouble() }.toFloat() * w / chosen.size
    val cy = chosen.sumOf { it.y.toDouble() }.toFloat() * h / chosen.size
    val rad = rotation * PI.toFloat() / 180f
    val zoom = scale.coerceIn(chosen.maxOf { .06f / it.width }, chosen.minOf { .95f / it.width })
    val moved = chosen.map {
        val x = (it.x * w - cx) * zoom
        val y = (it.y * h - cy) * zoom
        it.copy(x = (cx + x * cos(rad) - y * sin(rad)) / w,
            y = (cy + x * sin(rad) + y * cos(rad)) / h,
            width = it.width * zoom, angle = (it.angle + rotation) % 360f)
    }
    val left = .035f - moved.minOf { it.x }
    val right = .965f - moved.maxOf { it.x }
    val top = .035f - moved.minOf { it.y }
    val bottom = .965f - moved.maxOf { it.y }
    if (left > right || top > bottom) return this
    val shiftX = (dx / w).coerceIn(left, right)
    val shiftY = (dy / h).coerceIn(top, bottom)
    val result = moved.associate { it.key to it.copy(x = it.x + shiftX, y = it.y + shiftY) }
    return map { result[it.key] ?: it }
}

internal fun DiyItem.contains(px: Float, py: Float, w: Float, h: Float): Boolean {
    val rad = angle * PI.toFloat() / 180f
    val x0 = px - x * w
    val y0 = py - y * h
    val half = min(w, h) * width / 2
    return abs(x0 * cos(rad) + y0 * sin(rad)) <= half && abs(y0 * cos(rad) - x0 * sin(rad)) <= half / aspect
}
