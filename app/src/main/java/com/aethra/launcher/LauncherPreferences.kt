package com.aethra.launcher

import android.content.Context
import androidx.compose.ui.graphics.Color

data class LauncherTintOption(val labelId: Int, val color: Int)

object LauncherPreferences {
    private const val FILE = "aethra_launcher"
    private const val KEY_ICON_TINT = "icon_tint"
    private const val KEY_FAVORITES = "favorite_apps"
    private const val KEY_FAVORITE_ORDER = "favorite_order"
    private const val KEY_FAVORITES_INITIALIZED = "favorites_initialized"

    const val ORIGINAL_COLORS = 0

    val tintOptions = listOf(
        LauncherTintOption(com.app.nosatmosphereeffect.R.string.aethra_launcher_color_original, ORIGINAL_COLORS),
        LauncherTintOption(com.app.nosatmosphereeffect.R.string.aethra_launcher_color_blue, 0xFF8DB8FF.toInt()),
        LauncherTintOption(com.app.nosatmosphereeffect.R.string.aethra_launcher_color_white, 0xFFF4F7FB.toInt()),
        LauncherTintOption(com.app.nosatmosphereeffect.R.string.aethra_launcher_color_violet, 0xFFB89CFF.toInt()),
        LauncherTintOption(com.app.nosatmosphereeffect.R.string.aethra_launcher_color_rose, 0xFFFF9DB2.toInt()),
        LauncherTintOption(com.app.nosatmosphereeffect.R.string.aethra_launcher_color_green, 0xFF9DD9B0.toInt()),
    )

    fun iconTint(context: Context): Int =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getInt(KEY_ICON_TINT, ORIGINAL_COLORS)

    fun setIconTint(context: Context, color: Int) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putInt(KEY_ICON_TINT, color).apply()
    }

    fun favoritePackages(context: Context): Set<String> =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getStringSet(KEY_FAVORITES, emptySet()).orEmpty()

    fun favoriteOrder(context: Context): List<String> {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        return prefs.getString(KEY_FAVORITE_ORDER, null)
            ?.split('\n')
            ?.filter(String::isNotBlank)
            ?: prefs.getStringSet(KEY_FAVORITES, emptySet()).orEmpty().sorted()
    }

    fun initializeFavorites(context: Context, apps: List<LaunchableApp>): Set<String> {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_FAVORITES_INITIALIZED, false)) return favoritePackages(context)

        val saved = prefs.getStringSet(KEY_FAVORITES, null)
        val available = apps.map(LaunchableApp::packageName).distinct()
        val preferredDockPackages = listOf(
            "com.samsung.android.dialer",
            "com.samsung.android.messaging",
            "com.sec.android.app.camera",
            "com.sec.android.app.sbrowser",
            "com.sec.android.gallery3d",
            "com.google.android.dialer",
            "com.google.android.apps.messaging",
            "com.android.chrome",
        )
        val initial = saved ?: (preferredDockPackages.filter(available::contains) + available.filterNot { it == context.packageName })
            .distinct()
            .take(5)
            .toSet()
        val ordered = if (saved != null) saved.sorted() else initial.toList()
        prefs.edit()
            .putStringSet(KEY_FAVORITES, initial)
            .putString(KEY_FAVORITE_ORDER, ordered.joinToString("\n"))
            .putBoolean(KEY_FAVORITES_INITIALIZED, true)
            .apply()
        return initial
    }

    fun setFavorite(context: Context, packageName: String, favorite: Boolean): Set<String> {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY_FAVORITES, emptySet()).orEmpty()
        val updated = current.toMutableSet().apply {
            if (favorite) add(packageName) else remove(packageName)
        }
        val order = favoriteOrder(context).toMutableList().apply {
            remove(packageName)
            if (favorite) add(packageName)
        }
        prefs.edit()
            .putStringSet(KEY_FAVORITES, updated)
            .putString(KEY_FAVORITE_ORDER, order.joinToString("\n"))
            .putBoolean(KEY_FAVORITES_INITIALIZED, true)
            .apply()
        return updated
    }

    fun color(color: Int): Color? = color.takeIf { it != ORIGINAL_COLORS }?.let { Color(it) }
}
