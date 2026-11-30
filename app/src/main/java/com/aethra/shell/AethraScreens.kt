package com.aethra.shell

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aethra.data.ProfileCard
import com.aethra.data.WallpaperState
import com.aethra.design.*
import com.ajit.dynamicisland.InboxActivity
import com.ajit.dynamicisland.MainActivity as IslandMain
import com.ajit.dynamicisland.screens.Setup
import com.app.nosatmosphereeffect.MainActivity as WallpaperEditor
import com.app.nosatmosphereeffect.R
import com.app.nosatmosphereeffect.activity.PaletteDiagnosticsActivity
import com.app.nosatmosphereeffect.activity.ProfilesActivity
import com.app.nosatmosphereeffect.activity.SavedPlaylistsActivity

private const val THEME_PARK = "com.samsung.android.themedesigner"
private const val ROUTINES = "com.samsung.android.app.routines"

private fun Activity.open(cls: Class<*>) = startActivity(Intent(this, cls))
private fun Activity.openIsland(nav: Int) = startActivity(
    Intent(this, IslandMain::class.java).putExtra(IslandMain.EXTRA_NAV, nav)
        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
)

private fun Activity.openPackage(pkg: String, label: String) {
    val intent = packageManager.getLaunchIntentForPackage(pkg)
    if (intent == null) Toast.makeText(this, getString(R.string.aethra_customize_not_installed, label), Toast.LENGTH_LONG).show()
    else startActivity(intent)
}

@Composable
private fun Page(title: String, subtitle: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = AethraSpacing.page).padding(top = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AethraText(title, style = Aethra.type.display)
            AethraText(subtitle, style = Aethra.type.body, color = Aethra.colors.textSecondary)
        }
        content()
    }
}

@Composable
private fun Group(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AethraSectionLabel(label)
        AethraSurface(Modifier.fillMaxWidth()) { Column { content() } }
    }
}

// ---------------------------------------------------------------- Home

@Composable
internal fun HomeScreen(activity: Activity, wallpaper: WallpaperState, ready: Boolean, go: (AethraSection) -> Unit) {
    val c = Aethra.colors
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = AethraSpacing.page).padding(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AethraMark(size = 34.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                AethraText("Aethra", style = Aethra.type.title)
                AethraText(stringResource(R.string.aethra_home_greeting), style = Aethra.type.caption, color = c.textSecondary)
            }
            AethraStatus(stringResource(if (ready) R.string.aethra_home_island_ready else R.string.aethra_home_island_setup), ok = ready)
        }

        AethraSurface(Modifier.fillMaxWidth(), shape = AethraShapes.hero) {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                AethraDevicePreview(wallpaper.active?.thumb, Modifier.width(132.dp))
                Column(Modifier.weight(1f).height(286.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AethraText(stringResource(R.string.aethra_home_active_profile).uppercase(), style = Aethra.type.label, color = c.textTertiary)
                        val name = wallpaper.active?.name
                        AethraText(name ?: stringResource(R.string.aethra_home_no_profile), style = Aethra.type.title, maxLines = 3)
                        if (name == null) AethraText(stringResource(R.string.aethra_home_no_profile_hint), style = Aethra.type.body, color = c.textSecondary)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (wallpaper.active != null) {
                            AethraButton(stringResource(R.string.aethra_action_change_wallpaper), { activity.open(ProfilesActivity::class.java) }, Modifier.fillMaxWidth())
                            AethraButton(stringResource(R.string.aethra_action_edit_effect), { activity.open(WallpaperEditor::class.java) }, Modifier.fillMaxWidth(), AethraButtonKind.Secondary)
                        } else {
                            AethraButton(stringResource(R.string.aethra_action_create_wallpaper), { activity.open(WallpaperEditor::class.java) }, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AethraSectionLabel(stringResource(R.string.aethra_home_quick))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickTile(AethraIcons.Wallpapers, stringResource(R.string.aethra_nav_wallpapers), stringResource(R.string.aethra_quick_wallpapers_sub), Modifier.weight(1f)) { go(AethraSection.WALLPAPERS) }
                QuickTile(AethraIcons.Island, stringResource(R.string.aethra_nav_island), stringResource(R.string.aethra_quick_island_sub), Modifier.weight(1f)) { go(AethraSection.ISLAND) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickTile(AethraIcons.Modules, stringResource(R.string.aethra_island_modules), stringResource(R.string.aethra_quick_modules_sub), Modifier.weight(1f)) { activity.openIsland(com.ajit.dynamicisland.core.AppNavigation.TAB_MODULES) }
                QuickTile(AethraIcons.Settings, stringResource(R.string.aethra_nav_settings), stringResource(R.string.aethra_quick_settings_sub), Modifier.weight(1f)) { go(AethraSection.SETTINGS) }
            }
        }
    }
}

@Composable
private fun QuickTile(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    val c = Aethra.colors
    AethraSurface(modifier, onClick = onClick) {
        Column(Modifier.padding(16.dp).height(104.dp), verticalArrangement = Arrangement.SpaceBetween) {
            AethraIcon(icon, c.accent, size = 24.dp)
            Column {
                AethraText(title, style = Aethra.type.heading, maxLines = 1)
                AethraText(subtitle, style = Aethra.type.caption, color = c.textSecondary, maxLines = 2)
            }
        }
    }
}

// ---------------------------------------------------------------- Wallpapers

@Composable
internal fun WallpapersScreen(activity: Activity, wallpaper: WallpaperState) {
    val c = Aethra.colors
    Page(stringResource(R.string.aethra_wallpapers_title), stringResource(R.string.aethra_wallpapers_sub)) {
        if (wallpaper.profiles.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AethraSectionLabel(stringResource(R.string.aethra_wallpapers_profiles))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(wallpaper.profiles, key = { it.id }) { p -> ProfileThumb(p, p.id == wallpaper.activeId) { activity.open(ProfilesActivity::class.java) } }
                }
            }
        }
        Group(stringResource(R.string.aethra_wallpapers_tools)) {
            AethraRow(stringResource(R.string.aethra_wallpapers_gallery), subtitle = stringResource(R.string.aethra_wallpapers_gallery_sub), icon = AethraIcons.Wallpapers) { activity.open(ProfilesActivity::class.java) }
            AethraDivider()
            AethraRow(stringResource(R.string.aethra_wallpapers_editor), subtitle = stringResource(R.string.aethra_wallpapers_editor_sub), icon = AethraIcons.Layers) { activity.open(WallpaperEditor::class.java) }
            AethraDivider()
            AethraRow(stringResource(R.string.aethra_wallpapers_playlists), subtitle = stringResource(R.string.aethra_wallpapers_playlists_sub), icon = AethraIcons.Customize) { activity.open(SavedPlaylistsActivity::class.java) }
            AethraDivider()
            AethraRow(stringResource(R.string.aethra_wallpapers_palette), subtitle = stringResource(R.string.aethra_wallpapers_palette_sub), icon = AethraIcons.Open) { activity.open(PaletteDiagnosticsActivity::class.java) }
        }
    }
}

@Composable
private fun ProfileThumb(p: ProfileCard, active: Boolean, onClick: () -> Unit) {
    val c = Aethra.colors
    val shape = RoundedCornerShape(18.dp)
    Column(Modifier.width(96.dp).clickable(onClick = onClick), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier.fillMaxWidth().height(168.dp).clip(shape).background(c.surfaceRaised)
                .border(if (active) 2.dp else 1.dp, if (active) c.accent else c.outline, shape),
        ) {
            if (p.thumb != null) Image(p.thumb, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        AethraText(p.name, style = Aethra.type.caption, color = if (active) c.accent else c.textSecondary, maxLines = 1)
    }
}

// ---------------------------------------------------------------- Island

@Composable
internal fun IslandScreen(activity: Activity, resumeTick: Int) {
    val notif = remember(resumeTick) { Setup.notificationAccess(activity) }
    val a11y = remember(resumeTick) { Setup.accessibility(activity) }
    Page(stringResource(R.string.aethra_island_title), stringResource(R.string.aethra_island_sub)) {
        Group(stringResource(R.string.aethra_island_status)) {
            PermissionRow(stringResource(R.string.aethra_island_notif), notif) { Setup.openNotificationAccess(activity) }
            AethraDivider()
            PermissionRow(stringResource(R.string.aethra_island_a11y), a11y) { Setup.openAccessibility(activity) }
        }
        Group(stringResource(R.string.aethra_island_configure)) {
            AethraRow(stringResource(R.string.aethra_island_setup), subtitle = stringResource(R.string.aethra_island_setup_sub), icon = AethraIcons.Island) { activity.openIsland(com.ajit.dynamicisland.core.AppNavigation.TAB_ISLAND) }
            AethraDivider()
            AethraRow(stringResource(R.string.aethra_island_modules), subtitle = stringResource(R.string.aethra_island_modules_sub), icon = AethraIcons.Modules) { activity.openIsland(com.ajit.dynamicisland.core.AppNavigation.TAB_MODULES) }
            AethraDivider()
            AethraRow(stringResource(R.string.aethra_island_inbox), subtitle = stringResource(R.string.aethra_island_inbox_sub), icon = AethraIcons.Shield) { activity.open(InboxActivity::class.java) }
        }
    }
}

@Composable
private fun PermissionRow(title: String, granted: Boolean, onOpen: () -> Unit) {
    AethraRow(
        title,
        icon = AethraIcons.Shield,
        trailing = { AethraStatus(stringResource(if (granted) R.string.aethra_island_granted else R.string.aethra_island_missing), granted) },
        onClick = onOpen,
    )
}

// ---------------------------------------------------------------- Customize

private val plannedModules = listOf(
    "Aethra Widgets", "Aethra Dock", "Aethra Gestures", "Aethra Charging", "Aethra Shortcuts",
    "Aethra Lighting", "Aethra Studio", "Aethra Volume", "Aethra Performance",
)

@Composable
internal fun CustomizeScreen(activity: Activity) {
    val c = Aethra.colors
    Page(stringResource(R.string.aethra_customize_title), stringResource(R.string.aethra_customize_sub)) {
        Group(stringResource(R.string.aethra_customize_available)) {
            AethraRow(stringResource(R.string.aethra_customize_profiles), subtitle = stringResource(R.string.aethra_customize_profiles_sub), icon = AethraIcons.Layers) { activity.open(ProfilesActivity::class.java) }
            AethraDivider()
            AethraRow(stringResource(R.string.aethra_customize_themepark), subtitle = stringResource(R.string.aethra_customize_themepark_sub), icon = AethraIcons.Customize) { activity.openPackage(THEME_PARK, "Theme Park") }
            AethraDivider()
            AethraRow(stringResource(R.string.aethra_customize_routines), subtitle = stringResource(R.string.aethra_customize_routines_sub), icon = AethraIcons.Settings) { activity.openPackage(ROUTINES, "Modos y Rutinas / Modes and Routines") }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AethraSectionLabel(stringResource(R.string.aethra_customize_planned))
            AethraSurface(Modifier.fillMaxWidth()) {
                Column {
                    plannedModules.forEachIndexed { i, name ->
                        if (i > 0) AethraDivider()
                        AethraRow(name, icon = AethraIcons.Modules, trailing = { AethraText(stringResource(R.string.aethra_module_planned), style = Aethra.type.caption, color = c.textTertiary) })
                    }
                }
            }
            AethraText(stringResource(R.string.aethra_customize_planned_note), Modifier.padding(horizontal = 4.dp), Aethra.type.caption, c.textTertiary)
        }
    }
}

// ---------------------------------------------------------------- Settings

@Composable
internal fun SettingsScreen(
    activity: Activity,
    resumeTick: Int,
    mode: AethraThemeMode,
    onMode: (AethraThemeMode) -> Unit,
    adaptiveAccent: Boolean,
    onAdaptiveAccent: (Boolean) -> Unit,
) {
    val c = Aethra.colors
    val notif = remember(resumeTick) { Setup.notificationAccess(activity) }
    val a11y = remember(resumeTick) { Setup.accessibility(activity) }
    val info = remember { activity.packageManager.packageInfoCompat(activity.packageName) }
    val internet = remember { info?.requestedPermissions?.contains("android.permission.INTERNET") == true }
    Page(stringResource(R.string.aethra_settings_title), stringResource(R.string.aethra_settings_sub)) {
        Group(stringResource(R.string.aethra_settings_appearance)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AethraText(stringResource(R.string.aethra_settings_theme), style = Aethra.type.bodyStrong)
                AethraSegmented(
                    listOf(
                        AethraThemeMode.ADAPTIVE to stringResource(R.string.aethra_theme_adaptive),
                        AethraThemeMode.DARK to stringResource(R.string.aethra_theme_dark),
                        AethraThemeMode.AMOLED to stringResource(R.string.aethra_theme_amoled),
                        AethraThemeMode.LIGHT to stringResource(R.string.aethra_theme_light),
                    ),
                    mode, onMode,
                )
            }
            AethraDivider()
            AethraRow(
                stringResource(R.string.aethra_settings_accent),
                subtitle = stringResource(R.string.aethra_settings_accent_sub),
                trailing = { AethraSwitch(adaptiveAccent, onAdaptiveAccent) },
            )
        }
        Group(stringResource(R.string.aethra_settings_permissions)) {
            PermissionRow(stringResource(R.string.aethra_island_notif), notif) { Setup.openNotificationAccess(activity) }
            AethraDivider()
            PermissionRow(stringResource(R.string.aethra_island_a11y), a11y) { Setup.openAccessibility(activity) }
        }
        Group(stringResource(R.string.aethra_settings_privacy)) {
            AethraRow(
                stringResource(R.string.aethra_settings_internet),
                trailing = { AethraStatus(stringResource(if (internet) R.string.aethra_settings_internet_yes else R.string.aethra_settings_internet_no), ok = !internet) },
            )
            AethraText(stringResource(R.string.aethra_settings_privacy_note), Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp), Aethra.type.caption, c.textSecondary)
        }
        Group(stringResource(R.string.aethra_settings_about)) {
            AethraRow(stringResource(R.string.aethra_settings_version), trailing = { AethraText(info?.versionName ?: "-", style = Aethra.type.caption, color = c.textSecondary) })
            AethraDivider()
            AethraRow(stringResource(R.string.aethra_settings_package), trailing = { AethraText(activity.packageName, style = Aethra.type.caption, color = c.textSecondary, maxLines = 1) })
            AethraText(stringResource(R.string.aethra_settings_license), Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp), Aethra.type.caption, c.textSecondary)
        }
    }
}

@Suppress("DEPRECATION")
private fun PackageManager.packageInfoCompat(pkg: String) =
    runCatching { getPackageInfo(pkg, PackageManager.GET_PERMISSIONS) }.getOrNull()
