package uz.vohid.vport.download

import uz.vohid.vport.tr
import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import uz.vohid.vport.VPortApp
import com.yausername.youtubedl_android.YoutubeDL
import uz.vohid.vport.data.EngineChannel
import uz.vohid.vport.data.SettingsRepository
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.UnknownHostException

data class UpdateResult(val message: String, val ok: Boolean, val updated: Boolean)

/**
 * yt-dlp dvigatelini yangilaydi.
 *
 * Kutubxonaning o'z yangilashi GitHub API'ga (soatiga 60 so'rov limiti) va juda qisqa timeout'larga
 * tayanadi, shu sabab ko'p foydalanuvchi bor tarmoqlarda tez-tez yiqiladi. Bu yerda esa fayl
 * to'g'ridan-to'g'ri release havolasidan, uzoqroq timeout va qayta urinishlar bilan yuklanadi.
 * To'g'ridan-to'g'ri yo'l yiqilsa, kutubxonaning o'z yangilashi zaxira sifatida ishlatiladi.
 */
object EngineUpdater {

    private const val DAY_MS = 24L * 60 * 60 * 1000
    private const val RELEASE_PAGE = "https://github.com/yt-dlp/yt-dlp/releases/latest"
    private const val NIGHTLY_PAGE = "https://github.com/yt-dlp/yt-dlp-nightly-builds/releases/latest"
    private const val MASTER_PAGE = "https://github.com/yt-dlp/yt-dlp-master-builds/releases/latest"
    private const val MIN_SIZE = 1_000_000L

    private fun pageUrl(c: EngineChannel) = when (c) {
        EngineChannel.STABLE -> RELEASE_PAGE
        EngineChannel.NIGHTLY -> NIGHTLY_PAGE
        EngineChannel.MASTER -> MASTER_PAGE
    }

    /** Aniq reliz (tag) fayli: fayl va uning nazorat yig'indisi bir relizdan olinadi. */
    private fun assetUrl(c: EngineChannel, tag: String, name: String = "yt-dlp") =
        pageUrl(c).removeSuffix("latest") + "download/$tag/$name"

    private lateinit var app: Context
    private val mutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Har muvaffaqiyatli yangilanishda oshadi; parallel yuklashlar qayta yangilamasligi uchun. */
    @Volatile
    private var epoch = 0

    fun init(context: Context) {
        app = context.applicationContext
    }

    /** Yangilash tugaguncha kutadi (yangilanmayotgan bo'lsa darhol qaytadi). */
    suspend fun waitIdle() = mutex.withLock { }

    suspend fun update(context: Context): UpdateResult = mutex.withLock {
        withContext(Dispatchers.IO) {
            val repo = SettingsRepository(context)
            try {
                VPortApp.awaitEngine()
                updateDirect(context, repo)
            } catch (e: Throwable) {
                if (e is CancellationException) throw e
                runCatching { ErrorLog.add("yt-dlp yangilaş", errorReport(e)) }
                UpdateResult(tr("Yangilab bölmadi: {0}", (reason(e))), ok = false, updated = false)
            }
        }
    }

    /** Eng so'nggi versiya yorlig'i; tarmoq bo'lmasa yoki xato bo'lsa null. */
    suspend fun latestVersion(): String? = withContext(Dispatchers.IO) {
        runCatching { latestTag(SettingsRepository(app).settings.first().ytdlpChannel) }.getOrNull()
    }

    fun updateInBackground(context: Context) {
        val appContext = context.applicationContext
        scope.launch { update(appContext) }
    }

    /** Ruxsat berilgan bo'lsa va oxirgi yangilanishdan 24 soat o'tgan bo'lsa yangilaydi. */
    suspend fun autoUpdateIfDue(context: Context) {
        val s = SettingsRepository(context).settings.first()
        if (!s.autoUpdateYtdlp) return
        if (System.currentTimeMillis() - s.lastUpdateMs < DAY_MS) return
        update(context)
    }

    /**
     * [block] yiqilsa (masalan, yt-dlp eskirib sayt o'zgargan bo'lsa), dvigatelni yangilab bir marta
     * qayta urinadi. Foydalanuvchi bekor qilgan bo'lsa ([cancelled]) yoki tarmoq xatosi bo'lsa urinmaydi.
     */
    suspend fun <T> healing(cancelled: () -> Boolean = { false }, block: suspend () -> T): T {
        val startEpoch = epoch
        return try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            if (cancelled() || isNetworkFailure(e) || !updateAllowed()) throw e
            if (epoch != startEpoch) {
                // Boshqa yuklash dvigatelni allaqachon yangilab bo'ldi
                block()
            } else {
                val result = update(app)
                if (!result.updated) throw e
                block()
            }
        }
    }

    private suspend fun updateAllowed(): Boolean {
        val s = SettingsRepository(app).settings.first()
        return !s.onboardingDone || s.autoUpdateYtdlp
    }

    // ---------- To'g'ridan-to'g'ri yangilash ----------

    private suspend fun updateDirect(context: Context, repo: SettingsRepository): UpdateResult {
        val channel = repo.settings.first().ytdlpChannel
        val latest = latestTag(channel)
        val current = repo.settings.first().ytdlpVersion
        val target = File(context.noBackupFilesDir, "youtubedl-android/yt-dlp/yt-dlp")

        if (current == latest && target.exists()) {
            repo.setLastUpdate(System.currentTimeMillis())
            return UpdateResult(tr("Allaqaçon eng sönggi versiya ({0})", latest), ok = true, updated = false)
        }

        val dir = target.parentFile ?: throw IOException(tr("Dvigatel papkasi topilmadi"))
        dir.mkdirs()
        val tmp = File(dir, "yt-dlp.new")

        var last: Throwable? = null
        for (attempt in 1..3) {
            try {
                download(assetUrl(channel, latest), tmp)
                verifyChecksum(assetUrl(channel, latest, "SHA2-256SUMS"), tmp)
                // Qaytish uchun joriy versiyaning nusxasi: yangilash muvaffaqiyatli bo'lgandagina almashtiriladi
                val backupTmp = File(dir, "yt-dlp.prev.new")
                val prevLabel = current ?: runCatching { YoutubeDL.getInstance().version(context) }.getOrNull() ?: tr("nomaʼlum")
                val hadBackup = runCatching {
                    if (target.exists()) { target.copyTo(backupTmp, overwrite = true); true } else false
                }.getOrDefault(false)
                if (!tmp.renameTo(target)) {
                    tmp.copyTo(target, overwrite = true)
                    tmp.delete()
                }
                if (hadBackup) {
                    val prev = File(dir, "yt-dlp.prev")
                    prev.delete()
                    if (backupTmp.renameTo(prev)) repo.setYtdlpPrevVersion(prevLabel)
                }
                repo.setYtdlpVersion(latest)
                repo.setLastUpdate(System.currentTimeMillis())
                epoch++
                return UpdateResult(tr("Yangilandi: {0}", latest), ok = true, updated = true)
            } catch (e: CancellationException) {
                tmp.delete()
                throw e
            } catch (e: Throwable) {
                tmp.delete()
                last = e
                if (attempt < 3) delay(1500L * attempt)
            }
        }
        throw last ?: IOException(tr("Nomaʼlum xato"))
    }

    /** Oxirgi yangilashdan oldingi versiyani qaytaradi (zaxira fayl bo'lsa). */
    suspend fun rollback(context: Context): UpdateResult = mutex.withLock {
        withContext(Dispatchers.IO) {
            val repo = SettingsRepository(context)
            try {
                VPortApp.awaitEngine()
                val target = File(context.noBackupFilesDir, "youtubedl-android/yt-dlp/yt-dlp")
                val prev = File(target.parentFile, "yt-dlp.prev")
                val label = repo.settings.first().ytdlpPrevVersion
                if (!prev.exists() || prev.length() < MIN_SIZE || label == null) {
                    return@withContext UpdateResult(tr("Qaytariladigan oldingi versiya yöq"), ok = false, updated = false)
                }
                prev.copyTo(target, overwrite = true)
                prev.delete()
                repo.setYtdlpPrevVersion(null)
                repo.setYtdlpVersion(label)
                // Avto-yangilash qaytarishni darrov bekor qilib yubormasligi uchun
                repo.setLastUpdate(System.currentTimeMillis())
                epoch++
                UpdateResult(tr("Oldingi versiyaga qaytarildi: {0}", label), ok = true, updated = true)
            } catch (e: Throwable) {
                if (e is CancellationException) throw e
                UpdateResult(tr("Qaytarib bölmadi: {0}", (reason(e))), ok = false, updated = false)
            }
        }
    }

    private fun latestTag(channel: EngineChannel): String {
        val c = URL(pageUrl(channel)).openConnection() as HttpURLConnection
        try {
            c.instanceFollowRedirects = false
            c.requestMethod = "HEAD"
            c.connectTimeout = 15_000
            c.readTimeout = 15_000
            val location = c.getHeaderField("Location")
                ?: throw IOException(tr("Versiya aniqlanmadi (HTTP {0})", c.responseCode))
            return location.substringAfterLast('/')
        } finally {
            c.disconnect()
        }
    }

    private fun download(url: String, out: File) {
        val c = URL(url).openConnection() as HttpURLConnection
        try {
            c.instanceFollowRedirects = true
            c.connectTimeout = 20_000
            c.readTimeout = 30_000
            if (c.responseCode !in 200..299) throw IOException(tr("HTTP {0}", c.responseCode))
            val expected = c.contentLengthLong
            c.inputStream.use { input -> out.outputStream().use { input.copyTo(it) } }
            val size = out.length()
            if (size < MIN_SIZE || (expected > 0 && size != expected)) {
                throw IOException(tr("Fayl töliq yuklanmadi ({0} bayt)", size))
            }
        } finally {
            c.disconnect()
        }
    }

    /** Yuklangan faylning SHA-256 qiymati relizdagi SHA2-256SUMS bilan solishtiriladi. */
    private fun verifyChecksum(sumsUrl: String, file: File) {
        val c = URL(sumsUrl).openConnection() as HttpURLConnection
        val sums = try {
            c.connectTimeout = 15_000
            c.readTimeout = 15_000
            if (c.responseCode !in 200..299) throw IOException(tr("HTTP {0}", c.responseCode))
            c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
        val expected = checksumFor(sums, "yt-dlp")
        if (expected == null || !expected.equals(sha256(file), ignoreCase = true)) {
            throw IOException(tr("Fayl nazorat yiğindisi mos kelmadi"))
        }
    }

    private fun reason(e: Throwable): String = when (e) {
        is UnknownHostException -> tr("GitHubʼga ulanib bölmadi (internet yoki DNS)")
        else -> {
            val chain = generateSequence(e) { t -> t.cause?.takeIf { it !== t } }.take(4).toList()
            val kinds = chain.joinToString(" ← ") { t ->
                t.javaClass.simpleName + t.message?.trim()?.takeIf { it.isNotEmpty() }?.let { ": ${it.take(100)}" }.orEmpty()
            }
            val at = chain.last().stackTrace.firstOrNull()?.let { " @ ${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}" }.orEmpty()
            (kinds + at).take(320)
        }
    }
}
