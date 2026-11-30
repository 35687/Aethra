package com.ajit.dynamicisland

import com.app.nosatmosphereeffect.R

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.ajit.dynamicisland.core.IslandRepository
import com.ajit.dynamicisland.core.AppNavigation
import com.ajit.dynamicisland.core.Prefs
import com.ajit.dynamicisland.core.modules.ModuleRegistry
import com.ajit.dynamicisland.screens.IslandTab
import com.ajit.dynamicisland.screens.ModulesTab
import com.ajit.dynamicisland.screens.SettingsTab
import com.ajit.dynamicisland.screens.Setup
import com.ajit.dynamicisland.screens.Tab
import com.ajit.dynamicisland.ui.hig.Hig
import com.ajit.dynamicisland.ui.hig.TabBar
import com.app.nosatmosphereeffect.activity.ProfilesActivity
import kotlinx.coroutines.launch

/** One Atmo navigation shell: Wallpapers · Island · Modules · Settings. */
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
        private const val STATE_PAGE = "current_page"
        private const val PAGE_ISLAND = 0
        private const val PAGE_MODULES = 1
    }

    private lateinit var hig: Hig
    private lateinit var content: FrameLayout
    private lateinit var bar: TabBar
    private lateinit var island: IslandTab
    private lateinit var modules: ModulesTab
    private lateinit var settings: SettingsTab
    private val tabs = mutableListOf<Tab>()
    private var current = PAGE_ISLAND

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hig = Hig(this)
        // First run: existing users who already granted everything skip onboarding.
        if (!OnboardingActivity.done(this)) {
            if (Setup.ready(this)) Prefs(this).set(OnboardingActivity.PREF_DONE, true)
            else startActivity(Intent(this, OnboardingActivity::class.java))
        }
        ModuleRegistry.start(this)
        island = IslandTab(this, hig); modules = ModulesTab(this, hig); settings = SettingsTab(this, hig)
        tabs += listOf(island, modules, settings)

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(hig.bg) }
        content = FrameLayout(this)
        root.addView(content, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        bar = TabBar(hig, listOf(
            "Fondos" to R.drawable.ic_wallpaper,
            "Isla" to R.drawable.ic_tab_island,
            "Módulos" to R.drawable.ic_tab_modules,
            "Ajustes" to R.drawable.ic_tab_settings,
        )) { navigate(it) }
        root.addView(bar, hig.mp())
        setContentView(root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, i ->
            val b = i.getInsets(WindowInsetsCompat.Type.systemBars())
            content.setPadding(0, b.top, 0, 0); bar.setPadding(0, 0, 0, b.bottom); i
        }
        current = savedInstanceState?.getInt(STATE_PAGE) ?: when {
            intent.hasExtra(EXTRA_NAV) -> AppNavigation.pageFor(intent.getIntExtra(EXTRA_NAV, NAV_ISLAND)) ?: PAGE_ISLAND
            else -> intent.getIntExtra(EXTRA_TAB, TAB_ISLAND).coerceIn(PAGE_ISLAND, PAGE_MODULES + 1)
        }
        intent.getStringExtra(EXTRA_MODULE)?.let { modules.focusPkg = it }
        show(current)

        // Keep the live preview and module cards current.
        // Refreshes are merged (modules, tools and tiles often change together) and never rescan.
        lifecycleScope.launch { IslandRepository.activities.collect { if (current == PAGE_ISLAND) island.refreshPreview() } }
        lifecycleScope.launch { ModuleRegistry.modules.collect { if (current == PAGE_MODULES) refreshSoon() } }
        lifecycleScope.launch { ModuleRegistry.tools.collect { if (current == PAGE_MODULES) refreshSoon() } }
        lifecycleScope.launch { ModuleRegistry.tiles.collect { if (current == PAGE_ISLAND) refreshSoon() } }
    }

    private var refreshPending = false
    private fun refreshSoon() {
        if (refreshPending) return
        refreshPending = true
        content.post { refreshPending = false; if (!isFinishing) tabs[current].refresh() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(EXTRA_MODULE)?.let { modules.focusPkg = it }
        when {
            intent.hasExtra(EXTRA_NAV) -> navigate(intent.getIntExtra(EXTRA_NAV, NAV_ISLAND))
            intent.hasExtra(EXTRA_TAB) -> show(intent.getIntExtra(EXTRA_TAB, TAB_ISLAND))
        }
    }

    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); outState.putInt(STATE_PAGE, current) }

    override fun onResume() {
        super.onResume()
        // Pick up modules installed, removed or changed while we were away (publishes only real changes).
        ModuleRegistry.rescan()
        bar.select(AppNavigation.tabForPage(current))
        tabs[current].refresh()
        if (!Setup.ready(this)) bar.badge(NAV_ISLAND, "!")
    }

    private fun show(i: Int) {
        current = i.coerceIn(0, 2)
        content.removeAllViews()
        content.addView(tabs[current].root)
        bar.select(AppNavigation.tabForPage(current))
        tabs[current].refresh()
    }

    private fun navigate(tab: Int) {
        val page = AppNavigation.pageFor(tab)
        if (page == null) {
            startActivity(
                Intent(this, com.aethra.shell.AethraActivity::class.java)
                    .putExtra(com.aethra.shell.AethraSection.EXTRA_SECTION, com.aethra.shell.AethraSection.WALLPAPERS.id)
            )
        } else {
            show(page)
        }
    }

    /** Called by the Island tab once it knows the unread count. */
    fun setIslandBadge(unread: Int) = bar.badge(NAV_ISLAND, island.badge(unread))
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
