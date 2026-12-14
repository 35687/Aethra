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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.verticalScroll
import kotlinx.coroutines.flow.drop
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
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
    homePress: Int,
    apps: List<LaunchableApp>,
    iconTint: Int,
    homeState: LauncherHomeState,
    onOpenApp: (LaunchableApp) -> Unit,
    onAddPhoto: () -> Unit,
    onHomeStateChange: (LauncherHomeState) -> Unit,
    onAddWidget: () -> Unit,
    onRemoveWidget: (Int) -> Unit,
    widgetHost: LauncherWidgetHost,
    requestDiy: Boolean = false,
) {
    val context = LocalContext.current
    val swipeThreshold = with(LocalDensity.current) { 56.dp.toPx() }
    var drawerOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var overview by remember { mutableStateOf(false) }
    var diyEdit by remember { mutableStateOf(false) }
    val isDiy = homeState.mainPage in homeState.galaxyPages
    var editing by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var createFolderOpen by remember { mutableStateOf(false) }
    var openFolderId by remember { mutableStateOf<String?>(null) }
    var selectedTile by remember { mutableStateOf<String?>(null) }
    val pageState = rememberPagerState(initialPage = homeState.mainPage.coerceIn(0, homeState.pages.lastIndex)) { homeState.pages.size }

    var menu by remember { mutableStateOf<LaunchableApp?>(null) }
    var diyPrompt by remember { mutableStateOf(false) }
    fun startDiy() {
        val updated = homeState.enterDiy()
        if (updated != homeState) onHomeStateChange(updated)
        drawerOpen = false
        query = ""
        overview = false
        editing = false
        diyPrompt = false
        diyEdit = true
    }
    fun openDiy() {
        if (homeState.needsDiyPage) diyPrompt = true else startDiy()
    }
    LaunchedEffect(homePress) {
        diyPrompt = requestDiy
        overview = false
        diyEdit = false
        drawerOpen = false
        query = ""
        editing = false
        menu = null
        settingsOpen = false
        createFolderOpen = false
        openFolderId = null
        selectedTile = null
    }
    val latestState by rememberUpdatedState(homeState)
    BackHandler(enabled = editing || drawerOpen || overview || diyEdit) {
        if (drawerOpen) {
            drawerOpen = false
            query = ""
        } else {
            editing = false
            overview = false
            diyEdit = false
            selectedTile = null
        }
    }
    LaunchedEffect(pageState) {
        snapshotFlow { pageState.settledPage }.drop(1).collect { page ->
            selectedTile = null
            if (page != latestState.mainPage) onHomeStateChange(latestState.copy(mainPage = page))
        }
    }
    LaunchedEffect(homeState.mainPage, homeState.pages.size) {
        if (pageState.currentPage != homeState.mainPage) pageState.animateScrollToPage(homeState.mainPage)
    }
    val byKey = remember(apps) { apps.associateBy { it.component.flattenToString() } }
    val dockApps = homeState.dock.mapNotNull(byKey::get)
    val favorites = (homeState.pages[homeState.mainPage] + homeState.dock).toSet()
    val homeTint = if (homeState.monochrome) MONO else iconTint
    val visibleApps = remember(apps, query) {
        val term = query.trim().lowercase()
        if (term.isEmpty()) apps else apps.filter { it.label.lowercase().contains(term) }
    }

    val counts by com.ajit.dynamicisland.service.IslandNotificationListener.badges.collectAsState()
    CompositionLocalProvider(LocalCounts provides if (homeState.badges) counts else emptyMap()) {
    Box(Modifier.fillMaxSize()) {
        menu?.let { app ->
            val key = app.component.flattenToString()
            val pinned = key in homeState.pages[homeState.mainPage]
            val docked = key in homeState.dock
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { menu = null },
                title = { AethraText(app.label, style = Aethra.type.title) },
                text = {
                    Column {
                        androidx.compose.material3.TextButton(onClick = {
                            onHomeStateChange(homeState.toggleTile(key))
                            menu = null
                        }) { AethraText(stringResource(if (pinned) R.string.home_unpin else R.string.home_pin)) }
                        if (docked || homeState.dock.size < DOCK_SLOTS) {
                            androidx.compose.material3.TextButton(onClick = {
                                onHomeStateChange(homeState.toggleDock(key))
                                menu = null
                            }) { AethraText(stringResource(if (docked) R.string.home_undock else R.string.home_dock)) }
                        } else AethraText(stringResource(R.string.home_full), style = Aethra.type.caption)
                    }
                },
                confirmButton = { androidx.compose.material3.TextButton(onClick = { menu = null }) {
                    AethraText(stringResource(R.string.aethra_launcher_cancel))
                } },
            )
        }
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
                    choosing = diyEdit,
                    onDiy = ::openDiy,
                    favorites = if (diyEdit) homeState.pages[homeState.mainPage].toSet() else favorites,
                    gridColumns = homeState.drawerColumns,
                    iconSizeDp = homeState.iconSizeDp,
                    onEdit = {
                        drawerOpen = false
                        query = ""
                        if (!diyEdit) settingsOpen = true
                    },
                    onQueryChange = { query = it },
                    onOpenApp = { app ->
                        if (diyEdit) onHomeStateChange(homeState.toggleTile(app.component.flattenToString()))
                        else {
                            drawerOpen = false
                            query = ""
                            onOpenApp(app)
                        }
                    },
                    onAppMenu = { menu = it },
                )
            } else {
                val scale by androidx.compose.animation.core.animateFloatAsState(if (overview) .76f else 1f, label = "pages")
                Column(Modifier.fillMaxSize().navigationBarsPadding().graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    if (scale < 1f) {
                        clip = true
                        shape = RoundedCornerShape(32.dp)
                    }
                }.background(if (overview) Color.Black.copy(alpha = .38f) else Color.Transparent)
                    .then(if (diyEdit) Modifier else Modifier.openDrawerOnSwipe(swipeThreshold) { drawerOpen = true })) {
                    HorizontalPager(state = pageState, userScrollEnabled = !diyEdit, modifier = Modifier.weight(1f)) { page ->
                        val tileBounds = remember(page) { mutableStateMapOf<String, Rect>() }
                        val pagePackages = homeState.pages.getOrNull(page).orEmpty()
                        val homeTiles = pagePackages.mapNotNull { component ->
                            if (component.startsWith("folder:")) {
                                homeState.folders[component.removePrefix("folder:")]?.let { HomeTile.Folder(it) }
                            } else byKey[component]?.let(HomeTile::App)
                        }
                        val widgets = homeState.widgetsByPage.getOrNull(page).orEmpty()
                        if (page in homeState.galaxyPages && widgets.isEmpty()) {
                            Column(Modifier.fillMaxSize().statusBarsPadding()) {
                                Box(Modifier.weight(1f).fillMaxWidth().combinedClickable(
                                    onClick = {}, onLongClick = { overview = true },
                                    onLongClickLabel = stringResource(R.string.home_edit),
                                )) {
                                    DiyCanvas(homeState, page, diyEdit, homeTiles, apps, homeTint,
                                        onOpenApp, { openFolderId = it }, { diyEdit = !diyEdit },
                                        onAddPhoto, { drawerOpen = true }, onHomeStateChange)
                                }
                                if (homeTiles.isNotEmpty() || homeState.photos.any { it.page == page } ||
                                    page in homeState.playerPages || homeState.showDock && dockApps.isNotEmpty()) {
                                    Row(Modifier.fillMaxWidth().height(56.dp), horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically) {
                                        repeat(homeState.pages.size) { index ->
                                            if (index == 0) AethraIcon(AethraIcons.Home, Color.White.copy(alpha = if (page == 0) 1f else .5f), size = 13.dp)
                                            else Box(Modifier.padding(horizontal = 5.dp).size(7.dp).clip(RoundedCornerShape(50))
                                                .background(Color.White.copy(alpha = if (index == page) 1f else .5f)))
                                        }
                                    }
                                }
                            }
                        } else HomeSurface(
                            tiles = homeTiles,
                            allApps = apps,
                            page = page,
                            onAddPhoto = { editing = false; onAddPhoto() },
                            iconTint = homeTint,
                            iconSizeDp = homeState.iconSizeDp,
                            homeState = homeState,
                            editing = editing,
                            onHomeStateChange = onHomeStateChange,
                            widgetHost = widgetHost,
                            widgetIds = homeState.widgetsByPage.getOrElse(page) { emptyList() },
                            onOpenApp = onOpenApp,
                            onAppMenu = { menu = it },
                            onEditToggle = { selectedTile = null; if (editing) editing = false else overview = true },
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
                                val items = homeState.pages[page].toMutableList()
                                val from = items.indexOf(source)
                                val to = items.indexOf(target)
                                if (from >= 0 && to >= 0) {
                                    java.util.Collections.swap(items, from, to)
                                    val pages = homeState.pages.toMutableList()
                                    pages[page] = items
                                    onHomeStateChange(homeState.copy(pages = pages))
                                    selectedTile = source
                                }
                            },
                            onMoveTile = { delta ->
                                val selected = selectedTile ?: return@HomeSurface
                                val sourcePage = page
                                if (selected !in homeState.pages[sourcePage]) return@HomeSurface
                                val sourceItems = homeState.pages[sourcePage].toMutableList()
                                val sourceIndex = sourceItems.indexOf(selected)
                                val targetPage = when {
                                    sourceIndex + delta in sourceItems.indices -> sourcePage
                                    sourcePage + delta in homeState.pages.indices -> sourcePage + delta
                                    else -> sourcePage
                                }
                                sourceItems.removeAt(sourceIndex)
                                val pages = homeState.pages.toMutableList()
                                pages[sourcePage] = sourceItems
                                if (targetPage == sourcePage) pages[sourcePage] = sourceItems.toMutableList().apply { add((sourceIndex + delta).coerceIn(0, size), selected) }
                                else pages[targetPage] = pages[targetPage].toMutableList().apply {
                                    remove(selected)
                                    add(if (delta > 0) 0 else size, selected)
                                }
                                onHomeStateChange(homeState.copy(pages = pages, mainPage = targetPage))
                                selectedTile = selected
                            },
                        )
                    }
                    if (homeState.showDock && dockApps.isNotEmpty() && !overview) {
                        HomeDock(dockApps, homeTint, if (isDiy) 64 else (homeState.iconSizeDp + 8).coerceAtMost(64), onOpenApp) { menu = it }
                    }
                }
            }
        }
        if (overview && !drawerOpen) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .18f)).clickable { overview = false }
                .pointerInput(homeState.mainPage, homeState.pages.size) {
                    var distance = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { distance = 0f },
                        onHorizontalDrag = { _, amount -> distance += amount },
                        onDragEnd = {
                            val delta = when {
                                distance < -swipeThreshold -> 1
                                distance > swipeThreshold -> -1
                                else -> 0
                            }
                            val next = latestState.mainPage + delta
                            if (delta != 0 && next in latestState.pages.indices) {
                                onHomeStateChange(latestState.copy(mainPage = next))
                            }
                        },
                    )
                }.statusBarsPadding().navigationBarsPadding().padding(14.dp)) {
                Row(Modifier.align(Alignment.TopEnd), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EditAction("DIY", ::openDiy)
                    EditAction(stringResource(R.string.aethra_launcher_add_page)) {
                        val pages = homeState.pages + listOf(emptyList<String>())
                        onHomeStateChange(homeState.copy(pages = pages,
                            widgetsByPage = homeState.widgetsByPage + listOf(emptyList<Int>()), mainPage = pages.lastIndex))
                        overview = false
                    }
                }
                Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    OverviewAction(AethraIcons.Wallpapers, R.string.home_photo) { overview = false; onAddPhoto() }
                    if (!isDiy) {
                        OverviewAction(AethraIcons.Customize, R.string.home_edit) { overview = false; editing = true }
                        OverviewAction(AethraIcons.Modules, R.string.aethra_launcher_widgets) { overview = false; onAddWidget() }
                    } else {
                        OverviewAction(AethraIcons.Modules, R.string.home_apps) { overview = false; diyEdit = true; drawerOpen = true }
                        OverviewAction(AethraIcons.Layers, R.string.home_grid_mode) {
                            onHomeStateChange(homeState.copy(galaxyPages = homeState.galaxyPages - homeState.mainPage))
                            overview = false
                        }
                    }
                    OverviewAction(AethraIcons.Settings, R.string.home_settings_short) { settingsOpen = true }
                }
            }
        }
        if (diyPrompt) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { diyPrompt = false },
                title = { AethraText(stringResource(R.string.home_diy_title), style = Aethra.type.title) },
                text = { AethraText(stringResource(if (homeState.needsDiyPage) R.string.home_diy_widgets else R.string.home_diy_summary)) },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = ::startDiy) {
                        androidx.compose.material3.Text(stringResource(if (homeState.needsDiyPage) R.string.home_new_diy else R.string.home_open_diy))
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { diyPrompt = false }) {
                        androidx.compose.material3.Text(stringResource(R.string.aethra_launcher_cancel))
                    }
                },
            )
        }
        if (settingsOpen) {
            HomeSettingsDialog(
                state = homeState,
                onDismiss = { settingsOpen = false; overview = false; editing = false },
                onStateChange = onHomeStateChange,
            )
        }
        if (createFolderOpen) {
            CreateFolderDialog(
                apps = homeState.pages[homeState.mainPage].mapNotNull(byKey::get),
                onDismiss = { createFolderOpen = false },
                onCreate = { title, members ->
                    val id = "folder_${System.currentTimeMillis()}"
                    val folder = LauncherFolder(id, title, members.map { it.component.flattenToString() })
                    val currentPage = homeState.mainPage.coerceIn(0, homeState.pages.lastIndex)
                    val pages = homeState.pages.mapIndexed { index, page ->
                        val filtered = if (index == currentPage) page - folder.components.toSet() else page
                        if (index == currentPage) filtered + LauncherLayoutStore.folderKey(id) else filtered
                    }
                    onHomeStateChange(homeState.copy(pages = pages, folders = homeState.folders + (id to folder)))
                    createFolderOpen = false
                },
            )
        }
        openFolderId?.let { id ->
            homeState.folders[id]?.let { folder ->
                FolderDialog(
                    folder, apps,
                    onDismiss = { openFolderId = null },
                    onOpenApp = { onOpenApp(it); openFolderId = null },
                    onUnpack = {
                        val key = LauncherLayoutStore.folderKey(id)
                        val pages = homeState.pages.map { page ->
                            page.flatMap { if (it == key) folder.components else listOf(it) }.distinct()
                        }
                        onHomeStateChange(homeState.copy(pages = pages, folders = homeState.folders - id))
                        openFolderId = null
                    },
                )
            } ?: run { openFolderId = null }
        }
    }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.OverviewAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: Int,
    action: () -> Unit,
) {
    Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).clickable(onClick = action).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AethraIcon(icon, Color.White, size = 26.dp)
        AethraText(stringResource(label), style = Aethra.type.caption.copy(textAlign = TextAlign.Center,
            shadow = androidx.compose.ui.graphics.Shadow(Color.Black, Offset.Zero, 6f)), color = Color.White, maxLines = 2)
    }
}

private val LocalCounts = compositionLocalOf<Map<String, Int>> { emptyMap() }

private fun Modifier.openDrawerOnSwipe(threshold: Float, open: () -> Unit) = pointerInput(threshold) {
    var distance = 0f
    detectVerticalDragGestures(
        onVerticalDrag = { _, amount -> distance += amount },
        onDragEnd = {
            if (distance < -threshold) open()
            distance = 0f
        },
        onDragCancel = { distance = 0f },
    )
}

internal sealed interface HomeTile {
    val key: String
    data class App(val app: LaunchableApp) : HomeTile { override val key: String = app.component.flattenToString() }
    data class Folder(val folder: LauncherFolder) : HomeTile { override val key: String = LauncherLayoutStore.folderKey(folder.id) }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeSurface(
    tiles: List<HomeTile>,
    allApps: List<LaunchableApp>,
    page: Int,
    onAddPhoto: () -> Unit,
    iconTint: Int,
    iconSizeDp: Int,
    homeState: LauncherHomeState,
    editing: Boolean,
    onHomeStateChange: (LauncherHomeState) -> Unit,
    widgetHost: LauncherWidgetHost,
    widgetIds: List<Int>,
    onOpenApp: (LaunchableApp) -> Unit,
    onAppMenu: (LaunchableApp) -> Unit,
    onEditToggle: () -> Unit,
    onAddPage: () -> Unit,
    onAddWidget: () -> Unit,
    onRemoveWidget: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFolder: (String) -> Unit,
    onCreateFolder: () -> Unit,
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
    val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
    Column(
        Modifier.fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .combinedClickable(
                onClick = {},
                onLongClickLabel = stringResource(R.string.aethra_launcher_home_settings),
                onLongClick = onEditToggle,
            ),
    ) {
        Spacer(Modifier.height(8.dp))

        if (editing) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                AethraText(stringResource(R.string.aethra_launcher_edit_done), Modifier.clip(RoundedCornerShape(18.dp)).background(Color.Black.copy(alpha = 0.68f)).clickable(onClick = onEditToggle).padding(horizontal = 14.dp, vertical = 8.dp), style = Aethra.type.caption, color = Color.White)
            }
        }

        if (editing) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EditAction(stringResource(R.string.aethra_launcher_home_settings), onOpenSettings)
                EditAction(stringResource(R.string.home_photo), onAddPhoto)
                EditAction(stringResource(R.string.aethra_launcher_widgets), onAddWidget)
                EditAction(stringResource(R.string.aethra_launcher_add_page), onAddPage)
                EditAction(stringResource(R.string.aethra_launcher_create_folder), onCreateFolder)
            }
            if (selectedTile != null) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EditAction(stringResource(R.string.aethra_launcher_move_left), { onMoveTile(-1) })
                    EditAction(stringResource(R.string.aethra_launcher_move_right), { onMoveTile(1) })
                }
            }
        }

        val photos = homeState.photos.filter { it.page == page }
        val player = page in homeState.playerPages
        val empty = tiles.isEmpty() && widgetIds.isEmpty() && photos.isEmpty() && !player
        if (player) {
            HomePlayer()
            if (!editing && configuration.screenHeightDp >= 740) Spacer(Modifier.height(20.dp))
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (tiles.isNotEmpty() || widgetIds.isNotEmpty()) LazyVerticalGrid(
                columns = GridCells.Fixed(homeState.gridColumns),
                state = gridState,
                userScrollEnabled = gridState.canScrollForward || gridState.canScrollBackward,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 14.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(if (homeState.showLabels) 18.dp else 12.dp),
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
                                labelColor = Color.White,
                                showLabel = homeState.showLabels,
                                onOpen = { if (editing) onSelectTile(tile.key) else onOpenApp(tile.app) },
                                onLongClick = { if (editing) onSelectTile(tile.key) else onAppMenu(tile.app) },
                                selected = selectedTile == tile.key,
                            )
                            is HomeTile.Folder -> FolderTile(tile.folder, allApps, monochrome = homeState.monochrome, showLabel = homeState.showLabels, selected = selectedTile == tile.key, onOpen = { if (editing) onSelectTile(tile.key) else onOpenFolder(tile.folder.id) })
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
            PhotoLayer(photos) { updated ->
                onHomeStateChange(homeState.copy(photos = homeState.photos.filterNot { it.page == page } + updated))
            }
        }
        if (homeState.pages.size > 1 && (!empty || editing || homeState.showDock && homeState.dock.isNotEmpty())) {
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
internal fun FolderTile(folder: LauncherFolder, apps: List<LaunchableApp>, monochrome: Boolean, showLabel: Boolean, selected: Boolean, onOpen: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().semantics { contentDescription = folder.title }.clip(RoundedCornerShape(18.dp)).then(if (selected) Modifier.border(2.dp, Color.White, RoundedCornerShape(18.dp)) else Modifier).clickable(onClick = onOpen).padding(horizontal = 1.dp, vertical = 2.dp),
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
                            else MiniAppIcon(app, monochrome)
                        }
                    }
                }
            }
        }
        if (showLabel) AethraText(folder.title, modifier = Modifier.fillMaxWidth(), style = Aethra.type.caption.copy(textAlign = TextAlign.Center, fontSize = 11.sp), color = Color.White, maxLines = 1)
    }
}

@Composable
private fun MiniAppIcon(app: LaunchableApp, monochrome: Boolean) {
    val context = LocalContext.current
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, app.component, monochrome) {
        value = withContext(Dispatchers.IO) {
            runCatching { context.packageManager.getActivityIcon(app.component).mutate().toLauncherBitmap(monochrome).asImageBitmap() }.getOrNull()
        }
    }
    if (bitmap != null) Image(bitmap!!, contentDescription = null, colorFilter = if (monochrome) grayscale else null, modifier = Modifier.size(12.dp).clip(RoundedCornerShape(4.dp)))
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
private fun FolderDialog(
    folder: LauncherFolder,
    apps: List<LaunchableApp>,
    onDismiss: () -> Unit,
    onOpenApp: (LaunchableApp) -> Unit,
    onUnpack: () -> Unit,
) {
    val folderApps = folder.components.mapNotNull { key -> apps.firstOrNull { it.component.flattenToString() == key } }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { AethraText(folder.title, style = Aethra.type.title) },
        text = {
            LazyVerticalGrid(columns = GridCells.Fixed(3), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(folderApps, key = { it.component.flattenToString() }) { app ->
                    LauncherAppIcon(app, LauncherPreferences.ORIGINAL_COLORS, labelColor = Aethra.colors.textPrimary, onOpen = { onOpenApp(app) }, onLongClick = {})
                }
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onUnpack) {
                androidx.compose.material3.Text(stringResource(R.string.home_unpack))
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = onDismiss) { androidx.compose.material3.Text(stringResource(R.string.aethra_launcher_done)) } },
    )
}

@Composable
internal fun EditAction(label: String, action: () -> Unit) {
    Box(
        Modifier.widthIn(min = 48.dp).heightIn(min = 48.dp).clickable(role = Role.Button, onClick = action),
        contentAlignment = Alignment.Center,
    ) {
        AethraText(label, Modifier.background(Color.Black.copy(alpha = .68f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp), style = Aethra.type.caption, color = Color.White)
    }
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
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val free = state.mainPage in state.galaxyPages
                if (state.widgetsByPage.getOrNull(state.mainPage).isNullOrEmpty()) {
                    androidx.compose.material3.Button(onClick = {
                        onStateChange(state.galaxyStyle())
                        onDismiss()
                    }) { androidx.compose.material3.Text(stringResource(R.string.home_galaxy)) }
                    AethraText(stringResource(R.string.home_galaxy_info), style = Aethra.type.caption)
                    HomeSwitch(R.string.home_galaxy_spacing, free) {
                        onStateChange(state.copy(galaxyPages = if (it) state.galaxyPages + state.mainPage else state.galaxyPages - state.mainPage))
                    }
                } else AethraText(stringResource(R.string.home_widget_limit), style = Aethra.type.caption)
                HomeSwitch(R.string.home_badges, state.badges) { onStateChange(state.copy(badges = it)) }
                val context = LocalContext.current
                if (state.badges && !context.getSystemService(android.app.NotificationManager::class.java)
                        .isNotificationListenerAccessGranted(android.content.ComponentName(context,
                            com.ajit.dynamicisland.service.IslandNotificationListener::class.java))) {
                    androidx.compose.material3.TextButton(onClick = {
                        context.startActivity(android.content.Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    }) { androidx.compose.material3.Text(stringResource(R.string.home_badges_access)) }
                }
                HomeSwitch(R.string.home_show_dock, state.showDock) { onStateChange(state.copy(showDock = it)) }
                HomeSwitch(R.string.home_mono, state.monochrome) { onStateChange(state.copy(monochrome = it)) }
                HomeSwitch(R.string.home_player, state.mainPage in state.playerPages) {
                    val pages = if (it) state.playerPages + state.mainPage else state.playerPages - state.mainPage
                    onStateChange(state.copy(playerPages = pages))
                }
                if (!free) {
                AethraText(stringResource(R.string.aethra_launcher_home_grid), style = Aethra.type.caption, color = Aethra.colors.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GridChoice("4", state.gridColumns == 4) { onStateChange(state.copy(gridColumns = 4)) }
                    GridChoice("5", state.gridColumns == 5) { onStateChange(state.copy(gridColumns = 5)) }
                    GridChoice("6", state.gridColumns == 6) { onStateChange(state.copy(gridColumns = 6)) }
                }
                }
                AethraText(stringResource(R.string.aethra_launcher_apps_grid), style = Aethra.type.caption, color = Aethra.colors.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GridChoice("4", state.drawerColumns == 4) { onStateChange(state.copy(drawerColumns = 4)) }
                    GridChoice("5", state.drawerColumns == 5) { onStateChange(state.copy(drawerColumns = 5)) }
                }
                if (!free) Row(Modifier.fillMaxWidth().clickable { onStateChange(state.copy(showLabels = !state.showLabels)) }, verticalAlignment = Alignment.CenterVertically) {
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
private fun HomeSwitch(label: Int, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { change(!checked) }, verticalAlignment = Alignment.CenterVertically) {
        AethraText(stringResource(label), Modifier.weight(1f))
        androidx.compose.material3.Switch(checked, change)
    }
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
    onAppMenu: (LaunchableApp) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        apps.take(DOCK_SLOTS).forEach { app ->
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                LauncherDockIcon(app, iconTint, iconSizeDp, onOpen = { onOpenApp(app) }, onLongClick = { onAppMenu(app) })
            }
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
    choosing: Boolean,
    onDiy: () -> Unit,
    favorites: Set<String>,
    onEdit: () -> Unit,
    onQueryChange: (String) -> Unit,
    onOpenApp: (LaunchableApp) -> Unit,
    onAppMenu: (LaunchableApp) -> Unit,
) {
    val colors = Aethra.colors
    Column(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = .58f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, top = 7.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            AethraText(stringResource(R.string.aethra_launcher_all_apps), style = Aethra.type.title, color = Color.White, modifier = Modifier.weight(1f))
            if (!choosing) {
                EditAction("DIY", onDiy)
                Spacer(Modifier.width(8.dp))
            }
            EditAction(stringResource(if (choosing) R.string.aethra_launcher_done else R.string.home_settings_short), onEdit)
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
                items(apps, key = { it.component.flattenToString() }) { app ->
                    LauncherAppIcon(
                        app = app,
                        iconTint = iconTint,
                        iconSizeDp = iconSizeDp,
                        labelColor = Color.White,
                        onOpen = { onOpenApp(app) },
                        onLongClick = { onAppMenu(app) },
                        isPinned = app.component.flattenToString() in favorites,
                        selected = choosing && app.component.flattenToString() in favorites,
                    )
                }
            }
        }
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(colors.surfaceRaised)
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
    Box(Modifier.size((iconSizeDp + 8).dp), contentAlignment = Alignment.Center) {
        LauncherAppIcon(app, iconTint, iconSizeDp = iconSizeDp, labelColor = Color.Transparent, onOpen = onOpen, onLongClick = onLongClick, showLabel = false)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LauncherAppIcon(
    app: LaunchableApp,
    iconTint: Int,
    iconSizeDp: Int = 48,
    labelColor: Color,
    onOpen: () -> Unit,
    onLongClick: () -> Unit,
    isPinned: Boolean = false,
    showLabel: Boolean = true,
    selected: Boolean = false,
    free: Boolean = false,
) {
    val context = LocalContext.current
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, app.component, iconTint) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.packageManager.getActivityIcon(app.component).mutate().toLauncherBitmap(iconTint == MONO).asImageBitmap()
            }.getOrNull()
        }
    }
    val iconBitmap = bitmap
    Column(
        Modifier.fillMaxWidth()
            .then(if (selected) Modifier.border(2.dp, Color.White, RoundedCornerShape(18.dp)) else Modifier)
            .combinedClickable(role = Role.Button, onClick = onOpen, onLongClick = onLongClick)
            .semantics { contentDescription = app.label }
            .then(if (free) Modifier else Modifier.padding(horizontal = 1.dp, vertical = 2.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.size((iconSizeDp + 4).coerceAtLeast(48).dp), contentAlignment = Alignment.Center) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap,
                    contentDescription = null,
                    modifier = Modifier.size(iconSizeDp.dp),
                    colorFilter = if (iconTint == MONO) grayscale else LauncherPreferences.color(iconTint)?.let(ColorFilter::tint),
                )
            } else {
                AethraIcon(AethraIcons.Modules, Color.White, size = 28.dp)
            }
            val count = LocalCounts.current[app.packageName] ?: 0
            if (count > 0) {
                Box(Modifier.align(Alignment.TopEnd).offset(x = 3.dp, y = (-3).dp)
                    .background(Color(0xFFFF5015), RoundedCornerShape(50)).widthIn(min = 17.dp).heightIn(min = 17.dp)
                    .padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
                    AethraText(if (count > 999) "999+" else count.toString(), style = Aethra.type.bodyStrong.copy(fontSize = 10.sp, lineHeight = 12.sp), color = Color.White)
                }
            }
        }
        if (showLabel) {
            AethraText(
                app.label,
                modifier = Modifier.fillMaxWidth(),
                style = Aethra.type.caption.copy(
                    textAlign = TextAlign.Center, fontSize = 11.sp, lineHeight = 14.sp,
                    shadow = androidx.compose.ui.graphics.Shadow(Color.Black, Offset(0f, 1f), 5f),
                ),
                color = labelColor,
                maxLines = 1,
            )
        }
        if (isPinned) {
            Box(Modifier.size(4.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.86f)))
        }
    }
}

private fun Drawable.toLauncherBitmap(monochrome: Boolean): Bitmap {
    val bitmap = Bitmap.createBitmap(144, 144, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val glyph = if (monochrome && android.os.Build.VERSION.SDK_INT >= 33 &&
        this is android.graphics.drawable.AdaptiveIconDrawable
    ) this.monochrome else null
    if (glyph != null) {
        val plate = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = 0x9979797B.toInt() }
        canvas.drawRoundRect(0f, 0f, 144f, 144f, 44f, 44f, plate)
        plate.style = android.graphics.Paint.Style.STROKE
        plate.strokeWidth = 2f
        plate.color = 0x38FFFFFF
        canvas.drawRoundRect(1f, 1f, 143f, 143f, 44f, 44f, plate)
        glyph.mutate().setTint(0xFF101216.toInt())
        glyph.setBounds(-12, -12, 156, 156)
        glyph.draw(canvas)
    } else {
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
    }
    return bitmap
}

private const val MONO = 1
private val grayscale = ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix().apply { setToSaturation(0f) })

private const val DOCK_SLOTS = 5
