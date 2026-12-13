package uz.vohid.vport.ui

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uz.vohid.vport.data.MediaFormat
import uz.vohid.vport.download.DownloadItem
import uz.vohid.vport.download.Status
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/** Tugagan yuklash uchun fayl hajmi va davomiyligi («48 MB · 1:20»); fonda o'qiladi va eslab qolinadi. */
object FileMeta {
    private val cache = ConcurrentHashMap<String, String>()

    fun size(bytes: Long): String = when {
        bytes >= 1L shl 30 -> String.format(Locale.US, "%.1f GB", bytes / (1024.0 * 1024 * 1024))
        bytes >= 1L shl 20 -> String.format(Locale.US, "%.0f MB", bytes / (1024.0 * 1024))
        else -> String.format(Locale.US, "%d KB", maxOf(1L, bytes / 1024))
    }

    fun clock(ms: Long): String {
        val total = ms / 1000
        val h = total / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s) else String.format(Locale.US, "%d:%02d", m, s)
    }

    suspend fun load(context: Context, item: DownloadItem): String? {
        val uriText = item.savedUri ?: return null
        cache[uriText]?.let { return it }
        val text = withContext(Dispatchers.IO) {
            val uri = Uri.parse(uriText)
            val parts = mutableListOf<String>()
            runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val i = c.getColumnIndex(OpenableColumns.SIZE)
                        if (i >= 0 && !c.isNull(i)) c.getLong(i).takeIf { it > 0 }?.let { parts.add(size(it)) }
                    }
                }
            }
            if (item.format != MediaFormat.PHOTO) {
                runCatching {
                    val r = MediaMetadataRetriever()
                    try {
                        r.setDataSource(context, uri)
                        r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                            ?.takeIf { it > 0 }?.let { parts.add(clock(it)) }
                    } finally {
                        runCatching { r.release() }
                    }
                }
            }
            parts.joinToString(" · ")
        }
        if (text.isNotEmpty()) cache[uriText] = text
        return text.takeIf { it.isNotEmpty() }
    }
}

/** Qator uchun fayl meta-matni; tugamagan yuklashlarda null. */
@Composable
fun rememberFileMeta(item: DownloadItem): String? {
    val context = LocalContext.current
    val meta by produceState<String?>(null, item.savedUri, item.status) {
        value = if (item.status == Status.DONE && item.savedUri != null) FileMeta.load(context, item) else null
    }
    return meta
}
