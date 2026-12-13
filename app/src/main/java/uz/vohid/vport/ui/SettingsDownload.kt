package uz.vohid.vport.ui

import uz.vohid.vport.tr
import android.content.Intent
import androidx.compose.ui.res.imageResource
import androidx.core.app.ActivityCompat
import android.os.Build
import android.app.Activity
import android.Manifest
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.border
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material3.Card
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.TopAppBar
import uz.vohid.vport.download.CookieStore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import uz.vohid.vport.data.changedPages
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.vohid.vport.BuildConfig
import uz.vohid.vport.data.Quality
import uz.vohid.vport.data.ThemeMode
import uz.vohid.vport.download.DEFAULT_FOLDER
import uz.vohid.vport.download.describeTree
import uz.vohid.vport.download.formatBytes

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DownloadSettingsScreen(vm: SettingsViewModel, page: String, onBack: () -> Unit) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            // Ilova qayta ishga tushsa ham papkaga yozish huquqi saqlansin
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
            vm.setSaveTree(uri.toString())
        }
    }

    val pickMusicFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
            vm.setMusicTree(uri.toString())
        }
    }

    val cache by vm.cache.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.refreshCache() }

    SettingsPage(title = downloadPageTitle(page), onBack = onBack, onReset = { vm.resetPage(page); if (page == "video") vm.resetPage("music") }, changed = page in settings.changedPages() || (page == "video" && "music" in settings.changedPages())) {
        if (page == "video") {
        SettingsCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RowIcon(Icons.Rounded.HighQuality)
                    Spacer(Modifier.width(16.dp))
                    Text(tr(tr("Standart video sifati")), style = MaterialTheme.typography.bodyLarge)
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Quality.entries.forEach { q ->
                        FilterChip(
                            selected = settings.defaultQuality == q,
                            onClick = { vm.setDefaultQuality(q) },
                            label = { Text(q.label) },
                        )
                    }
                }
            }
            RowDivider()
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RowIcon(Icons.Rounded.MusicNote)
                    Spacer(Modifier.width(16.dp))
                    Text(tr(tr("MP3 sifati")), style = MaterialTheme.typography.bodyLarge)
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    uz.vohid.vport.data.MusicQuality.entries.forEach { q ->
                        FilterChip(
                            selected = settings.musicQuality == q,
                            onClick = { vm.setMusicQuality(q) },
                            label = { Text(q.label) },
                        )
                    }
                }
            }
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.Image,
                title = tr(tr("Muqova rasmini joylaş")),
                subtitle = tr(tr("Pleyerlarda albom rasmi körinadi")),
                checked = settings.musicCover,
                onChange = vm::setMusicCover,
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.ContentCut,
                title = tr(tr("Aniq kesiş")),
                subtitle = if (settings.preciseCut) tr(tr("Qism aniq kesiladi, lekin sekinroq")) else tr(tr("Tez, lekin kesiş joyi bir neça soniyaga farq qilişi mumkin")),
                checked = settings.preciseCut,
                onChange = vm::setPreciseCut,
            )
        }

        SectionLabel(tr(tr("Saqlaş joyi")))
        SettingsCard {
            val treeUri = settings.saveTreeUri
            ActionRow(
                icon = Icons.Rounded.Folder,
                title = tr(tr("Video papkasi")),
                subtitle = treeUri?.let { describeTree(Uri.parse(it)) } ?: DEFAULT_FOLDER,
                onClick = { pickFolder.launch(null) },
            )
            if (treeUri != null) {
                RowDivider()
                ActionRow(
                    icon = Icons.Rounded.RestartAlt,
                    title = tr(tr("Video: standart papkaga qaytariş")),
                    subtitle = DEFAULT_FOLDER,
                    onClick = { vm.setSaveTree(null) },
                    trailing = null,
                )
            }
            RowDivider()
            val musicTree = settings.musicTreeUri
            ActionRow(
                icon = Icons.Rounded.Folder,
                title = tr(tr("Musiqa papkasi")),
                subtitle = musicTree?.let { describeTree(Uri.parse(it)) }
                    ?: (treeUri?.let { describeTree(Uri.parse(it)) } ?: "$DEFAULT_FOLDER/Musiqa"),
                onClick = { pickMusicFolder.launch(null) },
            )
            if (musicTree != null) {
                RowDivider()
                ActionRow(
                    icon = Icons.Rounded.RestartAlt,
                    title = tr(tr("Musiqa: standart joyga qaytariş")),
                    subtitle = "$DEFAULT_FOLDER/Musiqa",
                    onClick = { vm.setMusicTree(null) },
                    trailing = null,
                )
            }
        }
        }
        if (page == "network") {
        SectionLabel(tr(tr("Tarmoq")))
        SettingsCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val modes = uz.vohid.vport.data.NetworkMode.entries
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().segmentTrack()) {
                    modes.forEachIndexed { i, mode ->
                        SegmentedButton(
                            selected = settings.networkMode == mode,
                            onClick = { vm.setNetworkMode(mode) },
                            shape = glassItemShape(i, modes.size),
                            colors = glassSegmentedColors(),
                            icon = {},
                        ) {
                            Text(
                                when (mode) {
                                    uz.vohid.vport.data.NetworkMode.ANY -> tr(tr("Hammasi"))
                                    uz.vohid.vport.data.NetworkMode.WIFI -> "Wi‑Fi"
                                    uz.vohid.vport.data.NetworkMode.MOBILE -> tr(tr("Mobil"))
                                },
                                maxLines = 1,
                            )
                        }
                    }
                }
                Text(
                    text = settings.networkMode.label + ". " + settings.networkMode.hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        SectionLabel(tr(tr("Tezlik")))
        SettingsCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RowIcon(Icons.Rounded.Layers)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(tr(tr("Bir vaqtda yuklaşlar")), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            tr(tr("Qolganlari navbatda kutadi")),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                val counts = listOf(1, 2, 3)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().segmentTrack()) {
                    counts.forEachIndexed { i, n ->
                        SegmentedButton(
                            selected = settings.maxParallel == n,
                            onClick = { vm.setMaxParallel(n) },
                            shape = glassItemShape(i, counts.size),
                            colors = glassSegmentedColors(),
                            icon = {},
                        ) { Text("$n ta", maxLines = 1) }
                    }
                }
            }
            RowDivider()
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RowIcon(Icons.Rounded.Speed)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(tr(tr("Tezlik çegarasi")), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            tr(tr("Har bir yuklaş uçun alohida")),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    uz.vohid.vport.data.SpeedLimit.entries.forEach { l ->
                        FilterChip(
                            selected = settings.speedLimit == l,
                            onClick = { vm.setSpeedLimit(l) },
                            label = { Text(l.label) },
                        )
                    }
                }
            }
            RowDivider()
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RowIcon(Icons.Rounded.Bolt)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(tr(tr("Tezlaştiriş")), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            tr(tr("Video bölaklab tuşadi. Faqat video va musiqaga")),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().segmentTrack()) {
                    uz.vohid.vport.data.FRAGMENT_OPTIONS.forEachIndexed { i, n ->
                        SegmentedButton(
                            selected = settings.fragmentThreads == n,
                            onClick = { vm.setFragmentThreads(n) },
                            shape = glassItemShape(i, uz.vohid.vport.data.FRAGMENT_OPTIONS.size),
                            colors = glassSegmentedColors(),
                            icon = {},
                        ) { Text(if (n == 4) "4 (tavsiya)" else "$n", maxLines = 1) }
                    }
                }
            }
        }

        SectionLabel(tr(tr("Fon rejimi")))
        SettingsCard {
            var unrestricted by remember { mutableStateOf(isBatteryUnrestricted(context)) }
            LifecycleResumeEffect(Unit) {
                unrestricted = isBatteryUnrestricted(context)
                onPauseOrDispose { }
            }
            SwitchRow(
                icon = Icons.Rounded.BatteryChargingFull,
                title = tr(tr("Batareya çeklovisiz işlaş")),
                subtitle = if (unrestricted) tr(tr("Yoqilgan")) else tr(tr("Ekran öçiq paytda yuklaş uzilmasligi uçun")),
                checked = unrestricted,
                onChange = { want ->
                    if (want) {
                        requestBatteryUnrestricted(context)
                    } else {
                        // Android ilovaga cheklovni o'zi qaytarishga ruxsat bermaydi: tizim ro'yxati ochiladi
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                        }
                    }
                },
            )
        }
        }
        if (page == "links") {
        SectionLabel(tr(tr("Köp havola")))
        SettingsCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val bulkModes = uz.vohid.vport.data.BulkMode.entries
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().segmentTrack()) {
                    bulkModes.forEachIndexed { i, mode ->
                        SegmentedButton(
                            selected = settings.bulkMode == mode,
                            onClick = { vm.setBulkMode(mode) },
                            shape = glassItemShape(i, bulkModes.size),
                            colors = glassSegmentedColors(),
                            icon = {},
                        ) { Text(mode.label, maxLines = 1) }
                    }
                }
                Text(
                    text = settings.bulkMode.hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        SectionLabel("Playlist")
        SettingsCard {
            val appContext = LocalContext.current.applicationContext
            var archived by remember { mutableStateOf(uz.vohid.vport.download.PlaylistArchive.count(appContext)) }
            var confirmClear by remember { mutableStateOf(false) }
            SwitchRow(
                icon = Icons.Rounded.PlaylistAddCheck,
                title = tr(tr("Yuklanganlarini ötkazib yuboriş")),
                subtitle = tr(tr("Playlist qayta yuklanganda faqat yangi videolar tuşadi")),
                checked = settings.skipDownloaded,
                onChange = vm::setSkipDownloaded,
            )
            RowDivider()
            ActionRow(
                icon = Icons.Rounded.DeleteSweep,
                title = tr(tr("Yuklangan videolar röyxatini tozalaş")),
                subtitle = if (archived == 0) "Hozirça böş" else "$archived ta video röyxatda",
                onClick = { if (archived > 0) confirmClear = true },
                trailing = null,
            )
            if (confirmClear) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { confirmClear = false },
                    title = { Text(tr(tr("Röyxat tozalansinmi?"))) },
                    text = { Text(tr(tr("Playlistlar keyingi yuklaşda hamma videolarni qaytadan yuklaydi. Telefondagi fayllar öçmaydi."))) },
                    confirmButton = {
                        TextButton(onClick = {
                            uz.vohid.vport.download.PlaylistArchive.clear(appContext)
                            archived = 0
                            confirmClear = false
                        }) { Text(tr(tr("Tozalaş"))) }
                    },
                    dismissButton = { TextButton(onClick = { confirmClear = false }) { Text(tr(tr("Bekor qiliş"))) } },
                )
            }
        }

        }
        if (page == "comfort") {
        NotificationsSection(vm)
        }
        if (page == "storage") {
        SectionLabel(tr(tr("Fayl nomi")))
        SettingsCard {
            uz.vohid.vport.data.FileNameTemplate.entries.forEachIndexed { i, t ->
                if (i > 0) RowDivider()
                ChoiceRow(
                    title = t.label,
                    subtitle = t.example,
                    selected = settings.fileNameTemplate == t,
                    onClick = { vm.setFileNameTemplate(t) },
                )
            }
            if (settings.fileNameTemplate == uz.vohid.vport.data.FileNameTemplate.CUSTOM) {
                RowDivider()
                CustomNameEditor(settings.customFileName, vm::setCustomFileName)
            }
        }
        Caption(tr(tr("Playlistda nomlar takrorlanmasligi uçun oxiriga [id] qöşiladi. Özgariş keyingi yuklaşlarga taʼsir qiladi")))
        SectionLabel(tr(tr("Xotira")))
        SettingsCard {
            val storage by vm.storage.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) { vm.refreshStorage() }
            InfoRow(tr(tr("Video fayllar")), storage.video?.let { formatBytes(it) } ?: tr(tr("Hisoblanmoqda…")))
            RowDivider()
            InfoRow(tr(tr("Musiqa fayllari")), storage.music?.let { formatBytes(it) } ?: tr(tr("Hisoblanmoqda…")))
            RowDivider()
            ActionRow(
                icon = Icons.Rounded.DeleteSweep,
                title = tr(tr("Keşni tozalaş")),
                subtitle = when {
                    cache.busy -> tr(tr("Tozalanmoqda…"))
                    cache.message != null -> cache.message.orEmpty()
                    else -> tr(tr("Yuklab olingan fayllar saqlanib qoladi"))
                },
                onClick = vm::clearCache,
                trailing = {
                    if (cache.busy) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = cache.bytes?.let { formatBytes(it) } ?: "…",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )
        }
        }
    }
}

internal fun downloadPageTitle(page: String) = when (page) {
    "video" -> tr(tr("Video va musiqa"))
    "network" -> tr(tr("Tarmoq va tezlik"))
    "links" -> tr(tr("Havolalar va playlist"))
    "storage" -> tr(tr("Fayllar va xotira"))
    else -> tr(tr("Bildirişnomalar"))
}

/** «Yuklash» bo'limining bosh sahifasi: har bir mavzu alohida ichki sahifada. */
@Composable
fun DownloadHubScreen(vm: SettingsViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val videoFolder = settings.saveTreeUri?.let { describeTree(Uri.parse(it)) } ?: DEFAULT_FOLDER
    val networkShort = when (settings.networkMode) {
        uz.vohid.vport.data.NetworkMode.ANY -> tr(tr("Hammasi"))
        uz.vohid.vport.data.NetworkMode.WIFI -> tr(tr("Faqat Wi‑Fi"))
        uz.vohid.vport.data.NetworkMode.MOBILE -> tr(tr("Faqat mobil"))
    }
    SettingsPage(title = tr(tr("Yuklaş va xotira")), onBack = onBack) {
        CategoryGroup {
            CategoryRow(
                icon = Icons.Rounded.Movie,
                title = tr(tr("Video va musiqa")),
                subtitle = "${settings.defaultQuality.label} · MP3 ${settings.musicQuality.label} · $videoFolder",
                onClick = { onNavigate(SettingsRoutes.DL_VIDEO) },
                changed = "video" in settings.changedPages() || "music" in settings.changedPages(),
            )
            CategoryDivider()
            CategoryRow(
                icon = Icons.Rounded.Speed,
                title = tr(tr("Tarmoq va tezlik")),
                subtitle = "$networkShort · ${settings.maxParallel} ta parallel · ${settings.speedLimit.label}",
                onClick = { onNavigate(SettingsRoutes.DL_NETWORK) },
                changed = "network" in settings.changedPages(),
            )
            CategoryDivider()
            CategoryRow(
                icon = Icons.Rounded.Link,
                title = tr(tr("Havolalar va playlist")),
                subtitle = "${settings.bulkMode.label} · playlist",
                onClick = { onNavigate(SettingsRoutes.DL_LINKS) },
                changed = "links" in settings.changedPages(),
            )
            CategoryDivider()
            CategoryRow(
                icon = Icons.Rounded.Storage,
                title = tr(tr("Fayllar va xotira")),
                subtitle = tr(tr("Fayl nomi · band joy · keş")),
                onClick = { onNavigate(SettingsRoutes.DL_STORAGE) },
                changed = "storage" in settings.changedPages(),
            )
        }
    }
}

// ======================= Ilova haqida =======================

/** «O'z shablonim» maydoni: tez qo'shish chiplari, tekshiruv va oldindan ko'rish. */
@Composable
internal fun CustomNameEditor(saved: String, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(saved) }
    LaunchedEffect(saved) { text = saved }
    val check = remember(text) { uz.vohid.vport.download.FileNameBuilder.check(text) }
    val preview = remember(text) { uz.vohid.vport.download.FileNameBuilder.preview(text) }
    val max = uz.vohid.vport.download.FileNameBuilder.MAX_LENGTH
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it.take(max) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(tr(tr("Şablon"))) },
            placeholder = { Text("{uploader} - {title}") },
            isError = check is uz.vohid.vport.download.FileNameBuilder.Check.Bad,
            supportingText = {
                Text(
                    when (check) {
                        is uz.vohid.vport.download.FileNameBuilder.Check.Bad -> check.reason
                        else -> tr(tr("Körinişi: {0}"), (preview.orEmpty()))
                    },
                )
            },
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            uz.vohid.vport.download.FileNameBuilder.tokens.forEach { t ->
                androidx.compose.material3.AssistChip(
                    onClick = { text = (text + "{${t.key}}").take(max) },
                    label = { Text(t.label) },
                )
            }
        }
        FilledTonalButton(
            onClick = { onSave(text) },
            enabled = check is uz.vohid.vport.download.FileNameBuilder.Check.Ok && text.trim() != saved,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) { Text(tr(tr("Saqlaş"))) }
    }
}
