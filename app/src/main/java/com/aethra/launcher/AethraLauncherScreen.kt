package com.aethra.launcher

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Optional Home surface modeled on the familiar Galaxy home-screen layout. */
@OptIn(ExperimentalAnimationApi::class)
@Composable
internal fun AethraLauncherScreen(
    apps: List<LaunchableApp>,
    favorites: Set<String>,
    iconTint: Int,
    homeState: LauncherHomeState,
    onOpenApp: (LaunchableApp) -> Unit,
    onToggleFavorite: (LaunchableApp) -> Unit,
    onHomeStateChange: (LauncherHomeState) -> Unit,
    onAddWidget: () -> Unit,
    onRemoveWidget: (Int) -> Unit,
    widgetHost: LauncherWidgetHost,
) {
    val context = LocalContext.current
    val swipeThreshold = with(LocalDensity.current) { 56.dp.toPx() }
    var drawerOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var createFolderOpen by remember { mutableStateOf(false) }
    var openFolderId by remember { mutableStateOf<String?>(null) }
    var selectedTile by remember { mutableStateOf<String?>(null) }
    val pageState = rememberPagerState(initialPage = homeState.mainPage.coerceIn(0, homeState.pages.lastIndex)) { homeState.pages.size }

    BackHandler(enabled = drawerOpen) {
        drawerOpen = false
        query = ""
    }
    LaunchedEffect(pageState) {
        snapshotFlow { pageState.currentPage }.collect { page ->
            if (page != homeState.mainPage) onHomeStateChange(homeState.copy(mainPage = page))
        }
    }
    LaunchedEffect(homeState.mainPage, homeState.pages.size) {
        pageState.animateScrollToPage(homeState.mainPage.coerceIn(0, homeState.pages.lastIndex))
    }

    val favoriteOrder = remember(favorites) { LauncherPreferences.favoriteOrder(context) }
    val pinnedApps = remember(apps, favorites, favoriteOrder) {
        val order = favoriteOrder.withIndex().associate { it.value to it.index }
        apps.filter { it.packageName in favorites }
            .distinctBy(LaunchableApp::packageName)
            .sortedBy { order[it.packageName] ?: Int.MAX_VALUE }
    }
    val dockApps = pinnedApps.take(DOCK_SLOTS)
    val visibleApps = remember(apps, query) {
        val term = query.trim().lowercase()
        if (term.isEmpty()) apps else apps.filter { it.label.lowercase().contains(term) }
    }

    Box(Modifier.fillMaxSize()) {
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
                    gridColumns = homeState.drawerColumns,
                    iconSizeDp = homeState.iconSizeDp,
                    onQueryChange = { query = it },
                    onOpenApp = { app ->
                        drawerOpen = false
                        query = ""
                        onOpenApp(app)
                    },
                    onToggleFavorite = onToggleFavorite,
                )
            } else {
                HorizontalPager(state = pageState, modifier = Modifier.fillMaxSize()) { page ->
                    val tileBounds = remember(page) { mutableStateMapOf<String, Rect>() }
                    val pagePackages = homeState.pages.getOrNull(page).orEmpty()
                    val dockComponents = dockApps.map { it.component.flattenToString() }.toSet()
                    val homeTiles = pagePackages.filterNot { it in dockComponents }.mapNotNull { component ->
                        if (component.startsWith("folder:")) {
                            homeState.folders[component.removePrefix("folder:")]?.let { HomeTile.Folder(it) }
                        } else apps.firstOrNull { it.component.flattenToString() == component && it.packageName in favorites }?.let(HomeTile::App)
                    }
                    HomeSurface(
                        tiles = homeTiles,
                        allApps = apps,
                        dockApps = dockApps,
                        iconTint = iconTint,
                        iconSizeDp = homeState.iconSizeDp,
                        homeState = homeState,
                        editing = editing,
                        onHomeStateChange = onHomeStateChange,
                        widgetHost = widgetHost,
                        widgetIds = homeState.widgetsByPage.getOrElse(page) { emptyList() },
                        onOpenApp = onOpenApp,
                        onToggleFavorite = onToggleFavorite,
                        onEditToggle = { editing = !editing },
                        onAddPage = {
                            val pages = homeState.pages + listOf(emptyList())
                            onHomeStateChange(homeState.copy(pages = pages, widgetsByPage = homeState.widgetsByPage + listOf(emptyList()), mainPage = pages.lastIndex))
                            editing = false
                        },
                        onAddWidget = onAddWidget,
                        onRemoveWidget = onRemoveWidget,
                        onOpenSettings = { settingsOpen = true },
                        onOpenFolder = { openFolderId = it },
                        onCreateFolder = { createFolderOpen = true },
                        selectedTile = selectedTile,
                        onSelectTile = { selectedTile = it },
                        tileBounds = tileBounds,
                        onReorderTiles = { source, target ->
                            val sourcePage = homeState.pages.indexOfFirst { source in it }
                            val targetPage = homeState.pages.indexOfFirst { target in it }
                            if (sourcePage >= 0 && targetPage >= 0) {
                                val pages = homeState.pages.map { it.toMutableList() }.toMutableList()
                                val sourceIndex = pages[sourcePage].indexOf(source)
                                val targetIndex = pages[targetPage].indexOf(target)
                                if (sourceIndex >= 0 && targetIndex >= 0) {
                                    if (sourcePage == targetPage) {
                                        pages[sourcePage][sourceIndex] = target
                                        pages[targetPage][targetIndex] = source
                                    } else {
                                        pages[sourcePage].removeAt(sourceIndex)
                                        pages[targetPage].add(targetIndex, source)
                                    }
                                }
                                onHomeStateChange(homeState.copy(pages = pages, mainPage = targetPage))
                                selectedTile = source
                            }
                        },
                        onMoveTile = { delta ->
                            val selected = selectedTile ?: return@HomeSurface
                            val sourcePage = homeState.pages.indexOfFirst { selected in it }
                            if (sourcePage < 0) return@HomeSurface
                            val sourceItems = homeState.pages[sourcePage].toMutableList()
                            val sourceIndex = sourceItems.indexOf(selected)
                            val targetPage = when {
                                sourceIndex + delta in 0..sourceItems.size -> sourcePage
                                sourcePage + delta in homeState.pages.indices -> sourcePage + delta
                                else -> sourcePage
                            }
                            sourceItems.removeAt(sourceIndex)
                            val pages = homeState.pages.toMutableList()
                            pages[sourcePage] = sourceItems
                            if (targetPage == sourcePage) pages[sourcePage] = sourceItems.toMutableList().apply { add((sourceIndex + delta).coerceIn(0, size), selected) }
                            else pages[targetPage] = pages[targetPage].toMutableList().apply { add(if (delta > 0) 0 else size, selected) }
                            onHomeStateChange(homeState.copy(pages = pages, mainPage = targetPage))
                            selectedTile = selected
                        },
                        onOpenDrawer = { drawerOpen = true },
                        swipeThreshold = swipeThreshold,
                    )
                }
            }
        }
        if (settingsOpen) {
            HomeSettingsDialog(
                state = homeState,
                onDismiss = { settingsOpen = false },
                onStateChange = onHomeStateChange,
            )
        }
        if (createFolderOpen) {
            CreateFolderDialog(
                apps = apps.filter { it.packageName in favorites && it !in dockApps },
                onDismiss = { createFolderOpen = false },
                onCreate = { title, members ->
                    val id = "folder_${System.currentTimeMillis()}"
                    val folder = LauncherFolder(id, title, members.map { it.component.flattenToString() })
                    val currentPage = homeState.mainPage.coerceIn(0, homeState.pages.lastIndex)
                    val pages = homeState.pages.mapIndexed { index, page ->
                        val filtered = page - folder.components.toSet()
                        if (index == currentPage) filtered + LauncherLayoutStore.folderKey(id) else filtered
                    }
                    onHomeStateChange(homeState.copy(pages = pages, folders = homeState.folders + (id to folder)))
                    createFolderOpen = false
                },
            )
        }
        openFolderId?.let { id ->
            homeState.folders[id]?.let { folder ->
                FolderDialog(folder, apps, onDismiss = { openFolderId = null }, onOpenApp = { onOpenApp(it); openFolderId = null })
            } ?: run { openFolderId = null }
        }
    }
}

private sealed interface HomeTile {
    val key: String
    data class App(val app: LaunchableApp) : HomeTile { override val key: String = app.component.flattenToString() }
    data class Folder(val folder: LauncherFolder) : HomeTile { override val key: String = LauncherLayoutStore.folderKey(folder.id) }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeSurface(
    tiles: List<HomeTile>,
    allApps: List<LaunchableApp>,
    dockApps: List<LaunchableApp>,
    iconTint: Int,
    iconSizeDp: Int,
    homeState: LauncherHomeState,
    editing: Boolean,
    onHomeStateChange: (LauncherHomeState) -> Unit,
    widgetHost: LauncherWidgetHost,
    widgetIds: List<Int>,
    onOpenApp: (LaunchableApp) -> Unit,
    onToggleFavorite: (LaunchableApp) -> Unit,
    onEditToggle: () -> Unit,
    onAddPage: () -> Unit,
    onAddWidget: () -> Unit,
    onRemoveWidget: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFolder: (String) -> Unit,
    onCreateFolder: () -> Unit,
    onOpenDrawer: () -> Unit,
    swipeThreshold: Float,
    selectedTile: String?,
    onSelectTile: (String) -> Unit,
    tileBounds: MutableMap<String, Rect>,
    onReorderTiles: (String, String) -> Unit,
    onMoveTile: (Int) -> Unit,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val dragThreshold = with(LocalDensity.current) { 100.dp.toPx() }
    var dragCursor by remember { mutableStateOf<Offset?>(null) }
    val colors = Aethra.colors
    Column(
        Modifier.fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .pointerInput(swipeThreshold) {
                var drag = 0f
                detectVerticalDragGestures(
                    onVerticalDrag = { _, amount -> drag += amount },
                    onDragEnd = { if (drag < -swipeThreshold) onOpenDrawer(); drag = 0f },
                    onDragCancel = { drag = 0f },
                )
            }
            .combinedClickable(onClick = {}, onLongClick = onEditToggle),
    ) {
        Spacer(Modifier.height(8.dp))

        if (editing) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                AethraText(stringResource(R.string.aethra_launcher_edit_done), Modifier.clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.16f)).clickable(onClick = onEditToggle).padding(horizontal = 14.dp, vertical = 8.dp), style = Aethra.type.caption, color = Color.White)
            }
        }

        if (editing) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EditAction(stringResource(R.string.aethra_launcher_widgets), onAddWidget)
                EditAction(stringResource(R.string.aethra_launcher_add_page), onAddPage)
                EditAction(stringResource(R.string.aethra_launcher_create_folder), onCreateFolder)
                EditAction(stringResource(R.string.aethra_launcher_home_settings), onOpenSettings)
            }
            if (selectedTile != null) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EditAction(stringResource(R.string.aethra_launcher_move_left), { onMoveTile(-1) })
                    EditAction(stringResource(R.string.aethra_launcher_move_right), { onMoveTile(1) })
                }
            }
        }

        if (tiles.isEmpty() && widgetIds.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AethraText(
                        stringResource(R.string.aethra_launcher_drawer_hint),
                        Modifier.fillMaxWidth(0.8f),
                        Aethra.type.body,
                        Color.White.copy(alpha = 0.86f),
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(homeState.gridColumns),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(top = 14.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                widgetIds.forEach { id ->
                    val provider = widgetHost.manager.getAppWidgetInfo(id)
                    if (provider != null) {
                        val widgetColumns = homeState.widgetColumns[id] ?: homeState.gridColumns
                        val widgetHeight = homeState.widgetHeights[id] ?: provider.minHeight.coerceIn(120, 280)
                        item(key = "widget:$id", span = { GridItemSpan(widgetColumns.coerceIn(1, maxLineSpan)) }) {
                            Column(Modifier.fillMaxWidth()) {
                                AndroidView(
                                    factory = { viewContext -> widgetHost.createWidgetView(viewContext, id) ?: android.view.View(viewContext) },
                                    modifier = Modifier.fillMaxWidth().height(widgetHeight.dp).padding(top = 8.dp),
                                    update = { view ->
                                        if (view is android.appwidget.AppWidgetHostView) {
                                            val width = ((configuration.screenWidthDp - 38) * widgetColumns / homeState.gridColumns).coerceAtLeast(1)
                                            val size = android.util.SizeF(width.toFloat(), widgetHeight.toFloat())
                                            if (view.getTag(R.id.aethra_widget_size_cache) != size) {
                                                view.updateAppWidgetSize(Bundle(), listOf(size))
                                                view.setTag(R.id.aethra_widget_size_cache, size)
                                            }
                                        }
                                    },
                                )
                                if (editing) {
                                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (provider.resizeMode and android.appwidget.AppWidgetProviderInfo.RESIZE_HORIZONTAL != 0) {
                                            EditAction(stringResource(R.string.aethra_launcher_widget_width), {
                                                val next = if (widgetColumns >= homeState.gridColumns) (homeState.gridColumns / 2).coerceAtLeast(1) else homeState.gridColumns
                                                onHomeStateChange(homeState.copy(widgetColumns = homeState.widgetColumns + (id to next)))
                                            })
                                        }
                                        if (provider.resizeMode and android.appwidget.AppWidgetProviderInfo.RESIZE_VERTICAL != 0) EditAction(stringResource(R.string.aethra_launcher_widget_shorter), {
                                            val minHeight = provider.minHeight.coerceAtLeast(80)
                                            onHomeStateChange(homeState.copy(widgetHeights = homeState.widgetHeights + (id to (widgetHeight - 48).coerceAtLeast(minHeight))))
                                        })
                                        if (provider.resizeMode and android.appwidget.AppWidgetProviderInfo.RESIZE_VERTICAL != 0) EditAction(stringResource(R.string.aethra_launcher_widget_taller), {
                                            val maxHeight = (provider.maxResizeHeight.takeIf { it > 0 } ?: 720).coerceAtLeast(provider.minHeight)
                                            onHomeStateChange(homeState.copy(widgetHeights = homeState.widgetHeights + (id to (widgetHeight + 48).coerceAtMost(maxHeight))))
                                        })
                                        EditAction(stringResource(R.string.aethra_launcher_remove_widget), { onRemoveWidget(id) })
                                    }
                                }
                            }
                        }
                    }
                }
                items(tiles, key = { it.key }) { tile ->
                    Box(
                        Modifier.fillMaxWidth().onGloballyPositioned { tileBounds[tile.key] = it.boundsInRoot() },
                    ) {
                        when (tile) {
                            is HomeTile.App -> LauncherAppIcon(
                                app = tile.app,
                                iconTint = iconTint,
                                iconSizeDp = iconSizeDp,
                                labelColor = if (homeState.showLabels) Color.White else Color.Transparent,
                                onOpen = { if (editing) onSelectTile(tile.key) else onOpenApp(tile.app) },
                                onLongClick = { if (editing) onSelectTile(tile.key) else onToggleFavorite(tile.app) },
                                selected = selectedTile == tile.key,
                            )
                            is HomeTile.Folder -> FolderTile(tile.folder, allApps, showLabel = homeState.showLabels, selected = selectedTile == tile.key, onOpen = { if (editing) onSelectTile(tile.key) else onOpenFolder(tile.folder.id) })
                        }
                        if (editing) {
                            Box(
                                Modifier.align(Alignment.TopEnd).padding(2.dp).size(28.dp)
                                    .clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.24f))
                                    .semantics { contentDescription = context.getString(R.string.aethra_launcher_drag_to_reorder) }
                                    .pointerInput(tile.key, editing) {
                                        detectDragGestures(
                                            onDragStart = { dragCursor = tileBounds[tile.key]?.center },
                                            onDrag = { change, amount -> change.consume(); dragCursor = (dragCursor ?: Offset.Zero) + amount },
                                            onDragEnd = {
                                                val cursor = dragCursor
                                                val nearest = cursor?.let { point -> tileBounds.filterKeys { it != tile.key }.minByOrNull { (_, rect) ->
                                                    val dx = rect.center.x - point.x; val dy = rect.center.y - point.y; dx * dx + dy * dy
                                                } }
                                                if (cursor != null && nearest != null) {
                                                    val dx = nearest.value.center.x - cursor.x; val dy = nearest.value.center.y - cursor.y
                                                    if (dx * dx + dy * dy <= dragThreshold * dragThreshold) onReorderTiles(tile.key, nearest.key)
                                                }
                                                dragCursor = null
                                            },
                                            onDragCancel = { dragCursor = null },
                                        )
                                    },
                                contentAlignment = Alignment.Center,
                            ) { AethraText("⠿", style = Aethra.type.bodyStrong, color = Color.White) }
                        }
                    }
                }
            }
        }

        HomeDock(apps = dockApps, iconTint = iconTint, iconSizeDp = iconSizeDp, onOpenApp = onOpenApp, onToggleFavorite = onToggleFavorite)
        if (homeState.pages.size > 1) {
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(homeState.pages.size) { page ->
                    Box(
                        Modifier.padding(horizontal = 3.dp).size(if (page == homeState.mainPage) 6.dp else 5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = if (page == homeState.mainPage) 0.95f else 0.45f)),
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderTile(folder: LauncherFolder, apps: List<LaunchableApp>, showLabel: Boolean, selected: Boolean, onOpen: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).then(if (selected) Modifier.border(2.dp, Color.White, RoundedCornerShape(18.dp)) else Modifier).clickable(onClick = onOpen).padding(horizontal = 1.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                folder.components.take(4).chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        row.forEach { component ->
                            val app = apps.firstOrNull { it.component.flattenToString() == component }
                            if (app == null) Box(Modifier.size(12.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.55f)))
                            else MiniAppIcon(app)
                        }
                    }
                }
            }
        }
        if (showLabel) AethraText(folder.title, modifier = Modifier.fillMaxWidth(), style = Aethra.type.caption.copy(textAlign = TextAlign.Center, fontSize = 11.sp), color = Color.White, maxLines = 1)
    }
}

@Composable
private fun MiniAppIcon(app: LaunchableApp) {
    val context = LocalContext.current
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, app.component) {
        value = withContext(Dispatchers.IO) {
            runCatching { context.packageManager.getActivityIcon(app.component).mutate().toLauncherBitmap().asImageBitmap() }.getOrNull()
        }
    }
    if (bitmap != null) Image(bitmap!!, contentDescription = null, modifier = Modifier.size(12.dp).clip(RoundedCornerShape(4.dp)))
    else Box(Modifier.size(12.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.55f)))
}

@Composable
private fun CreateFolderDialog(
    apps: List<LaunchableApp>,
    onDismiss: () -> Unit,
    onCreate: (String, List<LaunchableApp>) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { AethraText(stringResource(R.string.aethra_launcher_create_folder), style = Aethra.type.title) },
        text = {
            Column {
                androidx.compose.material3.OutlinedTextField(value = title, onValueChange = { title = it }, label = { androidx.compose.material3.Text(stringResource(R.string.aethra_launcher_folder_name)) }, singleLine = true)
                androidx.compose.foundation.lazy.LazyColumn(Modifier.height(280.dp)) {
                    items(apps, key = { it.component.flattenToString() }) { app ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Checkbox(checked = app.component.flattenToString() in selected, onCheckedChange = { checked ->
                                selected = if (checked) selected + app.component.flattenToString() else selected - app.component.flattenToString()
                            })
                            AethraText(app.label, Modifier.clickable {
                                val key = app.component.flattenToString()
                                selected = if (key in selected) selected - key else selected + key
                            }, style = Aethra.type.body)
                        }
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(enabled = selected.size >= 2 && title.isNotBlank(), onClick = {
                onCreate(title.trim(), apps.filter { it.component.flattenToString() in selected })
            }) { androidx.compose.material3.Text(stringResource(R.string.aethra_launcher_create)) }
        },
        dismissButton = { androidx.compose.material3.TextButton(onClick = onDismiss) { androidx.compose.material3.Text(stringResource(R.string.aethra_launcher_cancel)) } },
    )
}

@Composable
private fun FolderDialog(folder: LauncherFolder, apps: List<LaunchableApp>, onDismiss: () -> Unit, onOpenApp: (LaunchableApp) -> Unit) {
    val folderApps = folder.components.mapNotNull { key -> apps.firstOrNull { it.component.flattenToString() == key } }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { AethraText(folder.title, style = Aethra.type.title) },
        text = {
            LazyVerticalGrid(columns = GridCells.Fixed(3), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(folderApps, key = { it.component.flattenToString() }) { app ->
                    LauncherAppIcon(app, LauncherPreferences.ORIGINAL_COLORS, labelColor = Color.White, onOpen = { onOpenApp(app) }, onLongClick = {})
                }
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = onDismiss) { androidx.compose.material3.Text(stringResource(R.string.aethra_launcher_done)) } },
    )
}

@Composable
private fun EditAction(label: String, action: () -> Unit) {
    AethraText(label, Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.16f)).clickable(onClick = action).padding(horizontal = 12.dp, vertical = 10.dp), style = Aethra.type.caption, color = Color.White)
}

@Composable
private fun HomeSettingsDialog(
    state: LauncherHomeState,
    onDismiss: () -> Unit,
    onStateChange: (LauncherHomeState) -> Unit,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { AethraText(stringResource(R.string.aethra_launcher_home_settings), style = Aethra.type.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AethraText(stringResource(R.string.aethra_launcher_home_grid), style = Aethra.type.caption, color = Aethra.colors.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GridChoice("4 × 6", state.gridColumns == 4) { onStateChange(state.copy(gridColumns = 4)) }
                    GridChoice("5 × 6", state.gridColumns == 5) { onStateChange(state.copy(gridColumns = 5)) }
                }
                AethraText(stringResource(R.string.aethra_launcher_apps_grid), style = Aethra.type.caption, color = Aethra.colors.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GridChoice("4", state.drawerColumns == 4) { onStateChange(state.copy(drawerColumns = 4)) }
                    GridChoice("5", state.drawerColumns == 5) { onStateChange(state.copy(drawerColumns = 5)) }
                }
                Row(Modifier.fillMaxWidth().clickable { onStateChange(state.copy(showLabels = !state.showLabels)) }, verticalAlignment = Alignment.CenterVertically) {
                    AethraText(stringResource(R.string.aethra_launcher_app_labels), Modifier.weight(1f), style = Aethra.type.body)
                    androidx.compose.material3.Switch(checked = state.showLabels, onCheckedChange = { onStateChange(state.copy(showLabels = it)) })
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AethraText(stringResource(R.string.aethra_launcher_icon_size, state.iconSizeDp), Modifier.weight(1f), style = Aethra.type.body)
                }
                androidx.compose.material3.Slider(
                    value = state.iconSizeDp.toFloat(),
                    onValueChange = { value -> onStateChange(state.copy(iconSizeDp = ((value / 4).toInt() * 4).coerceIn(40, 64))) },
                    valueRange = 40f..64f,
                    steps = 5,
                )
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = onDismiss) { androidx.compose.material3.Text(stringResource(R.string.aethra_launcher_done)) } },
    )
}

@Composable
private fun GridChoice(label: String, selected: Boolean, onClick: () -> Unit) {
    AethraText(
        label,
        Modifier.clip(RoundedCornerShape(14.dp))
            .background(if (selected) Aethra.colors.accent.copy(alpha = 0.3f) else Aethra.colors.surfaceRaised)
            .border(1.dp, if (selected) Aethra.colors.accent else Aethra.colors.textTertiary.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        style = Aethra.type.body,
        color = Aethra.colors.textPrimary,
    )
}

@Composable
private fun HomeDock(
    apps: List<LaunchableApp>,
    iconTint: Int,
    iconSizeDp: Int,
    onOpenApp: (LaunchableApp) -> Unit,
    onToggleFavorite: (LaunchableApp) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        apps.take(DOCK_SLOTS).forEach { app ->
            LauncherDockIcon(app, iconTint, iconSizeDp, onOpen = { onOpenApp(app) }, onLongClick = { onToggleFavorite(app) })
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
    gridColumns: Int,
    iconSizeDp: Int,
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
                columns = GridCells.Fixed(gridColumns.coerceIn(4, 5)),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(17.dp),
            ) {
                items(apps, key = LaunchableApp::packageName) { app ->
                    LauncherAppIcon(
                        app = app,
                        iconTint = iconTint,
                        iconSizeDp = iconSizeDp,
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
private fun LauncherDockIcon(app: LaunchableApp, iconTint: Int, iconSizeDp: Int, onOpen: () -> Unit, onLongClick: () -> Unit) {
    Box(Modifier.size((iconSizeDp + 4).dp), contentAlignment = Alignment.Center) {
        LauncherAppIcon(app, iconTint, iconSizeDp = iconSizeDp, labelColor = Color.Transparent, onOpen = onOpen, onLongClick = onLongClick, showLabel = false)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LauncherAppIcon(
    app: LaunchableApp,
    iconTint: Int,
    iconSizeDp: Int = 48,
    labelColor: Color,
    onOpen: () -> Unit,
    onLongClick: () -> Unit,
    isPinned: Boolean = false,
    showLabel: Boolean = true,
    selected: Boolean = false,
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
            .then(if (selected) Modifier.border(2.dp, Color.White, RoundedCornerShape(18.dp)) else Modifier)
            .combinedClickable(role = Role.Button, onClick = onOpen, onLongClick = onLongClick)
            .semantics { contentDescription = app.label }
            .padding(horizontal = 1.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.size((iconSizeDp + 4).dp), contentAlignment = Alignment.Center) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap,
                    contentDescription = null,
                    modifier = Modifier.size(iconSizeDp.dp),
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

private const val DOCK_SLOTS = 5
