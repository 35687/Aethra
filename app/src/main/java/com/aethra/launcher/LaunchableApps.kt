package com.aethra.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

data class LaunchableApp(val component: ComponentName, val label: String) {
    val packageName: String get() = component.packageName
}

object LaunchableApps {
    /** Lists only apps that expose a normal launcher activity; Android package visibility is scoped in the manifest. */
    fun load(context: Context): List<LaunchableApp> {
        val pm = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_DEFAULT_ONLY)
            .mapNotNull { resolved ->
                val info = resolved.activityInfo ?: return@mapNotNull null
                LaunchableApp(
                    component = ComponentName(info.packageName, info.name),
                    label = resolved.loadLabel(pm).toString().takeIf(String::isNotBlank) ?: info.packageName,
                )
            }
            .distinctBy(LaunchableApp::component)
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
    }
}
