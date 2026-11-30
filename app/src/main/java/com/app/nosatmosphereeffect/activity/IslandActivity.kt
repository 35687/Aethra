package com.app.nosatmosphereeffect.activity

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import com.app.nosatmosphereeffect.MainActivity
import com.app.nosatmosphereeffect.island.IslandRuntime
import com.app.nosatmosphereeffect.island.IslandSettings
import com.app.nosatmosphereeffect.island.IslandSettingsStore
import com.app.nosatmosphereeffect.service.IslandAccessibilityService
import com.app.nosatmosphereeffect.service.IslandNotificationListenerService
import com.app.nosatmosphereeffect.ui.island.AtmoIslandTheme
import com.app.nosatmosphereeffect.ui.island.IslandAppearanceScreen
import com.app.nosatmosphereeffect.ui.island.IslandHomeScreen
import com.app.nosatmosphereeffect.ui.island.IslandPrivacyScreen
import java.io.Closeable

private enum class IslandPage(val label: String) {
    ISLAND("Isla"),
    APPEARANCE("Apariencia"),
    PRIVACY("Privacidad"),
    WALLPAPERS("Fondos")
}

class IslandActivity : ComponentActivity() {
    private val settingsStore by lazy { IslandSettingsStore(this) }
    private val saveHandler = Handler(Looper.getMainLooper())
    private var pendingSave: Runnable? = null
    private var page by mutableStateOf(IslandPage.ISLAND)
    private var settings by mutableStateOf(IslandSettings())
    private var events by mutableStateOf(emptyList<com.app.nosatmosphereeffect.island.IslandEvent>())
    private var sources by mutableStateOf(emptyList<com.app.nosatmosphereeffect.island.IslandSource>())
    private var notificationAccess by mutableStateOf(false)
    private var accessibilityEnabled by mutableStateOf(false)
    private var eventSubscription: Closeable? = null
    private var sourceSubscription: Closeable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
        settings = settingsStore.load()

        eventSubscription = IslandRuntime.events.observe { snapshot ->
            runOnUiThread { if (!isDestroyed) events = snapshot }
        }
        sourceSubscription = IslandRuntime.availableSources.observe { snapshot ->
            runOnUiThread { if (!isDestroyed) sources = snapshot }
        }

        setContent {
            AtmoIslandTheme {
                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        NavigationBar(containerColor = Color(0xF20A1017)) {
                            IslandPage.entries.forEach { destination ->
                                NavigationBarItem(
                                    selected = page == destination,
                                    onClick = {
                                        if (destination == IslandPage.WALLPAPERS) {
                                            startActivity(Intent(this@IslandActivity, ProfilesActivity::class.java))
                                        } else {
                                            page = destination
                                        }
                                    },
                                    icon = {
                                        androidx.compose.material3.Icon(
                                            when (destination) {
                                                IslandPage.ISLAND -> Icons.Rounded.Bolt
                                                IslandPage.APPEARANCE -> Icons.Rounded.Palette
                                                IslandPage.PRIVACY -> Icons.Rounded.PrivacyTip
                                                IslandPage.WALLPAPERS -> Icons.Rounded.Collections
                                            },
                                            contentDescription = destination.label
                                        )
                                    },
                                    label = { Text(destination.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                ) { padding ->
                    Box(
                        Modifier.fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF071019), Color(0xFF0C1722), Color(0xFF090D15))
                                )
                            )
                            .padding(padding)
                    ) {
                        when (page) {
                            IslandPage.ISLAND -> IslandHomeScreen(
                                settings = settings,
                                events = events,
                                notificationAccess = notificationAccess,
                                accessibilityEnabled = accessibilityEnabled,
                                onSettings = ::updateSettings,
                                onAppearance = { page = IslandPage.APPEARANCE },
                                onPrivacy = { page = IslandPage.PRIVACY }
                            )
                            IslandPage.APPEARANCE -> IslandAppearanceScreen(settings, ::updateSettings)
                            IslandPage.PRIVACY -> IslandPrivacyScreen(
                                notificationAccess = notificationAccess,
                                accessibilityEnabled = accessibilityEnabled,
                                settings = settings,
                                sources = sources,
                                onOpenNotificationSettings = ::openNotificationSettings,
                                onOpenAccessibilitySettings = ::openAccessibilitySettings,
                                onSettings = ::updateSettings
                            )
                            IslandPage.WALLPAPERS -> Unit
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        settings = settingsStore.load()
        notificationAccess = isServiceEnabled(ComponentName(this, IslandNotificationListenerService::class.java), "enabled_notification_listeners")
        accessibilityEnabled = isServiceEnabled(ComponentName(this, IslandAccessibilityService::class.java), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        IslandRuntime.events.retainPackages(settings.selectedPackages)
        if (!settings.enabled || !notificationAccess || !accessibilityEnabled) IslandRuntime.events.clear()
        if (!notificationAccess && settings.sourceDiscoveryEnabled) {
            settings = settings.copy(sourceDiscoveryEnabled = false)
            settingsStore.save(settings)
        }
        if (!notificationAccess) IslandRuntime.availableSources.clear()
        refreshIslandServices()
    }

    override fun onStop() {
        pendingSave?.let {
            saveHandler.removeCallbacks(it)
            settingsStore.save(settings)
            pendingSave = null
            refreshIslandServices()
        }
        super.onStop()
    }

    override fun onDestroy() {
        eventSubscription?.close()
        sourceSubscription?.close()
        saveHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun updateSettings(next: IslandSettings) {
        val previous = settings
        val safe = next.normalized()
        settings = safe
        if (!safe.enabled) {
            IslandRuntime.events.clear()
        } else {
            IslandRuntime.events.retainPackages(safe.selectedPackages)
        }
        val privacyTightened =
            (!safe.enabled && previous.enabled) ||
                (previous.showNotificationText && !safe.showNotificationText) ||
                (previous.sourceDiscoveryEnabled && !safe.sourceDiscoveryEnabled) ||
                !safe.selectedPackages.containsAll(previous.selectedPackages)
        if (privacyTightened) settingsStore.save(safe)
        if (previous.showNotificationText && !safe.showNotificationText) {
            IslandRuntime.events.clear()
        }
        if (previous.sourceDiscoveryEnabled && !safe.sourceDiscoveryEnabled) {
            IslandRuntime.availableSources.clear()
        }
        pendingSave?.let(saveHandler::removeCallbacks)
        val refresh = Runnable {
            settingsStore.save(safe)
            pendingSave = null
            refreshIslandServices()
        }
        pendingSave = refresh
        saveHandler.postDelayed(refresh, 250)
    }

    private fun refreshIslandServices() {
        sendBroadcast(
            Intent(ACTION_ISLAND_SETTINGS_CHANGED)
                .setPackage(packageName)
                .putExtra(EXTRA_ISLAND_ENABLED, settings.enabled)
        )
    }

    private fun openNotificationSettings() {
        startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }

    private fun openAccessibilitySettings() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    private fun isServiceEnabled(component: ComponentName, settingName: String): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, settingName).orEmpty()
        return enabled.split(':').any { ComponentName.unflattenFromString(it) == component }
    }

    companion object {
        const val ACTION_ISLAND_SETTINGS_CHANGED = "com.personal.atmoglass.s26.action.ISLAND_SETTINGS_CHANGED"
        const val EXTRA_ISLAND_ENABLED = "island_enabled"
    }
}
