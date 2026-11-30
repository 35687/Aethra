package com.app.nosatmosphereeffect.ui.island

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.app.nosatmosphereeffect.island.IslandSettings
import com.app.nosatmosphereeffect.island.IslandFontFamily
import com.app.nosatmosphereeffect.island.IslandPalette
import com.app.nosatmosphereeffect.island.IslandSource
import kotlin.math.roundToInt

@Composable
fun IslandAppearanceScreen(settings: IslandSettings, onSettings: (IslandSettings) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Apariencia", style = MaterialTheme.typography.headlineSmall)
                Text("Ajusta la cápsula sin mantener animaciones en reposo.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            GlassSurface(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tipografía", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IslandFontFamily.entries.forEach { font ->
                            FilterChip(
                                selected = settings.fontFamily == font,
                                onClick = { onSettings(settings.copy(fontFamily = font)) },
                                label = { Text(when (font) {
                                    IslandFontFamily.SYSTEM -> "Sistema"
                                    IslandFontFamily.SERIF -> "Serif"
                                    IslandFontFamily.MONOSPACE -> "Mono"
                                }) }
                            )
                        }
                    }
                    Text("Color de acento", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IslandPalette.entries.forEach { palette ->
                            FilterChip(
                                selected = settings.palette == palette,
                                onClick = { onSettings(settings.copy(palette = palette)) },
                                label = { Text(palette.label) }
                            )
                        }
                    }
                }
            }
        }
        item {
            GlassSurface(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Tamaño", style = MaterialTheme.typography.titleMedium)
                    ValueSlider("Ancho", settings.widthDp.toFloat(), 96f..240f, "${settings.widthDp} dp") {
                        onSettings(settings.copy(widthDp = it.roundToInt()))
                    }
                    ValueSlider("Alto", settings.heightDp.toFloat(), 34f..80f, "${settings.heightDp} dp") {
                        onSettings(settings.copy(heightDp = it.roundToInt()))
                    }
                    ValueSlider("Escala de texto", settings.fontScale, 0.75f..1.25f, "${(settings.fontScale * 100).roundToInt()}%") {
                        onSettings(settings.copy(fontScale = it))
                    }
                }
            }
        }
        item {
            GlassSurface(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Vidrio y posición", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "El cristal combina transparencia, borde y reflejo. Android no permite refractar los píxeles de otras apps sin capturar su pantalla.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ValueSlider("Transparencia", settings.opacity, 0.25f..1f, "${(settings.opacity * 100).roundToInt()}%") {
                        onSettings(settings.copy(opacity = it))
                    }
                    ValueSlider("Reflejo", settings.glassIntensity, 0f..1f, "${(settings.glassIntensity * 100).roundToInt()}%") {
                        onSettings(settings.copy(glassIntensity = it))
                    }
                    ValueSlider("Desplazamiento horizontal", settings.horizontalOffsetDp.toFloat(), -80f..80f, "${settings.horizontalOffsetDp} dp") {
                        onSettings(settings.copy(horizontalOffsetDp = it.roundToInt()))
                    }
                    ValueSlider("Desplazamiento vertical", settings.verticalOffsetDp.toFloat(), -80f..80f, "${settings.verticalOffsetDp} dp") {
                        onSettings(settings.copy(verticalOffsetDp = it.roundToInt()))
                    }
                    ValueSlider("Redondez", settings.cornerRadiusDp.toFloat(), 12f..40f, "${settings.cornerRadiusDp} dp") {
                        onSettings(settings.copy(cornerRadiusDp = it.roundToInt()))
                    }
                }
            }
        }
        item {
            GlassSurface(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                    ToggleRow("Animaciones suaves", "Respeta Reducir movimiento de Android", settings.animateTransitions) {
                        onSettings(settings.copy(animateTransitions = it))
                    }
                    ToggleRow("Ocultar en apps a pantalla completa", "Solo usa el indicador de pantalla completa del evento; no inspecciona contenido", settings.hideOnFullscreen) {
                        onSettings(settings.copy(hideOnFullscreen = it))
                    }
                }
            }
        }
    }
}

@Composable
fun IslandPrivacyScreen(
    notificationAccess: Boolean,
    accessibilityEnabled: Boolean,
    settings: IslandSettings,
    sources: List<IslandSource>,
    onOpenNotificationSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onSettings: (IslandSettings) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Privacidad y permisos", style = MaterialTheme.typography.headlineSmall)
                Text("Atmo no se conecta a Internet. Los permisos pueden revocarse en cualquier momento.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            PermissionCard(
                title = "Acceso a notificaciones",
                description = "Permite mostrar eventos de las apps que selecciones. Los datos activos solo viven en memoria.",
                enabled = notificationAccess,
                icon = Icons.Rounded.NotificationsActive,
                actionLabel = if (notificationAccess) "Administrar en Android" else "Abrir ajustes",
                onClick = onOpenNotificationSettings
            )
        }
        item {
            PermissionCard(
                title = "Servicio de isla",
                description = "Android exige Accesibilidad para dibujar sobre la barra superior. El servicio no lee texto, ventanas ni toques de otras apps y no ejecuta gestos.",
                enabled = accessibilityEnabled,
                icon = Icons.Rounded.Lock,
                actionLabel = if (accessibilityEnabled) "Administrar en Android" else "Abrir ajustes de Accesibilidad",
                onClick = onOpenAccessibilitySettings
            )
        }
        item {
            GlassSurface(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Contenido de notificaciones", style = MaterialTheme.typography.titleMedium)
                    Text("Por defecto solo se muestran el nombre de la app y el tipo de actividad.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ToggleRow("Mostrar texto de notificaciones", "El contenido se procesa en memoria y no se guarda", settings.showNotificationText) {
                        onSettings(settings.copy(showNotificationText = it))
                    }
                }
            }
        }
        item {
            GlassSurface(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Apps permitidas", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (!notificationAccess) "Concede acceso a notificaciones para descubrir apps. La selección inicial está vacía."
                        else if (sources.isEmpty()) "Aún no se detectan apps. Recibe una notificación de la app que quieras añadir y aparecerá aquí."
                        else "Solo las apps marcadas podrán generar contenido para la isla.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            GlassSurface(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Descubrir apps", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Mientras está activo, Atmo guarda temporalmente solo el nombre y paquete de apps que publiquen una notificación. No lee títulos ni mensajes hasta que elijas una app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            onSettings(settings.copy(sourceDiscoveryEnabled = !settings.sourceDiscoveryEnabled))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = notificationAccess
                    ) {
                        Text(if (settings.sourceDiscoveryEnabled) "Detener descubrimiento" else "Iniciar descubrimiento")
                    }
                }
            }
        }
        items(sources, key = IslandSource::packageName) { source ->
            val selected = source.packageName in settings.selectedPackages
            GlassSurface(Modifier.fillMaxWidth(), radius = 18.dp) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(source.label, style = MaterialTheme.typography.titleSmall)
                        Text(source.packageName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = selected,
                        onCheckedChange = { checked ->
                            val next = if (checked) settings.selectedPackages + source.packageName
                            else settings.selectedPackages - source.packageName
                            onSettings(settings.copy(selectedPackages = next))
                        }
                    )
                }
            }
        }
        item {
            GlassSurface(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Datos que guarda Atmo", style = MaterialTheme.typography.titleMedium)
                    Text("Solo tus preferencias y la lista de apps elegidas. No guarda títulos, mensajes, acciones ni historial de actividad.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    enabled: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    actionLabel: String,
    onClick: () -> Unit
) {
    GlassSurface(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                androidx.compose.material3.Icon(icon, null, tint = if (enabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                androidx.compose.material3.Icon(
                    if (enabled) Icons.Rounded.CheckCircle else Icons.Rounded.Tune,
                    null,
                    tint = if (enabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(actionLabel) }
        }
    }
}

@Composable
private fun ValueSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, valueLabel: String, onChange: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(valueLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value.coerceIn(range.start, range.endInclusive), onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/** Opening the system settings is intentionally initiated from an explicit user action. */
fun openNotificationAccessSettings(context: Context) {
    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
}
