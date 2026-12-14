package com.aethra.launcher

import android.content.Intent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.result.contract.ActivityResultContracts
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
    private var requestDiy by mutableStateOf(false)
    private var homePress by mutableIntStateOf(0)
    private var apps by mutableStateOf<List<LaunchableApp>>(emptyList())
    private var loadedLayout by mutableStateOf(false)
    private var iconTint by mutableIntStateOf(LauncherPreferences.ORIGINAL_COLORS)
    private var themeMode by mutableStateOf(AethraThemeMode.DARK)
    private var adaptiveAccent by mutableStateOf(true)
    private var accentSeed by mutableStateOf<Color?>(null)
    private var homeState by mutableStateOf(LauncherHomeState())
    private lateinit var widgetHost: LauncherWidgetHost
    private var pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    private val photoPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) lifecycleScope.launch {
            val id = withContext(Dispatchers.IO) { runCatching { importPhoto(uri) }.getOrNull() }
            if (id == null) {
                Toast.makeText(this@AethraLauncherActivity, R.string.home_photo_error, Toast.LENGTH_SHORT).show()
            } else {
                val page = homeState.mainPage
                val count = homeState.photos.count { it.page == page }
                val photo = HomePhoto(
                    id, page,
                    x = if (count % 2 == 0) .12f else .88f,
                    y = .58f + (count / 2 % 3) * .18f,
                )
                homeState = homeState.copy(photos = homeState.photos + photo)
                LauncherLayoutStore.save(this@AethraLauncherActivity, homeState)
            }
        }
    }

    private val widgetPicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val widgetId = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId) ?: pendingWidgetId
        if (result.resultCode != RESULT_OK || widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            discardWidget(widgetId)
            return@registerForActivityResult
        }
        pendingWidgetId = widgetId
        val provider = widgetHost.manager.getAppWidgetInfo(widgetId)
        if (provider == null) discardWidget(widgetId) else bindWidget(widgetId, provider)
    }

    private val widgetBinding = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val id = pendingWidgetId
        val provider = widgetHost.manager.getAppWidgetInfo(id)
        if (result.resultCode == RESULT_OK && provider != null) configureWidget(id, provider) else discardWidget(id)
    }

    private val widgetConfiguration = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val id = pendingWidgetId
        if (result.resultCode == RESULT_OK) {
            homeState = addWidgetToCurrentPage(homeState, id)
            LauncherLayoutStore.save(this, homeState)
            pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        } else discardWidget(id)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestDiy = savedInstanceState == null && intent.action == ACTION_DIY
        homeState = LauncherLayoutStore.restore(this) ?: LauncherHomeState()
        widgetHost = LauncherWidgetHost(this)
        pendingWidgetId = savedInstanceState?.getInt(STATE_PENDING_WIDGET, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID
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
                if (loadedLayout) AethraLauncherScreen(
                    homePress = homePress,
                    requestDiy = requestDiy,
                    apps = apps,
                    iconTint = iconTint,
                    homeState = homeState,
                    onOpenApp = ::openApp,
                    onHomeStateChange = { state -> homeState = state; LauncherLayoutStore.save(this@AethraLauncherActivity, state) },
                    onAddPhoto = { photoPicker.launch("image/*") },
                    onAddWidget = ::pickWidget,
                    onRemoveWidget = ::removeWidget,
                    widgetHost = widgetHost,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == ACTION_DIY || intent.hasCategory(Intent.CATEGORY_HOME)) {
            requestDiy = intent.action == ACTION_DIY
            homePress++
        }
    }

    override fun onResume() {
        super.onResume()
        themeMode = AethraPrefs.themeMode(this)
        adaptiveAccent = AethraPrefs.adaptiveAccent(this)
        accentSeed = AethraPrefs.accentSeed(this).takeIf { it != 0 }?.let { Color(it) }
        iconTint = LauncherPreferences.iconTint(this)
        refreshApps()
    }

    override fun onStart() {
        super.onStart()
        widgetHost.startListening()
    }

    override fun onStop() {
        widgetHost.stopListening()
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(STATE_PENDING_WIDGET, pendingWidgetId)
        super.onSaveInstanceState(outState)
    }

    private fun openApp(app: LaunchableApp) {
        try {
            startActivity(
                Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setComponent(app.component)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED),
            )
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.aethra_launcher_app_unavailable, app.label), Toast.LENGTH_SHORT).show()
            refreshApps()
        }
    }

    private fun refreshApps() {
        lifecycleScope.launch {
            val loaded = withContext(Dispatchers.IO) { LaunchableApps.load(applicationContext) }
            LauncherPreferences.initializeFavorites(this@AethraLauncherActivity, loaded)
            homeState = LauncherLayoutStore.load(this@AethraLauncherActivity, loaded)
            apps = loaded
            loadedLayout = true
        }
    }

    private fun pickWidget() {
        pendingWidgetId = widgetHost.allocateAppWidgetId()
        widgetPicker.launch(Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId))
    }

    private fun bindWidget(id: Int, provider: AppWidgetProviderInfo) {
        val allowed = runCatching { widgetHost.manager.bindAppWidgetIdIfAllowed(id, provider.provider) }.getOrDefault(false)
        if (allowed) configureWidget(id, provider)
        else widgetBinding.launch(
            Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider.provider),
        )
    }

    private fun configureWidget(id: Int, provider: AppWidgetProviderInfo) {
        val configure = provider.configure
        if (configure == null) {
            homeState = addWidgetToCurrentPage(homeState, id)
            LauncherLayoutStore.save(this, homeState)
            pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        } else widgetConfiguration.launch(
            Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                .setComponent(configure)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id),
        )
    }

    private fun discardWidget(id: Int) {
        if (id != AppWidgetManager.INVALID_APPWIDGET_ID) runCatching { widgetHost.deleteAppWidgetId(id) }
        pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        Toast.makeText(this, R.string.aethra_launcher_widget_cancelled, Toast.LENGTH_SHORT).show()
    }

    private fun removeWidget(id: Int) {
        runCatching { widgetHost.deleteAppWidgetId(id) }
        homeState = homeState.copy(
            widgetsByPage = homeState.widgetsByPage.map { it - id },
            widgetColumns = homeState.widgetColumns - id,
            widgetHeights = homeState.widgetHeights - id,
        )
        LauncherLayoutStore.save(this, homeState)
    }

    private fun addWidgetToCurrentPage(state: LauncherHomeState, id: Int): LauncherHomeState {
        val pageIndex = state.mainPage.coerceIn(0, state.pages.lastIndex)
        val widgets = state.widgetsByPage.toMutableList()
        while (widgets.size < state.pages.size) widgets.add(emptyList())
        widgets[pageIndex] = (widgets[pageIndex] + id).distinct()
        return state.copy(widgetsByPage = widgets)
    }

    companion object {
        internal const val ACTION_DIY = "com.aethra.launcher.EDIT_DIY"
        private const val STATE_PENDING_WIDGET = "aethra.pending_widget"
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
