package com.aethra.shell

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.aethra.design.*
import com.ajit.dynamicisland.core.IslandRepository
import com.ajit.dynamicisland.core.modules.ModuleRegistry
import com.ajit.dynamicisland.screens.IslandTab
import com.ajit.dynamicisland.screens.ModulesTab
import com.ajit.dynamicisland.screens.SettingsTab
import com.ajit.dynamicisland.screens.Tab
import com.ajit.dynamicisland.ui.hig.Hig
import com.app.nosatmosphereeffect.R
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge

/**
 * The Island section: Overview, Modules and Configuration in one place. The pages are the existing island screens
 * (their logic is untouched) rendered with Hig in the Aethra palette and hosted here, so moving between them is a
 * segmented control instead of separate activities. Detail pages (appearance, behaviour...) still open as full screens.
 */
@OptIn(FlowPreview::class)
@Composable
internal fun IslandSection(
    activity: AppCompatActivity,
    page: IslandPage,
    onPage: (IslandPage) -> Unit,
    resumeTick: Int,
    focusPkg: String?,
    onUnread: (Int?) -> Unit,
    onFocusConsumed: () -> Unit,
) {
    val colors = Aethra.colors
    // Rebuild the pages when the palette changes (theme mode or wallpaper accent).
    val pages = remember(colors) {
        val hig = Hig(activity, colors).apply { embedded = true }
        val island = IslandTab(activity, hig)
        val modules = ModulesTab(activity, hig)
        val settings = SettingsTab(activity, hig)
        Triple(island, modules, settings)
    }
    val island = pages.first
    val tabs: List<Tab> = listOf(pages.first, pages.second, pages.third)
    val current = tabs[page.id]
    val pageNow = rememberUpdatedState(page)
    val onUnreadNow = rememberUpdatedState(onUnread)

    LaunchedEffect(island) { island.onUnread = { onUnreadNow.value(it) } }
    LaunchedEffect(page, focusPkg) { if (page == IslandPage.MODULES && focusPkg != null) { pages.second.focusPkg = focusPkg; onFocusConsumed() } }
    LaunchedEffect(current, resumeTick) { current.refresh() }
    LaunchedEffect(island) { IslandRepository.activities.collect { if (pageNow.value == IslandPage.OVERVIEW) island.refreshPreview() } }
    LaunchedEffect(pages) {
        // Modules, tools and tiles often change together; merge the refreshes and never rescan from here.
        merge(ModuleRegistry.modules.map { }, ModuleRegistry.tools.map { }, ModuleRegistry.tiles.map { })
            .debounce(80)
            .collect { tabs[pageNow.value.id].refresh() }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.padding(horizontal = AethraSpacing.page).padding(top = 20.dp, bottom = 12.dp)) {
            AethraText(stringResource(R.string.aethra_island_title), style = Aethra.type.display)
            AethraText(stringResource(R.string.aethra_island_sub), Modifier.padding(top = 4.dp, bottom = 16.dp), Aethra.type.body, Aethra.colors.textSecondary)
            AethraSegmented(
                listOf(
                    IslandPage.OVERVIEW to stringResource(R.string.aethra_island_tab_overview),
                    IslandPage.MODULES to stringResource(R.string.aethra_island_tab_modules),
                    IslandPage.CONFIGURATION to stringResource(R.string.aethra_island_tab_config),
                ),
                page, onPage, Modifier.fillMaxWidth(),
            )
        }
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { FrameLayout(it) },
            update = { host ->
                val v = current.root
                if (v.parent !== host) {
                    (v.parent as? ViewGroup)?.removeView(v)
                    host.removeAllViews()
                    host.addView(v, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
                }
            },
        )
    }
}
