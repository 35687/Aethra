package com.aethra.launcher

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import com.aethra.design.Aethra
import com.aethra.design.AethraPrefs
import com.aethra.design.AethraTheme
import com.aethra.design.AethraThemeMode
import com.aethra.shell.AethraActivity
import com.aethra.shell.AethraSection
import com.aethra.shell.IslandPage
import com.app.nosatmosphereeffect.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Optional Android Home screen. The existing Aethra app icon and five-section shell remain unchanged. */
class AethraLauncherActivity : AppCompatActivity() {
    private var apps by mutableStateOf<List<LaunchableApp>>(emptyList())
    private var favorites by mutableStateOf<Set<String>>(emptySet())
    private var iconTint by mutableIntStateOf(LauncherPreferences.ORIGINAL_COLORS)
    private var themeMode by mutableStateOf(AethraThemeMode.DARK)
    private var adaptiveAccent by mutableStateOf(true)
    private var accentSeed by mutableStateOf<Color?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        themeMode = AethraPrefs.themeMode(this)
        setContent {
            AethraTheme(themeMode, accentSeed.takeIf { adaptiveAccent }) {
                val colors = Aethra.colors
                LaunchedEffect(colors.isLight) {
                    val bars = if (colors.isLight) {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    }
                    enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
                }
                AethraLauncherScreen(
                    apps = apps,
                    favorites = favorites,
                    iconTint = iconTint,
                    onOpenApp = ::openApp,
                    onToggleFavorite = ::toggleFavorite,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        themeMode = AethraPrefs.themeMode(this)
        adaptiveAccent = AethraPrefs.adaptiveAccent(this)
        accentSeed = AethraPrefs.accentSeed(this).takeIf { it != 0 }?.let { Color(it) }
        iconTint = LauncherPreferences.iconTint(this)
        favorites = LauncherPreferences.favoritePackages(this)
        refreshApps()
    }

    private fun openApp(app: LaunchableApp) {
        try {
            startActivity(
                Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setComponent(app.component)
                    .addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED),
            )
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.aethra_launcher_app_unavailable, app.label), Toast.LENGTH_SHORT).show()
            refreshApps()
        }
    }

    private fun refreshApps() {
        lifecycleScope.launch {
            val loaded = withContext(Dispatchers.IO) { LaunchableApps.load(applicationContext) }
            favorites = LauncherPreferences.initializeFavorites(this@AethraLauncherActivity, loaded)
            apps = loaded
        }
    }

    private fun toggleFavorite(app: LaunchableApp) {
        val adding = app.packageName !in favorites
        favorites = LauncherPreferences.setFavorite(this, app.packageName, adding)
        Toast.makeText(this, getString(if (adding) R.string.aethra_launcher_added_to_home else R.string.aethra_launcher_removed_from_home), Toast.LENGTH_SHORT).show()
    }

    private fun openSection(section: AethraSection, page: IslandPage = IslandPage.OVERVIEW) {
        startActivity(
            Intent(this, AethraActivity::class.java)
                .putExtra(AethraSection.EXTRA_SECTION, section.id)
                .putExtra(AethraActivity.EXTRA_ISLAND_PAGE, page.id)
                .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
    }
}
