package com.aethra.design

import android.content.Context

/** Local appearance preferences of the Aethra shell. Stored in private SharedPreferences, never synced. */
object AethraPrefs {
    private const val FILE = "aethra_prefs"
    private const val KEY_MODE = "theme_mode"
    private const val KEY_ADAPTIVE_ACCENT = "adaptive_accent"

    private fun sp(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun themeMode(c: Context): AethraThemeMode = AethraThemeMode.fromId(sp(c).getString(KEY_MODE, null))
    fun setThemeMode(c: Context, m: AethraThemeMode) = sp(c).edit().putString(KEY_MODE, m.id).apply()

    /** Accent follows the active wallpaper. On by default. */
    fun adaptiveAccent(c: Context): Boolean = sp(c).getBoolean(KEY_ADAPTIVE_ACCENT, true)
    fun setAdaptiveAccent(c: Context, v: Boolean) = sp(c).edit().putBoolean(KEY_ADAPTIVE_ACCENT, v).apply()
}
