package uz.vohid.vport

/**
 * O'zbek lotin alifbosining yangi (ö, ğ, ş, ç, ʼ) va eski (o', g', sh, ch, ') yozuvini bir xil
 * ko'rinishga keltiradi. Qidiruvda foydalanuvchi qaysi yozuvda yozmasin, natija topiladi.
 */
object UzAlphabet {
    fun fold(s: String): String {
        val sb = StringBuilder(s.length)
        for (ch in s.lowercase()) {
            when (ch) {
                'ö' -> sb.append('o')
                'ğ' -> sb.append('g')
                'ş' -> sb.append("sh")
                'ç' -> sb.append("ch")
                '\'', '‘', '’', 'ʻ', 'ʼ', '`', '´' -> Unit
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }
}
