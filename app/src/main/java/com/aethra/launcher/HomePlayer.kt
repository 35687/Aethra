package com.aethra.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.aethra.design.Aethra
import com.aethra.design.AethraText
import com.ajit.dynamicisland.service.IslandNotificationListener
import com.app.nosatmosphereeffect.R
import kotlinx.coroutines.awaitCancellation

internal enum class HomeControl(val label: Int) {
    Previous(R.string.home_previous),
    Play(R.string.home_play),
    Pause(R.string.home_pause),
    Next(R.string.home_next),
}

internal fun supportedControls(actions: Long, playing: Boolean) = buildList {
    fun supports(mask: Long) = actions and mask != 0L
    if (supports(PlaybackState.ACTION_SKIP_TO_PREVIOUS)) add(HomeControl.Previous)
    if (playing && supports(PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE)) add(HomeControl.Pause)
    if (!playing && supports(PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PLAY_PAUSE)) add(HomeControl.Play)
    if (supports(PlaybackState.ACTION_SKIP_TO_NEXT)) add(HomeControl.Next)
}

private data class Track(
    val controller: MediaController? = null,
    val metadata: MediaMetadata? = null,
    val playback: PlaybackState? = null,
    val denied: Boolean = false,
)

// Home has its own visible lifetime. Observing a session must never publish an island activity.
private suspend fun observeMusic(context: Context, render: (Track) -> Unit) {
    val manager = context.getSystemService(MediaSessionManager::class.java)
    val component = ComponentName(context, IslandNotificationListener::class.java)
    if (!context.getSystemService(android.app.NotificationManager::class.java)
            .isNotificationListenerAccessGranted(component)
    ) {
        render(Track(denied = true))
        return
    }
    val handler = Handler(Looper.getMainLooper())
    var controllers = emptyList<MediaController>()
    var last: MediaController? = null
    var active = true
    fun refresh() {
        if (!active) return
        val current = controllers.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
            ?: controllers.firstOrNull { it.sessionToken == last?.sessionToken }
            ?: controllers.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PAUSED }
        last = current
        render(Track(current, current?.metadata, current?.playbackState))
    }
    val callback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) = refresh()
        override fun onMetadataChanged(metadata: MediaMetadata?) = refresh()
    }
    val listener = MediaSessionManager.OnActiveSessionsChangedListener { sessions ->
        if (active) {
            controllers.forEach { it.unregisterCallback(callback) }
            controllers = sessions.orEmpty()
            controllers.forEach { it.registerCallback(callback, handler) }
            refresh()
        }
    }
    try {
        manager.addOnActiveSessionsChangedListener(listener, component, handler)
        listener.onActiveSessionsChanged(manager.getActiveSessions(component))
        awaitCancellation()
    } catch (_: SecurityException) {
        render(Track(denied = true))
    } finally {
        active = false
        runCatching { manager.removeOnActiveSessionsChangedListener(listener) }
        controllers.forEach { it.unregisterCallback(callback) }
    }
}

@Composable
internal fun HomePlayer() {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var track by remember { mutableStateOf(Track()) }
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { observeMusic(context) { track = it } }
    }
    val description = track.metadata?.description
    val playback = track.playback
    val controller = track.controller
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Color(0xCC242831)).heightIn(min = 76.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (controller == null) {
            val action = if (track.denied) Modifier.clickable {
                try {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                } catch (_: android.content.ActivityNotFoundException) {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                }
            } else Modifier
            AethraText(
                stringResource(if (track.denied) R.string.home_access else R.string.home_idle),
                Modifier.fillMaxWidth().then(action).padding(18.dp), Aethra.type.body, Color.White,
            )
        } else {
            description?.iconBitmap?.let { art ->
                Image(art.asImageBitmap(), null, Modifier.size(80.dp), contentScale = ContentScale.Crop)
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 4.dp)) {
                val title = listOfNotNull(description?.title, description?.subtitle).joinToString(" · ")
                AethraText(title.ifBlank { controller.packageName }, style = Aethra.type.caption, color = Color.White, maxLines = 1)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    supportedControls(playback?.actions ?: 0, playback?.state == PlaybackState.STATE_PLAYING).forEach { action ->
                        IconButton(onClick = {
                            with(controller.transportControls) {
                                when (action) {
                                    HomeControl.Previous -> skipToPrevious()
                                    HomeControl.Play -> play()
                                    HomeControl.Pause -> pause()
                                    HomeControl.Next -> skipToNext()
                                }
                            }
                        }) {
                            TransportIcon(action)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransportIcon(control: HomeControl) {
    val label = stringResource(control.label)
    Canvas(Modifier.size(24.dp).semantics { contentDescription = label }) {
        val unit = size.width / 24f
        fun bar(x: Int) = drawRect(Color.White, Offset(x * unit, 4 * unit), Size(3 * unit, 16 * unit))
        if (control == HomeControl.Pause) {
            bar(6)
            bar(15)
        } else {
            val previous = control == HomeControl.Previous
            val start = if (previous) 20 else if (control == HomeControl.Play) 6 else 4
            val tip = if (previous) 7 else if (control == HomeControl.Play) 20 else 17
            drawPath(Path().apply {
                moveTo(start * unit, 4 * unit)
                lineTo(tip * unit, 12 * unit)
                lineTo(start * unit, 20 * unit)
                close()
            }, Color.White)
            if (previous) bar(4)
            if (control == HomeControl.Next) bar(17)
        }
    }
}
