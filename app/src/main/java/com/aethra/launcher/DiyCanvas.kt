package com.aethra.launcher

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aethra.design.Aethra
import com.aethra.design.AethraText
import com.app.nosatmosphereeffect.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.roundToInt

@Composable
internal fun DiyCanvas(
    state: LauncherHomeState,
    page: Int,
    editing: Boolean,
    tiles: List<HomeTile>,
    apps: List<LaunchableApp>,
    tint: Int,
    open: (LaunchableApp) -> Unit,
    folder: (String) -> Unit,
    edit: () -> Unit,
    addPhoto: () -> Unit,
    addApps: () -> Unit,
    save: (LauncherHomeState) -> Unit,
) {
    val context = LocalContext.current
    val photos = state.photos.associateBy { "photo:" + it.id }
    val byKey = tiles.associateBy { it.key }
    val initial = remember(state, page) { state.canvasItems(page) }
    var items by remember(initial) { mutableStateOf(initial) }
    var selected by remember(editing) { mutableStateOf(emptySet<String>()) }
    var history by remember(editing) { mutableStateOf(emptyList<List<DiyItem>>()) }
    val currentState by rememberUpdatedState(state)
    val currentSave by rememberUpdatedState(save)
    fun persist(before: List<DiyItem>, after: List<DiyItem>, undo: Boolean = false) {
        if (before == after) return
        if (!undo) history = (history + listOf(before)).takeLast(25)
        val s = currentState
        items = after
        currentSave(s.copy(diy = s.diy + (page to after)))
    }
    fun select(key: String) {
        val group = items.members(key)
        selected = if (key in selected) selected - group else selected + group
    }
    val single = items.singleOrNull { it.key in selected }
    val selectedPhoto = single?.takeIf { it.photo }
    val accent = Aethra.colors.accent
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        val unit = minOf(maxWidth, maxHeight)
        if (page in state.playerPages) {
            Box(Modifier.fillMaxWidth().padding(start = unit * .05f, end = unit * .03f, top = maxHeight * .038f)) {
                HomePlayer()
            }
        }
        items.forEach { item ->
            key(item.key) {
                val photo = photos[item.key]
                val tile = byKey[item.key]
                val width = unit * item.width
                val height = width / item.aspect
                val isSelected = item.key in selected
                val shape = RoundedCornerShape(if (photo != null) item.radius else 31)
                val motion = Modifier.offset {
                    IntOffset((item.x * w - width.toPx() / 2).roundToInt(), (item.y * h - height.toPx() / 2).roundToInt())
                }.size(width, height).graphicsLayer { rotationZ = item.angle }
                Box(motion.then(if (isSelected) Modifier.border(2.dp, accent, shape) else Modifier),
                    contentAlignment = Alignment.Center) {
                    when {
                        photo != null -> {
                            val bitmap by produceState<Bitmap?>(null, photo.id) {
                                value = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(context.photoFile(photo.id).path) }
                            }
                            PhotoImage(photo.copy(angle = 0f, radius = item.radius), bitmap, Modifier.fillMaxSize().clickable { edit() })
                        }
                        tile is HomeTile.App -> LauncherAppIcon(tile.app, tint, width.value.roundToInt(),
                            Color.White, { open(tile.app) }, edit, showLabel = false, free = true)
                        tile is HomeTile.Folder -> FolderTile(tile.folder, apps, state.monochrome, false, false) { folder(tile.folder.id) }
                    }
                    if (editing) {
                        Box(Modifier.matchParentSize().clickable { select(item.key) })
                    }
                }
            }
        }
        if (editing) {
            // Gestures are measured on the stationary page, never on a rotating child.
            val active by rememberUpdatedState(items)
            Box(Modifier.matchParentSize().pointerInput(w, h, initial) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    val before = active
                    val hit = before.lastOrNull { it.contains(down.position.x, down.position.y, w, h) }
                    var changing = false
                    var distance = 0f
                    do {
                        val event = awaitPointerEvent()
                        val pan = event.calculatePan()
                        val zoom = event.calculateZoom()
                        val rotation = event.calculateRotation()
                        distance += pan.getDistance()
                        if (!changing && (distance > viewConfiguration.touchSlop || event.changes.size > 1)) {
                            if (hit != null && hit.key !in selected) selected = before.members(hit.key)
                            changing = true
                        }
                        if (changing && selected.isNotEmpty()) {
                            items = items.transform(selected, w, h, pan.x, pan.y, zoom, rotation)
                        }
                        event.changes.forEach { it.consume() }
                    } while (event.changes.any { it.pressed })
                    if (changing) persist(before, items)
                    else if (hit == null) selected = emptySet() else select(hit.key)
                }
            })
            val low = selected.isNotEmpty() && items.filter { it.key in selected }.all { it.y < .28f }
            Column(
                Modifier.align(if (low) Alignment.BottomCenter else Alignment.TopCenter)
                    .padding(8.dp).background(Color(0xED191A20), RoundedCornerShape(24.dp)).padding(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (selected.isEmpty()) {
                            EditAction(stringResource(R.string.home_apps), addApps)
                            EditAction(stringResource(R.string.home_photo), addPhoto)
                        } else {
                            if (selected.size > 1) {
                                val groups = items.filter { it.key in selected }.map { it.group }.distinct()
                                val grouped = groups.singleOrNull() != null
                                EditAction(stringResource(if (grouped) R.string.home_ungroup else R.string.home_group)) {
                                    val id = if (grouped) null else UUID.randomUUID().toString()
                                    persist(items, items.map { if (it.key in selected) it.copy(group = id) else it })
                                    selected = emptySet()
                                }
                            }
                            EditAction("−") { persist(items, items.transform(selected, w, h, scale = .92f)) }
                            EditAction("+") { persist(items, items.transform(selected, w, h, scale = 1.08f)) }
                            EditAction("−5°") { persist(items, items.transform(selected, w, h, rotation = -5f)) }
                            EditAction("+5°") { persist(items, items.transform(selected, w, h, rotation = 5f)) }
                            EditAction(stringResource(R.string.home_front)) { persist(items, items.sortedBy { it.key in selected }) }
                            if (single != null) EditAction(stringResource(R.string.home_unpin)) {
                                val updated = if (single.photo) state.copy(photos = state.photos - photos.getValue(single.key))
                                    else state.toggleTile(single.key)
                                save(updated.copy(diy = state.diy + (page to items - single)))
                                photos[single.key]?.let { context.photoFile(it.id).delete() }
                                selected = emptySet()
                                history = emptyList()
                            }
                        }
                        if (history.isNotEmpty()) EditAction(stringResource(R.string.home_undo)) {
                            persist(items, history.last(), true)
                            history = history.dropLast(1)
                            selected = emptySet()
                        }
                    }
                    EditAction(stringResource(R.string.aethra_launcher_done), edit)
                }
                if (selectedPhoto != null) {
                    fun replace(value: DiyItem) { items = items.map { if (it.key == value.key) value else it } }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AethraText(stringResource(R.string.home_corners), style = Aethra.type.caption, color = Color.White)
                        Slider(selectedPhoto.radius.toFloat(), { replace(selectedPhoto.copy(radius = it.roundToInt())) },
                            Modifier.weight(1f), valueRange = 0f..50f, onValueChangeFinished = { persist(initial, items) })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AethraText(stringResource(R.string.home_ratio), style = Aethra.type.caption, color = Color.White)
                        Slider(selectedPhoto.aspect, { replace(selectedPhoto.copy(aspect = it)) },
                            Modifier.weight(1f), valueRange = .6f..3f, onValueChangeFinished = { persist(initial, items) })
                    }
                } else AethraText(stringResource(R.string.home_diy_hint), Modifier.padding(8.dp), Aethra.type.caption, Color.White)
            }
        }
    }
}
