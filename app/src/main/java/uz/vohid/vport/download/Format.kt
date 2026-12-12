package uz.vohid.vport.download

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
    OPEN_COOKIES("Cookiesʼni oçiş"),
    UPDATE_ENGINE("Yuklovçini yangilaş"),
    BEST_QUALITY("Eng yaxşi sifatda uriniş"),
}

private class ErrorKind(val text: String, val action: ErrorAction = ErrorAction.NONE)

private val DRM_WORD = Regex("""\bdrm\b""")

/** yt-dlp xato matnini tanib, o'zbekcha izoh va tavsiya qilinadigan harakatni qaytaradi. */
private fun classify(msg: String): ErrorKind? {
    val low = msg.lowercase()
    return when {
        isLoginError(msg) ->
            ErrorKind("Bu post yopiq yoki sayt uni loginsiz bermadi. Oçiq postlar akkauntsiz yuklanadi; yopiq postlar uçun Sozlamalar → Maxfiylik → Cookies bölimi ixtiyoriy", ErrorAction.OPEN_COOKIES)
        "unsupported url" in low -> ErrorKind("Bu havola qöllab-quvvatlanmaydi")
        isNetworkText(low) -> ErrorKind("Internet aloqasini tekşiring")
        "no space left" in low -> ErrorKind("Telefon xotirasi töldi. Joy böşatib qayta urinib köring")
        "private video" in low || "this video is private" in low -> ErrorKind("Bu video yopiq (maxfiy)")
        "confirm your age" in low || "age-restricted" in low || "age restricted" in low ->
            ErrorKind("Video yoşga çeklangan. Cookies orqali akkauntga kiring", ErrorAction.OPEN_COOKIES)
        "sign in to confirm" in low ->
            ErrorKind("Sayt tasdiqlaşni talab qilmoqda. Cookiesʼni yoqing yoki yuklovçini yangilang", ErrorAction.OPEN_COOKIES)
        "not available in your country" in low || "geo" in low && "restrict" in low || "blocked it in your country" in low ->
            ErrorKind("Bu video sizning mintaqangizda köriş uçun yopilgan")
        "members-only" in low || "members only" in low || "join this channel" in low ->
            ErrorKind("Bu video faqat kanal aʼzolari uçun")
        DRM_WORD.containsMatchIn(low) -> ErrorKind("Video DRM bilan himoyalangan, uni yuklab bölmaydi")
        "requires payment" in low || "payment required" in low || "rent or buy" in low ->
            ErrorKind("Bu video pullik: avval sotib oling yoki ijaraga oling")
        "has been removed" in low || "been deleted" in low || "no longer available" in low || "video unavailable" in low ->
            ErrorKind("Video öçirilgan yoki mavjud emas")
        "copyright" in low -> ErrorKind("Mualliflik huquqi sababli video bloklangan")
        "premieres in" in low || "this live event will begin" in low -> ErrorKind("Bu video hali boşlanmagan (premyera)")
        "is live" in low || "live stream" in low -> ErrorKind("Jonli efirni yuklab bölmaydi")
        "http error 429" in low || "too many requests" in low ->
            ErrorKind("Server köp sörovdan töxtatdi. Birozdan keyin qayta urinib köring")
        "http error 404" in low -> ErrorKind("Video topilmadi (404). Havolani tekşiring")
        "http error 403" in low -> ErrorKind("Server ruxsat bermadi (403). Yuklovçini yangilab köring", ErrorAction.UPDATE_ENGINE)
        "unable to extract" in low || "nsig extraction failed" in low || "signature extraction failed" in low ->
            ErrorKind("Sayt özgargan bölişi mumkin. Yuklovçini yangilab köring", ErrorAction.UPDATE_ENGINE)
        "requested format is not available" in low ->
            ErrorKind("Tanlangan sifat mavjud emas. Boşqa sifatni tanlang", ErrorAction.BEST_QUALITY)
        "not available" in low || "unavailable" in low -> ErrorKind("Video mavjud emas")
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
        ?: if (msg.isBlank()) "Yuklab bölmadi (${e.javaClass.simpleName})" else "Yuklab bölmadi"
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
