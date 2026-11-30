package com.app.nosatmosphereeffect.ui.island

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    radius: Dp = 26.dp,
    fillAlpha: Float = 0.74f,
    glassIntensity: Float = 0.65f,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    val intensity = glassIntensity.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .shadow(18.dp, shape, ambientColor = Color(0x6644DDF4), spotColor = Color(0x553E92B5))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = (0.04f + 0.14f * intensity) * fillAlpha),
                        Color(0xFF1A2733).copy(alpha = 0.92f * fillAlpha),
                        Color(0xFF0D141C).copy(alpha = 0.96f * fillAlpha)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.18f + 0.34f * intensity),
                        Color(0xFF82E6FF).copy(alpha = 0.04f + 0.16f * intensity),
                        Color.White.copy(alpha = 0.04f + 0.08f * intensity)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}
