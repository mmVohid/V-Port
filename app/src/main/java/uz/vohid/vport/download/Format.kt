package uz.vohid.vport.download

import uz.vohid.vport.tr
import java.util.Locale

fun formatEta(seconds: Long): String {
    val m = seconds / 60
    val s = seconds % 60
    return if (m >= 60) {
        String.format(Locale.US, "%d:%02d:%02d", m / 60, m % 60, s)
    } else {
        String.format(Locale.US, "%d:%02d", m, s)
    }
}

fun formatDuration(seconds: Long): String = formatEta(seconds)

fun formatBytes(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> String.format(Locale.US, "%.0f KB", bytes / 1024.0)
    bytes < 1024L * 1024 * 1024 -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024))
    else -> String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024 * 1024))
}

const val DEFAULT_FOLDER = "Download/V-Port"

/** Rasmlar galereyadagi shu albomga tushadi. */
const val PHOTO_FOLDER = "Pictures/V-Port"

/** SAF papka manzilini o'qiladigan ko'rinishga keltiradi: "Ichki xotira/Movies/Videolar". */
fun describeTree(tree: android.net.Uri): String {
    val docId = runCatching { android.provider.DocumentsContract.getTreeDocumentId(tree) }.getOrNull()
        ?: return tree.toString()
    val volume = docId.substringBefore(':')
    val path = docId.substringAfter(':', "")
    val root = if (volume == "primary") "Içki xotira" else "SD karta"
    return if (path.isEmpty()) root else "$root/$path"
}

/** Xatodan keyin foydalanuvchiga taklif qilinadigan harakat (tugma sifatida ko'rsatiladi). */
enum class ErrorAction(val label: String) {
    NONE(""),
    UPDATE_ENGINE(tr(tr("Yuklovçini yangilaş"))),
    BEST_QUALITY(tr(tr("Eng yaxşi sifatda uriniş"))),
}

private class ErrorKind(val text: String, val action: ErrorAction = ErrorAction.NONE)

private val DRM_WORD = Regex("""\bdrm\b""")

/** yt-dlp xato matnini tanib, o'zbekcha izoh va tavsiya qilinadigan harakatni qaytaradi. */
private fun classify(msg: String): ErrorKind? {
    val low = msg.lowercase()
    return when {
        isLoginError(msg) ->
            ErrorKind(tr(tr("Bu post yopiq yoki sayt uni loginsiz bermadi. Ilova akkauntsiz faqat oçiq postlarni yuklaydi")))
        "unsupported url" in low -> ErrorKind(tr(tr("Bu havola qöllab-quvvatlanmaydi")))
        isNetworkText(low) -> ErrorKind(tr(tr("Internet aloqasini tekşiring")))
        "no space left" in low -> ErrorKind(tr(tr("Telefon xotirasi töldi. Joy böşatib qayta urinib köring")))
        "private video" in low || "this video is private" in low -> ErrorKind(tr(tr("Bu video yopiq (maxfiy)")))
        "confirm your age" in low || "age-restricted" in low || "age restricted" in low ->
            ErrorKind(tr(tr("Video yoşga çeklangan: akkauntsiz yuklab bölmaydi")))
        "sign in to confirm" in low ->
            ErrorKind(tr(tr("Sayt tasdiqlaşni talab qilmoqda. Yuklovçini yangilab köring")), ErrorAction.UPDATE_ENGINE)
        "not available in your country" in low || "geo" in low && "restrict" in low || "blocked it in your country" in low ->
            ErrorKind(tr(tr("Bu video sizning mintaqangizda köriş uçun yopilgan")))
        "members-only" in low || "members only" in low || "join this channel" in low ->
            ErrorKind(tr(tr("Bu video faqat kanal aʼzolari uçun")))
        DRM_WORD.containsMatchIn(low) -> ErrorKind("Video DRM bilan himoyalangan, uni yuklab bölmaydi")
        "requires payment" in low || "payment required" in low || "rent or buy" in low ->
            ErrorKind(tr(tr("Bu video pullik: avval sotib oling yoki ijaraga oling")))
        "has been removed" in low || "been deleted" in low || "no longer available" in low || "video unavailable" in low ->
            ErrorKind(tr(tr("Video öçirilgan yoki mavjud emas")))
        "copyright" in low -> ErrorKind(tr(tr("Mualliflik huquqi sababli video bloklangan")))
        "premieres in" in low || "this live event will begin" in low -> ErrorKind(tr(tr("Bu video hali boşlanmagan (premyera)")))
        "is live" in low || "live stream" in low -> ErrorKind(tr(tr("Jonli efirni yuklab bölmaydi")))
        "http error 429" in low || "too many requests" in low ->
            ErrorKind(tr(tr("Server köp sörovdan töxtatdi. Birozdan keyin qayta urinib köring")))
        "http error 404" in low -> ErrorKind(tr(tr("Video topilmadi (404). Havolani tekşiring")))
        "http error 403" in low -> ErrorKind(tr(tr("Server ruxsat bermadi (403). Yuklovçini yangilab köring")), ErrorAction.UPDATE_ENGINE)
        "unable to extract" in low || "nsig extraction failed" in low || "signature extraction failed" in low ->
            ErrorKind(tr(tr("Sayt özgargan bölişi mumkin. Yuklovçini yangilab köring")), ErrorAction.UPDATE_ENGINE)
        "requested format is not available" in low ->
            ErrorKind(tr(tr("Tanlangan sifat mavjud emas. Boşqa sifatni tanlang")), ErrorAction.BEST_QUALITY)
        "not available" in low || "unavailable" in low -> ErrorKind(tr(tr("Video mavjud emas")))
        else -> null
    }
}

/** yt-dlp xatosini foydalanuvchiga tushunarli qisqa matnga aylantiradi. */
fun friendlyError(e: Throwable): String {
    if (e is OfflineException || e is StorageLowException || e is NetworkModeException) return e.message.orEmpty()
    val msg = e.message.orEmpty()
    return classify(msg)?.text ?: msg.lineSequence()
        .lastOrNull { it.contains("ERROR", ignoreCase = true) }
        ?.substringAfter("ERROR:")
        ?.trim()
        ?.removePrefix("[vportphoto]")
        ?.trim()
        ?.take(140)
        ?.ifBlank { null }
        ?: if (msg.isBlank()) tr(tr("Yuklab bölmadi ({0})"), e.javaClass.simpleName) else tr(tr("Yuklab bölmadi"))
}

/** Saqlangan texnik xato matniga qarab, xato yonida ko'rsatiladigan harakat. */
fun errorAction(rawDetail: String?): ErrorAction =
    rawDetail?.let { classify(it)?.action } ?: ErrorAction.NONE

private fun isNetworkText(low: String) =
    "unable to resolve host" in low || "network is unreachable" in low || "temporary failure" in low ||
        "timed out" in low || "no address associated" in low || "connection reset" in low

/** Xato internet bilan bog'liqmi (shunda internet qaytganda yuklash o'zi davom etadi). */
fun isNetworkFailure(e: Throwable): Boolean =
    e is OfflineException || e is NetworkModeException || isNetworkText(e.message.orEmpty().lowercase())

/** Sayt akkaunt/cookie talab qilgan xato belgilari. */
fun isLoginError(msg: String): Boolean {
    val low = msg.lowercase()
    return "empty media response" in low || "login required" in low || "log in" in low ||
        "logged-in" in low || "rate-limit reached" in low || "--cookies" in low ||
        "401 unauthorized" in low || "'401'" in low
}

/** Texnik xato matni (nusxalash uchun): oxirgi qismi, qisqartirilgan. */
fun rawError(e: Throwable): String = e.message.orEmpty().trim().takeLast(1500)

/**
 * Xato jurnali uchun to'liq hisobot: xabar + istisno turlari zanjiri + stack boshi.
 * yt-dlp'ning o'z xabari (stderr) o'zi yetarli bo'lgani uchun unga qo'shimcha yozilmaydi.
 */
fun errorReport(e: Throwable): String {
    val base = rawError(e)
    if (e.javaClass.name.endsWith("YoutubeDLException") && e.cause == null && base.isNotBlank()) return base
    val chain = generateSequence(e) { t -> t.cause?.takeIf { it !== t } }.take(4).toList()
    val kinds = chain.joinToString(" ← ") { t ->
        t.javaClass.name + t.message?.trim()?.takeIf { it.isNotEmpty() }?.let { ": ${it.take(120)}" }.orEmpty()
    }
    val frames = chain.last().stackTrace.take(4).joinToString("\n") { "  at $it" }
    return (base + "\n[" + kinds + "]" + if (frames.isNotEmpty()) "\n$frames" else "").trim()
}
