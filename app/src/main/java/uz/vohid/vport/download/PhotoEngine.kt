package uz.vohid.vport.download

import uz.vohid.vport.tr
import android.content.Context
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import uz.vohid.vport.BuildConfig
import uz.vohid.vport.VPortApp
import uz.vohid.vport.data.PhotoInfo
import uz.vohid.vport.data.PhotoItem
import uz.vohid.vport.data.PhotoKind
import java.io.File
import java.util.zip.ZipInputStream

/**
 * Rasm va karusel postlari dvigateli.
 *
 * gallery-dl (sof Python) yt-dlp plagini orqali ulangan: ilova yt-dlp'ga `vportphoto:<havola>` beradi,
 * plagin postdagi rasmlar ro'yxatini qaytaradi, yuklashni esa yt-dlp o'zi bajaradi. Shu sababli
 * progress, bekor qilish, qayta urinish va cookie'lar video bilan bir xil ishlaydi.
 * To'plam (`assets/photo-bundle.zip`) `tools/photo/build-bundle.sh` bilan yig'iladi.
 */
object PhotoEngine {

    private const val BUNDLE = "photo-bundle.zip"
    private const val INFO_PROCESS_ID = "vport-photo-info"
    private const val TEST_PROCESS_ID = "vport-photo-test"
    private const val PREFIX = "vportphoto:"
    private val lock = Any()

    /** Faqat rasm bo'lishi mumkin bo'lgan havolalar: ular uchun avval rasm dvigateli ishlatiladi. */
    private val PHOTO_ONLY = listOf(
        Regex("""tiktok\.com/[^?#]*/photo/""", RegexOption.IGNORE_CASE),
        Regex("""(^|[./])pinterest\.[a-z.]+/pin/""", RegexOption.IGNORE_CASE),
        Regex("""(^|[./])pin\.it/""", RegexOption.IGNORE_CASE),
    )

    /** Video ham, rasm ham bo'lishi mumkin: avval yt-dlp, bo'lmasa rasm dvigateli sinab ko'riladi. */
    private val PHOTO_MAYBE = listOf(
        Regex("""tiktok\.com""", RegexOption.IGNORE_CASE),
        Regex("""instagram\.com""", RegexOption.IGNORE_CASE),
        Regex("""pinterest\.""", RegexOption.IGNORE_CASE),
        Regex("""(^|[./])pin\.it""", RegexOption.IGNORE_CASE),
        Regex("""(^|[./])(x|twitter)\.com""", RegexOption.IGNORE_CASE),
        Regex("""(^|[./])facebook\.com""", RegexOption.IGNORE_CASE),
        Regex("""(^|[./])flickr\.com""", RegexOption.IGNORE_CASE),
        Regex("""(^|[./])imgur\.com""", RegexOption.IGNORE_CASE),
        Regex("""(^|[./])reddit\.com""", RegexOption.IGNORE_CASE),
    )

    fun isPhotoOnly(url: String) = PHOTO_ONLY.any { it.containsMatchIn(url) }

    fun mayHavePhotos(url: String) = isPhotoOnly(url) || PHOTO_MAYBE.any { it.containsMatchIn(url) }

    /** Rasm ma'lumotini olish jarayonini to'xtatadi (yangi havola kiritilganda). */
    fun cancel() {
        runCatching { YoutubeDL.destroyProcessById(INFO_PROCESS_ID) }
    }

    /** Havola bo'yicha post ichidagi rasmlar (va musiqa) ro'yxati. */
    suspend fun fetch(url: String, cancelled: () -> Boolean = { false }): PhotoInfo = withContext(Dispatchers.IO) {
        Preflight.requireOnline()
        VPortApp.awaitEngine()
        EngineUpdater.waitIdle()
        CookieStore.prepareIfEnabled(url)
        val request = YoutubeDLRequest(PREFIX + url).apply {
            addOption("--dump-single-json")
            addOption("--skip-download")
            addOption("--no-warnings")
            addOption("--yes-playlist")
            addOption("--socket-timeout", "20")
            applyPlugin(this, url)
        }
        if (cancelled()) throw kotlinx.coroutines.CancellationException()
        parse(YoutubeDL.getInstance().execute(request, INFO_PROCESS_ID).out)
    }

    /** Dvigatel sinovi: Python, gallery-dl va requests ishlayaptimi. Natija bitta qator matn. */
    suspend fun selfTest(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        try {
            VPortApp.awaitEngine()
            val request = YoutubeDLRequest(PREFIX + "selftest").apply {
                addOption("--dump-single-json")
                addOption("--skip-download")
                addOption("--no-warnings")
                applyPlugin(this, null)
            }
            val out = YoutubeDL.getInstance().execute(request, TEST_PROCESS_ID).out
            val json = out.lineSequence().map { it.trim() }.lastOrNull { it.startsWith("{") }
                ?: return@withContext false to tr(tr("Javob böş"))
            val title = JSONObject(json).optString("title")
            title.endsWith("| OK") to title
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            false to friendlyError(e)
        }
    }

    /** Plagin papkasini va (bo'lsa) cookie faylini yt-dlp buyrug'iga qo'shadi. */
    fun applyPlugin(request: YoutubeDLRequest, url: String?) {
        request.addOption("--plugin-dirs", File(installedHome(), "plugins").absolutePath)
        url?.let { CookieStore.fileFor(it) }?.let { request.addOption("--extractor-args", "vportphoto:cookies=${it.absolutePath}") }
    }

    internal fun parse(raw: String): PhotoInfo {
        val json = raw.lineSequence().map { it.trim() }.lastOrNull { it.startsWith("{") }
            ?: throw IllegalStateException(tr(tr("Rasm maʼlumoti olinmadi")))
        val o = JSONObject(json)
        val entries = o.optJSONArray("entries")
        val items = buildList {
            if (entries != null) {
                for (i in 0 until entries.length()) {
                    val e = entries.optJSONObject(i) ?: continue
                    val url = e.optString("url").takeIf { it.startsWith("http") } ?: continue
                    add(
                        PhotoItem(
                            index = e.optInt("playlist_index", i + 1).takeIf { it > 0 } ?: (i + 1),
                            url = url,
                            kind = when (e.optString("vport_kind")) {
                                "audio" -> PhotoKind.AUDIO
                                "video" -> PhotoKind.VIDEO
                                else -> PhotoKind.IMAGE
                            },
                            ext = e.optString("ext").ifBlank { "jpg" },
                            referer = e.optJSONObject("http_headers")?.optString("Referer")?.takeIf { it.isNotBlank() },
                        )
                    )
                }
            }
        }
        if (items.isEmpty()) throw IllegalStateException(tr(tr("ERROR: Rasm topilmadi")))
        return PhotoInfo(
            title = o.optString("title").ifBlank { tr(tr("Rasm")) },
            uploader = o.optString("uploader").takeIf { it.isNotBlank() && it != "null" },
            items = items,
        )
    }

    // ---------- To'plamni o'rnatish ----------

    internal fun homeDir(): File = installedHome()

    /** Keyingi chaqiruvda to'plam qayta ochilsin (yangilangan nusxa qo'llanishi uchun). */
    internal fun resetInstall() = synchronized(lock) {
        File(VPortApp.appContext().noBackupFilesDir, "photo/INSTALLED").delete()
        Unit
    }

    private fun installedHome(): File = synchronized(lock) {
        val ctx: Context = VPortApp.appContext()
        val home = File(ctx.noBackupFilesDir, "photo")
        val marker = File(home, "INSTALLED")
        val stamp = "${BuildConfig.VERSION_NAME}/${BuildConfig.VERSION_CODE}"
        if (marker.isFile && marker.readText() == stamp && File(home, "plugins").isDirectory) return home
        home.deleteRecursively()
        home.mkdirs()
        val root = home.canonicalFile
        ctx.assets.open(BUNDLE).use { raw ->
            ZipInputStream(raw.buffered()).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    val target = File(root, entry.name).canonicalFile
                    // Zip-slip himoyasi: fayl faqat o'z papkasi ichiga yoziladi
                    if (!target.path.startsWith(root.path + File.separator)) continue
                    if (entry.isDirectory) {
                        target.mkdirs()
                    } else {
                        target.parentFile?.mkdirs()
                        target.outputStream().use { zip.copyTo(it) }
                    }
                }
            }
        }
        PhotoUpdater.applyOverride(home)
        marker.writeText(stamp)
        home
    }
}
