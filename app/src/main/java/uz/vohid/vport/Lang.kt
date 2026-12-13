package uz.vohid.vport

import android.content.Context
import java.util.concurrent.ConcurrentHashMap

/** Ilova tili. [code] SharedPreferences'da saqlanadi va ilova oçilganda bir marta qöllanadi. */
data class AppLanguage(val code: String, val nativeName: String, val description: String)

/**
 * Ko'p tillilik: ilovadagi barcha matnlar kodda özbekça (yangi alifbo) yoziladi, `tr("matn")` esa ularni
 * tanlangan tilga özgartiradi. Tarjimalar `assets/lang/<til>.json` fayllarida: {"özbekça matn": "tarjima"}.
 * Tarjima topilmasa, matnning özi körsatiladi. «O'zbekcha» (eski lotin) yangi alifbodan avtomatik hosil qilinadi.
 */
object Lang {
    const val UZ = "uz"
    const val UZ_OLD = "uz-old"
    const val RU = "ru"
    const val EN = "en"

    private const val PREFS = "vport_lang"
    private const val KEY = "code"

    @Volatile
    var code: String = UZ
        private set

    @Volatile
    private var table: Map<String, String> = emptyMap()
    private val oldCache = ConcurrentHashMap<String, String>()

    /** Ilova boşlanişida, boşqa har qanday matndan oldin chaqiriladi. */
    fun init(context: Context) {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        val chosen = saved ?: systemDefault(context)
        apply(context, chosen)
    }

    /** Birinçi oçilişda telefon tiliga qarab: ruscha yoki inglizça bölsa va tarjima bor bölsa. */
    private fun systemDefault(context: Context): String {
        val sys = context.resources.configuration.locales.get(0)?.language.orEmpty()
        return when {
            sys == "ru" && hasCatalog(context, RU) -> RU
            sys == "en" && hasCatalog(context, EN) -> EN
            else -> UZ
        }
    }

    private fun hasCatalog(context: Context, lang: String): Boolean =
        runCatching { context.assets.list("lang")?.contains("$lang.json") == true }.getOrDefault(false)

    private fun apply(context: Context, lang: String) {
        code = lang
        table = if (lang == RU || lang == EN) loadCatalog(context, lang) else emptyMap()
        oldCache.clear()
    }

    private fun loadCatalog(context: Context, lang: String): Map<String, String> = runCatching {
        val text = context.assets.open("lang/$lang.json").bufferedReader().use { it.readText() }
        val json = org.json.JSONObject(text)
        val map = HashMap<String, String>(json.length() * 2)
        for (k in json.keys()) {
            val v = json.optString(k, "")
            if (v.isNotBlank()) map[k] = v
        }
        map
    }.getOrDefault(emptyMap())

    /** Tanlangan til saqlanadi; ilova qayta oçilganda qöllanadi. */
    fun save(context: Context, lang: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, lang).apply()
    }

    /** Hozir tanlab qöyilgan (saqlangan) til: ba'zan [code]dan farq qiladi (qayta oçilgunça). */
    fun saved(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null) ?: code

    /** Mavjud tillar: özbekça ikkala yozuvda doim, boşqalari tarjima fayli bölsa. */
    fun available(context: Context): List<AppLanguage> = buildList {
        add(AppLanguage(UZ, "Özbekça", "Özbek tili (yangi alifbo)"))
        add(AppLanguage(UZ_OLD, "O'zbekcha", "O'zbek tili (eski lotin)"))
        if (hasCatalog(context, RU)) add(AppLanguage(RU, "Русский", "Rus tili"))
        if (hasCatalog(context, EN)) add(AppLanguage(EN, "English", "Ingliz tili"))
    }

    internal fun translate(key: String): String = when (code) {
        UZ -> key
        UZ_OLD -> oldCache.getOrPut(key) { newToOldLatin(key) }
        else -> table[key] ?: key
    }

    /** Yangi özbek alifbosidan eski lotinga: ö→o', ğ→g', ş→sh, ç→ch, ʼ→'. */
    fun newToOldLatin(s: String): String {
        if (s.none { it in "ÖöĞğŞşÇçʼ" }) return s
        val sb = StringBuilder(s.length + 8)
        for ((i, c) in s.withIndex()) {
            val nextUpper = s.getOrNull(i + 1)?.isUpperCase() == true
            when (c) {
                'ö' -> sb.append("o'")
                'Ö' -> sb.append("O'")
                'ğ' -> sb.append("g'")
                'Ğ' -> sb.append("G'")
                'ş' -> sb.append("sh")
                'Ş' -> sb.append(if (nextUpper) "SH" else "Sh")
                'ç' -> sb.append("ch")
                'Ç' -> sb.append(if (nextUpper) "CH" else "Ch")
                'ʼ' -> sb.append('\'')
                else -> sb.append(c)
            }
        }
        return sb.toString()
    }
}

/**
 * Matnni tanlangan tilga özgartiradi. `{0}`, `{1}` … o'rniga [args] qöyiladi.
 * Kalit — özbekça (yangi alifbo) matnning özi, shuning uçun kodda o'qilishi oson.
 */
fun tr(key: String, vararg args: Any?): String {
    val text = Lang.translate(key)
    if (args.isEmpty()) return text
    var out = text
    for (i in args.indices) out = out.replace("{$i}", args[i].toString())
    return out
}
