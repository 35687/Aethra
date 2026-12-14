package com.aethra.launcher

import android.view.MotionEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.semantics.getAllSemanticsNodes
import org.robolectric.Shadows.shadowOf
import java.time.Duration
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.WindowManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class HomeAndroidTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test fun homeIsOptionalAndRequestsTheSystemWallpaper() {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(context.packageName)
        val info = context.packageManager.resolveActivity(home, 0)!!.activityInfo
        assertEquals(AethraLauncherActivity::class.java.name, info.name)
        assertNotEquals(context.packageName, info.taskAffinity)
        val controller = Robolectric.buildActivity(AethraLauncherActivity::class.java).create()
        try {
            val flags = controller.get().window.attributes.flags
            assertTrue(flags and WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER != 0)
        } finally {
            controller.destroy()
        }
    }

    @Test fun existingFavoritesAreMigratedOnlyOnce() {
        val apps = (1..6).map { LaunchableApp(ComponentName("sample$it", "Main"), "App $it") }
        val keys = apps.map { it.component.flattenToString() }
        context.getSharedPreferences("aethra_launcher", Context.MODE_PRIVATE).edit()
            .putString("favorite_order", apps.joinToString("\n") { it.packageName })
            .putString("home_layout_v1", org.json.JSONObject(LauncherLayoutStore.encode(
                LauncherHomeState(pages = listOf(keys)),
            )).apply { remove("dock"); put("version", 1) }.toString())
            .apply()
        val migrated = LauncherLayoutStore.load(context, apps)
        assertEquals(keys.take(5), migrated.dock)
        assertEquals(keys.takeLast(1), migrated.pages.single())
        val hidden = migrated.toggleDock(keys[1]).copy(showDock = false)
        LauncherLayoutStore.save(context, hidden)
        assertEquals(hidden, LauncherLayoutStore.load(context, apps.reversed()))
    }

    @Test fun dragTwiceOnDiyCanvasCommitsBothGestures() {
        val host = Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup()
        try {
            val activity = host.get()
            val view = ComposeView(activity)
            val photo = HomePhoto(java.util.UUID.randomUUID().toString(), 0)
            var saved by androidx.compose.runtime.mutableStateOf(LauncherHomeState(photos = listOf(photo)))
            activity.setContentView(view, android.view.ViewGroup.LayoutParams(400, 720))
            view.setContent {
                DiyCanvas(saved, 0, true, emptyList(), emptyList(), 0, {}, {}, {}, {}, {}, { saved = it })
            }
            fun settle() {
                shadowOf(android.os.Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            }
            settle()
            // The first layout must already use the measured page width and height.
            val root = view.getChildAt(0) as RootForTest
            val image = saved.canvasItems(0).single()
            assertTrue(root.semanticsOwner.getAllSemanticsNodes(mergingEnabled = false).any {
                val bounds = it.boundsInRoot
                bounds.width > 0 && bounds.width < view.width &&
                    bounds.contains(androidx.compose.ui.geometry.Offset(image.x * view.width, image.y * view.height))
            })
            fun drag(dx: Float) {
                val item = saved.canvasItems(0).single()
                val x = item.x * view.width
                val y = item.y * view.height
                val t = android.os.SystemClock.uptimeMillis()
                fun send(type: Int, delta: Float, elapsed: Long) {
                    val e = MotionEvent.obtain(t, t + elapsed, type, x + delta, y, 0)
                    view.dispatchTouchEvent(e)
                    e.recycle()
                }
                send(MotionEvent.ACTION_DOWN, 0f, 0)
                send(MotionEvent.ACTION_MOVE, dx, 16)
                send(MotionEvent.ACTION_UP, dx, 32)
                settle()
                assertEquals(x + dx, saved.canvasItems(0).single().x * view.width, 1f)
            }
            drag(90f)
            drag(75f)
        } finally {
            host.pause().stop().destroy()
        }
    }
}
