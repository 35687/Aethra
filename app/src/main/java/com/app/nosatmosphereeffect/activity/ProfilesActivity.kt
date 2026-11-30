package com.app.nosatmosphereeffect.activity

import android.graphics.BitmapFactory
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.format.DateFormat
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.app.nosatmosphereeffect.MainActivity
import com.app.nosatmosphereeffect.R
import com.ajit.dynamicisland.MainActivity as IslandMainActivity
import com.app.nosatmosphereeffect.profiles.ProfileLibrary
import com.app.nosatmosphereeffect.profiles.ProfileSelectionPolicy
import com.app.nosatmosphereeffect.profiles.ProfileSummary
import com.app.nosatmosphereeffect.profiles.SamsungRoutineShortcutPolicy
import com.app.nosatmosphereeffect.storage.WallpaperStorageCoordinator
import com.app.nosatmosphereeffect.ui.island.AtmoIslandTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.absoluteValue

/** Launcher wallpaper picker; profile data and thumbnail decoding stay on the IO executor. */
@OptIn(ExperimentalMaterial3Api::class)
class ProfilesActivity : ComponentActivity() {
    private val io = Executors.newSingleThreadExecutor()
    private var profiles by mutableStateOf<List<ProfileSummary>>(emptyList())
    private var active by mutableStateOf<String?>(null)
    private var thumbnails by mutableStateOf<Map<String, ImageBitmap>>(emptyMap())
    private var busy by mutableStateOf(true)
    private var dialog by mutableStateOf<DialogState?>(null)
    private var iconPackPrompt by mutableStateOf<String?>(null)
    private var routineSetupProfileId by mutableStateOf<String?>(null)
    private var pendingRoutineProfileId: String? = null

    private val routineShortcutPicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val profileId = pendingRoutineProfileId
        pendingRoutineProfileId = null
        if (profileId == null || result.resultCode != RESULT_OK) return@registerForActivityResult
        val resultData = result.data
        val shortcut = resultData?.getParcelableExtra(SHORTCUT_INTENT_EXTRA, Intent::class.java)
        val component = shortcut?.component
        val routineUuid = readRoutineUuid(shortcut)
        if (component == null ||
            !SamsungRoutineShortcutPolicy.canLink(component.packageName, component.className) ||
            !SamsungRoutineShortcutPolicy.hasRoutineUuid(routineUuid)
        ) {
            Toast.makeText(this, "Samsung no devolvió una rutina compatible", Toast.LENGTH_LONG).show()
            return@registerForActivityResult
        }
        val safeShortcut = Intent().setComponent(component).apply {
            when (routineUuid) {
                is Long -> putExtra(SamsungRoutineShortcutPolicy.ROUTINE_UUID_EXTRA, routineUuid)
                is Int -> putExtra(SamsungRoutineShortcutPolicy.ROUTINE_UUID_EXTRA, routineUuid)
                is String -> putExtra(SamsungRoutineShortcutPolicy.ROUTINE_UUID_EXTRA, routineUuid)
            }
        }
        val uri = safeShortcut.toUri(Intent.URI_INTENT_SCHEME)
        val label = resultData.getStringExtra(SHORTCUT_NAME_EXTRA)?.take(100)
        saveRoutineLink(profileId, uri, label)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The launcher icon keeps pointing at this component so existing home-screen icons keep working;
        // the Aethra shell is the real entry point, the gallery below is reached from inside it.
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_LAUNCHER)) {
            startActivity(Intent(this, com.aethra.shell.AethraActivity::class.java))
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            AtmoIslandTheme {
                val pagerState = rememberPagerState(pageCount = { profiles.size })
                val scope = rememberCoroutineScope()
                LaunchedEffect(active, profiles) {
                    val activePage = profiles.indexOfFirst { it.id == active }
                    if (activePage >= 0 && pagerState.currentPage != activePage) pagerState.animateScrollToPage(activePage)
                }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Mis fondos", fontWeight = FontWeight.SemiBold) },
                            navigationIcon = {
                                IconButton(onClick = ::closePicker) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver") }
                            },
                            actions = {
                                IconButton(onClick = { startActivity(android.content.Intent(this@ProfilesActivity, MainActivity::class.java)) }) {
                                    Icon(Icons.Rounded.Settings, contentDescription = "Ajustes de fondos")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                        )
                    },
                    bottomBar = {
                        Column {
                            Surface(color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f), tonalElevation = 2.dp) {
                                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Button(
                                    onClick = {
                                        profiles.getOrNull(pagerState.currentPage)?.let { profile ->
                                            if (profile.id == active) customizeProfile(profile)
                                            else if (!busy) activateProfile(profile)
                                        }
                                    },
                                        enabled = !busy && profiles.isNotEmpty(),
                                        modifier = Modifier.weight(1f).height(52.dp),
                                        shape = RoundedCornerShape(18.dp)
                                    ) {
                                        val selectedProfile = profiles.getOrNull(pagerState.currentPage)
                                        Icon(if (selectedProfile?.id == active) Icons.Rounded.Edit else Icons.Rounded.Check, null)
                                        Spacer(Modifier.width(8.dp))
                                        Text(if (selectedProfile?.id == active) "Personalizar" else "Usar fondo")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            if (profiles.isEmpty()) {
                                                startActivity(android.content.Intent(this@ProfilesActivity, MainActivity::class.java))
                                            } else {
                                                dialog = DialogState("Añadir fondo actual", "Nuevo fondo") { name ->
                                                    runTask("No se pudo guardar el fondo") { ProfileLibrary.saveCurrent(this@ProfilesActivity, name) }
                                                }
                                            }
                                        },
                                        enabled = !busy,
                                        modifier = Modifier.weight(1f).height(52.dp),
                                        shape = RoundedCornerShape(18.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(8.dp)); Text(if (profiles.isEmpty()) "Elegir fondo" else "Añadir fondo", maxLines = 1)
                                    }
                                }
                                TextButton(
                                    onClick = { profiles.getOrNull(pagerState.currentPage)?.let { profile ->
                                        dialog = DialogState("Guardar cambios en ${profile.name}", profile.name) { name ->
                                            runTask("No se pudieron guardar los cambios") { ProfileLibrary.saveCurrent(this@ProfilesActivity, name, profile.id) }
                                        }
                                    } },
                                    enabled = !busy && ProfileSelectionPolicy.canSaveCurrentInto(
                                        profiles.getOrNull(pagerState.currentPage)?.id, active
                                    ),
                                    modifier = Modifier.align(Alignment.CenterHorizontally).height(34.dp)
                                ) { Icon(Icons.Rounded.Save, null, Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Guardar diseño actual") }
                                }
                            }
                            Surface(
                                modifier = Modifier.navigationBarsPadding(),
                                color = MaterialTheme.colorScheme.background.copy(alpha = 0.98f),
                                tonalElevation = 3.dp,
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    val items = listOf(
                                        Triple("Fondos", R.drawable.ic_wallpaper, IslandMainActivity.NAV_WALLPAPERS),
                                        Triple("Isla", R.drawable.ic_tab_island, IslandMainActivity.NAV_ISLAND),
                                        Triple("Módulos", R.drawable.ic_tab_modules, IslandMainActivity.NAV_MODULES),
                                        Triple("Ajustes", R.drawable.ic_tab_settings, IslandMainActivity.NAV_SETTINGS),
                                    )
                                    items.forEachIndexed { index, (label, icon, destination) ->
                                        val selected = index == 0
                                        Column(
                                            Modifier.weight(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { if (!selected) openAtmoDestination(destination) }
                                                .padding(vertical = 5.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Icon(
                                                painter = androidx.compose.ui.res.painterResource(icon),
                                                contentDescription = label,
                                                modifier = Modifier.size(22.dp),
                                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                ) { padding ->
                    Column(
                        Modifier.fillMaxSize().padding(padding).padding(top = 6.dp, bottom = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Tu pantalla, a tu estilo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text("Desliza para cambiar de fondo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        }

                        if (profiles.isNotEmpty()) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                contentPadding = PaddingValues(horizontal = 34.dp),
                                pageSpacing = 14.dp,
                                key = { page -> profiles.getOrNull(page)?.id ?: page }
                            ) { page ->
                                val profile = profiles.getOrNull(page) ?: return@HorizontalPager
                                val offset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                                val scale by animateFloatAsState(targetValue = 1f - offset * 0.055f, label = "wallpaperCardScale")
                                WallpaperPreviewCard(
                                    profile = profile,
                                    image = thumbnails[profile.id],
                                    active = profile.id == active,
                                    menuContent = { closeMenu ->
                                        DropdownMenuItem(text = { Text("Personalizar") }, leadingIcon = { Icon(Icons.Rounded.Edit, null) }, onClick = { closeMenu(); customizeProfile(profile) })
                                        DropdownMenuItem(
                                            text = { Text(if (profile.iconPackName == null) "Asociar paquete de iconos" else "Cambiar paquete: ${profile.iconPackName}", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            leadingIcon = { Icon(Icons.Rounded.Palette, null) },
                                            onClick = {
                                                closeMenu()
                                                dialog = DialogState(
                                                    title = "Paquete de iconos para ${profile.name}",
                                                    initial = profile.iconPackName.orEmpty(),
                                                    label = "Nombre guardado en Theme Park (vacío para quitar)"
                                                ) { value ->
                                                    runTask("No se pudo guardar el paquete de iconos") {
                                                        ProfileLibrary.setIconPackName(this@ProfilesActivity, profile.id, value)
                                                    }
                                                }
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(if (profile.iconRoutineName == null) "Vincular rutina de iconos" else "Cambiar rutina: ${profile.iconRoutineName}", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            leadingIcon = { Icon(Icons.Rounded.Palette, null) },
                                            onClick = { closeMenu(); routineSetupProfileId = profile.id }
                                        )
                                        if (profile.iconRoutineUri != null) {
                                            DropdownMenuItem(
                                                text = { Text("Desvincular rutina") },
                                                leadingIcon = { Icon(Icons.Rounded.Delete, null) },
                                                onClick = { closeMenu(); runTask("No se pudo desvincular la rutina") { ProfileLibrary.setIconRoutine(this@ProfilesActivity, profile.id, null) } }
                                            )
                                        }
                                        DropdownMenuItem(text = { Text("Guardar diseño actual") }, leadingIcon = { Icon(Icons.Rounded.Save, null) }, enabled = ProfileSelectionPolicy.canSaveCurrentInto(profile.id, active), onClick = { closeMenu(); dialog = DialogState("Guardar cambios en ${profile.name}", profile.name) { name -> runTask("No se pudieron guardar los cambios") { ProfileLibrary.saveCurrent(this@ProfilesActivity, name, profile.id) } } })
                                        DropdownMenuItem(text = { Text("Duplicar") }, leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) }, onClick = { closeMenu(); dialog = DialogState("Duplicar fondo", "${profile.name} copia") { name -> runTask("No se pudo duplicar") { ProfileLibrary.duplicate(this@ProfilesActivity, profile.id, name) } } })
                                        DropdownMenuItem(text = { Text("Renombrar") }, leadingIcon = { Icon(Icons.Rounded.Edit, null) }, onClick = { closeMenu(); dialog = DialogState("Renombrar fondo", profile.name) { name -> runTask("No se pudo renombrar") { ProfileLibrary.rename(this@ProfilesActivity, profile.id, name) } } })
                                        DropdownMenuItem(text = { Text("Eliminar") }, leadingIcon = { Icon(Icons.Rounded.Delete, null) }, enabled = profile.id != active, onClick = { closeMenu(); if (profile.id != active) runTask("No se pudo eliminar") { ProfileLibrary.delete(this@ProfilesActivity, profile.id) } })
                                    },
                                    onClick = { if (!busy && profile.id != active) activateProfile(profile) },
                                    modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = scale; scaleY = scale }
                                )
                            }
                            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                profiles.indices.forEach { index ->
                                    val selected = pagerState.currentPage == index
                                    Box(Modifier.size(if (selected) 18.dp else 6.dp, 6.dp).clip(CircleShape).background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)).clickable { scope.launch { pagerState.animateScrollToPage(index) } })
                                }
                            }
                            Text(
                                profiles.getOrNull(pagerState.currentPage)?.name.orEmpty(),
                                Modifier.padding(top = 6.dp, bottom = 4.dp).padding(horizontal = 24.dp),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else if (!busy) {
                            EmptyGallery(Modifier.weight(1f), onOpenEngine = { startActivity(android.content.Intent(this@ProfilesActivity, MainActivity::class.java)) })
                        }
                    }
                    dialog?.let { state -> NameDialog(state, onDismiss = { dialog = null }, onSave = { name -> dialog = null; state.save(name) }) }
                    iconPackPrompt?.let { packName ->
                        AlertDialog(
                            onDismissRequest = { iconPackPrompt = null },
                            title = { Text("Paquete de iconos: $packName") },
                            text = {
                                Text("El fondo ya cambió. Android no permite que Atmo aplique por sí sola un paquete guardado. En Theme Park, entra en Icono, elige «$packName» y toca Aplicar.")
                            },
                            confirmButton = {
                                TextButton(onClick = { iconPackPrompt = null; openThemePark() }) { Text("Abrir Theme Park") }
                            },
                            dismissButton = { TextButton(onClick = { iconPackPrompt = null }) { Text("Ahora no") } }
                        )
                    }
                    routineSetupProfileId?.let { profileId ->
                        AlertDialog(
                            onDismissRequest = { routineSetupProfileId = null },
                            title = { Text("Vincular rutina de iconos") },
                            text = {
                                Text("Primero crea una rutina manual en Modos y Rutinas con la acción Theme Park para aplicar el paquete que quieras. Marca ese paquete como favorito en Theme Park; después selecciónalo aquí para asociarlo a este fondo.")
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    routineSetupProfileId = null
                                    profiles.firstOrNull { it.id == profileId }?.let(::pickRoutineShortcut)
                                }) { Text("Elegir rutina") }
                            },
                            dismissButton = { TextButton(onClick = { routineSetupProfileId = null }) { Text("Ahora no") } }
                        )
                    }
                }
            }
        }
    }

    /** Switch destinations inside the same Atmo app and reuse its existing MainActivity task. */
    private fun openIsland() {
        openAtmoDestination(IslandMainActivity.NAV_ISLAND)
    }

    private fun openAtmoDestination(destination: Int) {
        startActivity(
            Intent(this, IslandMainActivity::class.java)
                .putExtra(IslandMainActivity.EXTRA_NAV, destination)
                .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        )
    }

    /** Back from the root picker opens island settings, while an in-app picker simply closes. */
    private fun closePicker() {
        if (isTaskRoot) openIsland()
        finish()
    }

    override fun onResume() { super.onResume(); reload() }
    override fun onDestroy() { io.shutdownNow(); super.onDestroy() }

    private fun customizeProfile(profile: ProfileSummary) {
        val wasActive = profile.id == active
        runTask("No se pudo abrir el perfil", onSuccess = {
            if (!wasActive && profile.iconRoutineUri != null) runIconRoutine(profile)
            startActivity(Intent(this, MainActivity::class.java))
        }) {
            if (ProfileSelectionPolicy.needsActivation(profile.id, ProfileLibrary.activeId(this))) {
                ProfileLibrary.activate(this, profile.id)
            }
        }
    }

    private fun activateProfile(profile: ProfileSummary) {
        runTask(
            "No se pudo activar el fondo",
            onSuccess = {
                if (profile.iconRoutineUri != null) runIconRoutine(profile)
                else profile.iconPackName?.let { iconPackPrompt = it }
            }
        ) {
            ProfileLibrary.activate(this@ProfilesActivity, profile.id)
        }
    }

    private fun pickRoutineShortcut(profile: ProfileSummary) {
        if (packageManager.getLaunchIntentForPackage(SamsungRoutineShortcutPolicy.PACKAGE) == null) {
            Toast.makeText(this, "Instala o actualiza Modos y Rutinas de Samsung", Toast.LENGTH_LONG).show()
            return
        }
        pendingRoutineProfileId = profile.id
        routineShortcutPicker.launch(
            Intent(SamsungRoutineShortcutPolicy.CREATE_SHORTCUT_ACTION)
                .setPackage(SamsungRoutineShortcutPolicy.PACKAGE)
        )
    }

    private fun saveRoutineLink(profileId: String, uri: String, label: String?) {
        busy = true
        io.execute {
            val error = runCatching {
                WallpaperStorageCoordinator.runExclusive {
                    ProfileLibrary.setIconRoutine(this@ProfilesActivity, profileId, uri, label)
                }
            }.exceptionOrNull()
            runOnUiThread {
                if (!isDestroyed) {
                    if (error != null) {
                        Log.e("AtmoProfiles", "Could not save linked Samsung routine", error)
                        Toast.makeText(this, "No se pudo vincular la rutina", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this, "Rutina vinculada a ${profiles.firstOrNull { it.id == profileId }?.name ?: "el fondo"}", Toast.LENGTH_SHORT).show()
                    }
                    reload()
                }
            }
        }
    }

    private fun runIconRoutine(profile: ProfileSummary) {
        val launched = runCatching {
            val shortcut = Intent.parseUri(profile.iconRoutineUri, Intent.URI_INTENT_SCHEME)
            val component = shortcut.component
            if (component == null ||
                !SamsungRoutineShortcutPolicy.canLink(component.packageName, component.className) ||
                !SamsungRoutineShortcutPolicy.hasRoutineUuid(readRoutineUuid(shortcut))
            ) throw IllegalArgumentException("Atajo Samsung inválido")
            startActivity(shortcut)
        }.onFailure { Log.w("AtmoProfiles", "Could not run linked Samsung icon routine", it) }.isSuccess
        if (!launched) {
            iconPackPrompt = profile.iconPackName ?: profile.iconRoutineName ?: "Theme Park"
            Toast.makeText(this, "No se pudo ejecutar la rutina; puedes abrir Theme Park manualmente", Toast.LENGTH_LONG).show()
        }
    }

    private fun openThemePark() {
        val launchIntent = packageManager.getLaunchIntentForPackage(THEME_PARK_PACKAGE)
        if (launchIntent != null) {
            startActivity(launchIntent)
            return
        }
        runCatching {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(THEME_PARK_STORE_URL)))
        }.onFailure {
            Toast.makeText(this, "Instala Theme Park desde Galaxy Store para aplicar el paquete", Toast.LENGTH_LONG).show()
        }
    }

    private fun readRoutineUuid(intent: Intent?): Any? {
        val extras = intent?.extras ?: return null
        val key = SamsungRoutineShortcutPolicy.ROUTINE_UUID_EXTRA
        return runCatching { extras.getLong(key) }.getOrNull()?.takeIf { it != 0L }
            ?: runCatching { extras.getInt(key) }.getOrNull()?.takeIf { it != 0 }
            ?: runCatching { extras.getString(key) }.getOrNull()?.takeIf(String::isNotBlank)
    }

    private fun reload() {
        busy = true
        io.execute {
            val loaded = runCatching { WallpaperStorageCoordinator.runExclusive {
                ProfileLibrary.ensureInitialProfile(this)
                ProfileLibrary.list(this) to ProfileLibrary.activeId(this)
            } }.getOrElse { Log.e("AtmoProfiles", "load failed", it); emptyList<ProfileSummary>() to null }
            val thumbs = loaded.first.mapNotNull { profile -> runCatching {
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(profile.image.absolutePath, options)
                options.inSampleSize = maxOf(1, minOf(options.outWidth / 360, options.outHeight / 620))
                options.inJustDecodeBounds = false
                BitmapFactory.decodeFile(profile.image.absolutePath, options)?.asImageBitmap()?.let { profile.id to it }
            }.getOrNull() }.toMap()
            runOnUiThread { if (!isDestroyed) { profiles = loaded.first; active = loaded.second; thumbnails = thumbs; busy = false } }
        }
    }

    private fun runTask(errorMessage: String, onSuccess: () -> Unit = {}, task: () -> Unit) {
        if (busy) return
        busy = true
        io.execute {
            val error = runCatching { WallpaperStorageCoordinator.runExclusive(task) }.exceptionOrNull()
            runOnUiThread { if (!isDestroyed) {
                if (error != null) { Log.e("AtmoProfiles", errorMessage, error); Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show() }
                else onSuccess()
                reload()
            } }
        }
    }

    private data class DialogState(
        val title: String,
        val initial: String,
        val label: String = "Nombre",
        val save: (String) -> Unit
    )

    @Composable private fun NameDialog(state: DialogState, onDismiss: () -> Unit, onSave: (String) -> Unit) {
        var value by remember(state) { mutableStateOf(state.initial) }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(state.title) },
            text = { OutlinedTextField(value, { value = it.take(100) }, label = { Text(state.label) }, singleLine = true) },
            confirmButton = { TextButton(onClick = { onSave(value) }) { Text("Guardar") } },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
        )
    }

    @Composable private fun WallpaperPreviewCard(
        profile: ProfileSummary,
        image: ImageBitmap?,
        active: Boolean,
        menuContent: @Composable ColumnScope.(closeMenu: () -> Unit) -> Unit,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        var expanded by remember(profile.id) { mutableStateOf(false) }
        val date = remember { SimpleDateFormat("EEEE d 'de' MMMM", Locale.forLanguageTag("es")).format(Date()).replaceFirstChar { it.uppercase() } }
        Card(
            modifier = modifier.fillMaxWidth().aspectRatio(0.70f).clickable(onClick = onClick),
            shape = RoundedCornerShape(34.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = if (active) 0.56f else 0.3f)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Box(Modifier.fillMaxSize()) {
                if (image != null) Image(image, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF405D67), Color(0xFF161C2D)))))
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent, Color.Black.copy(alpha = 0.55f)))))
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Surface(color = Color.Black.copy(alpha = 0.20f), shape = RoundedCornerShape(50), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.26f))) {
                        Text("PANTALLA DE BLOQUEO", Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    }
                    Box {
                        Surface(color = Color.Black.copy(alpha = 0.20f), shape = CircleShape, border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))) {
                            IconButton(onClick = { expanded = true }, modifier = Modifier.size(40.dp)) { Icon(Icons.Rounded.MoreVert, "Opciones del fondo", tint = Color.White) }
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) { menuContent { expanded = false } }
                    }
                }
                Column(Modifier.align(Alignment.Center).padding(horizontal = 18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(date, color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                    Surface(color = Color.White.copy(alpha = 0.12f), shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f))) {
                        Text(
                            DateFormat.getTimeFormat(this@ProfilesActivity).format(Date()),
                            Modifier.padding(horizontal = 16.dp, vertical = 3.dp),
                            color = Color.White,
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Light
                        )
                    }
                }
                Row(Modifier.align(Alignment.BottomStart).padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (active) Surface(color = Color.White.copy(alpha = 0.88f), shape = RoundedCornerShape(40.dp)) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Rounded.Check, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Text("ACTIVO", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(profile.name, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }

    @Composable private fun EmptyGallery(modifier: Modifier = Modifier, onOpenEngine: () -> Unit) {
        Column(
            modifier.fillMaxWidth().padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(shape = RoundedCornerShape(32.dp), color = MaterialTheme.colorScheme.surfaceContainer, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))) {
                Icon(Icons.Rounded.Add, null, Modifier.padding(28.dp).size(48.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(18.dp))
            Text("Crea tu primera pantalla", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("Elige un fondo y configura tu reloj en Atmo Glass; luego guárdalo aquí para cambiarlo cuando quieras.", Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onOpenEngine, Modifier.padding(top = 18.dp)) { Text("Configurar fondo") }
        }
    }

    private companion object {
        const val SHORTCUT_INTENT_EXTRA = "android.intent.extra.shortcut.INTENT"
        const val SHORTCUT_NAME_EXTRA = "android.intent.extra.shortcut.NAME"
        const val THEME_PARK_PACKAGE = "com.samsung.android.themedesigner"
        const val THEME_PARK_STORE_URL = "https://galaxystore.samsung.com/detail/com.samsung.android.themedesigner"
    }
}
