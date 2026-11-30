package com.app.nosatmosphereeffect.island

import android.app.PendingIntent

/** Ephemeral notification-derived activity. Never serialize this object. */
data class IslandEvent(
    val key: String,
    val packageName: String,
    val appLabel: String,
    val title: String?,
    val text: String?,
    val postedAtMillis: Long,
    val actions: List<IslandAction> = emptyList(),
    val contentIntent: PendingIntent? = null,
    val media: Boolean = false
)

data class IslandAction(
    val label: String,
    val pendingIntent: PendingIntent
)
