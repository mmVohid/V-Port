package uz.vohid.vport

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import uz.vohid.vport.data.MediaFormat
import uz.vohid.vport.download.DownloadManager

/**
 * Ulashish menyusidagi "Tezkor yuklash" varianti. Ekran ko'rsatmaydi: havolani oladi, turini o'zi
 * aniqlaydi (video bo'lsa MP4, rasm post bo'lsa barcha rasmlar), orqa fonda yuklaydi va darhol yopiladi.
 */
class QuickShareActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleQuickShare(null)
    }
}

/** Ulashish menyusidagi "Tezkor musiqa yuklash" varianti: ekransiz, faqat ovoz (MP3). */
class QuickShareAudioActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleQuickShare(MediaFormat.MP3)
    }
}

private val URL_REGEX = Regex("""https?://\S+""")

private fun ComponentActivity.handleQuickShare(format: MediaFormat?) {
    val text = if (intent?.action == Intent.ACTION_SEND) intent.getStringExtra(Intent.EXTRA_TEXT) else null
    val url = text?.let { URL_REGEX.find(it)?.value }
    if (url == null) {
        Toast.makeText(this, tr("Havola topilmadi"), Toast.LENGTH_SHORT).show()
    } else {
        // Ekransiz rejimda so'rab bo'lmaydi: avval yuklangan havola takrorlanmaydi
        val seen = if (format == null) {
            DownloadManager.isDuplicate(url, MediaFormat.MP4) || DownloadManager.isDuplicate(url, MediaFormat.PHOTO)
        } else {
            DownloadManager.isDuplicate(url, format)
        }
        if (seen) {
            Toast.makeText(this, tr("Allaqaçon yuklangan. Qayta yuklaş uçun ilovani oçing"), Toast.LENGTH_LONG).show()
            finish()
            return
        }
        DownloadManager.quickDownload(url, format ?: MediaFormat.MP4, auto = format == null)
        Toast.makeText(
            this,
            if (format == MediaFormat.MP3) tr("Musiqa yuklaş boşlandi") else tr("Yuklaş boşlandi"),
            Toast.LENGTH_SHORT,
        ).show()
    }
    finish()
}
