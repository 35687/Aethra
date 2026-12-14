package com.aethra.launcher

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** App-private, versioned layout for the optional Aethra Home surface. */
data class LauncherFolder(
    val id: String,
    val title: String,
    val components: List<String>,
)

data class LauncherHomeState(
    val pages: List<List<String>> = listOf(emptyList()),
    val folders: Map<String, LauncherFolder> = emptyMap(),
    val widgetsByPage: List<List<Int>> = listOf(emptyList()),
    val widgetColumns: Map<Int, Int> = emptyMap(),
    val widgetHeights: Map<Int, Int> = emptyMap(),
    val gridColumns: Int = 4,
    val drawerColumns: Int = 4,
    val iconSizeDp: Int = 48,
    val showLabels: Boolean = true,
    val dock: List<String> = emptyList(),
    val showDock: Boolean = true,
    val monochrome: Boolean = false,
    val diy: Map<Int, List<DiyItem>> = emptyMap(),
    val badges: Boolean = false,
    val galaxyPages: Set<Int> = emptySet(),
    val playerPages: Set<Int> = emptySet(),
    val photos: List<HomePhoto> = emptyList(),
    val mainPage: Int = 0,
)

object LauncherLayoutStore {
    private const val KEY_STATE = "home_layout_v1"
    private const val PREFIX_FOLDER = "folder:"

    internal fun restore(context: Context): LauncherHomeState? {
        val raw = context.getSharedPreferences("aethra_launcher", Context.MODE_PRIVATE).getString(KEY_STATE, null)
        return raw?.let { runCatching { decode(JSONObject(it)) }.getOrNull() }
    }

    fun load(context: Context, installedApps: List<LaunchableApp>): LauncherHomeState {
        val prefs = context.getSharedPreferences("aethra_launcher", Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_STATE, null)
        val json = saved?.let { runCatching { JSONObject(it) }.getOrNull() }
        val state = json?.let(::decode) ?: LauncherHomeState()
        if (json?.has("dock") == true) return state.normalized(installedApps)

        val pinned = LauncherPreferences.favoriteOrder(context).mapNotNull { pkg ->
            installedApps.firstOrNull { it.packageName == pkg }?.component?.flattenToString()
        }.distinct()
        val migrated = (if (json == null) state.copy(pages = listOf(pinned)) else state)
            .withLegacyDock(pinned)
        save(context, migrated)
        return migrated.normalized(installedApps)
    }

    fun save(context: Context, state: LauncherHomeState) {
        context.getSharedPreferences("aethra_launcher", Context.MODE_PRIVATE)
            .edit().putString(KEY_STATE, encode(state)).apply()
    }

    fun folderKey(id: String): String = PREFIX_FOLDER + id

    internal fun encode(state: LauncherHomeState): String = JSONObject().apply {
        put("version", 3)
        put("badges", state.badges)
        put("diy", JSONObject().also { layouts ->
            state.diy.forEach { (page, items) -> layouts.put(page.toString(), JSONArray(items.map { it.json() })) }
        })
        put("dock", JSONArray(state.dock))
        put("showDock", state.showDock)
        put("monochrome", state.monochrome)
        put("galaxyPages", JSONArray(state.galaxyPages.toList()))
        put("playerPages", JSONArray(state.playerPages.toList()))
        put("photos", JSONArray(state.photos.map { it.encode() }))
        put("gridColumns", state.gridColumns.coerceIn(4, 6))
        put("drawerColumns", state.drawerColumns.coerceIn(4, 5))
        put("iconSizeDp", state.iconSizeDp.coerceIn(40, 64))
        put("showLabels", state.showLabels)
        put("mainPage", state.mainPage.coerceIn(0, (state.pages.size - 1).coerceAtLeast(0)))
        put("pages", JSONArray().also { array -> state.pages.forEach { page -> array.put(JSONArray(page)) } })
        put("widgetsByPage", JSONArray().also { array -> state.widgetsByPage.forEach { pageWidgets -> array.put(JSONArray(pageWidgets)) } })
        put("widgetColumns", JSONObject().also { sizes -> state.widgetColumns.forEach { (id, columns) -> sizes.put(id.toString(), columns) } })
        put("widgetHeights", JSONObject().also { sizes -> state.widgetHeights.forEach { (id, height) -> sizes.put(id.toString(), height) } })
        put("folders", JSONArray().also { array ->
            state.folders.values.forEach { folder ->
                array.put(JSONObject().put("id", folder.id).put("title", folder.title).put("components", JSONArray(folder.components)))
            }
        })
    }.toString()

    internal fun decode(json: JSONObject): LauncherHomeState {
        val pagesJson = json.optJSONArray("pages") ?: JSONArray()
        val pages = (0 until pagesJson.length()).map { index ->
            val page = pagesJson.optJSONArray(index) ?: JSONArray()
            (0 until page.length()).mapNotNull(page::optString).filter(String::isNotBlank)
        }.ifEmpty { listOf(emptyList()) }
        val foldersJson = json.optJSONArray("folders") ?: JSONArray()
        val widgetsJson = json.optJSONArray("widgetsByPage") ?: JSONArray()
        val widgetColumnsJson = json.optJSONObject("widgetColumns") ?: JSONObject()
        val widgetHeightsJson = json.optJSONObject("widgetHeights") ?: JSONObject()
        val folders = buildMap {
            for (index in 0 until foldersJson.length()) {
                val folder = foldersJson.optJSONObject(index) ?: continue
                val id = folder.optString("id").takeIf(String::isNotBlank) ?: continue
                val values = folder.optJSONArray("components") ?: JSONArray()
                put(id, LauncherFolder(id, folder.optString("title", "Folder"), (0 until values.length()).mapNotNull(values::optString)))
            }
        }
        return LauncherHomeState(
            dock = json.optJSONArray("dock")?.let { array ->
                List(array.length()) { array.optString(it) }.distinct().take(5)
            }.orEmpty(),
            showDock = json.optBoolean("showDock", true),
            monochrome = json.optBoolean("monochrome"),
            badges = json.optBoolean("badges"),
            diy = buildMap {
                val layouts = json.optJSONObject("diy")
                for (page in pages.indices) {
                    val items = layouts?.optJSONArray(page.toString()) ?: continue
                    put(page, (0 until items.length()).mapNotNull { items.optJSONObject(it)?.let(DiyItem::read) })
                }
            },
            galaxyPages = json.optJSONArray("galaxyPages")?.let { array ->
                List(array.length()) { array.optInt(it) }.filter { it in pages.indices }.toSet()
            }.orEmpty(),
            playerPages = json.optJSONArray("playerPages")?.let { array ->
                List(array.length()) { array.optInt(it) }.filter { it in pages.indices }.toSet()
            }.orEmpty(),
            photos = json.optJSONArray("photos")?.let { array ->
                (0 until array.length()).mapNotNull { array.optJSONObject(it)?.let(HomePhoto::decode) }
                    .filter { it.page in pages.indices }.distinctBy { it.id }
            }.orEmpty(),
            pages = pages,
            folders = folders,
            widgetsByPage = (0 until widgetsJson.length()).map { pageIndex ->
                val page = widgetsJson.optJSONArray(pageIndex) ?: JSONArray()
                (0 until page.length()).mapNotNull { index -> page.optInt(index).takeIf { id -> id > 0 } }
            },
            widgetColumns = widgetColumnsJson.keys().asSequence().mapNotNull { key -> key.toIntOrNull()?.let { it to widgetColumnsJson.optInt(key) } }.toMap(),
            widgetHeights = widgetHeightsJson.keys().asSequence().mapNotNull { key -> key.toIntOrNull()?.let { it to widgetHeightsJson.optInt(key) } }.toMap(),
            gridColumns = json.optInt("gridColumns", 4).coerceIn(4, 6),
            drawerColumns = json.optInt("drawerColumns", 4).coerceIn(4, 5),
            iconSizeDp = json.optInt("iconSizeDp", 48).coerceIn(40, 64),
            showLabels = json.optBoolean("showLabels", true),
            mainPage = json.optInt("mainPage", 0),
        )
    }

    private fun LauncherHomeState.normalized(installedApps: List<LaunchableApp>): LauncherHomeState {
        val components = installedApps.map { it.component.flattenToString() }.toSet()
        val knownFolderKeys = folders.keys.map(::folderKey).toSet()
        val cleanPages = pages.map { page ->
            page.filter { it in components || it in knownFolderKeys }.distinct()
        }.ifEmpty { listOf(emptyList()) }
        val validWidgetIds = widgetsByPage.flatten().toSet()
        val visibleFolders = cleanPages.flatten().filter { it.startsWith(PREFIX_FOLDER) }.map { it.removePrefix(PREFIX_FOLDER) }.toSet()
        return copy(
            dock = dock.filter { it in components },
            pages = cleanPages,
            widgetsByPage = (0 until cleanPages.size).map { widgetsByPage.getOrNull(it).orEmpty() },
            widgetColumns = widgetColumns.filterKeys { it in validWidgetIds }.mapValues { (_, columns) -> columns.coerceIn(1, 5) },
            widgetHeights = widgetHeights.filterKeys { it in validWidgetIds }.mapValues { (_, height) -> height.coerceIn(80, 1200) },
            folders = folders.filterKeys { it in visibleFolders },
            gridColumns = gridColumns.coerceIn(4, 6),
            drawerColumns = drawerColumns.coerceIn(4, 5),
            iconSizeDp = iconSizeDp.coerceIn(40, 64),
            mainPage = mainPage.coerceIn(0, cleanPages.lastIndex),
        )
    }
}
