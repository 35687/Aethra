package com.aethra.launcher

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aethra.design.Aethra
import com.aethra.design.AethraIcon
import com.aethra.design.AethraIcons
import com.aethra.design.AethraText
import com.app.nosatmosphereeffect.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date

/** One UI-style home: wallpaper, a compact clock widget, pinned apps, a translucent dock and swipe-up app drawer. */
@OptIn(ExperimentalAnimationApi::class)
@Composable
internal fun AethraLauncherScreen(
    apps: List<LaunchableApp>,
    favorites: Set<String>,
    iconTint: Int,
    onOpenApp: (LaunchableApp) -> Unit,
    onToggleFavorite: (LaunchableApp) -> Unit,
) {
    val context = LocalContext.current
    val swipeThreshold = with(LocalDensity.current) { 72.dp.toPx() }
    var drawerOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var now by remember { mutableStateOf(Date()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(30_000)
        }
    }
    BackHandler(enabled = drawerOpen) {
        drawerOpen = false
        query = ""
    }

    val favoriteOrder = remember(favorites) { LauncherPreferences.favoriteOrder(context) }
    val pinnedApps = remember(apps, favorites, favoriteOrder) {
        val order = favoriteOrder.withIndex().associate { it.value to it.index }
        apps.filter { it.packageName in favorites }
            .distinctBy(LaunchableApp::packageName)
            .sortedBy { order[it.packageName] ?: Int.MAX_VALUE }
    }
    val dockApps = pinnedApps.take(DOCK_SLOTS)
    val homeApps = pinnedApps.drop(DOCK_SLOTS)
    val visibleApps = remember(apps, query) {
        val term = query.trim().lowercase()
        if (term.isEmpty()) apps else apps.filter { it.label.lowercase().contains(term) }
    }

    Box(
        Modifier.fillMaxSize()
            .pointerInput(drawerOpen, swipeThreshold) {
                var drag = 0f
                detectVerticalDragGestures(
                    onVerticalDrag = { _, amount -> drag += amount },
                    onDragEnd = {
                        if (!drawerOpen && drag < -swipeThreshold) drawerOpen = true
                        if (drawerOpen && drag > swipeThreshold) {
                            drawerOpen = false
                            query = ""
                        }
                        drag = 0f
                    },
                    onDragCancel = { drag = 0f },
                )
            },
    ) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.15f),
                    0.46f to Color.Transparent,
                    1f to Color.Black.copy(alpha = 0.26f),
                ),
            ),
        )

        AnimatedContent(
            targetState = drawerOpen,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                if (targetState) {
                    (fadeIn() + slideInVertically { it / 7 }) togetherWith
                        (fadeOut() + slideOutVertically { -it / 12 })
                } else {
                    (fadeIn() + slideInVertically { -it / 12 }) togetherWith
                        (fadeOut() + slideOutVertically { it / 7 })
                }
            },
            label = "launcher_surface",
        ) { showingDrawer ->
            if (showingDrawer) {
                AppDrawer(
                    apps = visibleApps,
                    query = query,
                    iconTint = iconTint,
                    favorites = favorites,
                    onQueryChange = { query = it },
                    onOpenApp = { app ->
                        drawerOpen = false
                        query = ""
                        onOpenApp(app)
                    },
                    onToggleFavorite = onToggleFavorite,
                )
            } else {
                HomeSurface(
                    apps = homeApps,
                    dockApps = dockApps,
                    now = now,
                    iconTint = iconTint,
                    onOpenApp = onOpenApp,
                    onToggleFavorite = onToggleFavorite,
                )
            }
        }
    }
}

@Composable
private fun HomeSurface(
    apps: List<LaunchableApp>,
    dockApps: List<LaunchableApp>,
    now: Date,
    iconTint: Int,
    onOpenApp: (LaunchableApp) -> Unit,
    onToggleFavorite: (LaunchableApp) -> Unit,
) {
    val context = LocalContext.current
    val colors = Aethra.colors
    Column(
        Modifier.fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(Modifier.padding(start = 5.dp, top = 5.dp)) {
            AethraText(
                DateFormat.getTimeFormat(context).format(now),
                style = Aethra.type.display.copy(fontSize = 42.sp, lineHeight = 48.sp),
                color = Color.White,
            )
            AethraText(
                DateFormat.getLongDateFormat(context).format(now),
                style = Aethra.type.bodyStrong,
                color = Color.White.copy(alpha = 0.9f),
            )
        }

        if (apps.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AethraText(
                        stringResource(R.string.aethra_launcher_drawer_hint),
                        Modifier.fillMaxWidth(0.8f),
                        Aethra.type.body,
                        Color.White.copy(alpha = 0.86f),
                    )
                    AethraText(
                        stringResource(R.string.aethra_launcher_swipe_up),
                        style = Aethra.type.caption,
                        color = Color.White.copy(alpha = 0.7f),
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(HOME_COLUMNS),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(top = 14.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                items(apps, key = LaunchableApp::packageName) { app ->
                    LauncherAppIcon(
                        app = app,
                        iconTint = iconTint,
                        labelColor = Color.White,
                        onOpen = { onOpenApp(app) },
                        onLongClick = { onToggleFavorite(app) },
                    )
                }
            }
        }

        HomeDock(apps = dockApps, iconTint = iconTint, onOpenApp = onOpenApp, onToggleFavorite = onToggleFavorite)
    }
}

@Composable
private fun HomeDock(
    apps: List<LaunchableApp>,
    iconTint: Int,
    onOpenApp: (LaunchableApp) -> Unit,
    onToggleFavorite: (LaunchableApp) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(26.dp))
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        apps.take(DOCK_SLOTS).forEach { app ->
            LauncherDockIcon(app, iconTint, onOpen = { onOpenApp(app) }, onLongClick = { onToggleFavorite(app) })
        }
        if (apps.isEmpty()) {
            AethraText(
                stringResource(R.string.aethra_launcher_dock_hint),
                style = Aethra.type.caption,
                color = Color.White.copy(alpha = 0.9f),
            )
        }
    }
}

@Composable
private fun AppDrawer(
    apps: List<LaunchableApp>,
    query: String,
    iconTint: Int,
    favorites: Set<String>,
    onQueryChange: (String) -> Unit,
    onOpenApp: (LaunchableApp) -> Unit,
    onToggleFavorite: (LaunchableApp) -> Unit,
) {
    val colors = Aethra.colors
    Column(
        Modifier.fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, top = 7.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            AethraText(stringResource(R.string.aethra_launcher_all_apps), style = Aethra.type.title, color = Color.White, modifier = Modifier.weight(1f))
            AethraText("${apps.size}", style = Aethra.type.caption, color = Color.White.copy(alpha = 0.75f))
        }
        if (apps.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                AethraText(
                    stringResource(if (query.isBlank()) R.string.aethra_launcher_no_apps else R.string.aethra_launcher_no_matches),
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(DRAWER_COLUMNS),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(17.dp),
            ) {
                items(apps, key = LaunchableApp::packageName) { app ->
                    LauncherAppIcon(
                        app = app,
                        iconTint = iconTint,
                        labelColor = Color.White,
                        onOpen = { onOpenApp(app) },
                        onLongClick = { onToggleFavorite(app) },
                        isPinned = app.packageName in favorites,
                    )
                }
            }
        }
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White.copy(alpha = 0.88f))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AethraIcon(AethraIcons.Search, colors.textSecondary, size = 20.dp)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) AethraText(stringResource(R.string.aethra_launcher_search), style = Aethra.type.body, color = colors.textTertiary)
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = Aethra.type.body.copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(colors.accent),
                )
            }
            if (query.isNotEmpty()) AethraText("×", Modifier.clickable { onQueryChange("") }, style = Aethra.type.title, color = colors.textSecondary)
        }
    }
}

@Composable
private fun LauncherDockIcon(app: LaunchableApp, iconTint: Int, onOpen: () -> Unit, onLongClick: () -> Unit) {
    Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
        LauncherAppIcon(app, iconTint, labelColor = Color.Transparent, onOpen = onOpen, onLongClick = onLongClick, showLabel = false)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LauncherAppIcon(
    app: LaunchableApp,
    iconTint: Int,
    labelColor: Color,
    onOpen: () -> Unit,
    onLongClick: () -> Unit,
    isPinned: Boolean = false,
    showLabel: Boolean = true,
) {
    val context = LocalContext.current
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, app.component) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.packageManager.getActivityIcon(app.component).mutate().toLauncherBitmap().asImageBitmap()
            }.getOrNull()
        }
    }
    val iconBitmap = bitmap
    Column(
        Modifier.fillMaxWidth()
            .combinedClickable(role = Role.Button, onClick = onOpen, onLongClick = onLongClick)
            .semantics { contentDescription = app.label }
            .padding(horizontal = 1.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)),
                    colorFilter = LauncherPreferences.color(iconTint)?.let(ColorFilter::tint),
                )
            } else {
                AethraIcon(AethraIcons.Modules, Color.White, size = 28.dp)
            }
        }
        if (showLabel) {
            AethraText(
                app.label,
                modifier = Modifier.fillMaxWidth(),
                style = Aethra.type.caption.copy(textAlign = TextAlign.Center, fontSize = 11.sp, lineHeight = 14.sp),
                color = labelColor,
                maxLines = 1,
            )
        }
        if (isPinned) {
            Box(Modifier.size(4.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.86f)))
        }
    }
}

private fun Drawable.toLauncherBitmap(): Bitmap {
    val bitmap = Bitmap.createBitmap(144, 144, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bitmap
}

private const val HOME_COLUMNS = 4
private const val DRAWER_COLUMNS = 4
private const val DOCK_SLOTS = 5
