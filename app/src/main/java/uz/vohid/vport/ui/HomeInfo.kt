package uz.vohid.vport.ui

import uz.vohid.vport.tr
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import uz.vohid.vport.data.PlaylistEntry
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import uz.vohid.vport.download.formatBytes
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.vohid.vport.data.MediaInfo
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import uz.vohid.vport.download.ErrorAction
import uz.vohid.vport.download.errorAction
import uz.vohid.vport.download.DownloadManager
import uz.vohid.vport.download.TimeRange
import uz.vohid.vport.download.formatDuration

/** Ma'lumot olinayotganda: tayyor kartalar shakli (joy-egalari). Kartalar chiqqanda sahifa sakramaydi. */
@Composable
internal fun SkeletonInfo() {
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
internal fun ActiveDownloadRow(id: String, modifier: Modifier = Modifier) {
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
internal fun ErrorCard(message: String, detail: String?, url: String, onRetry: () -> Unit, onAction: (ErrorAction) -> Unit) {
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
internal fun InfoCard(info: MediaInfo) {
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
internal fun OptionsCard(ui: HomeUi, vm: HomeViewModel, onPickEntries: () -> Unit) {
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

/** Playlistdan kerakli videolarni belgilash oynasi. Hammasi belgilangan bo'lsa, null qaytadi (= hammasi). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlaylistPickerSheet(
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
