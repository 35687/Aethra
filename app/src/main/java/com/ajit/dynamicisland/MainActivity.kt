package com.ajit.dynamicisland

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.aethra.shell.AethraActivity
import com.ajit.dynamicisland.core.AppNavigation

/**
 * Legacy entry point of the island pages. Notifications, module cards, tiles and shortcuts still target this class
 * with [EXTRA_NAV], [EXTRA_TAB] and [EXTRA_MODULE]; it forwards them to the Aethra shell, which now hosts those pages
 * so there is a single navigation. It never shows anything itself.
 */
class MainActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_TAB = "tab"
        const val EXTRA_NAV = "nav_destination"
        const val EXTRA_MODULE = "module"
        // Keep the legacy page indices stable for existing notification and module PendingIntents.
        const val TAB_ISLAND = 0; const val TAB_MODULES = 1; const val TAB_SETTINGS = 2
        const val NAV_WALLPAPERS = AppNavigation.TAB_WALLPAPERS
        const val NAV_ISLAND = AppNavigation.TAB_ISLAND
        const val NAV_MODULES = AppNavigation.TAB_MODULES
        const val NAV_SETTINGS = AppNavigation.TAB_SETTINGS
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(AethraActivity.forwardLegacy(this, intent))
        finish()
    }
}

/** Phone maker detection for keep-alive guidance. Component names are best-effort; we fall back to App info. */
enum class Brand(val label: String, val slug: String, val autostart: ComponentName?) {
    XIAOMI("Xiaomi / Redmi / POCO (HyperOS, MIUI)", "xiaomi", null),
    SAMSUNG("Samsung (One UI)", "samsung", ComponentName("com.samsung.android.lool", "com.samsung.android.sm.battery.ui.BatteryActivity")),
    ONEPLUS("OnePlus (OxygenOS)", "oneplus", ComponentName("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity")),
    OPPO("OPPO / realme (ColorOS, realme UI)", "oppo", ComponentName("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity")),
    VIVO("vivo / iQOO (Funtouch OS, OriginOS)", "vivo", ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity")),
    HUAWEI("Huawei / Honor", "huawei", null),
    MOTOROLA("Motorola", "motorola", null),
    GOOGLE("Google Pixel", "google", null),
    OTHER("Android", "", null);

    companion object {
        fun detect(): Brand = when (android.os.Build.MANUFACTURER.lowercase()) {
            "xiaomi", "redmi", "poco" -> XIAOMI
            "samsung" -> SAMSUNG
            "oneplus" -> ONEPLUS
            "oppo", "realme" -> OPPO
            "vivo", "iqoo" -> VIVO
            "huawei", "honor" -> HUAWEI
            "motorola" -> MOTOROLA
            "google" -> GOOGLE
            else -> OTHER
        }
    }
}
