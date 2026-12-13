package uz.vohid.vport.download

import uz.vohid.vport.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import uz.vohid.vport.VPortApp
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream

/**
 * Rasm yuklovchisi (gallery-dl) yangilanishi.
 *
 * gallery-dl sof Python paketi: PyPI'dagi eng so'nggi wheel yuklab olinadi, `gallery_dl/` papkasi
 * `noBackupFilesDir/photo-gdl` ichiga qo'yiladi va o'rnatilgan to'plamga qo'shiladi. Yangi versiya
 * sinovdan o'tmasa, avvalgisi qaytariladi. Ilova yangilansa ham, bu nusxa ilova ichidagidan yangi
 * bo'lsa, saqlanib qoladi.
 */
object PhotoUpdater {

    private const val PYPI = "https://pypi.org/pypi/gallery-dl/json"
    private const val MIN_SIZE = 200_000L
    private const val MAX_SIZE = 20_000_000L
    private val mutex = Mutex()

    data class Latest(val version: String, val wheelUrl: String)

    private fun overrideDir(): File = File(VPortApp.appContext().noBackupFilesDir, "photo-gdl")

    /** Ilova ichidagi to'plam versiyasi (`VERSION` fayli). */
    private fun bundledVersion(home: File): String? =
        File(home, "VERSION").takeIf { it.isFile }?.readText()?.trim()?.ifEmpty { null }

    private fun overrideVersion(): String? =
        File(overrideDir(), "VERSION").takeIf { it.isFile && File(overrideDir(), "gallery_dl").isDirectory }
            ?.readText()?.trim()?.ifEmpty { null }

    /** "1.32.22" kabi versiyalarni son bo'yicha solishtiradi. */
    internal fun compare(a: String, b: String): Int {
        val x = a.split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val y = b.split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(x.size, y.size)) {
            val c = x.getOrElse(i) { 0 }.compareTo(y.getOrElse(i) { 0 })
            if (c != 0) return c
        }
        return 0
    }

    /** O'rnatilgan gallery-dl versiyasi (yangilangan nusxa bo'lsa, o'sha). */
    suspend fun currentVersion(): String? = withContext(Dispatchers.IO) {
        val bundled = bundledVersion(PhotoEngine.homeDir())
        val over = overrideVersion()
        if (over != null && (bundled == null || compare(over, bundled) > 0)) over else bundled
    }

    /** To'plam qayta ochilganda yangilangan nusxani ustiga qo'yadi (PhotoEngine chaqiradi). */
    internal fun applyOverride(home: File) {
        val over = overrideVersion() ?: return
        val bundled = bundledVersion(home)
        if (bundled != null && compare(over, bundled) <= 0) return
        val target = File(home, "libs/gallery_dl")
        target.deleteRecursively()
        File(overrideDir(), "gallery_dl").copyRecursively(target, overwrite = true)
        File(home, "VERSION").writeText(over)
    }

    private fun open(url: String): HttpURLConnection = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 20_000
        readTimeout = 60_000
        setRequestProperty("User-Agent", "V-Port")
        instanceFollowRedirects = true
    }

    suspend fun latest(): Latest = withContext(Dispatchers.IO) {
        val conn = open(PYPI)
        try {
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val version = json.getJSONObject("info").getString("version")
            val files = json.getJSONObject("releases").optJSONArray(version) ?: json.getJSONArray("urls")
            var wheel: String? = null
            for (i in 0 until files.length()) {
                val f = files.getJSONObject(i)
                if (f.optString("packagetype") == "bdist_wheel" && f.optString("filename").endsWith("-py3-none-any.whl")) {
                    wheel = f.getString("url")
                }
            }
            Latest(version, wheel ?: error(tr(tr("Paket topilmadi"))))
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Yangilaydi. Qaytadi: (xabar, muvaffaqiyatli, yangilandimi).
     * Yangi versiya sinovdan o'tmasa, eski holat tiklanadi.
     */
    suspend fun update(): Triple<String, Boolean, Boolean> = mutex.withLock {
        withContext(Dispatchers.IO) {
            try {
                val current = currentVersion()
                val latest = latest()
                if (current != null && compare(latest.version, current) <= 0) {
                    return@withContext Triple(tr(tr("Eng sönggi versiya örnatilgan")), true, false)
                }
                val base = overrideDir()
                val fresh = File(base.parentFile, "photo-gdl.new")
                fresh.deleteRecursively()
                fresh.mkdirs()
                val root = fresh.canonicalFile
                val conn = open(latest.wheelUrl)
                var total = 0L
                try {
                    ZipInputStream(conn.inputStream.buffered()).use { zip ->
                        while (true) {
                            val entry = zip.nextEntry ?: break
                            if (entry.isDirectory || !entry.name.startsWith("gallery_dl/")) continue
                            val target = File(root, entry.name).canonicalFile
                            if (!target.path.startsWith(root.path + File.separator)) continue // zip-slip himoyasi
                            target.parentFile?.mkdirs()
                            target.outputStream().use { out ->
                                val n = zip.copyTo(out)
                                total += n
                            }
                            if (total > MAX_SIZE) error(tr(tr("Fayl juda katta")))
                        }
                    }
                } finally {
                    conn.disconnect()
                }
                if (total < MIN_SIZE || !File(root, "gallery_dl/version.py").isFile) error("Yuklangan fayl buzilgan")
                File(root, "VERSION").writeText(latest.version)

                // Almashtirish: eski nusxa zaxirada turadi
                val old = File(base.parentFile, "photo-gdl.old")
                old.deleteRecursively()
                if (base.exists()) base.renameTo(old)
                fresh.renameTo(base)
                PhotoEngine.resetInstall()
                val (ok, why) = PhotoEngine.selfTest()
                if (!ok) {
                    base.deleteRecursively()
                    if (old.exists()) old.renameTo(base)
                    PhotoEngine.resetInstall()
                    return@withContext Triple(tr(tr("Yangi versiya işlamadi, avvalgisi qoldirildi ({0})"), why), false, false)
                }
                old.deleteRecursively()
                Triple(tr(tr("Yangilandi: gallery-dl {0}"), latest.version), true, true)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                Triple(tr(tr("Yangilab bölmadi: {0}"), (friendlyError(e))), false, false)
            }
        }
    }
}
