package com.app.nosatmosphereeffect.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import android.provider.Settings
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.ContextCompat
import com.app.nosatmosphereeffect.activity.IslandActivity
import com.app.nosatmosphereeffect.island.IslandRuntime
import com.app.nosatmosphereeffect.island.IslandOverlayController
import com.app.nosatmosphereeffect.island.IslandSettingsStore
import com.app.nosatmosphereeffect.island.IslandVisibilityPolicy
import java.io.Closeable

/**
 * Draws the optional island window. This service never obtains a window root,
 * text, node tree, screenshots, clicks or gesture events from other apps.
 */
class IslandAccessibilityService : AccessibilityService() {
    private val settingsStore by lazy { IslandSettingsStore(this) }
    private var overlay: IslandOverlayController? = null
    private var fullscreenWindow = false
    private var receiverRegistered = false
    private var eventSubscription: Closeable? = null

    private val stateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    fullscreenWindow = false
                    overlay?.detach()
                    IslandRuntime.events.clear()
                }
                Intent.ACTION_USER_PRESENT,
                Intent.ACTION_SCREEN_ON -> {
                    sendBroadcast(
                        Intent(IslandActivity.ACTION_ISLAND_SETTINGS_CHANGED).setPackage(packageName)
                    )
                    refreshOverlay()
                }
                IslandActivity.ACTION_ISLAND_SETTINGS_CHANGED -> refreshOverlay()
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceInfo = serviceInfo.apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            notificationTimeout = 150
            flags = 0
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(IslandActivity.ACTION_ISLAND_SETTINGS_CHANGED)
        }
        ContextCompat.registerReceiver(this, stateReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        receiverRegistered = true
        eventSubscription = IslandRuntime.events.observe { refreshOverlay() }
        refreshOverlay()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        // Inspect only the platform's full-screen bit; never read event.text/source/root.
        fullscreenWindow = event.isFullScreen
        refreshOverlay()
    }

    override fun onInterrupt() {
        overlay?.detach()
        IslandRuntime.events.clear()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        overlay?.detach()
        overlay = null
        IslandRuntime.events.clear()
        eventSubscription?.close()
        eventSubscription = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        overlay?.detach()
        overlay = null
        if (receiverRegistered) {
            runCatching { unregisterReceiver(stateReceiver) }
            receiverRegistered = false
        }
        super.onDestroy()
    }

    private fun refreshOverlay() {
        val settings = settingsStore.load()
        val keyguardLocked = getSystemService(Context.KEYGUARD_SERVICE)
            .let { it as? android.app.KeyguardManager }
            ?.isKeyguardLocked == true
        val interactive = getSystemService(Context.POWER_SERVICE)
            .let { it as? PowerManager }
            ?.isInteractive == true
        val notificationAccess = isComponentEnabled(
            ComponentName(this, IslandNotificationListenerService::class.java),
            "enabled_notification_listeners"
        )
        val shouldShow = IslandVisibilityPolicy.shouldShow(
            settings = settings,
            accessibilityEnabled = true,
            notificationAccessEnabled = notificationAccess,
            screenInteractive = interactive,
            keyguardLocked = keyguardLocked,
            fullscreenWindow = fullscreenWindow,
            hasActiveEvents = IslandRuntime.events.snapshot().isNotEmpty()
        )

        if (!shouldShow) {
            overlay?.detach()
            return
        }
        val controller = overlay ?: IslandOverlayController(
            context = this,
            windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager,
            settingsProvider = settingsStore::load
        ).also { overlay = it }
        controller.attach()
        controller.refresh()
    }

    private fun isComponentEnabled(component: ComponentName, settingName: String): Boolean {
        return Settings.Secure.getString(contentResolver, settingName).orEmpty()
            .split(':')
            .any { ComponentName.unflattenFromString(it) == component }
    }
}
