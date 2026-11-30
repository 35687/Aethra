package com.app.nosatmosphereeffect.ui.island

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.util.Date
import com.app.nosatmosphereeffect.island.IslandEvent
import com.app.nosatmosphereeffect.island.IslandSettings

@Composable
fun IslandHomeScreen(
    settings: IslandSettings,
    events: List<IslandEvent>,
    notificationAccess: Boolean,
    accessibilityEnabled: Boolean,
    onSettings: (IslandSettings) -> Unit,
    onAppearance: () -> Unit,
    onPrivacy: () -> Unit
) {
    var expandedPreview by remember { mutableStateOf(true) }
    var sample by remember { mutableStateOf(0) }
    val previewFont = when (settings.fontFamily) {
        com.app.nosatmosphereeffect.island.IslandFontFamily.SYSTEM -> FontFamily.SansSerif
        com.app.nosatmosphereeffect.island.IslandFontFamily.SERIF -> FontFamily.Serif
        com.app.nosatmosphereeffect.island.IslandFontFamily.MONOSPACE -> FontFamily.Monospace
    }
    val accentColor = Color(settings.palette.argb)
    val samples = listOf(
        "Música en reproducción" to Icons.Rounded.MusicNote,
        "Mensaje nuevo" to Icons.Rounded.NotificationsActive,
        "Temporizador" to Icons.Rounded.Timer
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ATMO", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Island", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = onAppearance) {
                Icon(Icons.Rounded.Tune, null, Modifier.size(17.dp))
                Text("  Ajustar")
            }
            Surface(
                shape = CircleShape,
                color = if (settings.enabled && accessibilityEnabled) Color(0x223DE0C1) else Color(0x22FFFFFF),
                contentColor = if (settings.enabled && accessibilityEnabled) Color(0xFF8CF2D5) else MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(if (settings.enabled && accessibilityEnabled) Color(0xFF67E7C4) else Color(0xFF8996A1)))
                    Text(if (settings.enabled && accessibilityEnabled) "ACTIVA" else "VISTA PREVIA", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }

        Text(
            "Actividades importantes, reunidas en una cápsula discreta.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        GlassSurface(Modifier.fillMaxWidth().weight(1f).animateContentSize(), radius = 34.dp) {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x332E89A7), Color.Transparent, Color(0x224A62B9))))) {
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(android.text.format.DateFormat.format("EEEE, d MMMM", Date()).toString(), color = Color.White.copy(alpha = 0.76f), style = MaterialTheme.typography.bodySmall)
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(17.dp))
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("9:41", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Light, color = Color.White, fontFamily = previewFont)
                    Text("Vista previa · pantalla principal", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.58f))
                    Spacer(Modifier.height(24.dp))

                    GlassSurface(
                        modifier = Modifier
                            .width(maxOf(settings.widthDp, if (expandedPreview) 220 else settings.widthDp).coerceAtMost(270).dp)
                            .offset(x = settings.horizontalOffsetDp.dp, y = settings.verticalOffsetDp.dp),
                        fillAlpha = settings.opacity,
                        glassIntensity = settings.glassIntensity,
                        radius = settings.cornerRadiusDp.dp
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(Modifier.size(28.dp), shape = CircleShape, color = Color(0xFF172A35)) {
                                    Icon(samples[sample].second, null, tint = accentColor, modifier = Modifier.padding(6.dp))
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(if (events.isNotEmpty()) events.first().appLabel else "Atmo Island", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    Text(
                                        if (events.isNotEmpty()) (events.first().title ?: "Actividad en curso") else samples[sample].first,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Alternar vista", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            AnimatedVisibility(expandedPreview, enter = fadeIn(), exit = fadeOut()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        if (events.isNotEmpty()) events.first().text ?: "Contenido oculto por privacidad" else "La cápsula se adapta a lo que está pasando.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.78f),
                                        maxLines = 2
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(shape = RoundedCornerShape(20.dp), color = Color(0x2234D6F0)) {
                                            Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                Icon(Icons.Rounded.PlayArrow, null, Modifier.size(16.dp), tint = accentColor)
                                                Text("Abrir actividad", style = MaterialTheme.typography.labelSmall, color = accentColor)
                                            }
                                        }
                                        if (events.size > 1) Text("+${events.size - 1}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { expandedPreview = !expandedPreview }) {
                        Text(if (expandedPreview) "Ver estado compacto" else "Ver estado expandido")
                    }
                    TextButton(onClick = { sample = (sample + 1) % samples.size }) {
                        Icon(Icons.Rounded.Bolt, null, Modifier.size(16.dp)); Text("  Probar otro ejemplo")
                    }
                }
            }
        }

        GlassSurface(Modifier.fillMaxWidth(), radius = 24.dp) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.Bolt, null, tint = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f)) {
                        Text("Activar Atmo Island", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Los permisos se activan por separado.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = settings.enabled,
                        onCheckedChange = { onSettings(settings.copy(enabled = it)) }
                    )
                }
                if (!notificationAccess || !accessibilityEnabled) {
                    Text(
                        buildString {
                            if (!notificationAccess) append("Falta acceso a notificaciones.")
                            if (!notificationAccess && !accessibilityEnabled) append(" ")
                            if (!accessibilityEnabled) append("Falta activar el servicio de isla en Accesibilidad.")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(onClick = onPrivacy, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Settings, null); Text("  Configurar permisos")
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                        Text("Permisos listos · tu bloqueo Samsung queda intacto", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
