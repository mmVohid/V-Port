package uz.vohid.vport.ui

import uz.vohid.vport.tr
import uz.vohid.vport.download.DownloadItem

/** Yuklashlar sahifasidagi tartib: faqat tugaganlar tartiblanadi, faol yuklashlar tepada qoladi. */
enum class SortMode(val label: String) {
    NEW(tr(tr("Yangilari avval"))),
    OLD(tr(tr("Eskilari avval"))),
    NAME(tr(tr("Nomi böyiça"))),
}

private fun norm(s: String) = uz.vohid.vport.UzAlphabet.fold(s)

/** Sarlavha yoki muallif ichida qidiruv so'zlari (hammasi) bo'lsa mos keladi; bo'sh qidiruv hammasini o'tkazadi. */
fun matchesQuery(item: DownloadItem, query: String): Boolean {
    val tokens = norm(query).split(' ').filter { it.isNotBlank() }
    if (tokens.isEmpty()) return true
    val hay = norm("${item.title} ${item.uploader.orEmpty()}")
    return tokens.all { it in hay }
}

fun sortFinished(list: List<DownloadItem>, mode: SortMode): List<DownloadItem> = when (mode) {
    SortMode.NEW -> list.sortedByDescending { it.createdAt }
    SortMode.OLD -> list.sortedBy { it.createdAt }
    SortMode.NAME -> list.sortedBy { norm(it.title) }
}


private val AUTHOR_TITLE = Regex("^(?:Post|Video|Reel|Photo) by (.+)$")

/** Ro'yxatdagi sarlavha: "Post by x" kabi umumiy nom o'rniga `@x`; havola bo'lsa sayt nomi. */
fun displayTitle(item: DownloadItem): String {
    val t = item.title.trim()
    AUTHOR_TITLE.find(t)?.let { return "@" + (item.uploader?.trim()?.takeIf { u -> u.isNotEmpty() } ?: it.groupValues[1]) }
    if (t.startsWith("http://") || t.startsWith("https://")) {
        val host = t.substringAfter("://").substringBefore('/').removePrefix("www.").removePrefix("m.")
        if (host.isNotEmpty()) return host
    }
    return t
}

private fun cal(ms: Long) = java.util.Calendar.getInstance().apply { timeInMillis = ms }

private fun dayDiff(ms: Long): Int {
    val a = cal(ms).apply { set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0); set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0) }
    val b = cal(System.currentTimeMillis()).apply { set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0); set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0) }
    return ((b.timeInMillis - a.timeInMillis) / 86_400_000L).toInt()
}

/** Ro'yxat guruhi: Bugun / Kecha / Avvalroq. */
fun dayGroup(ms: Long): String = when (dayDiff(ms)) {
    0 -> tr(tr("Bugun"))
    1 -> tr(tr("Keça"))
    else -> tr(tr("Avvalroq"))
}

private val MONTHS = listOf("yan", "fev", "mar", "apr", "may", "iyun", "iyul", "avg", "sen", "okt", "noy", "dek")

/** Qisqa vaqt: bugun "12:41", kecha "kecha", undan oldin "5 dek". */
fun shortDate(ms: Long): String {
    val c = cal(ms)
    return when (dayDiff(ms)) {
        0 -> "%02d:%02d".format(c.get(java.util.Calendar.HOUR_OF_DAY), c.get(java.util.Calendar.MINUTE))
        1 -> tr(tr("keça"))
        else -> "${c.get(java.util.Calendar.DAY_OF_MONTH)} ${MONTHS[c.get(java.util.Calendar.MONTH)]}"
    }
}
