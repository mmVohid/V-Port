package uz.vohid.vport.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/** Sozlamalar ichidagi qidiruv natijasi: bosilganda tegishli sahifa ochiladi. */
data class SettingsEntry(
    val title: String,
    val path: String,
    val route: String,
    val keywords: String = "",
    /** Sahifa ichidagi bo'lim sarlavhasi: qidiruvdan ochilganda shu joyga o'tkazilib, ajratib ko'rsatiladi. */
    val section: String = "",
)

/** Qidiruvdan ochilgan sahifada qaysi bo'lim ajratib ko'rsatilishi (bir martalik). */
object SettingsFocus {
    var section by androidx.compose.runtime.mutableStateOf<String?>(null)
}

object SettingsIndex {
    val entries: List<SettingsEntry> = listOf(
        SettingsEntry("Standart video sifati", "Yuklaş › Video", SettingsRoutes.DL_VIDEO, "1080p 720p 480p 360p sifat video", section = "Video"),
        SettingsEntry("Saqlaş joyi (video)", "Yuklaş › Video", SettingsRoutes.DL_VIDEO, "papka joy fayl saqlaş", section = "Video"),
        SettingsEntry("MP3 sifati", "Yuklaş › Musiqa", SettingsRoutes.DL_MUSIC, "musiqa mp3 bitrate kbps 320 192 128 audio ovoz", section = "Sifat"),
        SettingsEntry("Muqova rasmi", "Yuklaş › Musiqa", SettingsRoutes.DL_MUSIC, "musiqa mp3 rasm cover muqova metadata nom ijroçi", section = "Muqova va maʼlumot"),
        SettingsEntry("Musiqa papkasi", "Yuklaş › Musiqa", SettingsRoutes.DL_MUSIC, "musiqa mp3 papka joy saqlaş", section = "Saqlaş joyi"),
        SettingsEntry("Tarmoq: Wi-Fi yoki mobil", "Yuklaş › Tarmoq va tezlik", SettingsRoutes.DL_NETWORK, "wifi mobil internet tarmoq", section = "Tarmoq"),
        SettingsEntry("Bir vaqtda yuklaşlar soni", "Yuklaş › Tarmoq va tezlik", SettingsRoutes.DL_NETWORK, "parallel navbat tezlik", section = "Tarmoq"),
        SettingsEntry("Tezlik çegarasi", "Yuklaş › Tarmoq va tezlik", SettingsRoutes.DL_NETWORK, "limit tezlik sekin", section = "Tezlik"),
        SettingsEntry("Parça oqimlari (tezlaştiriş)", "Yuklovçi va yangilaniş", SettingsRoutes.ENGINE, "fragment oqim 4 8 16 tezlik tezlaştiriş", section = "Yuklaş tezligi"),
        SettingsEntry("Köp havola rejimi", "Yuklaş › Havolalar va fayl nomi", SettingsRoutes.DL_LINKS, "bulk bir neçta havola joylaş", section = "Köp havola"),
        SettingsEntry("Playlist: yuklanganlarini ötkaziş", "Yuklaş › Havolalar va fayl nomi", SettingsRoutes.DL_LINKS, "playlist arxiv yangi video takror", section = "Playlist"),
        SettingsEntry("Yodlangan videolarni tozalaş", "Yuklaş › Havolalar va fayl nomi", SettingsRoutes.DL_LINKS, "playlist arxiv tozalaş", section = "Playlist"),
        SettingsEntry("Fayl nomi şabloni", "Yuklaş › Havolalar va fayl nomi", SettingsRoutes.DL_LINKS, "nom şablon fayl", section = "Fayl nomi"),
        SettingsEntry("Batareya çeklovisiz işlaş", "Yuklaş va xotira › Xotira va batareya", SettingsRoutes.DL_STORAGE, "batareya optimallaştiriş fon", section = "Batareya"),
        SettingsEntry("Bildirişnomada «Buferdan yuklaş»", "Bildirişnomalar", SettingsRoutes.DL_COMFORT, "bildirişnoma bufer tugma plitka", section = "Qöşimça sozlamalar"),
        SettingsEntry("Bildirişnomalar", "Bildirişnomalar", SettingsRoutes.DL_COMFORT, "xabar bildirişnoma ruxsat", section = "Bildirişnomalar"),
        SettingsEntry("Bildirişnoma tovuşi", "Bildirişnomalar", SettingsRoutes.DL_COMFORT, "tovuş melodiya ovoz signal xabar", section = "Qöşimça sozlamalar"),
        SettingsEntry("Jim soatlar", "Bildirişnomalar", SettingsRoutes.DL_COMFORT, "jim tun uyqu bezovta qilmang tovuşsiz vaqt", section = "Qöşimça sozlamalar"),
        SettingsEntry("Hamma tugaganda bitta xabar", "Bildirişnomalar", SettingsRoutes.DL_COMFORT, "umumiy xabar yiğma navbat", section = "Qöşimça sozlamalar"),
        SettingsEntry("Batafsil xabar (tugmalar, tezlik)", "Bildirişnomalar", SettingsRoutes.DL_COMFORT, "tugma pauza bekor oçiş ulaşiş davom tezlik qolgan vaqt batafsil", section = "Qöşimça sozlamalar"),
        SettingsEntry("Tugaş signali (tebraniş)", "Bildirişnomalar", SettingsRoutes.DL_COMFORT, "vibratsiya tebraniş signal", section = "Qöşimça sozlamalar"),
        SettingsEntry("Keşni tozalaş", "Yuklaş va xotira › Xotira va batareya", SettingsRoutes.DL_STORAGE, "keş xotira tozalaş vaqtinçalik", section = "Keş"),
        SettingsEntry("Inkognito rejimi", "Maxfiylik", SettingsRoutes.PRIVACY, "inkognito maxfiy tarix"),
        SettingsEntry("Tarixni saqlaş muddati", "Maxfiylik", SettingsRoutes.PRIVACY, "tarix muddat öçiriş", section = "Tarix"),
        SettingsEntry("Yuklaşlarni qulflaş", "Maxfiylik", SettingsRoutes.PRIVACY, "qulf pin barmoq izi parol biometrik himoya", section = "Qulf"),
        SettingsEntry("Mavzu: yoruğ yoki qoronği", "Taşqi köriniş", SettingsRoutes.APPEARANCE, "mavzu tema qoronği yoruğ dark"),
        SettingsEntry("Aksent rangi", "Taşqi köriniş", SettingsRoutes.APPEARANCE, "rang aksent kök yaşil", section = "Aksent rangi"),
        SettingsEntry("AMOLED (sof qora fon)", "Taşqi köriniş", SettingsRoutes.APPEARANCE, "amoled qora fon", section = "Qoronği rejim"),
        SettingsEntry("Yangilaniş kanali (Barqaror / Nightly / Master)", "Yuklovçi va yangilaniş", SettingsRoutes.ENGINE, "kanal nightly master barqaror stable yt-dlp", section = "Yangilaniş kanali"),
        SettingsEntry("Oldingi yt-dlp versiyasiga qaytiş", "Yuklovçi va yangilaniş", SettingsRoutes.ENGINE, "qaytiş rollback eski versiya yt-dlp", section = "Yangilaniş kanali"),
        SettingsEntry("yt-dlp yangilaş", "Yuklovçi va yangilaniş", SettingsRoutes.ENGINE, "dvigatel yuklovçi yangilaş versiya yt-dlp", section = "Yangilaniş"),
        SettingsEntry("gallery-dl yangilaş (rasm yuklovçisi)", "Yuklovçi va yangilaniş", SettingsRoutes.ENGINE, "rasm foto gallery-dl yuklovçi dvigatel yangilaş versiya instagram tiktok"),
        SettingsEntry("Aniq kesiş (qismni yuklaş)", "Yuklaş › Video", SettingsRoutes.DL_VIDEO, "qism kesiş keyframe aniq tez bölak", section = "Qismni yuklaş"),
        SettingsEntry("Xatolik haqida xabar", "Bildirişnomalar", SettingsRoutes.DL_COMFORT, "xato bildirişnoma xabar muvaffaqiyatsiz", section = "Bildirişnomalar"),
        SettingsEntry("Band joy (video va musiqa hajmi)", "Yuklaş va xotira › Xotira va batareya", SettingsRoutes.DL_STORAGE, "xotira hajm joy megabayt gigabayt", section = "Xotira"),
        SettingsEntry("Qöşimça yt-dlp argumentlari", "Yuklovçi va yangilaniş", SettingsRoutes.ENGINE, "argument buyruq konsol ilğor qöşimça", section = "Mutaxassislar uçun"),
        SettingsEntry("Jonli log (yt-dlp çiqişi)", "Yuklovçi va yangilaniş", SettingsRoutes.ENGINE, "log konsol çiqiş jurnal", section = "Mutaxassislar uçun"),
        SettingsEntry("Sozlamalar qanday tuzilgan (tuşuntiriş)", "Sozlamalar", SettingsRoutes.MAIN, "yordam tuşuntiriş qöllanma bölim nima uçun"),
        SettingsEntry("Muammolarni tekşiriş", "Yuklovçi va yangilaniş › Muammolar", SettingsRoutes.DIAG, "tekşiriş taşxis muammo ruxsat diagnostika"),
        SettingsEntry("Telegramda xato yuboriş", "Yuklovçi va yangilaniş › Muammolar", SettingsRoutes.DIAG, "xato yuboriş telegram bot jurnal", section = "Muammolar"),
        SettingsEntry("Telegram kanal", "Ilova haqida › Yangilanişlar", SettingsRoutes.ABOUT, "telegram kanal yangilik eʼlon aloqa", section = "Yangilanişlar"),
        SettingsEntry("Loyihani qöllab-quvvatlaş", "Ilova haqida", SettingsRoutes.ABOUT, "qöllab quvvatlaş yordam ulaşiş yulduzça star homiy sponsor donat", section = "Loyihani qöllab-quvvatlaş"),
        SettingsEntry("Köp söraladigan savollar (FAQ)", "Yuklovçi va yangilaniş › Muammolar", SettingsRoutes.FAQ, "savol javob faq yordam nega yuklanmadi muqova fayl qayerda"),
        SettingsEntry("Ilovani yangilaş (APK yuklaş)", "Ilova haqida", SettingsRoutes.ABOUT, "yangilaş yangi versiya apk örnatiş yuklab oliş"),
        SettingsEntry("Oçiq manba litsenziyalari", "Ilova haqida", SettingsRoutes.LICENSES, "litsenziya kutubxona oçiq manba yt-dlp ffmpeg"),
        SettingsEntry("Maxfiylik: maʼlumotlar qayerda", "Maxfiylik", SettingsRoutes.PRIVACY, "maxfiylik kuzatuv hisob maʼlumot", section = "Dastur maxfiyligi"),
        SettingsEntry("Statistika: yuklangan fayllar soni", "Ilova haqida", SettingsRoutes.ABOUT, "statistika soni video musiqa yuklangan", section = "Statistika"),
        SettingsEntry("Versiya tafsiloti (qurilma maʼlumoti)", "Ilova haqida", SettingsRoutes.ABOUT, "versiya build qurilma android tafsilot"),
        SettingsEntry("Muallif", "Ilova haqida", SettingsRoutes.ABOUT, "muallif vohid github dasturçi", section = "Muallif"),
        SettingsEntry("Yangiliklar", "Ilova haqida", SettingsRoutes.ABOUT, "yangilik versiya özgarişlar"),
        SettingsEntry("Ilova yangilanişini tekşiriş", "Ilova haqida", SettingsRoutes.ABOUT, "yangilaniş versiya reliz", section = "Yangilanişlar"),
        SettingsEntry("Yordam va qöllanma", "Yuklovçi va yangilaniş › Muammolar", SettingsRoutes.GUIDE, "yordam qöllanma yöriqnoma", section = "Muammolar"),
        SettingsEntry("Xato jurnali", "Yuklovçi va yangilaniş › Muammolar", SettingsRoutes.DIAG, "xato jurnal log", section = "Muammolar"),
        SettingsEntry("Muammo haqida xabar beriş (Issues)", "Yuklovçi va yangilaniş › Muammolar", SettingsRoutes.DIAG, "issues github xabar taklif muammo", section = "Muammolar"),
    )

    /** Apostrof, tire va registr farqlarini yo'qotadi: "Ko'p" va "kop" bir xil topiladi. */
    fun normalize(s: String): String =
        uz.vohid.vport.UzAlphabet.fold(s).replace(Regex("[\\-\\u2011]"), "")

    /** Har bir so'z sarlavha, yo'l yoki kalit so'zlar ichida bo'lsa, qator mos keladi. Sarlavhadan boshlanganlar oldinda. */
    fun search(query: String): List<SettingsEntry> {
        val tokens = normalize(query).split(' ', '\t').filter { it.isNotBlank() }
        if (tokens.isEmpty()) return emptyList()
        return entries.indices
            .filter { i -> tokens.all { it in haystacks[i] } }
            .sortedBy { i -> if (titles[i].startsWith(tokens.first())) 0 else 1 }
            .map { entries[it] }
    }

    // Normalizatsiya bir marta hisoblanadi: har harf bosilganda qayta ishlanmaydi
    private val haystacks: List<String> by lazy { entries.map { normalize("${it.title} ${it.path} ${it.keywords}") } }
    private val titles: List<String> by lazy { entries.map { normalize(it.title) } }
}
