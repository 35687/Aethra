package com.app.nosatmosphereeffect.profiles

import java.util.Base64

/** Typed, bounded serialization for the preferences belonging to one wallpaper. */
internal data class ProfileSnapshot(val values: Map<String, Any>) {
    fun encode(): String = values.toSortedMap().entries.joinToString("\n") { (key, value) ->
        val (type, text) = when (value) {
            is String -> "s" to value
            is Boolean -> "b" to value.toString()
            is Int -> "i" to value.toString()
            is Long -> "l" to value.toString()
            is Float -> "f" to value.toString()
            else -> throw IllegalArgumentException("Unsupported preference type")
        }
        "$type\t${encodeText(key)}\t${encodeText(text)}"
    }

    companion object {
        private fun encodeText(value: String): String =
            Base64.getEncoder().encodeToString(value.toByteArray(Charsets.UTF_8))

        fun decode(serialized: String): ProfileSnapshot {
            require(serialized.length <= 1_000_000) { "Profile too large" }
            if (serialized.isEmpty()) return ProfileSnapshot(emptyMap())
            val result = mutableMapOf<String, Any>()
            for (line in serialized.lines()) {
                val parts = line.split('\t')
                require(parts.size == 3) { "Malformed profile" }
                try {
                    val key = String(Base64.getDecoder().decode(parts[1]), Charsets.UTF_8)
                    val value = String(Base64.getDecoder().decode(parts[2]), Charsets.UTF_8)
                    require(key.isNotEmpty() && !result.containsKey(key))
                    result[key] = when (parts[0]) {
                        "s" -> value
                        "b" -> when (value) { "true" -> true; "false" -> false; else -> error("Invalid boolean") }
                        "i" -> value.toInt()
                        "l" -> value.toLong()
                        "f" -> value.toFloat().also { require(it.isFinite()) }
                        else -> throw IllegalArgumentException("Unknown preference type")
                    }
                } catch (e: RuntimeException) {
                    throw IllegalArgumentException("Invalid profile", e)
                }
            }
            return ProfileSnapshot(result)
        }
    }
}
