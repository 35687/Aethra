package com.aethra.shell

import android.app.Activity
import android.content.Intent
import android.text.format.DateFormat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aethra.data.ProfileCard
import com.aethra.data.WallpaperState
import com.aethra.design.*
import com.app.nosatmosphereeffect.R
import com.app.nosatmosphereeffect.activity.PaletteDiagnosticsActivity
import com.app.nosatmosphereeffect.activity.SavedPlaylistsActivity
import com.app.nosatmosphereeffect.profiles.ProfileSelectionPolicy
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.absoluteValue

/** Wallpapers section: a large swipeable preview of every saved profile plus the engine tools. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WallpaperLibraryScreen(activity: Activity, state: WallpaperState, lib: WallpaperLibrary) {
    val c = Aethra.colors
    val profiles = state.profiles
    lib.onProfiles(profiles)
    val pager = rememberPagerState(pageCount = { profiles.size })
    LaunchedEffect(state.activeId, profiles.size) {
        val i = profiles.indexOfFirst { it.id == state.activeId }
        if (i >= 0 && pager.currentPage != i) pager.animateScrollToPage(i)
    }
    val selected = profiles.getOrNull(pager.currentPage)
    val isActive = selected != null && selected.id == state.activeId
    val screenH = LocalConfiguration.current.screenHeightDp
    val cardH = (screenH * 0.46f).coerceIn(280f, 520f).dp

    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(top = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Column(Modifier.padding(horizontal = AethraSpacing.page), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AethraText(stringResource(R.string.aethra_wallpapers_title), style = Aethra.type.display)
            AethraText(stringResource(if (profiles.isEmpty()) R.string.aethra_wallpapers_sub else R.string.aethra_lib_hint), style = Aethra.type.body, color = c.textSecondary)
        }

        if (profiles.isNotEmpty()) {
            HorizontalPager(
                state = pager,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 56.dp),
                pageSpacing = 14.dp,
                key = { profiles.getOrNull(it)?.id ?: it },
            ) { page ->
                val p = profiles.getOrNull(page) ?: return@HorizontalPager
                val offset = ((pager.currentPage - page) + pager.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                val scale by animateFloatAsState(1f - offset * 0.06f, label = "pageScale")
                LibraryCard(p, p.id == state.activeId, { lib.menuFor = p.id }, { if (!lib.busy && p.id != state.activeId) lib.activate(p) },
                    Modifier.height(cardH).scale(scale))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                profiles.indices.forEach { i ->
                    val on = pager.currentPage == i
                    Box(Modifier.padding(horizontal = 3.dp).size(if (on) 18.dp else 6.dp, 6.dp).clip(AethraShapes.pill).background(if (on) c.accent else c.surfaceRaised))
                }
            }
            Column(Modifier.padding(horizontal = AethraSpacing.page), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AethraText(selected?.name.orEmpty(), style = Aethra.type.title, maxLines = 1)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    selected?.iconPackName?.let { Meta(stringResource(R.string.aethra_lib_meta_pack, it)) }
                    selected?.iconRoutineName?.let { Meta(stringResource(R.string.aethra_lib_meta_routine, it)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AethraButton(
                        stringResource(if (isActive) R.string.aethra_lib_customize else R.string.aethra_lib_use),
                        { selected?.let { if (isActive) lib.customize(it, state.activeId) else if (!lib.busy) lib.activate(it) } },
                        Modifier.weight(1f),
                    )
                    AethraButton(stringResource(R.string.aethra_lib_add), { lib.askAddCurrent() }, Modifier.weight(1f), AethraButtonKind.Secondary)
                }
                if (selected != null && ProfileSelectionPolicy.canSaveCurrentInto(selected.id, state.activeId)) {
                    AethraButton(stringResource(R.string.aethra_lib_save_current), { lib.askSaveInto(selected) }, Modifier.fillMaxWidth(), AethraButtonKind.Ghost)
                }
            }
        } else {
            EmptyLibrary(lib)
        }

        Column(Modifier.padding(horizontal = AethraSpacing.page), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AethraSectionLabel(stringResource(R.string.aethra_wallpapers_tools))
            AethraSurface(Modifier.fillMaxWidth()) {
                Column {
                    AethraRow(stringResource(R.string.aethra_wallpapers_editor), subtitle = stringResource(R.string.aethra_wallpapers_editor_sub), icon = AethraIcons.Layers) { lib.openEditor() }
                    AethraDivider()
                    AethraRow(stringResource(R.string.aethra_wallpapers_playlists), subtitle = stringResource(R.string.aethra_wallpapers_playlists_sub), icon = AethraIcons.Customize) { activity.startActivity(Intent(activity, SavedPlaylistsActivity::class.java)) }
                    AethraDivider()
                    AethraRow(stringResource(R.string.aethra_wallpapers_palette), subtitle = stringResource(R.string.aethra_wallpapers_palette_sub), icon = AethraIcons.Open) { activity.startActivity(Intent(activity, PaletteDiagnosticsActivity::class.java)) }
                }
            }
        }
    }

    // ---- overflow sheet
    val menuProfile = profiles.firstOrNull { it.id == lib.menuFor }
    if (menuProfile != null) {
        ModalBottomSheet(onDismissRequest = { lib.menuFor = null }, containerColor = c.surface, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
            Column(Modifier.navigationBarsPadding().padding(bottom = 16.dp)) {
                AethraText(menuProfile.name, Modifier.padding(horizontal = 20.dp, vertical = 8.dp), Aethra.type.heading, maxLines = 1)
                val close = { lib.menuFor = null }
                SheetAction(R.string.aethra_lib_customize, AethraIcons.Customize) { close(); lib.customize(menuProfile, state.activeId) }
                SheetAction(if (menuProfile.iconPackName == null) stringResource(R.string.aethra_lib_icon_pack) else stringResource(R.string.aethra_lib_icon_pack_change, menuProfile.iconPackName), AethraIcons.Wallpapers) { close(); lib.askIconPack(menuProfile) }
                SheetAction(if (menuProfile.iconRoutineName == null) stringResource(R.string.aethra_lib_routine_link) else stringResource(R.string.aethra_lib_routine_change, menuProfile.iconRoutineName), AethraIcons.Settings) { close(); lib.routineSetupProfileId = menuProfile.id }
                if (menuProfile.iconRoutineUri != null) SheetAction(R.string.aethra_lib_routine_unlink, AethraIcons.Open) { close(); lib.unlinkRoutine(menuProfile) }
                if (ProfileSelectionPolicy.canSaveCurrentInto(menuProfile.id, state.activeId)) SheetAction(R.string.aethra_lib_save_current, AethraIcons.Check) { close(); lib.askSaveInto(menuProfile) }
                SheetAction(R.string.aethra_lib_duplicate, AethraIcons.Layers) { close(); lib.askDuplicate(menuProfile) }
                SheetAction(R.string.aethra_lib_rename, AethraIcons.Customize) { close(); lib.askRename(menuProfile) }
                if (menuProfile.id != state.activeId) SheetAction(R.string.aethra_lib_delete, AethraIcons.Shield, danger = true) { close(); lib.delete(menuProfile, state.activeId) }
            }
        }
    }

    // ---- dialogs
    lib.dialog?.let { d ->
        var value by remember(d) { mutableStateOf(d.initial) }
        AlertDialog(
            onDismissRequest = { lib.dialog = null },
            containerColor = c.surface,
            title = { Text(d.title) },
            text = { OutlinedTextField(value, { value = it.take(100) }, label = { Text(stringResource(d.labelRes)) }, singleLine = true) },
            confirmButton = { TextButton({ lib.dialog = null; d.save(value) }) { Text(stringResource(R.string.aethra_lib_save)) } },
            dismissButton = { TextButton({ lib.dialog = null }) { Text(stringResource(R.string.aethra_lib_cancel)) } },
        )
    }
    lib.iconPackPrompt?.let { pack ->
        AlertDialog(
            onDismissRequest = { lib.iconPackPrompt = null },
            containerColor = c.surface,
            title = { Text(stringResource(R.string.aethra_lib_pack_prompt_title, pack)) },
            text = { Text(stringResource(R.string.aethra_lib_pack_prompt_text, pack)) },
            confirmButton = { TextButton({ lib.iconPackPrompt = null; lib.openThemePark() }) { Text(stringResource(R.string.aethra_lib_open_themepark)) } },
            dismissButton = { TextButton({ lib.iconPackPrompt = null }) { Text(stringResource(R.string.aethra_lib_not_now)) } },
        )
    }
    lib.routineSetupProfileId?.let { id ->
        AlertDialog(
            onDismissRequest = { lib.routineSetupProfileId = null },
            containerColor = c.surface,
            title = { Text(stringResource(R.string.aethra_lib_routine_link)) },
            text = { Text(stringResource(R.string.aethra_lib_routine_text)) },
            confirmButton = { TextButton({ lib.routineSetupProfileId = null; profiles.firstOrNull { it.id == id }?.let(lib::pickRoutine) }) { Text(stringResource(R.string.aethra_lib_routine_choose)) } },
            dismissButton = { TextButton({ lib.routineSetupProfileId = null }) { Text(stringResource(R.string.aethra_lib_not_now)) } },
        )
    }
}

@Composable
private fun Meta(text: String) {
    AethraText(text, Modifier.clip(AethraShapes.pill).background(Aethra.colors.accentWash).padding(horizontal = 10.dp, vertical = 5.dp), Aethra.type.caption, Aethra.colors.accent, maxLines = 1)
}

@Composable
private fun SheetAction(res: Int, icon: androidx.compose.ui.graphics.vector.ImageVector, danger: Boolean = false, onClick: () -> Unit) =
    SheetAction(stringResource(res), icon, danger, onClick)

@Composable
private fun SheetAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, danger: Boolean = false, onClick: () -> Unit) {
    val c = Aethra.colors
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        AethraIcon(icon, if (danger) c.danger else c.accent, size = 22.dp)
        Spacer(Modifier.width(16.dp))
        AethraText(label, style = Aethra.type.bodyStrong, color = if (danger) c.danger else c.textPrimary, maxLines = 1)
    }
}

@Composable
private fun LibraryCard(p: ProfileCard, active: Boolean, onMenu: () -> Unit, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Aethra.colors
    val ctx = LocalContext.current
    val shape = RoundedCornerShape(30.dp)
    val date = remember { SimpleDateFormat("EEEE d MMMM", Locale.getDefault()).format(Date()).replaceFirstChar { it.uppercase() } }
    val time = remember { DateFormat.getTimeFormat(ctx).format(Date()) }
    Box(
        modifier.fillMaxWidth().clip(shape).background(c.surfaceRaised)
            .border(if (active) 2.dp else 1.dp, if (active) c.accent else c.outline, shape).clickable(onClick = onClick),
    ) {
        if (p.thumb != null) Image(p.thumb, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(c.surfaceRaised, c.background))))
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x40000000), Color.Transparent, Color(0x70000000)))))
        Box(Modifier.align(Alignment.TopCenter).padding(top = 10.dp).width(70.dp).height(18.dp).clip(AethraShapes.pill).background(Color.Black))
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            AethraText(date, style = Aethra.type.bodyStrong, color = Color.White.copy(alpha = 0.92f))
            AethraText(time, style = TextStyle(fontSize = 56.sp, lineHeight = 60.sp, fontWeight = FontWeight.Light, letterSpacing = (-1).sp), color = Color.White)
        }
        Box(
            Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 8.dp).size(44.dp).clip(AethraShapes.pill).background(Color(0x55000000)).clickable(onClick = onMenu),
            contentAlignment = Alignment.Center,
        ) { AethraIcon(AethraIcons.Settings, Color.White, size = 20.dp, description = stringResource(R.string.aethra_lib_more)) }
        if (active) {
            Row(
                Modifier.align(Alignment.BottomStart).padding(16.dp).clip(AethraShapes.pill).background(c.accent).padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AethraIcon(AethraIcons.Check, c.onAccent, size = 14.dp)
                Spacer(Modifier.width(5.dp))
                AethraText(stringResource(R.string.aethra_lib_active), style = Aethra.type.label, color = c.onAccent)
            }
        }
    }
}

@Composable
private fun EmptyLibrary(lib: WallpaperLibrary) {
    val c = Aethra.colors
    Column(Modifier.fillMaxWidth().padding(horizontal = AethraSpacing.page), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AethraSurface(Modifier.fillMaxWidth(), shape = AethraShapes.hero) {
            Column(Modifier.padding(28.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AethraMark(size = 64.dp)
                AethraText(stringResource(R.string.aethra_lib_empty_title), style = Aethra.type.title)
                AethraText(stringResource(R.string.aethra_lib_empty_text), style = Aethra.type.body, color = c.textSecondary)
                AethraButton(stringResource(R.string.aethra_lib_empty_cta), { lib.openEditor() })
            }
        }
    }
}
