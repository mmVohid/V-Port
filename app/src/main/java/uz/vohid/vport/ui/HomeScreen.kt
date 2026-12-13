package uz.vohid.vport.ui

import uz.vohid.vport.tr
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.ui.res.imageResource
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import uz.vohid.vport.data.PlaylistEntry
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Check
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import coil.request.ImageRequest
import uz.vohid.vport.data.PhotoInfo
import uz.vohid.vport.data.PhotoItem
import uz.vohid.vport.data.PhotoKind
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import uz.vohid.vport.download.formatBytes
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import uz.vohid.vport.data.MediaInfo
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.runtime.produceState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import uz.vohid.vport.VPortApp
import uz.vohid.vport.download.DownloadItem
import uz.vohid.vport.download.ErrorAction
import uz.vohid.vport.download.errorAction
import uz.vohid.vport.download.DownloadManager
import uz.vohid.vport.download.TimeRange
import uz.vohid.vport.download.formatDuration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: HomeViewModel,
    snackbar: SnackbarHostState,
    onOpenDownloads: (uz.vohid.vport.data.MediaFormat) -> Unit,
    onOpenSettings: () -> Unit,
    onErrorAction: (ErrorAction) -> Unit = {},
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val ui by vm.ui.collectAsStateWithLifecycle()
    val banner by vm.banner.collectAsStateWithLifecycle()
    val update by vm.update.collectAsStateWithLifecycle()
    var showPicker by remember { mutableStateOf(false) }
    var showNews by remember { mutableStateOf(false) }
    val hasNews by vm.hasNews.collectAsStateWithLifecycle()
    if (ui.duplicate) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = vm::dismissDuplicate,
            title = { Text(if (ui.photo != null) tr("Bu post avval yuklangan") else tr("Bu video avval yuklangan")) },
            text = { Text(tr("Şu havola ilgari yuklab olingan. Yana yuklaysizmi?")) },
            confirmButton = {
                TextButton(onClick = { if (ui.photo != null) vm.downloadPhoto(force = true) else vm.download(force = true) }) { Text(tr("Yana yuklaş")) }
            },
            dismissButton = { TextButton(onClick = vm::dismissDuplicate) { Text(tr("Bekor qiliş")) } },
        )
    }
    // Faqat faol yuklashlar id ro'yxati kuzatiladi: progress o'zgarganda butun sahifa emas, faqat o'sha qator qayta chiziladi
    val activeIds by remember {
        DownloadManager.items
            .map { list -> list.filter { it.isActive }.map { it.id } }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    // Pastdagi Rasm / Musiqa / Video tugmalaridagi faol yuklashlar soni (video, musiqa, rasm)
    val activeByType by remember {
        DownloadManager.items
            .map { list ->
                val active = list.filter { it.isActive }
                Triple(
                    active.count { it.format == uz.vohid.vport.data.MediaFormat.MP4 },
                    active.count { it.format == uz.vohid.vport.data.MediaFormat.MP3 },
                    active.count { it.format == uz.vohid.vport.data.MediaFormat.PHOTO },
                )
            }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = Triple(0, 0, 0))
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val focus = LocalFocusManager.current
    val keyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    // Ma'lumot kelganda klaviatura yopiladi: "Yuklash" tugmasi va sifat tanlovi ko'rinib qoladi
    LaunchedEffect(ui.info != null || ui.photo != null) {
        if (ui.info != null || ui.photo != null) {
            keyboard?.hide()
            focus.clearFocus()
        }
    }
    val haptic = LocalHapticFeedback.current
    val engineState by produceState(0) {
        value = if (VPortApp.engineReady.isCompleted) 1 else 0
        value = if (runCatching { VPortApp.engineReady.await() }.isSuccess) 1 else 2
    }
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    val pasteFromClipboard: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (!vm.onPaste(clipboard.getText()?.text.orEmpty())) {
            scope.launch { snackbar.showSnackbar(tr("Buferda havola yöq")) }
        }
    }
    LaunchedEffect(Unit) { vm.events.collect { snackbar.showSnackbar(it) } }

    if (showNews) {
        WhatsNewSheet(onSeen = vm::markNewsSeen, onDismiss = { showNews = false })
    }

    val pickInfo = ui.info
    if (showPicker && pickInfo != null && pickInfo.entries.isNotEmpty()) {
        PlaylistPickerSheet(
            entries = pickInfo.entries,
            initial = ui.selectedEntries,
            onDone = {
                vm.setSelectedEntries(it)
                showPicker = false
            },
            onDismiss = { showPicker = false },
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            HomeHeader(
                engineState = engineState,
                hasNews = hasNews,
                onNews = { showNews = true },
                onSettings = onOpenSettings,
            )
        },
    ) { pad ->
      val side = adaptiveSidePadding()
      Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(
                start = side,
                end = side,
                top = pad.calculateTopPadding() + 20.dp,
                bottom = 104.dp + navBottom,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            update?.let { u ->
                item(key = "update") {
                    UpdateBanner(
                        version = u.version,
                        onDownload = { openExternalUrl(context, u.url) },
                        onDismiss = vm::dismissUpdate,
                        modifier = Modifier.animateItem(),
                    )
                }
            }
            if (banner.phase != BannerPhase.HIDDEN) {
                item(key = "engine") {
                    EngineBanner(
                        state = banner,
                        onUpdate = vm::updateEngineNow,
                        onDismiss = vm::dismissBanner,
                        modifier = Modifier.animateItem(),
                    )
                }
            }
            item(key = "url") {
                OutlinedTextField(
                    value = ui.url,
                    onValueChange = { vm.onUrlChange(it) },
                    modifier = Modifier.fillMaxWidth().glass(RoundedCornerShape(20.dp)),
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    label = { Text(tr("Havola")) },
                    placeholder = { Text("https://…") },
                    leadingIcon = { PlatformBadge(ui.url) },
                    trailingIcon = if (ui.url.isNotEmpty()) {
                        {
                            IconButton(onClick = { vm.onUrlChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = tr("Tozalaş"))
                            }
                        }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        focus.clearFocus()
                        vm.onUrlChange(ui.url, immediate = true)
                    }),
                )
            }

            item(key = "loading") {
                AnimatedVisibility(visible = ui.fetching) { SkeletonInfo() }
            }

            item(key = "error") {
                AnimatedVisibility(visible = ui.error != null) {
                    ErrorCard(
                        message = ui.error.orEmpty(),
                        detail = ui.errorDetail,
                        url = ui.url,
                        onRetry = vm::retryFetch,
                        onAction = onErrorAction,
                    )
                }
            }

            ui.bulk?.let { bulk ->
                item(key = "bulk-header") {
                    BulkHeader(
                        bulk = bulk,
                        onCancel = vm::cancelBulk,
                        onAll = { vm.setAllBulk(true) },
                        onNone = { vm.setAllBulk(false) },
                    )
                }
                items(bulk.urls.size, key = { "bulk-$it" }, contentType = { "bulk-row" }) { i ->
                    BulkRow(
                        url = bulk.urls[i],
                        checked = i in bulk.selected,
                        selectable = bulk.selectable,
                        onToggle = { vm.toggleBulk(i) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }

            item(key = "info") {
                AnimatedVisibility(visible = ui.info != null) {
                    ui.info?.let { info ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            InfoCard(info)
                            OptionsCard(ui = ui, vm = vm, onPickEntries = { showPicker = true })
                        }
                    }
                }
            }

            ui.photo?.let { photo ->
                item(key = "photo-header") {
                    PhotoHeader(
                        photo = photo,
                        selected = ui.photoSelected.size,
                        onCancel = { vm.onUrlChange("") },
                        onAll = { vm.setAllPhotos(true) },
                        onNone = { vm.setAllPhotos(false) },
                    )
                }
                val rows = photo.items.chunked(PHOTO_COLUMNS)
                items(rows.size, key = { "photo-row-$it" }, contentType = { "photo-row" }) { i ->
                    PhotoRow(
                        row = rows[i],
                        selected = ui.photoSelected,
                        onToggle = vm::togglePhoto,
                        modifier = Modifier.animateItem(),
                    )
                }
                item(key = "photo-note") {
                    Text(
                        text = tr("Rasmlar asl sifatida galereyadagi V-Port albomiga saqlanadi. Boşqalarning rasmlarini ruxsatsiz qayta joylamang."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
            }

            if (activeIds.isNotEmpty()) {
                item(key = "active-header") {
                    Text(
                        text = tr("Faol yuklaşlar"),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 4.dp, top = 12.dp),
                    )
                }
                items(activeIds, key = { it }, contentType = { "download" }) { id ->
                    ActiveDownloadRow(id = id, modifier = Modifier.animateItem())
                }
            } else if (ui.info == null && ui.photo == null && !ui.fetching && ui.error == null) {
                item(key = "empty") { EmptyState() }
            }
        }
        AnimatedVisibility(
            visible = !imeVisible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
        ) {
            FloatingBar(
                onPaste = pasteFromClipboard,
                onPhotos = { onOpenDownloads(uz.vohid.vport.data.MediaFormat.PHOTO) },
                onVideos = { onOpenDownloads(uz.vohid.vport.data.MediaFormat.MP4) },
                onMusic = { onOpenDownloads(uz.vohid.vport.data.MediaFormat.MP3) },
                videoActive = activeByType.first,
                musicActive = activeByType.second,
                photoActive = activeByType.third,
                downloadLabel = run {
                    val bulk = ui.bulk
                    val info = ui.info
                    when {
                        ui.photo != null -> tr("Rasmlarni yuklaş ({0})", ui.photoSelected.size)
                        bulk != null ->
                            if (bulk.selectable) tr("Tanlanganlarni yuklaş ({0})", bulk.selected.size) else tr("{0} ta havolani yuklaş", bulk.urls.size)
                        info != null ->
                            if (info.isPlaylist) tr("Playlistni yuklaş ({0})", (ui.selectedEntries?.size ?: info.entryCount)) else if (ui.format == uz.vohid.vport.data.MediaFormat.MP3) tr("MP3 yuklaş") else tr("Videoni yuklaş")
                        else -> null
                    }
                },
                downloadEnabled = (ui.bulk?.selected?.isNotEmpty() ?: true) && ui.selectedEntries?.isEmpty() != true &&
                    (ui.photo == null || ui.photoSelected.isNotEmpty()),
                onDownload = {
                    focus.clearFocus()
                    keyboard?.hide()
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    when {
                        ui.bulk != null -> vm.downloadBulk()
                        ui.photo != null -> vm.downloadPhoto()
                        else -> vm.download()
                    }
                },
            )
        }
      }
    }
}

/** Ma'lumot olinayotganda: tayyor kartalar shakli (joy-egalari). Kartalar chiqqanda sahifa sakramaydi. */
@Composable
private fun SkeletonInfo() {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse",
    )
    val block = MaterialTheme.colorScheme.surfaceContainerHighest
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = pulse }
            .semantics { contentDescription = tr("Maʼlumot olinmoqda") },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().glass(RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = glassCardColors(),
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(width = 128.dp, height = 72.dp).clip(RoundedCornerShape(12.dp)).background(block))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonLine(1f)
                    SkeletonLine(0.6f)
                    SkeletonLine(0.35f, 10.dp)
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth().glass(RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = glassCardColors(),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SkeletonLine(0.3f, 12.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(4) {
                        Box(Modifier.size(width = 64.dp, height = 32.dp).clip(RoundedCornerShape(8.dp)).background(block))
                    }
                }
            }
        }
    }
}

@Composable
private fun SkeletonLine(fraction: Float, height: androidx.compose.ui.unit.Dp = 14.dp) {
    Box(
        Modifier
            .fillMaxWidth(fraction)
            .height(height)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    )
}

/** Faol yuklash qatori o'z holatini o'zi kuzatadi: progress o'zgarganda faqat shu qator qayta chiziladi. */
@Composable
private fun ActiveDownloadRow(id: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val item by remember(id) {
        DownloadManager.items.map { list -> list.firstOrNull { it.id == id } }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = DownloadManager.items.value.firstOrNull { it.id == id })
    val current = item ?: return
    DownloadRow(
        item = current,
        onCancel = { DownloadManager.cancel(id) },
        onRetry = { DownloadManager.retry(id) },
        onOpen = { openFile(context, current) },
        onRemove = { DownloadManager.remove(id) },
        modifier = modifier,
    )
}

@Composable
private fun ErrorCard(message: String, detail: String?, url: String, onRetry: () -> Unit, onAction: (ErrorAction) -> Unit) {
    // Sifatni almashtirish faqat yuklash qatorida mazmunli; bu yerda sifat tanlagich bor
    val action = errorAction(detail).takeIf { it != ErrorAction.BEST_QUALITY } ?: ErrorAction.NONE
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth().glass(
            RoundedCornerShape(20.dp),
            tint = MaterialTheme.colorScheme.errorContainer,
            tintAlpha = 0.65f,
        ),
        shape = RoundedCornerShape(20.dp),
        colors = glassCardColors(MaterialTheme.colorScheme.onErrorContainer),
    ) {
        Column(Modifier.padding(start = 16.dp, top = 14.dp, end = 8.dp, bottom = 6.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, modifier = Modifier.padding(top = 1.dp))
                Spacer(Modifier.width(12.dp))
                Text(message, Modifier.weight(1f).padding(end = 8.dp), style = MaterialTheme.typography.bodyMedium)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!detail.isNullOrBlank()) {
                    TextButton(onClick = {
                        clipboard.setText(androidx.compose.ui.text.AnnotatedString("$url\n$detail"))
                        Toast.makeText(context, tr("Xato matni nusxalandi"), Toast.LENGTH_SHORT).show()
                    }, modifier = Modifier.heightIn(min = 48.dp)) { Text(tr("Nusxalaş")) }
                }
                if (action != ErrorAction.NONE) {
                    TextButton(onClick = { onAction(action) }, modifier = Modifier.heightIn(min = 48.dp)) { Text(action.label) }
                }
                androidx.compose.material3.FilledTonalButton(onClick = onRetry, modifier = Modifier.heightIn(min = 48.dp)) { Text(tr("Qayta")) }
            }
        }
    }
}

@Composable
private fun InfoCard(info: MediaInfo) {
    Card(
        modifier = Modifier.fillMaxWidth().glass(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = glassCardColors(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Thumbnail(info.thumbnail, modifier = Modifier.size(width = 128.dp, height = 72.dp))
            Spacer(Modifier.width(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = info.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                info.uploader?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val meta = if (info.isPlaylist) {
                    tr("Playlist · {0} ta video", info.entryCount)
                } else {
                    info.durationSec?.let { formatDuration(it) }
                }
                meta?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun OptionsCard(ui: HomeUi, vm: HomeViewModel, onPickEntries: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().glass(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = glassCardColors(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Tur: video (MP4) yoki faqat ovoz (MP3). Tanlov faqat shu yuklash uchun
            androidx.compose.material3.SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().segmentTrack()) {
                listOf(uz.vohid.vport.data.MediaFormat.MP4 to "Video", uz.vohid.vport.data.MediaFormat.MP3 to tr("Musiqa")).forEachIndexed { i, (f, label) ->
                    SegmentedButton(
                        selected = ui.format == f,
                        onClick = { vm.setFormat(f) },
                        shape = glassItemShape(i, 2),
                        colors = glassSegmentedColors(),
                        icon = {},
                    ) {
                        // Ikona va yozuv bitta qatorda: aks holda ustma-ust tushadi
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (f == uz.vohid.vport.data.MediaFormat.MP3) Icons.Rounded.MusicNote else Icons.Rounded.Movie,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }
            if (ui.format == uz.vohid.vport.data.MediaFormat.MP3) {
                Text(
                    text = tr("Faqat ovoz (MP3) · eng yaxşi sifat"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = tr("Video sifati"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ui.availableQualities.forEach { q ->
                        val size = ui.info?.sizes?.get(q)
                        FilterChip(
                            selected = ui.quality == q,
                            onClick = { vm.setQuality(q) },
                            label = { Text(if (size != null) "${q.label} · ~${formatBytes(size)}" else q.label) },
                        )
                    }
                }
            }

            val info = ui.info
            // Videoning bir qismini yuklash (faqat bitta video uchun)
            if (info != null && !info.isPlaylist && (info.durationSec ?: 0L) > 1L) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Faqat bir qismini yuklaş"), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            tr("Boşlaniş va tugaş vaqtini özingiz belgilang"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = ui.sectionOn, onCheckedChange = vm::setSectionOn)
                }
                if (ui.sectionOn) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = ui.sectionStart,
                            onValueChange = vm::setSectionStart,
                            label = { Text(tr("Boşlaniş")) },
                            placeholder = { Text("0:00") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = ui.sectionEnd,
                            onValueChange = vm::setSectionEnd,
                            label = { Text(tr("Tugaş")) },
                            placeholder = { Text(TimeRange.format(info.durationSec ?: 0L)) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        tr("Video uzunligi {0}. Vaqt 1:20 yoki 1:02:03 körinişida yoziladi", (TimeRange.format(info.durationSec ?: 0L))),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (info != null && info.isPlaylist && info.entries.isNotEmpty()) {
                val picked = ui.selectedEntries
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onPickEntries)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Videolarni tanlaş"), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = if (picked == null) tr("Hammasi ({0})", info.entryCount) else tr("{0} / {1} tanlangan", picked.size, info.entryCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
                }
            }

            if (info != null && info.isPlaylist) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Yuklanganlarini ötkazib yuboriş"), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            tr("Avval yuklangan videolar qayta tuşmaydi, faqat yangilari"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = ui.skipDownloaded, onCheckedChange = vm::setSkipDownloaded)
                }
            }

            if (ui.hasVideoAndList) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Butun playlistni yuklaş"), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            tr("Havola playlist içidagi videoga tegişli"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = ui.wholePlaylist, onCheckedChange = vm::setWholePlaylist)
                }
            }
        }
    }
}

private val URL_REGEX = Regex("""https?://\S+""")

@Composable
private fun HomeHeader(engineState: Int, hasNews: Boolean, onNews: () -> Unit, onSettings: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "V-Port",
            style = MaterialTheme.typography.headlineLarge.copy(
                color = scheme.onSurface,
                fontWeight = FontWeight.ExtraBold,
            ),
            modifier = Modifier.weight(1f),
        )
        // Holat faqat muammo bo'lganda ko'rsatiladi
        AnimatedVisibility(visible = engineState == 2, enter = fadeIn(), exit = fadeOut()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .glass(RoundedCornerShape(50), tintAlpha = 0.45f)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(scheme.error))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Yuklovçi xatosi"), style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.width(10.dp))
            }
        }
        NewsButton(hasNews = hasNews, onClick = onNews)
        Spacer(Modifier.width(8.dp))
        // Sozlamalar yuqorida, yangiliklar yonida: pastdagi panel kundalik amallarga qoladi
        Box(
            modifier = Modifier
                .size(48.dp)
                .glass(CircleShape, tint = scheme.primaryContainer, tintAlpha = 0.4f),
            contentAlignment = Alignment.Center,
        ) {
            IconButton(onClick = onSettings, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Settings, contentDescription = tr("Sozlamalar"), tint = scheme.primary, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun FloatingBar(
    onPaste: () -> Unit,
    onPhotos: () -> Unit,
    onVideos: () -> Unit,
    onMusic: () -> Unit,
    videoActive: Int,
    musicActive: Int,
    photoActive: Int,
    /** null bo'lsa — oddiy panel; bo'lmasa asosiy tugma "yuklash" ga aylanadi. */
    downloadLabel: String?,
    downloadEnabled: Boolean,
    onDownload: () -> Unit,
) {
    val pasteSource = remember { MutableInteractionSource() }
    val downloadSource = remember { MutableInteractionSource() }
    val setSource = remember { MutableInteractionSource() }
    val dlSource = remember { MutableInteractionSource() }
    val photoSource = remember { MutableInteractionSource() }
    val side = adaptiveSidePadding()
    Row(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(start = side, end = side, top = 12.dp, bottom = 16.dp)
            .fillMaxWidth()
            .glass(RoundedCornerShape(32.dp), tintAlpha = 0.88f)
            // Eng tiniq shishada ro'yxat tepasidan o'tayotgan kontent ustida ham tugmalar o'qilishi uchun yengil fon
            .then(if (isGlass()) Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)) else Modifier)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Crossfade(targetState = downloadLabel, modifier = Modifier.weight(1f), label = "mainAction") { label ->
            if (label == null) {
                Button(
                    onClick = onPaste,
                    interactionSource = pasteSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .pressScale(pasteSource),
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        tr("Joylaş"),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Button(
                    onClick = onDownload,
                    enabled = downloadEnabled,
                    interactionSource = downloadSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .pressScale(downloadSource),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(label, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                }
            }
        }
        if (downloadLabel == null) {
            BarAction(Icons.Rounded.PhotoLibrary, tr("Rasm"), photoActive, onPhotos, photoSource, tr("Rasm yuklaşlari"))
            BarAction(Icons.Rounded.LibraryMusic, tr("Musiqa"), musicActive, onMusic, dlSource, tr("Musiqa yuklaşlari"))
            BarAction(Icons.Rounded.VideoLibrary, tr("Video"), videoActive, onVideos, setSource, tr("Video yuklaşlari"))
        }
    }
}

/** Pastki panel amali: ikonka + qisqa yozuv (tanish belgi), 56x52dp tegiş maydoni, bosilganda yumşoq kichrayiş. */
@Composable
private fun BarAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    badge: Int,
    onClick: () -> Unit,
    source: MutableInteractionSource,
    description: String,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .width(56.dp)
            .heightIn(min = 52.dp)
            .pressScale(source)
            .clip(RoundedCornerShape(18.dp))
            .background(scheme.onSurface.copy(alpha = 0.07f))
            .clickable(interactionSource = source, indication = androidx.compose.foundation.LocalIndication.current, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BadgedBox(badge = { if (badge > 0) Badge { Text("$badge") } }) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp), tint = scheme.onSurface)
        }
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Havola domeniga qarab platforma belgisi; noma'lum bo'lsa oddiy havola ikonkasi. */
@Composable
private fun PlatformBadge(url: String) {
    val scheme = MaterialTheme.colorScheme
    val host = if (url.isBlank()) null else runCatching { Uri.parse(url.trim()).host?.lowercase() }.getOrNull()
    val (color, icon) = when {
        host == null -> null to Icons.Rounded.Link
        "youtube" in host || "youtu.be" in host -> Color(0xFFFF0033) to Icons.Rounded.PlayArrow
        "instagram" in host -> Color(0xFFE1306C) to Icons.Rounded.CameraAlt
        "tiktok" in host -> Color(0xFF00BFB3) to Icons.Rounded.MusicNote
        "facebook" in host || "fb.watch" in host -> Color(0xFF1877F2) to Icons.Rounded.ThumbUp
        "twitter" in host || host == "x.com" || host.endsWith(".x.com") -> Color(0xFF1D9BF0) to Icons.Rounded.Tag
        else -> scheme.primary to Icons.Rounded.Public
    }
    if (color == null) {
        Icon(icon, contentDescription = null)
    } else {
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(color),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun UpdateBanner(version: String, onDownload: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().glass(
            RoundedCornerShape(20.dp),
            tint = MaterialTheme.colorScheme.primaryContainer,
            tintAlpha = 0.85f,
        ),
        shape = RoundedCornerShape(20.dp),
        colors = glassCardColors(MaterialTheme.colorScheme.onPrimaryContainer),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.SystemUpdate, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(tr("Yangi versiya bor"), style = MaterialTheme.typography.titleSmall)
                Text("v$version", style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onDownload) { Text(tr("Yuklab oliş")) }
            IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = tr("Yopiş")) }
        }
    }
}

private fun openExternalUrl(context: android.content.Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, tr("Brauzer topilmadi"), Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun BulkHeader(bulk: BulkUi, onCancel: () -> Unit, onAll: () -> Unit, onNone: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().glass(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = glassCardColors(),
    ) {
        Column(Modifier.padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("{0} ta havola topildi", bulk.urls.size), style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = if (bulk.selectable) tr("Kerakli havolalarni belgilang") else tr("Hammasi navbatga qöşiladi"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onCancel) { Text(tr("Bekor qiliş")) }
            }
            if (bulk.selectable) {
                Row {
                    TextButton(onClick = onAll) { Text(tr("Hammasi")) }
                    TextButton(onClick = onNone) { Text(tr("Heç biri")) }
                }
            }
        }
    }
}

@Composable
private fun BulkRow(url: String, checked: Boolean, selectable: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val host = runCatching { Uri.parse(url).host }.getOrNull() ?: url
    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(16.dp))
            .let { if (selectable) it.clickable(onClick = onToggle) else it }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selectable) {
            Checkbox(checked = checked, onCheckedChange = null)
            Spacer(Modifier.width(12.dp))
        }
        PlatformBadge(url)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(host, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                url,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Playlistdan kerakli videolarni belgilash oynasi. Hammasi belgilangan bo'lsa, null qaytadi (= hammasi). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaylistPickerSheet(
    entries: List<PlaylistEntry>,
    initial: Set<Int>?,
    onDone: (Set<Int>?) -> Unit,
    onDismiss: () -> Unit,
) {
    var selected by remember { mutableStateOf(initial ?: entries.map { it.index }.toSet()) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr("Videolarni tanlang"), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                Text(
                    "${selected.size} / ${entries.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Row(Modifier.padding(horizontal = 12.dp)) {
                TextButton(onClick = { selected = entries.map { it.index }.toSet() }) { Text(tr("Hammasi")) }
                TextButton(onClick = { selected = emptySet() }) { Text(tr("Heç biri")) }
            }
            LazyColumn(Modifier.weight(1f, fill = false)) {
                items(entries, key = { it.index }, contentType = { "entry" }) { e ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selected = if (e.index in selected) selected - e.index else selected + e.index
                            }
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = e.index in selected, onCheckedChange = null)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "${e.index}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(28.dp),
                        )
                        Column(Modifier.weight(1f)) {
                            Text(e.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            e.durationSec?.let {
                                Text(
                                    formatDuration(it),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
            Button(
                onClick = { onDone(if (selected.size == entries.size) null else selected) },
                enabled = selected.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .height(52.dp),
            ) {
                Text(tr("Tayyor ({0})", selected.size), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

private const val PHOTO_COLUMNS = 3

/** Rasm posti sarlavhasi: nechta fayl topilgani va hammasini belgilash/bekor qilish. */
@Composable
private fun PhotoHeader(photo: PhotoInfo, selected: Int, onCancel: () -> Unit, onAll: () -> Unit, onNone: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().glass(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = glassCardColors(),
    ) {
        Column(Modifier.padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = photo.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val audio = photo.items.count { it.kind == PhotoKind.AUDIO }
                    val parts = listOfNotNull(
                        photo.uploader,
                        tr("{0} ta rasm", photo.imageCount).takeIf { photo.imageCount > 0 },
                        tr("musiqa bor").takeIf { audio > 0 },
                    )
                    Text(
                        text = parts.joinToString(" · ").ifBlank { tr("Fayllar topildi") },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                TextButton(onClick = onCancel) { Text(tr("Bekor qiliş")) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onAll) { Text(tr("Hammasi")) }
                TextButton(onClick = onNone) { Text(tr("Heç biri")) }
                Spacer(Modifier.weight(1f))
                Text(
                    text = tr("{0}/{1} tanlandi", selected, photo.items.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun PhotoRow(row: List<PhotoItem>, selected: Set<Int>, onToggle: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        row.forEach { item ->
            PhotoCell(
                item = item,
                checked = item.index in selected,
                onToggle = { onToggle(item.index) },
                modifier = Modifier.weight(1f),
            )
        }
        // Oxirgi qator to'lmasa, kataklar bir xil kenglikda qoladi
        repeat(PHOTO_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
    }
}

/** Bitta rasm (yoki musiqa/video) katagi: bosilganda belgilanadi. */
@Composable
private fun PhotoCell(item: PhotoItem, checked: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    val context = LocalContext.current
    val label = when (item.kind) {
        PhotoKind.IMAGE -> tr("Rasm {0}", item.index)
        PhotoKind.AUDIO -> tr("Musiqa")
        PhotoKind.VIDEO -> "Video ${item.index}"
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(scheme.surfaceContainerHighest)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        if (item.kind == PhotoKind.IMAGE) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(item.url)
                    .apply { item.referer?.let { addHeader("Referer", it) } }
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(
                    imageVector = if (item.kind == PhotoKind.AUDIO) Icons.Rounded.MusicNote else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp),
                )
                Text(
                    text = if (item.kind == PhotoKind.AUDIO) "Musiqa" else "Video",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
        if (checked) {
            Box(Modifier.fillMaxSize().border(3.dp, scheme.primary, shape))
        }
        // Belgi: tanlanganda ichida galochka bor (faqat rangga tayanmaydi)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(if (checked) scheme.primary else Color.Black.copy(alpha = 0.35f))
                .border(1.5.dp, if (checked) scheme.primary else Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier.size(172.dp).glass(CircleShape, tint = MaterialTheme.colorScheme.primaryContainer, tintAlpha = 0.35f),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.foundation.Image(
                bitmap = androidx.compose.ui.graphics.ImageBitmap.imageResource(uz.vohid.vport.R.drawable.vohid_logo),
                contentDescription = null,
                modifier = Modifier.size(124.dp),
                // Piksel uslubi tiniq qolishi uchun yumshatilmaydi
                filterQuality = androidx.compose.ui.graphics.FilterQuality.None,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(tr("Havola qöşing"), style = MaterialTheme.typography.titleMedium)
        Text(
            text = tr("Havolani nusxalang va pastdagi tugmani bosing yoki boşqa ilovadan «Ulaşiş» orqali yuboring"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 24.dp),
            textAlign = TextAlign.Center,
        )
        Text(
            text = "YouTube · Instagram · TikTok · Facebook · Pinterest",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(top = 4.dp)
                .glass(RoundedCornerShape(50), tintAlpha = 0.5f)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

internal fun shareFile(context: android.content.Context, item: DownloadItem) {
    val uri = item.savedUri?.let(Uri::parse) ?: return
    val send = Intent(Intent.ACTION_SEND)
        .setType(item.mime ?: "video/*")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    val chooser = Intent.createChooser(send, tr("Ulaşiş")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(chooser)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, tr("Ulaşiş uçun ilova topilmadi"), Toast.LENGTH_SHORT).show()
    }
}

/** Bir nechta faylni birdan ulashadi (Yuklashlardagi tanlash rejimi). */
internal fun shareFiles(context: android.content.Context, items: List<DownloadItem>) {
    val uris = items.mapNotNull { it.savedUri?.let(Uri::parse) }
    if (uris.isEmpty()) {
        Toast.makeText(context, tr("Ulaşiş uçun fayl yöq"), Toast.LENGTH_SHORT).show()
        return
    }
    val kinds = items.mapNotNull { it.mime?.substringBefore('/') }.distinct()
    val type = if (kinds.size == 1) "${kinds[0]}/*" else "*/*"
    val send = if (uris.size == 1) {
        Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, uris[0])
    } else {
        Intent(Intent.ACTION_SEND_MULTIPLE).putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
    }.setType(type).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    val chooser = Intent.createChooser(send, tr("Ulaşiş")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(chooser)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, tr("Ulaşiş uçun ilova topilmadi"), Toast.LENGTH_SHORT).show()
    }
}

internal fun openFile(context: android.content.Context, item: DownloadItem) {
    val uri = item.savedUri?.let(Uri::parse) ?: return
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, item.mime ?: "*/*")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, tr("Faylni oçadigan ilova topilmadi"), Toast.LENGTH_SHORT).show()
    }
}
