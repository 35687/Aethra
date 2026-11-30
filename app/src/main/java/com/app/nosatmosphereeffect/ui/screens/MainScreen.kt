package com.app.nosatmosphereeffect.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import com.aethra.design.Aethra
import com.aethra.design.AethraButton
import com.aethra.design.AethraButtonKind
import com.aethra.design.AethraDivider
import com.aethra.design.AethraIcons
import com.aethra.design.AethraRow
import com.aethra.design.AethraSectionLabel
import com.aethra.design.AethraShapes
import com.aethra.design.AethraSurface
import com.aethra.design.AethraSwitch
import com.aethra.design.AethraText
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.app.nosatmosphereeffect.R
import com.app.nosatmosphereeffect.wallpaper.AlwaysAppliedTarget
import com.app.nosatmosphereeffect.wallpaper.WallpaperBehaviorSettings
import com.app.nosatmosphereeffect.ui.components.AtmoAnimatedIconButton
import com.app.nosatmosphereeffect.ui.components.AtmoChip
import com.app.nosatmosphereeffect.ui.components.AtmoIconMotion
import com.app.nosatmosphereeffect.ui.components.AtmoOutlinedButton
import com.app.nosatmosphereeffect.ui.components.AtmoPrimaryButton
import com.app.nosatmosphereeffect.ui.components.AtmoReveal
import com.app.nosatmosphereeffect.ui.components.AtmoShapeBadge
import com.app.nosatmosphereeffect.ui.components.LivePulseDot
import com.app.nosatmosphereeffect.ui.components.effectFamilyIcon
import com.app.nosatmosphereeffect.ui.components.AtmoSegmentedControl
import com.app.nosatmosphereeffect.ui.components.AtmoSettingsGroup
import com.app.nosatmosphereeffect.ui.components.AtmoTonalButton
import com.app.nosatmosphereeffect.ui.components.SettingSwitchRow
import com.app.nosatmosphereeffect.ui.components.WallpaperTransitionPreview
import com.app.nosatmosphereeffect.ui.model.EffectCatalog
import com.app.nosatmosphereeffect.ui.model.RendererStatusUiModel
import com.app.nosatmosphereeffect.ui.preview.EffectPreviewSettingsMode
import com.aethra.design.AethraThemeMode
import com.app.nosatmosphereeffect.ui.theme.AtmoMotion
import com.app.nosatmosphereeffect.ui.theme.LocalAtmoExpressive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    wallpaperActive: Boolean,
    statusText: String,
    isSamsungDevice: Boolean,
    activeEffectId: String?,
    previewBitmap: ImageBitmap?,
    isPlaylistMode: Boolean,
    isThemePlaylistMode: Boolean,
    syncColors: Boolean,
    wallpaperBehavior: WallpaperBehaviorSettings,
    onSyncColorsChange: (Boolean) -> Unit,
    themeMode: AethraThemeMode,
    onThemeModeChange: (AethraThemeMode) -> Unit,
    adaptiveAccent: Boolean,
    onAdaptiveAccentChange: (Boolean) -> Unit,
    onSetupWallpaper: () -> Unit,
    onChangeEffect: () -> Unit,
    onPickSingleImage: () -> Unit,
    onPickMultipleImages: () -> Unit,
    onPickThemePlaylists: () -> Unit,
    onEditExistingPlaylist: () -> Unit,
    onOpenSavedPlaylists: (() -> Unit)? = null,
    onOpenProfiles: () -> Unit = {},
    onPickFolderPlaylist: (() -> Unit)? = null,
    onAdvancedSettings: () -> Unit,
    onTitleTap: () -> Unit,
    rendererStatus: RendererStatusUiModel? = null
) {
    var showImageSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showAdaptiveClockSheet by remember { mutableStateOf(false) }

    val c = Aethra.colors
    Column(Modifier.fillMaxSize().background(c.background)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 24.dp, end = 12.dp, top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AethraText(
                stringResource(R.string.aethra_wallpapers_editor),
                Modifier.weight(1f).clickable(onClick = onTitleTap),
                Aethra.type.title, maxLines = 1
            )
            if (isSamsungDevice) HeaderIcon(Icons.AutoMirrored.Rounded.Help, stringResource(R.string.main_samsung_clock_setup)) { showAdaptiveClockSheet = true }
            HeaderIcon(Icons.Rounded.Settings, stringResource(R.string.main_appearance_settings)) { showSettingsSheet = true }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().widthIn(max = 760.dp).align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState()).navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (wallpaperActive) {
                ActiveWallpaperPanel(
                    effectId = activeEffectId ?: "ATMOSPHERE",
                    previewBitmap = previewBitmap,
                    isPlaylistMode = isPlaylistMode,
                    isThemePlaylistMode = isThemePlaylistMode,
                    wallpaperBehavior = wallpaperBehavior,
                    onChangeEffect = onChangeEffect,
                    onChangeImage = { showImageSheet = true }
                )
            } else {
                EmptyWallpaperPanel(statusText = statusText, onSetupWallpaper = onSetupWallpaper)
            }

            AethraButton(
                stringResource(R.string.aethra_nav_wallpapers), onOpenProfiles, Modifier.fillMaxWidth(),
                AethraButtonKind.Secondary, AethraIcons.Wallpapers
            )

            if (wallpaperActive) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AethraSectionLabel(stringResource(R.string.aethra_editor_group))
                    AethraSurface(Modifier.fillMaxWidth()) {
                        Column {
                            AethraRow(
                                stringResource(R.string.main_sync_colors),
                                subtitle = stringResource(
                                    if (isPlaylistMode) {
                                        if (isThemePlaylistMode) R.string.main_sync_colors_theme else R.string.main_sync_colors_playlist
                                    } else R.string.main_sync_colors_single
                                ),
                                trailing = { AethraSwitch(syncColors, onSyncColorsChange) },
                                onClick = { onSyncColorsChange(!syncColors) },
                            )
                            AethraDivider()
                            AethraRow(
                                stringResource(R.string.main_fine_tune),
                                icon = AethraIcons.Customize,
                                onClick = onAdvancedSettings,
                            )
                        }
                    }
                }
            }

            if (rendererStatus != null) RendererStatusFooter(status = rendererStatus)
        }
    }

    if (showImageSheet) {
        WallpaperModeSheet(
            title = stringResource(R.string.main_wallpaper_image),
            isPlaylistMode = isPlaylistMode,
            isThemePlaylistMode = isThemePlaylistMode,
            onDismiss = { showImageSheet = false },
            onPickSingle = { showImageSheet = false; onPickSingleImage() },
            onPickMultiple = { showImageSheet = false; onPickMultipleImages() },
            onPickThemePlaylists = { showImageSheet = false; onPickThemePlaylists() },
            onEditExisting = { showImageSheet = false; onEditExistingPlaylist() },
            onOpenSaved = onOpenSavedPlaylists?.let { open ->
                { showImageSheet = false; open() }
            },
            onPickFolder = onPickFolderPlaylist?.let { pick ->
                { showImageSheet = false; pick() }
            }
        )
    }

    if (showSettingsSheet) {
        AppearanceSettingsSheet(
            themeMode = themeMode,
            adaptiveAccent = adaptiveAccent,
            onThemeModeChange = onThemeModeChange,
            onAdaptiveAccentChange = onAdaptiveAccentChange,
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showAdaptiveClockSheet) {
        SamsungAdaptiveClockSheet(
            wallpaperActive = wallpaperActive,
            activeEffectId = activeEffectId,
            isPlaylistMode = isPlaylistMode,
            onDismiss = { showAdaptiveClockSheet = false }
        )
    }
}

@Composable
fun RendererStatusFooter(
    status: RendererStatusUiModel,
    modifier: Modifier = Modifier
) {
    val vulkanActive = status.isVulkanActive
    val containerColor by animateColorAsState(
        targetValue = if (vulkanActive) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        label = "rendererStatusContainer"
    )

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(if (LocalAtmoExpressive.current) 28.dp else 18.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        AnimatedContent(
            targetState = status,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "rendererStatusContent"
        ) { currentStatus ->
            val active = currentStatus.isVulkanActive
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (active) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Memory,
                        contentDescription = null,
                        tint = if (active) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.renderer_status_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (active) {
                            stringResource(R.string.renderer_vulkan_active)
                        } else {
                            stringResource(R.string.renderer_opengl_active)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (active) {
                            stringResource(
                                R.string.renderer_vulkan_version,
                                currentStatus.vulkanVersion.orEmpty()
                            )
                        } else if (currentStatus.fallbackReason != null) {
                            stringResource(
                                R.string.renderer_vulkan_fallback_reason,
                                currentStatus.fallbackReason
                            )
                        } else {
                            stringResource(R.string.renderer_current_wallpaper_renderer)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(12.dp))
                AtmoChip(
                    text = stringResource(
                        if (active) {
                            R.string.renderer_backend_vulkan
                        } else {
                            R.string.renderer_backend_opengl
                        }
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SamsungAdaptiveClockSheet(
    wallpaperActive: Boolean,
    activeEffectId: String?,
    isPlaylistMode: Boolean,
    onDismiss: () -> Unit
) {
    val effect = EffectCatalog.find(activeEffectId)
    val originalFirst = EffectCatalog.startsFromOriginalWallpaper(activeEffectId)
    val compatible = wallpaperActive && !isPlaylistMode && originalFirst
    val resources = LocalResources.current
    val compatibleEffectNames = remember(resources) {
        EffectCatalog.items
            .filter { EffectCatalog.startsFromOriginalWallpaper(it.id) }
            .joinToString { resources.getString(it.title) }
    }
    val effectTitle = stringResource(effect.title)
    val statusTitle: String
    val statusMessage: String
    when {
        !wallpaperActive -> {
            statusTitle = stringResource(R.string.samsung_status_choose_title)
            statusMessage = stringResource(R.string.samsung_status_choose_message)
        }
        isPlaylistMode -> {
            statusTitle = stringResource(R.string.samsung_status_single_title)
            statusMessage = stringResource(R.string.samsung_status_single_message)
        }
        !originalFirst -> {
            statusTitle = stringResource(R.string.samsung_status_direction_title)
            statusMessage = stringResource(R.string.samsung_status_direction_message, effectTitle)
        }
        else -> {
            statusTitle = stringResource(R.string.samsung_status_ready_title)
            statusMessage = stringResource(R.string.samsung_status_ready_message, effectTitle)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AtmoShapeBadge(icon = Icons.Rounded.Schedule, active = true, size = 46.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(stringResource(R.string.samsung_title), style = MaterialTheme.typography.headlineSmall)
                    Text(
                        stringResource(R.string.samsung_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                stringResource(R.string.samsung_intro),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (compatible) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (compatible) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                        contentDescription = null,
                        tint = if (compatible) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                    Column(Modifier.weight(1f)) {
                        Text(statusTitle, style = MaterialTheme.typography.titleMedium)
                        Text(
                            statusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AdaptiveClockStep(
                    number = 1,
                    icon = Icons.Rounded.Home,
                    title = stringResource(R.string.samsung_step1_title),
                    message = stringResource(R.string.samsung_step1_message)
                )
                AdaptiveClockStep(
                    number = 2,
                    icon = Icons.Rounded.Lock,
                    title = stringResource(R.string.samsung_step2_title),
                    message = stringResource(R.string.samsung_step2_message)
                )
                AdaptiveClockStep(
                    number = 3,
                    icon = Icons.Rounded.Schedule,
                    title = stringResource(R.string.samsung_step3_title),
                    message = stringResource(R.string.samsung_step3_message)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(stringResource(R.string.samsung_compatible_effects), style = MaterialTheme.typography.titleMedium)
                Text(
                    compatibleEffectNames,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    stringResource(R.string.samsung_no_playlists),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            AtmoPrimaryButton(
                text = stringResource(R.string.common_got_it),
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AdaptiveClockStep(
    number: Int,
    icon: ImageVector,
    title: String,
    message: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        number.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 1.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HeaderIcon(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp).clip(AethraShapes.pill).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, description, tint = Aethra.colors.textSecondary, modifier = Modifier.size(22.dp)) }
}

/** The preview is phone shaped and as large as the screen allows; the effect and image buttons sit right under it. */
@Composable
private fun LargePreview(effectId: String, bitmap: ImageBitmap?, mode: EffectPreviewSettingsMode) {
    val c = Aethra.colors
    val height = (LocalConfiguration.current.screenHeightDp * 0.42f).coerceIn(240f, 460f).dp
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(Modifier.height(height).aspectRatio(0.62f).clip(AethraShapes.hero).border(1.dp, c.outline, AethraShapes.hero)) {
            WallpaperTransitionPreview(effectId = effectId, wallpaper = bitmap, settingsMode = mode, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun ActiveWallpaperPanel(
    effectId: String,
    previewBitmap: ImageBitmap?,
    isPlaylistMode: Boolean,
    isThemePlaylistMode: Boolean,
    wallpaperBehavior: WallpaperBehaviorSettings,
    onChangeEffect: () -> Unit,
    onChangeImage: () -> Unit
) {
    val c = Aethra.colors
    val effect = EffectCatalog.find(effectId)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            LivePulseDot(color = c.accent)
            Spacer(Modifier.width(8.dp))
            AethraText(
                stringResource(
                    when {
                        isThemePlaylistMode -> R.string.main_active_theme_playlists
                        isPlaylistMode -> R.string.main_active_playlist
                        else -> R.string.main_active_wallpaper
                    }
                ),
                Modifier.weight(1f), Aethra.type.bodyStrong, maxLines = 1
            )
            AethraText(
                stringResource(
                    when {
                        isThemePlaylistMode -> R.string.main_chip_light_dark
                        isPlaylistMode -> R.string.main_chip_playlist
                        else -> R.string.main_chip_single
                    }
                ),
                Modifier.clip(AethraShapes.pill).background(c.accentWash).padding(horizontal = 10.dp, vertical = 5.dp),
                Aethra.type.caption, c.accent, maxLines = 1
            )
        }

        LargePreview(effectId, previewBitmap, EffectPreviewSettingsMode.SAVED_ACTIVE)

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AethraText(stringResource(effect.title), style = Aethra.type.display, maxLines = 2)
            AethraText(
                if (wallpaperBehavior.transitionsEnabled) {
                    stringResource(effect.transition, stringResource(effect.name))
                } else {
                    stringResource(
                        when (wallpaperBehavior.alwaysAppliedTarget) {
                            AlwaysAppliedTarget.HOME -> R.string.main_always_home
                            AlwaysAppliedTarget.LOCK -> R.string.main_always_lock
                            AlwaysAppliedTarget.BOTH -> R.string.main_always_both
                        }
                    )
                },
                style = Aethra.type.body, color = c.textSecondary
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AethraButton(stringResource(R.string.main_button_effect), onChangeEffect, Modifier.weight(1f), AethraButtonKind.Primary, AethraIcons.Layers)
            AethraButton(stringResource(R.string.main_button_image), onChangeImage, Modifier.weight(1f), AethraButtonKind.Secondary, AethraIcons.Wallpapers)
        }
    }
}

@Composable
private fun EmptyWallpaperPanel(statusText: String, onSetupWallpaper: () -> Unit) {
    val c = Aethra.colors
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        LargePreview("ATMOSPHERE", null, EffectPreviewSettingsMode.EFFECT_DEFAULTS)
        AethraText(stringResource(R.string.main_create_wallpaper), style = Aethra.type.display)
        AethraText(statusText, style = Aethra.type.body, color = c.textSecondary)
        AethraButton(stringResource(R.string.main_choose_effect_image), onSetupWallpaper, Modifier.fillMaxWidth(), AethraButtonKind.Primary, AethraIcons.Wallpapers)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppearanceSettingsSheet(
    themeMode: AethraThemeMode,
    adaptiveAccent: Boolean,
    onThemeModeChange: (AethraThemeMode) -> Unit,
    onAdaptiveAccentChange: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    // Same settings as Aethra > Settings > Appearance: one source of truth for the whole app.
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(stringResource(R.string.appearance_title), style = MaterialTheme.typography.headlineSmall)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.appearance_theme), style = MaterialTheme.typography.titleMedium)
                AtmoSegmentedControl(
                    options = listOf(
                        stringResource(R.string.aethra_theme_adaptive),
                        stringResource(R.string.aethra_theme_dark),
                        stringResource(R.string.aethra_theme_amoled),
                        stringResource(R.string.aethra_theme_light)
                    ),
                    selectedIndex = themeMode.ordinal,
                    onSelected = { onThemeModeChange(AethraThemeMode.entries[it]) }
                )
            }
            SettingSwitchRow(
                title = stringResource(R.string.aethra_settings_accent),
                subtitle = stringResource(R.string.aethra_settings_accent_sub),
                checked = adaptiveAccent,
                onCheckedChange = onAdaptiveAccentChange
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperModeSheet(
    title: String = stringResource(R.string.mode_title),
    isPlaylistMode: Boolean = false,
    isThemePlaylistMode: Boolean = false,
    onDismiss: () -> Unit,
    onPickSingle: () -> Unit,
    onPickMultiple: () -> Unit,
    onPickThemePlaylists: () -> Unit,
    onEditExisting: (() -> Unit)? = null,
    onOpenSaved: (() -> Unit)? = null,
    onPickFolder: (() -> Unit)? = null
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 18.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
            )
            ModeOption(
                title = stringResource(R.string.mode_single),
                subtitle = stringResource(R.string.mode_single_subtitle),
                icon = Icons.Rounded.Image,
                onClick = onPickSingle
            )
            ModeOption(
                title = stringResource(if (isPlaylistMode) R.string.mode_new_playlist else R.string.mode_playlist),
                subtitle = stringResource(R.string.mode_playlist_subtitle),
                icon = Icons.Rounded.Collections,
                onClick = onPickMultiple
            )
            if (onPickFolder != null) {
                ModeOption(
                    title = stringResource(R.string.mode_folder),
                    subtitle = stringResource(R.string.mode_folder_subtitle),
                    icon = Icons.Rounded.Folder,
                    onClick = onPickFolder
                )
            }
            ModeOption(
                title = stringResource(if (isThemePlaylistMode) R.string.mode_new_theme else R.string.mode_theme),
                subtitle = stringResource(R.string.mode_theme_subtitle),
                icon = Icons.Rounded.Brightness6,
                onClick = onPickThemePlaylists
            )
            if (isPlaylistMode && onEditExisting != null) {
                ModeOption(
                    title = if (isThemePlaylistMode) {
                        stringResource(R.string.mode_edit_theme)
                    } else {
                        stringResource(R.string.mode_edit_playlist)
                    },
                    subtitle = stringResource(R.string.mode_edit_subtitle),
                    icon = Icons.Rounded.Edit,
                    onClick = onEditExisting
                )
            }
            if (onOpenSaved != null) {
                ModeOption(
                    title = stringResource(R.string.mode_saved),
                    subtitle = stringResource(R.string.mode_saved_subtitle),
                    icon = Icons.Rounded.Bookmarks,
                    onClick = onOpenSaved
                )
            }
        }
    }
}

@Composable
private fun ModeOption(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val expressive = LocalAtmoExpressive.current
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(stiffness = 700f, dampingRatio = 0.72f),
        label = "modeOptionScale"
    )
    val container by animateColorAsState(
        targetValue = if (pressed) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        label = "modeOptionColor"
    )

    Surface(
        color = container,
        shape = RoundedCornerShape(if (expressive) 28.dp else 20.dp),
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .scale(scale)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                    onClick = {
                        if (expressive) {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                        }
                        onClick()
                    }
                )
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AtmoShapeBadge(
                icon = icon,
                active = pressed,
                size = 44.dp,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
