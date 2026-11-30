package com.ajit.dynamicisland.ui

/** Island colour themes (inspired by "Atmo Black / Glass / Light / Rose / Ocean / Lavender" styles). */
data class Palette(
    val id: String, val name: String,
    val bg: Int, val fg: Int, val fg2: Int, val fg3: Int, val surface: Int,
    val stroke: Int = 0, val bgAlpha: Float = 1f,
)

object Themes {
    val all = listOf(
        Palette("black", "Atmo Black", 0xFF000000.toInt(), 0xFFFFFFFF.toInt(), 0xFFAEAEB2.toInt(), 0xFF8E8E93.toInt(), 0xFF2C2C2E.toInt()),
    )
    fun byId(id: String?) = all.firstOrNull { it.id == id } ?: all.first()
}
