package com.aethra.launcher

import android.graphics.Bitmap
import android.graphics.Canvas
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aethra.design.Aethra
import com.aethra.design.AethraIcon
import com.aethra.design.AethraIcons
import com.aethra.design.AethraSectionLabel
import com.aethra.design.AethraShapes
import com.aethra.design.AethraSpacing
import com.aethra.design.AethraSurface
import com.aethra.design.AethraText
import com.app.nosatmosphereeffect.R
import kotlinx.coroutines.delay
import java.util.Date

@Composable
internal fun AethraLauncherScreen(
    apps: List<LaunchableApp>,
    favorites: Set<String>,
    iconTint: Int,
    onOpenApp: (LaunchableApp) -> Unit,
    onToggleFavorite: (LaunchableApp) -> Unit,
    onOpenWallpapers: () -> Unit,
    onOpenIsland: () -> Unit,
    onOpenModules: () -> Unit,
    onOpenCustomize: () -> Unit,
) {
    val context = LocalContext.current
    val colors = Aethra.colors
    var query by remember { mutableStateOf("") }
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(30_000)
        }
    }
    BackHandler { query = "" }

    val visibleApps = remember(apps, query) {
        val term = query.trim().lowercase()
        if (term.isEmpty()) apps else apps.filter { it.label.lowercase().contains(term) }
    }
    val favoriteApps = remember(apps, favorites) { apps.filter { it.packageName in favorites } }

    Column(
        Modifier.fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = AethraSpacing.page)
            .padding(top = 14.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                AethraText(DateFormat.getTimeFormat(context).format(now), style = Aethra.type.display)
                AethraText(DateFormat.getLongDateFormat(context).format(now), style = Aethra.type.caption, color = colors.textSecondary)
            }
            AethraSurface(
                Modifier.size(46.dp),
                shape = AethraShapes.control,
                onClick = onOpenCustomize,
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    AethraIcon(AethraIcons.Settings, colors.textPrimary, size = 22.dp, description = stringResource(R.string.aethra_launcher_customize))
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LauncherTool(AethraIcons.Wallpapers, stringResource(R.string.aethra_nav_wallpapers), Modifier.weight(1f), onOpenWallpapers)
            LauncherTool(AethraIcons.Island, stringResource(R.string.aethra_nav_island), Modifier.weight(1f), onOpenIsland)
            LauncherTool(AethraIcons.Modules, stringResource(R.string.aethra_island_modules), Modifier.weight(1f), onOpenModules)
            LauncherTool(AethraIcons.Customize, stringResource(R.string.aethra_nav_customize), Modifier.weight(1f), onOpenCustomize)
        }

        if (favoriteApps.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AethraSectionLabel(stringResource(R.string.aethra_launcher_favorites))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(favoriteApps, key = { it.component.flattenToString() }) { app ->
                        LauncherAppIcon(app, iconTint, onOpen = { onOpenApp(app) }, onLongClick = { onToggleFavorite(app) })
                    }
                }
            }
        }

        AethraSurface(Modifier.fillMaxWidth(), shape = AethraShapes.control) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AethraIcon(AethraIcons.Search, colors.textSecondary, size = 20.dp)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) AethraText(stringResource(R.string.aethra_launcher_search), style = Aethra.type.body, color = colors.textTertiary)
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = Aethra.type.body.copy(color = colors.textPrimary),
                        cursorBrush = SolidColor(colors.accent),
                    )
                }
                AethraText("${visibleApps.size}", style = Aethra.type.caption, color = colors.textTertiary)
            }
        }

        if (visibleApps.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                AethraText(
                    stringResource(if (apps.isEmpty()) R.string.aethra_launcher_no_apps else R.string.aethra_launcher_no_matches),
                    style = Aethra.type.body,
                    color = colors.textSecondary,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 68.dp),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                items(visibleApps, key = { it.component.flattenToString() }) { app ->
                    LauncherAppIcon(app, iconTint, onOpen = { onOpenApp(app) }, onLongClick = { onToggleFavorite(app) })
                }
            }
        }
    }
}

@Composable
private fun LauncherTool(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = Aethra.colors
    AethraSurface(modifier, shape = AethraShapes.control, onClick = onClick) {
        Column(
            Modifier.fillMaxWidth().height(66.dp).padding(horizontal = 4.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            AethraIcon(icon, colors.accent, size = 20.dp)
            AethraText(label, style = Aethra.type.caption, color = colors.textSecondary, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LauncherAppIcon(
    app: LaunchableApp,
    iconTint: Int,
    onOpen: () -> Unit,
    onLongClick: () -> Unit,
) {
    val context = LocalContext.current
    val colors = Aethra.colors
    val bitmap = remember(app.component) {
        runCatching {
            val drawable = context.packageManager.getActivityIcon(app.component).mutate()
            val bitmap = Bitmap.createBitmap(144, 144, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap.asImageBitmap()
        }.getOrNull()
    }
    Column(
        Modifier.fillMaxWidth()
            .clip(AethraShapes.control)
            .combinedClickable(
                role = Role.Button,
                onClick = onOpen,
                onLongClick = onLongClick,
            )
            .semantics {
                contentDescription = app.label
            }
            .padding(horizontal = 2.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surfaceRaised)
                .border(1.dp, colors.outline.copy(alpha = 0.8f), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    colorFilter = LauncherPreferences.color(iconTint)?.let(ColorFilter::tint),
                )
            } else {
                AethraIcon(AethraIcons.Modules, colors.textSecondary, size = 26.dp)
            }
        }
        Spacer(Modifier.height(5.dp))
        AethraText(app.label, style = Aethra.type.caption, color = colors.textPrimary, maxLines = 1)
    }
}
