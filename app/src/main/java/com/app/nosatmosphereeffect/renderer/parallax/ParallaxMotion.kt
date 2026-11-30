package com.app.nosatmosphereeffect.renderer.parallax

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Turns the phone's tilt (and, optionally, a slow drift) into a layer offset in -1..1 on each axis.
 *
 * Tilt is measured from gravity and compared with a slowly adapting rest pose, so whatever angle the phone is held
 * at becomes the centre after a few seconds. No permission is needed. The sensor is only registered while
 * [start] has been called, which the renderer does only while the wallpaper is visible.
 */
internal class ParallaxMotion(
    context: Context,
    /** Called from the sensor thread when the target moved, to wake an idle renderer. */
    private val onMotion: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val sensor: Sensor? = sensorManager?.let {
        it.getDefaultSensor(Sensor.TYPE_GRAVITY) ?: it.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    /** True when this phone can report tilt at all. Without it only the drift mode moves anything. */
    val hasTilt: Boolean get() = sensor != null

    @Volatile private var targetX = 0f
    @Volatile private var targetY = 0f
    @Volatile private var refX = Float.NaN
    @Volatile private var refZ = Float.NaN
    @Volatile private var running = false
    private var currentX = 0f
    private var currentY = 0f
    private var lastNanos = 0L
    private var startNanos = 0L

    fun start() {
        if (running) return
        val manager = sensorManager ?: return
        val s = sensor ?: return
        refX = Float.NaN
        refZ = Float.NaN
        running = manager.registerListener(this, s, SensorManager.SENSOR_DELAY_GAME)
    }

    fun stop() {
        if (!running) return
        running = false
        sensorManager?.unregisterListener(this)
        targetX = 0f
        targetY = 0f
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onSensorChanged(event: SensorEvent) {
        val gx = event.values[0]
        val gz = event.values[2]
        val g = sqrt(event.values[0] * event.values[0] + event.values[1] * event.values[1] + gz * gz)
        if (g < 1f) return
        val nx = gx / g
        val nz = gz / g
        // The rest pose follows slowly (about three seconds), so the wallpaper settles wherever the phone is held.
        if (refX.isNaN()) { refX = nx; refZ = nz }
        refX += (nx - refX) * REST_FOLLOW
        refZ += (nz - refZ) * REST_FOLLOW
        val x = -((nx - refX) / FULL_TILT).coerceIn(-1f, 1f)
        val y = ((nz - refZ) / FULL_TILT).coerceIn(-1f, 1f)
        val moved = abs(x - targetX) + abs(y - targetY) > WAKE_DELTA
        targetX = x
        targetY = y
        if (moved) onMotion()
    }

    /** True while the layers are still travelling towards where the phone says they should be. */
    fun settling(): Boolean = abs(targetX - currentX) + abs(targetY - currentY) > SETTLED

    /**
     * The offset for this frame, eased towards the target. Frame-rate independent: [smoothing] 0 follows at once,
     * 1 takes about a second to catch up.
     */
    fun sample(nowNanos: Long, mode: ParallaxMode, smoothing: Float, invert: Boolean, out: FloatArray) {
        if (startNanos == 0L) startNanos = nowNanos
        val dt = if (lastNanos == 0L) 0.016f else ((nowNanos - lastNanos) / 1e9f).coerceIn(0.001f, 0.1f)
        lastNanos = nowNanos
        val seconds = (nowNanos - startNanos) / 1e9f
        val sign = if (invert) -1f else 1f
        var tx = if (mode == ParallaxMode.DRIFT) 0f else targetX * sign
        var ty = if (mode == ParallaxMode.DRIFT) 0f else targetY * sign
        if (mode != ParallaxMode.TILT) {
            // Two slow sines with unrelated periods trace a loop that never visibly repeats.
            tx += DRIFT * sin(seconds * 0.55f)
            ty += DRIFT * 0.6f * cos(seconds * 0.38f + 1f)
        }
        val follow = if (smoothing <= 0.001f) 1f else 1f - kotlin.math.exp(-dt / (0.04f + 0.5f * smoothing))
        currentX += (tx.coerceIn(-1f, 1f) - currentX) * follow
        currentY += (ty.coerceIn(-1f, 1f) - currentY) * follow
        out[0] = currentX
        out[1] = currentY
    }

    fun reset() {
        currentX = 0f; currentY = 0f; lastNanos = 0L; startNanos = 0L
    }

    private companion object {
        /** Tilt (as a sine of the angle) that moves the layers all the way: about 20 degrees. */
        const val FULL_TILT = 0.34f
        const val REST_FOLLOW = 0.004f
        const val WAKE_DELTA = 0.004f
        const val SETTLED = 0.002f
        const val DRIFT = 0.55f
    }
}
