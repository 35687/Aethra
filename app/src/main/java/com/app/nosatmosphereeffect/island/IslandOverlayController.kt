package com.app.nosatmosphereeffect.island

import android.app.PendingIntent
import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import com.app.nosatmosphereeffect.island.IslandEvent
import com.app.nosatmosphereeffect.island.IslandRuntime
import com.app.nosatmosphereeffect.island.IslandSettings
import java.io.Closeable

/** Owns a single event-driven accessibility overlay window. */
class IslandOverlayController(
    private val context: Context,
    private val windowManager: WindowManager,
    private val settingsProvider: () -> IslandSettings
) {
    private var root: LinearLayout? = null
    private var params: WindowManager.LayoutParams? = null
    private var expanded = false
    private var events: List<IslandEvent> = emptyList()
    private var eventSubscription: Closeable? = null
    private val density = context.resources.displayMetrics.density

    fun attach() {
        if (root != null) {
            render()
            return
        }
        val view = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(5), dp(10), dp(5))
            minimumWidth = dp(settingsProvider().widthDp)
            minimumHeight = dp(settingsProvider().heightDp)
            alpha = 0f
            elevation = dp(10).toFloat()
            contentDescription = "Atmo Island"
            setOnClickListener {
                expanded = !expanded
                render()
            }
        }
        root = view
        eventSubscription = IslandRuntime.events.observe { next ->
            events = next
            view.post {
                if (root === view) {
                    render()
                    updateWindowSize()
                }
            }
        }

        params = WindowManager.LayoutParams(
            dp(settingsProvider().widthDp),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = dp(settingsProvider().horizontalOffsetDp)
            y = statusBarHeightPx() + dp(settingsProvider().verticalOffsetDp)
        }
        windowManager.addView(view, params)
        render()
        val animatorScale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        val transitionScale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.TRANSITION_ANIMATION_SCALE,
            1f
        )
        if (IslandMotionPolicy.shouldAnimate(settingsProvider().animateTransitions, animatorScale, transitionScale)) {
            val duration = (220f * minOf(animatorScale, transitionScale)).toLong().coerceIn(80L, 500L)
            view.animate().alpha(1f).setDuration(duration).start()
        } else {
            view.alpha = 1f
        }
    }

    fun refresh() {
        root?.post {
            if (root != null) {
                render()
                updateWindowSize()
            }
        }
    }

    fun detach() {
        eventSubscription?.close()
        eventSubscription = null
        val old = root
        root = null
        params = null
        expanded = false
        events = emptyList()
        if (old != null) {
            old.animate().cancel()
            if (old.isAttachedToWindow) {
                runCatching { windowManager.removeViewImmediate(old) }
            }
        }
    }

    private fun render() {
        val view = root ?: return
        val settings = settingsProvider().normalized()
        val event = events.firstOrNull()
        view.removeAllViews()
        view.minimumWidth = dp(settings.widthDp)
        view.minimumHeight = dp(settings.heightDp)
        view.background = glassBackground(settings)
        view.setPadding(dp(10), dp(5), dp(10), dp(5))
        view.contentDescription = event?.let { "Atmo Island, ${it.appLabel}" } ?: "Atmo Island"

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(3), 0, dp(3), 0)
        }
        val dot = TextView(context).apply {
            text = "●"
            textSize = 12f
            setTextColor(settings.palette.argb)
            gravity = Gravity.CENTER
        }
        header.addView(dot, LinearLayout.LayoutParams(dp(24), dp(28)))
        val labels = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        labels.addView(TextView(context).apply {
            text = event?.takeIf { settings.showNotificationText }?.title?.takeIf(String::isNotBlank)
                ?: event?.appLabel
                ?: "Atmo Island"
            textSize = 12f * settings.fontScale
            setTextColor(AndroidColor.WHITE)
            typeface = typefaceFor(settings.fontFamily)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        })
        labels.addView(TextView(context).apply {
            text = when {
                event?.media == true -> "Reproducción multimedia"
                event != null && settings.showNotificationText -> event.text ?: "Actividad activa"
                event != null -> "Actividad activa · contenido oculto"
                else -> "Esperando actividad"
            }
            textSize = 10f * settings.fontScale
            setTextColor(0xFFB8C6D0.toInt())
            typeface = typefaceFor(settings.fontFamily)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        })
        header.addView(labels, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        if (event != null && event.contentIntent != null) {
            header.isClickable = true
            header.setOnClickListener { send(event.contentIntent) }
        }
        view.addView(header, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(settings.heightDp - 10).coerceAtLeast(dp(24))
        ))

        if (expanded) {
            val detail = event?.text?.takeIf { settings.showNotificationText } ?: when {
                event != null -> "Toca una acción para abrirla en su app."
                else -> "Las actividades compatibles aparecerán aquí."
            }
            view.addView(TextView(context).apply {
                text = detail
                textSize = 11f * settings.fontScale
                setTextColor(0xFFE2EDF4.toInt())
                typeface = typefaceFor(settings.fontFamily)
                maxLines = 2
                setPadding(dp(5), dp(8), dp(5), dp(4))
            })
            if (settings.showNotificationText) {
                event?.actions?.take(MAX_ACTIONS)?.forEach { action ->
                    view.addView(TextView(context).apply {
                        text = action.label
                        textSize = 11f
                        setTextColor(settings.palette.argb)
                        setPadding(dp(5), dp(7), dp(5), dp(7))
                        isClickable = true
                        contentDescription = action.label
                        setOnClickListener { send(action.pendingIntent) }
                    })
                }
            }
        }
        updateWindowSize()
    }

    private fun send(pendingIntent: PendingIntent?) {
        if (pendingIntent == null) return
        runCatching { pendingIntent.send() }
        expanded = false
        render()
    }

    private fun updateWindowSize() {
        val view = root ?: return
        val layout = params ?: return
        val settings = settingsProvider().normalized()
        layout.width = dp(settings.widthDp)
        layout.height = WindowManager.LayoutParams.WRAP_CONTENT
        layout.x = dp(settings.horizontalOffsetDp)
        layout.y = statusBarHeightPx() + dp(settings.verticalOffsetDp)
        runCatching { windowManager.updateViewLayout(view, layout) }
    }

    private fun glassBackground(settings: IslandSettings): GradientDrawable {
        val strength = settings.glassIntensity.coerceIn(0f, 1f)
        val alpha = (settings.opacity.coerceIn(0.25f, 1f) * 235).toInt()
        val highlight = (strength * 65).toInt().coerceIn(0, 90)
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                AndroidColor.argb(alpha, 32 + highlight / 3, 50 + highlight, 65 + highlight),
                AndroidColor.argb(alpha, 12, 19, 28)
            )
        ).apply {
            cornerRadius = dp(settings.cornerRadiusDp).toFloat()
            val paletteColor = settings.palette.argb
            setStroke(
                dp(1),
                AndroidColor.argb(
                    (80 + strength * 110).toInt(),
                    AndroidColor.red(paletteColor),
                    AndroidColor.green(paletteColor),
                    AndroidColor.blue(paletteColor)
                )
            )
        }
    }

    private fun statusBarHeightPx(): Int {
        val id = context.resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (id != 0) context.resources.getDimensionPixelSize(id) else dp(24)
    }

    private fun dp(value: Int): Int = (value * density).toInt()

    private fun typefaceFor(family: IslandFontFamily): Typeface = when (family) {
        IslandFontFamily.SYSTEM -> Typeface.DEFAULT
        IslandFontFamily.SERIF -> Typeface.SERIF
        IslandFontFamily.MONOSPACE -> Typeface.MONOSPACE
    }

    private companion object {
        const val MAX_ACTIONS = 3
    }
}
