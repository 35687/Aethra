package com.aethra.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.palette.graphics.Palette
import com.app.nosatmosphereeffect.profiles.ProfileLibrary
import com.app.nosatmosphereeffect.storage.WallpaperStorageCoordinator

internal data class ProfileCard(
    val id: String,
    val name: String,
    val thumb: ImageBitmap?,
    val iconPackName: String? = null,
    val iconRoutineUri: String? = null,
    val iconRoutineName: String? = null,
)

internal data class WallpaperState(val profiles: List<ProfileCard>, val activeId: String?, val seed: Color?) {
    val active: ProfileCard? get() = profiles.firstOrNull { it.id == activeId }
    companion object { val Empty = WallpaperState(emptyList(), null, null) }
}

/** Read-only view over the existing wallpaper profiles. Never creates or modifies a profile. Call off the main thread. */
internal object WallpaperRepo {
    /** @param ensureInitial creates the first profile from the current wallpaper when none exists, like the old gallery did. */
    fun load(context: Context, ensureInitial: Boolean = false): WallpaperState = runCatching {
        val (list, active) = WallpaperStorageCoordinator.runExclusive {
            if (ensureInitial) ProfileLibrary.ensureInitialProfile(context)
            ProfileLibrary.list(context) to ProfileLibrary.activeId(context)
        }
        var seed: Color? = null
        val cards = list.map { p ->
            val bmp = decode(p.image)
            if (p.id == active && bmp != null) seed = dominant(bmp)
            ProfileCard(p.id, p.name, bmp?.asImageBitmap(), p.iconPackName, p.iconRoutineUri, p.iconRoutineName)
        }
        WallpaperState(cards, active, seed)
    }.getOrDefault(WallpaperState.Empty)

    private fun decode(file: java.io.File): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        val opts = BitmapFactory.Options().apply { inSampleSize = maxOf(1, minOf(bounds.outWidth / 360, bounds.outHeight / 620)) }
        BitmapFactory.decodeFile(file.absolutePath, opts)
    }.getOrNull()

    private fun dominant(bmp: Bitmap): Color? = runCatching {
        val p = Palette.from(bmp).maximumColorCount(16).generate()
        val rgb = p.vibrantSwatch?.rgb ?: p.lightVibrantSwatch?.rgb ?: p.dominantSwatch?.rgb
        rgb?.let { Color(it or (0xFF shl 24)) }
    }.getOrNull()
}
