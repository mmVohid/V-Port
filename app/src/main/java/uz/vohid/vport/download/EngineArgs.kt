package uz.vohid.vport.download

/** Foydalanuvchi yozgan qo'shimcha yt-dlp argumentlarini bo'laklarga ajratadi va xavfli bo'lganlarini aniqlaydi. */
object EngineArgs {
    /** Bo'shliq bo'yicha ajratadi; "..." va '...' ichidagi bo'shliqlar saqlanadi, \ belgisi keyingi belgini himoya qiladi. */
    fun split(text: String): List<String> {
        val out = mutableListOf<String>()
        val cur = StringBuilder()
        var quote: Char? = null
        var started = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                c == '\\' && i + 1 < text.length && quote != '\'' -> {
                    cur.append(text[++i])
                    started = true
                }
                quote != null -> if (c == quote) quote = null else cur.append(c)
                c == '"' || c == '\'' -> {
                    quote = c
                    started = true
                }
                c.isWhitespace() -> if (started) {
                    out += cur.toString()
                    cur.clear()
                    started = false
                }
                else -> {
                    cur.append(c)
                    started = true
                }
            }
            i++
        }
        if (started) out += cur.toString()
        return out
    }

    /** Ilova ishini buzadigan yoki telefonda buyruq ishga tushiradigan variantlar rad etiladi. */
    private val BLOCKED = setOf(
        "--exec", "--exec-before-download", "-o", "--output", "-P", "--paths",
        "--config-locations", "--config-location", "--plugin-dirs", "--batch-file", "-a",
        "--download-archive", "--cookies", "--no-playlist", "--yes-playlist",
        "--netrc-cmd", "--print-to-file", "--downloader", "--external-downloader", "--ffmpeg-location",
        "--alias", "--load-info-json", "--cookies-from-browser",
    )

    /** O'zi ruxsat etilgan, lekin taqiqlangan variant nomining boshi bo'lgan variantlar. */
    private val ALLOWED = setOf("--netrc", "--print")

    fun blocked(args: List<String>): List<String> =
        args.filter { it.startsWith("-") }.map { it.substringBefore('=') }.filter(::isBlocked).distinct()

    private fun isBlocked(arg: String): Boolean = when {
        arg in ALLOWED -> false
        arg in BLOCKED -> true
        // yt-dlp qisqartirilgan uzun nomni ham qabul qiladi (--exe = --exec)
        arg.startsWith("--") -> arg.length > 2 && BLOCKED.any { it.startsWith(arg) }
        // Qiymati yopishtirib yozilgan qisqa variant: -o/yo'l, -P/papka, -afayl
        else -> arg.length > 2 && arg.take(2) in BLOCKED
    }
}
