package com.app.nosatmosphereeffect.profiles

/** Normalizes a user-entered name for a saved Theme Park icon theme. */
internal object ProfileIconPackName {
    fun normalize(value: String?): String? = value?.trim()?.take(100)?.takeIf(String::isNotEmpty)
}
