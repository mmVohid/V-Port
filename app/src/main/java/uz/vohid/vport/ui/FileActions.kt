package uz.vohid.vport.ui

import uz.vohid.vport.tr
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import uz.vohid.vport.download.DownloadItem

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
