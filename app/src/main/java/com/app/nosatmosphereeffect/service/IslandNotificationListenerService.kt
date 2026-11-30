package com.app.nosatmosphereeffect.service

import android.app.Notification
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.app.KeyguardManager
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.content.ContextCompat
import com.app.nosatmosphereeffect.activity.IslandActivity
import com.app.nosatmosphereeffect.island.IslandAction
import com.app.nosatmosphereeffect.island.IslandEvent
import com.app.nosatmosphereeffect.island.IslandEventPolicy
import com.app.nosatmosphereeffect.island.IslandRuntime
import com.app.nosatmosphereeffect.island.IslandSettingsStore

/** Reads only notifications from the user's explicit allow-list; content stays in process memory. */
class IslandNotificationListenerService : NotificationListenerService() {
    private val settingsStore by lazy { IslandSettingsStore(this) }
    private var receiverRegistered = false

    private val settingsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val settings = settingsStore.load()
            if (!settings.enabled) IslandRuntime.events.clear()
            else IslandRuntime.events.retainPackages(settings.selectedPackages)
            if (!settings.sourceDiscoveryEnabled) IslandRuntime.availableSources.clear()
            rebuildActiveNotifications()
        }
    }

    override fun onCreate() {
        super.onCreate()
        ContextCompat.registerReceiver(
            this,
            settingsReceiver,
            IntentFilter(IslandActivity.ACTION_ISLAND_SETTINGS_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        receiverRegistered = true
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        rebuildActiveNotifications()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        receive(sbn)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        IslandRuntime.events.remove(sbn.key)
    }

    override fun onListenerDisconnected() {
        IslandRuntime.events.clear()
        IslandRuntime.availableSources.clear()
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        IslandRuntime.events.clear()
        if (receiverRegistered) {
            runCatching { unregisterReceiver(settingsReceiver) }
            receiverRegistered = false
        }
        super.onDestroy()
    }

    private fun rebuildActiveNotifications() {
        val active = runCatching { activeNotifications.orEmpty().toList() }.getOrDefault(emptyList())
        val settings = settingsStore.load()
        active.forEach { receive(it, settings) }
    }

    private fun receive(sbn: StatusBarNotification, currentSettings: com.app.nosatmosphereeffect.island.IslandSettings? = null) {
        if (sbn.packageName == packageName) return
        val keyguardLocked = getSystemService(Context.KEYGUARD_SERVICE)
            .let { it as? KeyguardManager }
            ?.isKeyguardLocked == true
        if (keyguardLocked) return
        val settings = currentSettings ?: settingsStore.load()
        val sourceLabel = applicationLabel(sbn.packageName)

        if (settings.sourceDiscoveryEnabled) {
            IslandRuntime.availableSources.record(sbn.packageName, sourceLabel)
        }
        if (!isAccessibilityEnabled() || !IslandEventPolicy.shouldAccept(sbn.packageName, settings)) return

        val notification = sbn.notification ?: return
        val extras = notification.extras
        // Text and notification action labels are not even read unless the user opts in.
        val displayText = IslandEventPolicy.displayText(
            title = if (settings.showNotificationText) extras.getCharSequence(Notification.EXTRA_TITLE) else null,
            body = if (settings.showNotificationText) {
                extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
                    ?: extras.getCharSequence(Notification.EXTRA_TEXT)
            } else null,
            settings = settings
        )
        val title = if (settings.showNotificationText) {
            extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()?.take(80)
        } else null
        val actions = if (settings.showNotificationText) {
            notification.actions.orEmpty().mapNotNull { action ->
                val label = action.title?.toString()?.trim()?.take(40)
                val pendingIntent = action.actionIntent
                if (label.isNullOrEmpty() || pendingIntent == null) null else IslandAction(label, pendingIntent)
            }.take(3)
        } else {
            emptyList()
        }
        val isMedia = notification.category == Notification.CATEGORY_TRANSPORT ||
            extras.containsKey(Notification.EXTRA_MEDIA_SESSION)
        IslandRuntime.events.publish(
            IslandEvent(
                key = sbn.key,
                packageName = sbn.packageName,
                appLabel = sourceLabel,
                title = title,
                text = displayText,
                postedAtMillis = sbn.postTime,
                actions = actions,
                contentIntent = notification.contentIntent,
                media = isMedia
            )
        )
    }

    private fun applicationLabel(sourcePackage: String): String =
        runCatching {
            val info = packageManager.getApplicationInfo(sourcePackage, 0)
            packageManager.getApplicationLabel(info).toString().take(80)
        }.getOrDefault(sourcePackage.take(80))

    private fun isAccessibilityEnabled(): Boolean {
        val component = ComponentName(this, IslandAccessibilityService::class.java)
        return Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            .orEmpty()
            .split(':')
            .any { ComponentName.unflattenFromString(it) == component }
    }
}
