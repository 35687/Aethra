package com.aethra.launcher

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
}
