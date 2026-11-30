package com.aethra.shell

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aethra.design.Aethra
import com.aethra.design.AethraText
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Stylised phone showing the active wallpaper, the island capsule and the current time.
 * It is a preview of the composition, not a render of the live wallpaper engine: the engine draws its own clock.
 */
@Composable
fun AethraDevicePreview(wallpaper: ImageBitmap?, modifier: Modifier = Modifier) {
    val c = Aethra.colors
    val shape = RoundedCornerShape(26.dp)
    val time = remember { LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) }
    Box(
        modifier
            .aspectRatio(9f / 19.5f)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(c.surfaceRaised, c.background)))
            .border(1.5.dp, c.textTertiary.copy(alpha = 0.55f), shape),
    ) {
        if (wallpaper != null) {
            Image(wallpaper, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(c.accent.copy(alpha = 0.22f), Color.Transparent))))
        }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x33000000), Color.Transparent, Color(0x55000000)))))
        Box(Modifier.align(Alignment.TopCenter).padding(top = 8.dp).fillMaxWidth(0.3f).height(9.dp).clip(RoundedCornerShape(50)).background(Color.Black))
        AethraText(
            time,
            Modifier.align(Alignment.TopCenter).padding(top = 52.dp),
            TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Light, letterSpacing = (-0.5).sp),
            Color.White,
        )
        Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).fillMaxWidth(0.34f).height(3.dp).clip(RoundedCornerShape(50)).background(Color(0x99FFFFFF)))
    }
}
