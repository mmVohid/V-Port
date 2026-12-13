package uz.vohid.vport.download

import uz.vohid.vport.tr

/** Videoning bir qismini yuklash uchun vaqt kiritish va tekshirish (yt-dlp --download-sections). */
object TimeRange {
    /** "1:20", "01:02:03" yoki "90" (soniya) ni soniyaga aylantiradi; noto'g'ri bo'lsa null. */
    fun parse(text: String): Long? {
        val parts = text.trim().split(':')
        if (parts.isEmpty() || parts.size > 3 || parts.any { it.isBlank() || !it.all(Char::isDigit) || it.length > 6 }) return null
        val nums = parts.map { it.toLong() }
        // Daqiqa va soniya 59 dan oshmasligi kerak (faqat bitta raqam bo'lsa, soniya sifatida qabul qilinadi)
        if (nums.size > 1 && nums.drop(1).any { it > 59 }) return null
        return nums.fold(0L) { acc, n -> acc * 60 + n }
    }

    /** 80 -> "1:20", 3723 -> "1:02:03". */
    fun format(sec: Long): String {
        val h = sec / 3600
        val m = (sec % 3600) / 60
        val s = sec % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
    }

    /**
     * Tekshiradi va xato matnini qaytaradi (hammasi joyida bo'lsa null).
     * [duration] ma'lum bo'lsa, tugash undan oshmasligi kerak.
     */
    fun validate(start: Long?, end: Long?, duration: Long?): String? = when {
        start == null -> tr("Boşlaniş vaqti notöğri. Masalan: 1:20")
        end == null -> tr("Tugaş vaqti notöğri. Masalan: 3:45")
        end <= start -> tr("Tugaş vaqti boşlanişdan keyin bölişi kerak")
        end - start < 1 -> tr("Qism kamida 1 soniya bölsin")
        duration != null && start >= duration -> tr("Boşlaniş video uzunligidan oşib ketdi ({0})", format(duration))
        duration != null && end > duration -> tr("Tugaş video uzunligidan oşib ketdi ({0})", format(duration))
        else -> null
    }
}
