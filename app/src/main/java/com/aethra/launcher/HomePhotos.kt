package com.aethra.launcher

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aethra.design.Aethra
import com.aethra.design.AethraText
import com.app.nosatmosphereeffect.R
import java.io.File
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal fun Context.photoFile(id: String) = File(noBackupFilesDir, "home-$id.jpg")

internal fun Context.importPhoto(uri: Uri): String {
    val id = UUID.randomUUID().toString()
    val bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { decoder, info, _ ->
        val size = info.size
        val scale = 1024f / maxOf(size.width, size.height)
        if (scale < 1f) decoder.setTargetSize(
            (size.width * scale).roundToInt().coerceAtLeast(1),
            (size.height * scale).roundToInt().coerceAtLeast(1),
        )
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
    }
    val file = photoFile(id)
    try {
        file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it)) }
    } catch (e: Exception) {
        file.delete()
        throw e
    } finally {
        bitmap.recycle()
    }
    return id
}

@Composable
internal fun PhotoImage(photo: HomePhoto, bitmap: Bitmap?, modifier: Modifier) {
    Box(modifier.rotate(photo.angle).clip(RoundedCornerShape(photo.radius)), contentAlignment = Alignment.Center) {
        if (bitmap != null) {
            Image(bitmap.asImageBitmap(), stringResource(R.string.home_photo), Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            AethraText(stringResource(R.string.home_photo), Modifier.background(Aethra.colors.surface).padding(8.dp))
        }
    }
}

@Composable
internal fun PhotoLayer(photos: List<HomePhoto>, update: (List<HomePhoto>) -> Unit) {
    val context = LocalContext.current
    val latestUpdate by rememberUpdatedState(update)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        photos.forEach { photo ->
            key(photo.id) {
                val bitmap by produceState<Bitmap?>(null, photo.id) {
                    value = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(context.photoFile(photo.id).path) }
                }
                var draft by remember(photo) { mutableStateOf(photo) }
                var dialog by remember { mutableStateOf(false) }
                val w = minOf(maxWidth * draft.width, maxHeight * draft.aspect)
                val h = w / draft.aspect
                val dx = maxWidth - w
                val dy = maxHeight - h
                val commit = { latestUpdate(photos.map { if (it.id == draft.id) draft else it }) }
                Box(
                    Modifier.offset { IntOffset((dx.toPx() * draft.x).roundToInt(), (dy.toPx() * draft.y).roundToInt()) }
                        .size(w, h)
                        .pointerInput(photo, dx, dy, photos) {
                            detectDragGesturesAfterLongPress(
                                onDragCancel = { draft = photo },
                                onDragEnd = commit,
                            ) { change, delta ->
                                change.consume()
                                draft = draft.moved(delta.x / dx.toPx().coerceAtLeast(1f), delta.y / dy.toPx().coerceAtLeast(1f))
                            }
                        }
                        .clickable(onClickLabel = stringResource(R.string.home_edit_photo)) { dialog = true },
                ) {
                    PhotoImage(draft, bitmap, Modifier.fillMaxSize())
                }
                if (dialog) {
                    val cancel = { draft = photo; dialog = false }
                    AlertDialog(
                        onDismissRequest = cancel,
                        title = {
                            Box(Modifier.fillMaxWidth().height(132.dp), contentAlignment = Alignment.Center) {
                                PhotoImage(draft, bitmap, Modifier.heightIn(max = 108.dp).widthIn(max = 180.dp).aspectRatio(draft.aspect))
                            }
                        },
                        text = {
                            Column(Modifier.verticalScroll(rememberScrollState())) {
                                PhotoSlider(R.string.home_width, draft.width, .18f.. .85f) { draft = draft.copy(width = it) }
                                PhotoSlider(R.string.home_ratio, draft.aspect, .6f..3f) { draft = draft.copy(aspect = it) }
                                PhotoSlider(R.string.home_angle, draft.angle, -45f..45f) { draft = draft.copy(angle = it) }
                                PhotoSlider(R.string.home_corners, draft.radius.toFloat(), 0f..50f) { draft = draft.copy(radius = it.roundToInt()) }
                                PhotoSlider(R.string.home_x, draft.x, 0f..1f) { draft = draft.copy(x = it) }
                                PhotoSlider(R.string.home_y, draft.y, 0f..1f) { draft = draft.copy(y = it) }
                                TextButton(onClick = {
                                    latestUpdate(photos - photo)
                                    context.photoFile(photo.id).delete()
                                }) { Text(stringResource(R.string.home_delete_photo)) }
                            }
                        },
                        confirmButton = { TextButton(onClick = { commit(); dialog = false }) { Text(stringResource(R.string.aethra_launcher_done)) } },
                        dismissButton = { TextButton(onClick = cancel) { Text(stringResource(R.string.aethra_launcher_cancel)) } },
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoSlider(label: Int, value: Float, range: ClosedFloatingPointRange<Float>, change: (Float) -> Unit) {
    AethraText(stringResource(label), style = Aethra.type.caption)
    Slider(value, change, valueRange = range)
}
