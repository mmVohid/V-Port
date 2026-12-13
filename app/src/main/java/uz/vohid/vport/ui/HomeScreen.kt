package uz.vohid.vport.ui

import uz.vohid.vport.tr
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.semantics.contentDescription
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.produceState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import uz.vohid.vport.VPortApp
import uz.vohid.vport.download.ErrorAction
import uz.vohid.vport.download.DownloadManager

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
