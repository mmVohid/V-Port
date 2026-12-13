package uz.vohid.vport.ui

import uz.vohid.vport.tr
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import uz.vohid.vport.download.DownloadManager
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import android.widget.Toast
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import uz.vohid.vport.download.DEFAULT_FOLDER
import uz.vohid.vport.download.DownloadItem
import uz.vohid.vport.download.ErrorAction
import uz.vohid.vport.download.errorAction
import uz.vohid.vport.download.Status

/** 16:9 rasm; rasm bo'lmasa tur ikonkasi ko'rsatiladi. */
@Composable
fun Thumbnail(url: String?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Videocam,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun DownloadRow(
    item: DownloadItem,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    onErrorAction: (ErrorAction) -> Unit = {},
    /** Navbatdagi o'rni (1 dan); null bo'lsa ko'rsatilmaydi. */
    queuePos: Int? = null,
    /** Berilsa, karta bosilganda ilova ichida ijro etadi; "Boshqa ilovada ochish" esa menyuda qoladi. */
    onPlay: (() -> Unit)? = null,
    onMoveToFront: (() -> Unit)? = null,
    dragHandle: (@Composable () -> Unit)? = null,
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var menuOpen by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var details by remember { mutableStateOf(false) }
    val finished = item.status == Status.DONE && item.savedUri != null
    val glassMode = isGlass()
    Card(
        modifier = if (glassMode) modifier.fillMaxWidth().glass(RoundedCornerShape(20.dp)) else modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (glassMode) 20.dp else 16.dp),
        colors = if (glassMode) glassCardColors() else CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressThumb(item)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = displayTitle(item),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    StatusLine(item, queuePos)
                    if (item.status == Status.QUEUED || item.status == Status.RUNNING) {
                        val bar by animateFloatAsState(item.progress, label = "bar")
                        val barModifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(4.dp).clip(RoundedCornerShape(2.dp))
                        if (item.status == Status.RUNNING && item.progress > 0f) {
                            LinearProgressIndicator(
                                progress = { bar },
                                modifier = barModifier,
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = barModifier,
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            )
                        }
                    }
                }
                if (finished) {
                    // Tugagan yuklash: butun karta bosiladi, qolgan amallar bitta menyuda
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = tr("Boşqa amallar"))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(tr("Ulaşiş")) },
                                leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    shareFile(context, item)
                                },
                            )
                            if (onPlay != null) {
                                DropdownMenuItem(
                                    text = { Text(tr("Boşqa ilovada oçiş")) },
                                    leadingIcon = { Icon(Icons.Rounded.OpenInNew, contentDescription = null) },
                                    onClick = {
                                        menuOpen = false
                                        onOpen()
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(tr("Tafsilotlar")) },
                                leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    details = true
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(tr("Röyxatdan olib taşlaş")) },
                                leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    onRemove()
                                },
                            )
                            if (!item.playlist) {
                                DropdownMenuItem(
                                    text = { Text(tr("Telefondan ham öçiriş")) },
                                    leadingIcon = { Icon(Icons.Rounded.DeleteForever, contentDescription = null) },
                                    onClick = {
                                        menuOpen = false
                                        confirmDelete = true
                                    },
                                )
                            }
                        }
                    }
                } else if (item.status == Status.DONE) {
                    // Yangi video bo'lmagan: ochiladigan fayl yo'q, faqat ro'yxatdan olib tashlash
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Rounded.Delete, contentDescription = tr("Röyxatdan olib taşlaş"))
                    }
                }
            }

            when (item.status) {
                Status.QUEUED, Status.RUNNING -> Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onMoveToFront != null && queuePos != null && queuePos > 1) {
                        TextButton(onClick = onMoveToFront) {
                            Icon(Icons.Rounded.ArrowUpward, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Birinçi"))
                        }
                    }
                    if (item.status == Status.RUNNING) {
                        TextButton(onClick = { DownloadManager.pause(item.id) }) {
                            Icon(Icons.Rounded.Pause, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Pauza"))
                        }
                    }
                    TextButton(onClick = onCancel) {
                        Icon(Icons.Rounded.Close, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Bekor qiliş"))
                    }
                    dragHandle?.invoke()
                }
                Status.FAILED, Status.CANCELED -> {
                    // Xato sababiga mos tavsiya: bir bosishda to'g'ri joyga olib boradi
                    val action = if (item.status == Status.FAILED) errorAction(item.errorDetail) else ErrorAction.NONE
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (action != ErrorAction.NONE) {
                            FilledTonalButton(onClick = { onErrorAction(action) }) { Text(action.label) }
                            Spacer(Modifier.width(8.dp))
                        }
                        if (item.status == Status.CANCELED && item.paused) {
                            TextButton(onClick = { DownloadManager.resume(item.id) }) { Text(tr("Davom ettiriş")) }
                        } else {
                            TextButton(onClick = onRetry) { Text(tr("Qayta")) }
                        }
                        Box {
                            IconButton(onClick = { menuOpen = true }) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = tr("Boşqa amallar"))
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                if (item.status == Status.FAILED && !item.errorDetail.isNullOrBlank()) {
                                    DropdownMenuItem(
                                        text = { Text(tr("Xato matnini nusxalaş")) },
                                        leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                                        onClick = {
                                            menuOpen = false
                                            clipboard.setText(AnnotatedString("${item.url}\n${item.errorDetail}"))
                                            Toast.makeText(context, tr("Xato matni nusxalandi"), Toast.LENGTH_SHORT).show()
                                        },
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text(tr("Röyxatdan olib taşlaş")) },
                                    leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) },
                                    onClick = {
                                        menuOpen = false
                                        onRemove()
                                    },
                                )
                            }
                        }
                    }
                }
                Status.DONE -> {}
            }
        }
    }
    if (details) {
        AlertDialog(
            onDismissRequest = { details = false },
            title = { Text(tr("Tafsilotlar")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailLine(tr("Nomi"), item.title)
                    DetailLine(tr("Havola"), item.url)
                    DetailLine(tr("Joy"), item.savedTo ?: DEFAULT_FOLDER)
                    if (item.format == uz.vohid.vport.data.MediaFormat.MP4) DetailLine(tr("Sifat"), item.quality.label)
                    if (item.detail.isNotBlank()) DetailLine(tr("Izoh"), item.detail)
                }
            },
            confirmButton = { TextButton(onClick = { details = false }) { Text(tr("Yopiş")) } },
        )
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(tr("Faylni öçirasizmi?")) },
            text = { Text(tr("«{0}» telefondan butunlay öçadi. Buni qaytarib bölmaydi.", (displayTitle(item)))) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    scope.launch {
                        val ok = DownloadManager.deleteFile(item.id)
                        Toast.makeText(
                            context,
                            if (ok) tr("Fayl öçirildi") else tr("Faylni öçirib bölmadi"),
                            Toast.LENGTH_SHORT,
                        ).show()
                        if (ok) onRemove()
                    }
                }) { Text(tr("Öçiriş"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(tr("Bekor qiliş")) }
            },
        )
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

/**
 * Ixcham 16:9 rasm (yumaloq burchakli to'rtburchak). Ustida: yuklanayotganda foiz, tugagach yashil ✓, xatoda qizil belgi.
 * Coil rasmni o'zi ko'rsatiladigan o'lchamgacha kichraytirib yuklaydi.
 */
@Composable
private fun ProgressThumb(item: DownloadItem) {
    val scheme = MaterialTheme.colorScheme
    val video = item.format == uz.vohid.vport.data.MediaFormat.MP4
    val sizeModifier = if (video) Modifier.width(96.dp).aspectRatio(16f / 9f) else Modifier.size(72.dp)
    Box(
        modifier = sizeModifier
            .clip(RoundedCornerShape(12.dp))
            .background(scheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        if (item.thumbnail != null) {
            AsyncImage(
                model = item.thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else {
            Icon(
                when (item.format) {
                    uz.vohid.vport.data.MediaFormat.PHOTO -> Icons.Rounded.PhotoLibrary
                    uz.vohid.vport.data.MediaFormat.MP3 -> Icons.Rounded.MusicNote
                    else -> Icons.Rounded.Videocam
                },
                null, tint = scheme.onSurfaceVariant,
            )
        }
        when (item.status) {
            Status.QUEUED, Status.RUNNING -> Box(
                Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center,
            ) {
                if (item.status == Status.RUNNING && item.progress > 0f) {
                    Text(
                        "${(item.progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                    )
                } else {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        strokeCap = StrokeCap.Round,
                    )
                }
            }
            // Muvaffaqiyat jim: tugagan yuklashda belgi yo'q. Faqat xato belgilanadi
            Status.FAILED -> StatusBadge(
                icon = Icons.Rounded.Close,
                container = scheme.error,
                content = scheme.onError,
                modifier = Modifier.align(Alignment.BottomEnd),
            )
            Status.DONE -> {
                val count = fileCount(item)
                if (item.format == uz.vohid.vport.data.MediaFormat.PHOTO && count > 1) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                }
            }
            Status.CANCELED -> {}
        }
    }
}

/** "6 ta fayl" izohidan fayllar soni; bitta bo'lsa 1. */
private fun fileCount(item: DownloadItem): Int =
    Regex("(\\d+) ta fayl").find(item.detail)?.groupValues?.get(1)?.toIntOrNull() ?: 1

@Composable
private fun StatusBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, container: Color, content: Color, modifier: Modifier) {
    Box(
        modifier = modifier.padding(4.dp).size(20.dp).clip(CircleShape).background(container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = content)
    }
}

@Composable
private fun StatusLine(item: DownloadItem, queuePos: Int? = null) {
    val scheme = MaterialTheme.colorScheme
    val fileMeta = rememberFileMeta(item)
    val (text, color) = when (item.status) {
        Status.QUEUED -> (if (queuePos != null) tr("Navbatda · {0}-örin", queuePos) else "Navbatda") to scheme.onSurfaceVariant
        Status.RUNNING -> {
            val pct = "${(item.progress * 100).toInt()}%"
            when {
                item.progress <= 0f && item.detail.isNotBlank() -> item.detail
                item.detail.isBlank() -> pct
                else -> "$pct · ${item.detail}"
            } to scheme.primary
        }
        Status.DONE -> if (item.savedUri == null) {
            item.detail.ifBlank { tr("Tayyor") } to scheme.onSurfaceVariant
        } else {
            // Ixcham meta: fayl yo'li emas, foydali ma'lumot (yo'l "Tafsilotlar"da)
            listOfNotNull(
                fileMeta,
                item.detail.takeIf { it.isNotBlank() },
                item.sectionLabel,
                when (item.format) {
                    uz.vohid.vport.data.MediaFormat.MP3 -> "MP3"
                    uz.vohid.vport.data.MediaFormat.MP4 -> item.quality.label.takeIf { item.quality != uz.vohid.vport.data.Quality.BEST }
                    else -> null
                },
                shortDate(item.createdAt),
            ).joinToString(" · ") to scheme.onSurfaceVariant
        }
        Status.FAILED -> (item.error ?: tr("Xatolik")) to scheme.error
        Status.CANCELED -> if (item.paused) {
            (if (item.progress > 0f) tr("Pauzada · {0}%", ((item.progress * 100).toInt())) else tr("Pauzada")) to scheme.onSurfaceVariant
        } else {
            tr("Bekor qilindi") to scheme.onSurfaceVariant
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (item.status == Status.FAILED) {
            Icon(Icons.Rounded.ErrorOutline, null, Modifier.size(14.dp), tint = scheme.error)
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = color,
            maxLines = if (item.status == Status.FAILED) 2 else 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}


/** Kontent eng ko'pi bilan shu kenglikda markazda turadi (planshet, katlanuvchi va gorizontal ekranlar uchun). */
private val MAX_CONTENT_WIDTH = 680.dp

/**
 * Ro'yxat va sozlamalar uchun yon chetlar: tor ekranda 16 dp, keng ekranda kontent markazga yig'iladi.
 * Gorizontal holatda kesik (notch) va tizim panellari ostiga kirmaydi.
 */
@Composable
fun adaptiveSidePadding(): androidx.compose.ui.unit.Dp {
    val width = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp
    val dir = androidx.compose.ui.platform.LocalLayoutDirection.current
    val safe = androidx.compose.foundation.layout.WindowInsets.safeDrawing.asPaddingValues()
    val inset = maxOf(safe.calculateStartPadding(dir), safe.calculateEndPadding(dir))
    return maxOf(16.dp + inset, (width - MAX_CONTENT_WIDTH) / 2)
}
