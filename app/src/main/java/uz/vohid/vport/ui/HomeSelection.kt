package uz.vohid.vport.ui

import uz.vohid.vport.tr
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.material3.Checkbox
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.MusicNote

@Composable
internal fun BulkHeader(bulk: BulkUi, onCancel: () -> Unit, onAll: () -> Unit, onNone: () -> Unit) {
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
internal fun BulkRow(url: String, checked: Boolean, selectable: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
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

internal const val PHOTO_COLUMNS = 3

/** Rasm posti sarlavhasi: nechta fayl topilgani va hammasini belgilash/bekor qilish. */
@Composable
internal fun PhotoHeader(photo: PhotoInfo, selected: Int, onCancel: () -> Unit, onAll: () -> Unit, onNone: () -> Unit) {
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
internal fun PhotoRow(row: List<PhotoItem>, selected: Set<Int>, onToggle: (Int) -> Unit, modifier: Modifier = Modifier) {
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
