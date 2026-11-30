package com.app.nosatmosphereeffect.renderer.layers

import android.content.Context
import android.graphics.Bitmap
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.util.Log
import com.app.nosatmosphereeffect.image.WallpaperFitHelper
import com.app.nosatmosphereeffect.renderer.parallax.ParallaxMode
import com.app.nosatmosphereeffect.renderer.parallax.ParallaxMotion
import com.app.nosatmosphereeffect.renderer.parallax.ParallaxSettings
import com.app.nosatmosphereeffect.subject.GlesSubjectMask
import com.app.nosatmosphereeffect.wallpaper.WallpaperScrollRenderer
import java.io.Closeable
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * Turns the finished frame of ANY effect into two layers, a subject in front and everything else behind it, and moves
 * them against each other as the phone tilts. Because it works on the finished frame (clock included) it combines with
 * every effect instead of being one: the effect draws as usual, then this wrapper copies the frame and redraws it.
 *
 * It has its own subject mask, made from the same photo the effect uses, so the effects themselves need no changes.
 * When the switch is off it only forwards calls and costs nothing.
 *
 * @param previewSource the in-app preview's image; null for the live wallpaper, which reads the active wallpaper.
 * @param state what to do right now; read on every frame.
 * @param requestFrame asks the surface for another frame, used while the layers are moving.
 */
internal class LayersPostRenderer(
    private val context: Context,
    private val inner: GLSurfaceView.Renderer,
    private val previewSource: (() -> Bitmap?)? = null,
    private val state: () -> LayersState,
    private val requestFrame: () -> Unit
) : GLSurfaceView.Renderer, WallpaperScrollRenderer, Closeable {

    private val mask = GlesSubjectMask(context, "Layers") { requestFrame() }
    private val motion = ParallaxMotion(context) { requestFrame() }
    private val offset = FloatArray(2)

    private var compositeProgram = 0
    private var fillProgram = 0
    private var vertexArray = 0
    private var frameTexture = 0
    private var fillA = 0
    private var fillB = 0
    private var framebuffer = 0
    private var frameW = 0
    private var frameH = 0
    private var fillW = 0
    private var fillH = 0
    private var width = 0
    private var height = 0
    private var failed = false

    @Volatile private var visible = previewSource != null
    @Volatile private var scrollOffsetX = 0.5f
    private var windowX = 1f
    private var maskKey: Any? = null
    private var maskCheckedAt = 0L
    private var frameStart = 0L
    private var sensorOn = false
    private var maskWanted = false

    override fun setWallpaperOffset(xOffset: Float) {
        scrollOffsetX = xOffset.coerceIn(0f, 1f)
        (inner as? WallpaperScrollRenderer)?.setWallpaperOffset(xOffset)
    }

    /** Called with the surface's visibility, so the tilt sensor only runs while the wallpaper can be seen. */
    fun setVisible(value: Boolean) {
        visible = value
        if (!value) stopSensor() else requestFrame()
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        // A new context: every GL object made in the old one is gone with it.
        compositeProgram = 0; fillProgram = 0; vertexArray = 0
        frameTexture = 0; fillA = 0; fillB = 0; framebuffer = 0
        frameW = 0; frameH = 0; fillW = 0; fillH = 0
        failed = false
        maskKey = null
        mask.resetForNewContext()
        inner.onSurfaceCreated(gl, config)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        this.width = width
        this.height = height
        maskKey = null
        inner.onSurfaceChanged(gl, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        frameStart = System.nanoTime()
        inner.onDrawFrame(gl)
        val current = state()
        if (!current.enabled || failed || width <= 0 || height <= 0) {
            if (!current.enabled) idle()
            return
        }
        runCatching { drawLayers(current.settings) }.onFailure {
            failed = true
            stopSensor()
            Log.w(TAG, "Layers unavailable; drawing the effect without them", it)
        }
    }

    /** Switched off: stop the sensor and let the segmentation resources go. */
    private fun idle() {
        stopSensor()
        if (maskWanted) {
            maskWanted = false
            mask.configure(false)
        }
    }

    private fun drawLayers(settings: ParallaxSettings) {
        if (compositeProgram == 0) buildResources()
        maskWanted = true
        if (mask.configure(true)) maskKey = null
        refreshMask()
        mask.applyPending()
        syncSensor(settings)

        // The finished frame, copied out of the window surface.
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
        ensureTexture(frameTexture, width, height, GLES30.GL_RGB, frameW != width || frameH != height)
        frameW = width; frameH = height
        GLES30.glCopyTexSubImage2D(GLES30.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height)

        GLES30.glDisable(GLES30.GL_BLEND)
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        GLES30.glDisable(GLES30.GL_SCISSOR_TEST)
        // Our own empty vertex array: the effect may have left client-side attribute arrays enabled.
        GLES30.glBindVertexArray(vertexArray)

        val maskReady = mask.ready
        if (maskReady) fillPass()

        motion.sample(frameStart, settings.mode, settings.smoothing, settings.invert, offset)
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
        GLES30.glViewport(0, 0, width, height)
        GLES30.glUseProgram(compositeProgram)
        bind(GLES30.GL_TEXTURE0, frameTexture)
        bind(GLES30.GL_TEXTURE1, if (maskReady) fillB else frameTexture)
        GLES30.glUniform1i(loc(compositeProgram, "uFrame"), 0)
        GLES30.glUniform1i(loc(compositeProgram, "uFill"), 1)
        mask.bind(compositeProgram, 2, "uMask")
        GLES30.glUniform2f(loc(compositeProgram, "uOffset"), offset[0], offset[1])
        GLES30.glUniform1f(loc(compositeProgram, "uMax"), settings.maxShift)
        GLES30.glUniform1f(loc(compositeProgram, "uShade"), settings.depthShade)
        GLES30.glUniform1f(loc(compositeProgram, "uMaskReady"), if (maskReady) 1f else 0f)
        GLES30.glUniform1f(loc(compositeProgram, "uWindowX"), windowX)
        GLES30.glUniform1f(loc(compositeProgram, "uOffsetX"), scrollOffsetX)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)
        GLES30.glBindVertexArray(0)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)

        pumpFrames(settings)
    }

    /** The background behind the subject: the surroundings' colour, blurred only from pixels that are not subject. */
    private fun fillPass() {
        val w = (width / 4).coerceAtLeast(1)
        val h = (height / 4).coerceAtLeast(1)
        val resized = fillW != w || fillH != h
        ensureTexture(fillA, w, h, GLES30.GL_RGBA, resized)
        ensureTexture(fillB, w, h, GLES30.GL_RGBA, resized)
        fillW = w; fillH = h
        val stepX = REACH / 7f
        val stepY = stepX * width / height
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, framebuffer)
        GLES30.glViewport(0, 0, w, h)
        GLES30.glUseProgram(fillProgram)
        GLES30.glUniform1i(loc(fillProgram, "uSrc"), 0)
        mask.bind(fillProgram, 2, "uMask")
        GLES30.glUniform1f(loc(fillProgram, "uMaskReady"), 1f)
        GLES30.glUniform1f(loc(fillProgram, "uWindowX"), windowX)
        GLES30.glUniform1f(loc(fillProgram, "uOffsetX"), scrollOffsetX)

        GLES30.glFramebufferTexture2D(GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_TEXTURE_2D, fillA, 0)
        bind(GLES30.GL_TEXTURE0, frameTexture)
        GLES30.glUniform2f(loc(fillProgram, "uStep"), stepX, 0f)
        GLES30.glUniform1f(loc(fillProgram, "uPass"), 0f)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)

        GLES30.glFramebufferTexture2D(GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_TEXTURE_2D, fillB, 0)
        bind(GLES30.GL_TEXTURE0, fillA)
        GLES30.glUniform2f(loc(fillProgram, "uStep"), 0f, stepY)
        GLES30.glUniform1f(loc(fillProgram, "uPass"), 1f)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
    }

    /** Asks for the mask of the photo on screen again whenever the photo (or the surface) changed. */
    private fun refreshMask() {
        val now = System.nanoTime()
        val live = previewSource == null
        // Cheap file stamps, so look at most once a second; a preview only reloads when the surface changed.
        if (maskKey != null && (!live || now - maskCheckedAt < KEY_CHECK_NANOS)) return
        maskCheckedAt = now
        val key: Any = if (live) WallpaperFitHelper.renderKey(context, width, height) else Pair(width, height)
        if (key == maskKey) return
        maskKey = key
        val image = if (live) {
            WallpaperFitHelper.buildForAnalysis(context, width, height)
        } else {
            WallpaperFitHelper.loadForRender(context, width, height, previewSource)
        }
        windowX = image.windowX
        // The coordinator copies what it needs before returning, as the effects' own renderers rely on.
        mask.onImageLoaded(image.bitmap)
        image.bitmap.recycle()
    }

    private fun syncSensor(settings: ParallaxSettings) {
        val wanted = visible && settings.mode != ParallaxMode.DRIFT
        if (wanted && !sensorOn) {
            motion.reset()
            motion.start()
            sensorOn = true
        } else if (!wanted) {
            stopSensor()
        }
    }

    private fun stopSensor() {
        if (!sensorOn) return
        sensorOn = false
        motion.stop()
    }

    /** Frames keep coming only while something moves, and never faster than the chosen cap. */
    private fun pumpFrames(settings: ParallaxSettings) {
        if (!visible) return
        val moving = settings.mode != ParallaxMode.TILT || motion.settling()
        if (!moving) return
        val spare = settings.frameIntervalNanos - (System.nanoTime() - frameStart)
        if (spare > 1_000_000L) {
            try { Thread.sleep(spare / 1_000_000L) } catch (_: InterruptedException) { Thread.currentThread().interrupt() }
        }
        requestFrame()
    }

    private fun buildResources() {
        vertexArray = IntArray(1).also { GLES30.glGenVertexArrays(1, it, 0) }[0]
        framebuffer = IntArray(1).also { GLES30.glGenFramebuffers(1, it, 0) }[0]
        frameTexture = newTexture()
        fillA = newTexture()
        fillB = newTexture()
        compositeProgram = program("shaders/layers/composite.frag")
        fillProgram = program("shaders/layers/fill.frag")
    }

    private fun newTexture(): Int {
        val id = IntArray(1).also { GLES30.glGenTextures(1, it, 0) }[0]
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, id)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)
        return id
    }

    /** Binds [texture] and, when [reallocate], gives it new storage of the given size. */
    private fun ensureTexture(texture: Int, w: Int, h: Int, format: Int, reallocate: Boolean) {
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texture)
        if (reallocate) {
            GLES30.glTexImage2D(GLES30.GL_TEXTURE_2D, 0, format, w, h, 0, format, GLES30.GL_UNSIGNED_BYTE, null)
        }
    }

    private fun bind(unit: Int, texture: Int) {
        GLES30.glActiveTexture(unit)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texture)
    }

    private fun loc(program: Int, name: String) = GLES30.glGetUniformLocation(program, name)

    private fun program(fragmentAsset: String): Int {
        val vertex = compile(GLES30.GL_VERTEX_SHADER, "shaders/layers/layers.vert")
        val fragment = compile(GLES30.GL_FRAGMENT_SHADER, fragmentAsset)
        val id = GLES30.glCreateProgram()
        GLES30.glAttachShader(id, vertex)
        GLES30.glAttachShader(id, fragment)
        GLES30.glLinkProgram(id)
        GLES30.glDeleteShader(vertex)
        GLES30.glDeleteShader(fragment)
        val status = IntArray(1)
        GLES30.glGetProgramiv(id, GLES30.GL_LINK_STATUS, status, 0)
        check(status[0] == GLES30.GL_TRUE) { "$fragmentAsset: ${GLES30.glGetProgramInfoLog(id)}" }
        return id
    }

    private fun compile(type: Int, asset: String): Int {
        val source = context.assets.open(asset).bufferedReader().use { it.readText() }
        val id = GLES30.glCreateShader(type)
        GLES30.glShaderSource(id, source)
        GLES30.glCompileShader(id)
        val status = IntArray(1)
        GLES30.glGetShaderiv(id, GLES30.GL_COMPILE_STATUS, status, 0)
        check(status[0] == GLES30.GL_TRUE) { "$asset: ${GLES30.glGetShaderInfoLog(id)}" }
        return id
    }

    override fun close() {
        stopSensor()
        mask.close()
    }

    private companion object {
        const val TAG = "LayersPostRenderer"
        /** How far the background colour is gathered from around the subject, as a fraction of the screen. */
        const val REACH = 0.06f
        const val KEY_CHECK_NANOS = 1_000_000_000L
    }
}
