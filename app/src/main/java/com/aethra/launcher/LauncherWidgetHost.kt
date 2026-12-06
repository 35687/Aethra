package com.aethra.launcher

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.content.Context

/** Small wrapper around Android's public widget-host APIs. Binding is still approved by Android's system UI. */
class LauncherWidgetHost(context: Context) : AppWidgetHost(context.applicationContext, HOST_ID) {
    val manager: AppWidgetManager = AppWidgetManager.getInstance(context.applicationContext)

    fun createWidgetView(context: Context, widgetId: Int): AppWidgetHostView? {
        val provider = manager.getAppWidgetInfo(widgetId) ?: return null
        return runCatching {
            createView(context, widgetId, provider).apply {
                setAppWidget(widgetId, provider)
            }
        }.getOrNull()
    }

    companion object {
        const val HOST_ID = 0xAE71
    }
}
