package uz.vohid.vport.ui

import uz.vohid.vport.tr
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
        SettingsEntry(tr(tr("Standart video sifati")), tr(tr("Yuklaş › Video va musiqa")), SettingsRoutes.DL_VIDEO, tr(tr("1080p 720p 480p 360p sifat video"))),
        SettingsEntry(tr(tr("Video papkasi")), tr(tr("Yuklaş › Video va musiqa")), SettingsRoutes.DL_VIDEO, tr(tr("papka joy fayl saqlaş")), section = tr(tr("Saqlaş joyi"))),
        SettingsEntry(tr(tr("MP3 sifati")), tr(tr("Yuklaş › Video va musiqa")), SettingsRoutes.DL_VIDEO, tr(tr("musiqa mp3 bitrate kbps 320 192 128 audio ovoz"))),
        SettingsEntry(tr(tr("Muqova rasmi")), tr(tr("Yuklaş › Video va musiqa")), SettingsRoutes.DL_VIDEO, tr(tr("musiqa mp3 rasm cover muqova metadata nom ijroçi"))),
        SettingsEntry(tr(tr("Musiqa papkasi")), tr(tr("Yuklaş › Video va musiqa")), SettingsRoutes.DL_VIDEO, tr(tr("musiqa mp3 papka joy saqlaş"))),
        SettingsEntry(tr(tr("Tarmoq: Wi-Fi yoki mobil")), tr(tr("Yuklaş › Tarmoq va tezlik")), SettingsRoutes.DL_NETWORK, tr(tr("wifi mobil internet tarmoq")), section = tr(tr("Tarmoq"))),
        SettingsEntry(tr(tr("Bir vaqtda yuklaşlar soni")), tr(tr("Yuklaş › Tarmoq va tezlik")), SettingsRoutes.DL_NETWORK, tr(tr("parallel navbat tezlik")), section = tr(tr("Tarmoq"))),
        SettingsEntry(tr(tr("Tezlik çegarasi")), tr(tr("Yuklaş › Tarmoq va tezlik")), SettingsRoutes.DL_NETWORK, tr(tr("limit tezlik sekin")), section = tr(tr("Tezlik"))),
        SettingsEntry(tr(tr("Parça oqimlari (tezlaştiriş)")), tr(tr("Yuklaş › Tarmoq va tezlik")), SettingsRoutes.DL_NETWORK, tr(tr("fragment oqim 4 8 16 tezlik tezlaştiriş")), section = tr(tr("Tezlik"))),
        SettingsEntry(tr(tr("Köp havola rejimi")), tr(tr("Yuklaş › Havolalar va playlist")), SettingsRoutes.DL_LINKS, tr(tr("bulk bir neçta havola joylaş")), section = tr(tr("Köp havola"))),
        SettingsEntry(tr(tr("Playlist: yuklanganlarini ötkaziş")), tr(tr("Yuklaş › Havolalar va playlist")), SettingsRoutes.DL_LINKS, tr(tr("playlist arxiv yangi video takror")), section = "Playlist"),
        SettingsEntry(tr(tr("Yodlangan videolarni tozalaş")), tr(tr("Yuklaş › Havolalar va playlist")), SettingsRoutes.DL_LINKS, tr(tr("playlist arxiv tozalaş")), section = "Playlist"),
        SettingsEntry(tr(tr("Fayl nomi şabloni")), tr(tr("Yuklaş › Fayllar va xotira")), SettingsRoutes.DL_STORAGE, tr(tr("nom şablon fayl")), section = tr(tr("Fayl nomi"))),
        SettingsEntry(tr(tr("Batareya çeklovisiz işlaş")), tr(tr("Yuklaş › Tarmoq va tezlik")), SettingsRoutes.DL_NETWORK, tr(tr("batareya optimallaştiriş fon")), section = tr(tr("Fon rejimi"))),
        SettingsEntry(tr(tr("Bildirişnomada «Buferdan yuklaş»")), tr(tr("Bildirişnomalar")), SettingsRoutes.DL_COMFORT, tr(tr("bildirişnoma bufer tugma plitka"))),
        SettingsEntry(tr(tr("Bildirişnomalar")), tr(tr("Bildirişnomalar")), SettingsRoutes.DL_COMFORT, tr(tr("xabar bildirişnoma ruxsat")), section = tr(tr("Bildirişnomalar"))),
        SettingsEntry(tr(tr("Jim soatlar")), tr(tr("Bildirişnomalar")), SettingsRoutes.DL_COMFORT, tr(tr("jim tun uyqu bezovta qilmang tovuşsiz vaqt"))),
        SettingsEntry(tr(tr("Tugaş signali (tebraniş)")), tr(tr("Bildirişnomalar")), SettingsRoutes.DL_COMFORT, tr(tr("vibratsiya tebraniş signal"))),
        SettingsEntry(tr(tr("Keşni tozalaş")), tr(tr("Yuklaş › Fayllar va xotira")), SettingsRoutes.DL_STORAGE, tr(tr("keş xotira tozalaş vaqtinçalik")), section = tr(tr("Xotira"))),
        SettingsEntry(tr(tr("Inkognito rejimi")), tr(tr("Maxfiylik")), SettingsRoutes.PRIVACY, tr(tr("inkognito maxfiy tarix"))),
        SettingsEntry(tr(tr("Tarixni saqlaş muddati")), tr(tr("Maxfiylik")), SettingsRoutes.PRIVACY, tr(tr("tarix muddat öçiriş")), section = tr(tr("Tarix"))),
        SettingsEntry(tr(tr("Yuklaşlarni qulflaş")), tr(tr("Maxfiylik")), SettingsRoutes.PRIVACY, tr(tr("qulf pin barmoq izi parol biometrik himoya")), section = tr(tr("Qulf"))),
        SettingsEntry(tr(tr("Mavzu: yoruğ yoki qoronği")), tr(tr("Taşqi köriniş")), SettingsRoutes.APPEARANCE, tr(tr("mavzu tema qoronği yoruğ dark"))),
        SettingsEntry(tr(tr("Aksent rangi")), tr(tr("Taşqi köriniş")), SettingsRoutes.APPEARANCE, tr(tr("rang aksent kök yaşil")), section = tr(tr("Aksent rangi"))),
        SettingsEntry(tr(tr("Dizayn uslubi (Klassik, Liquid Glass)")), tr(tr("Taşqi köriniş")), SettingsRoutes.APPEARANCE, tr(tr("liquid glass shisha klassik uslub dizayn"))),
        SettingsEntry(tr(tr("AMOLED (sof qora fon)")), tr(tr("Taşqi köriniş")), SettingsRoutes.APPEARANCE, tr(tr("amoled qora fon")), section = tr(tr("Qoronği rejim"))),
        SettingsEntry(tr(tr("Yangilaniş kanali (Barqaror / Nightly / Master)")), tr(tr("Yuklovçi va yangilaniş")), SettingsRoutes.ENGINE, tr(tr("kanal nightly master barqaror stable yt-dlp")), section = tr(tr("Yangilaniş kanali"))),
        SettingsEntry(tr(tr("Oldingi yt-dlp versiyasiga qaytiş")), tr(tr("Yuklovçi va yangilaniş")), SettingsRoutes.ENGINE, tr(tr("qaytiş rollback eski versiya yt-dlp")), section = tr(tr("Yangilaniş kanali"))),
        SettingsEntry(tr(tr("yt-dlp yangilaş")), tr(tr("Yuklovçi va yangilaniş")), SettingsRoutes.ENGINE, tr(tr("dvigatel yuklovçi yangilaş versiya yt-dlp")), section = tr(tr("Yangilaniş"))),
        SettingsEntry(tr(tr("gallery-dl yangilaş (rasm yuklovçisi)")), tr(tr("Yuklovçi va yangilaniş")), SettingsRoutes.ENGINE, tr(tr("rasm foto gallery-dl yuklovçi dvigatel yangilaş versiya instagram tiktok"))),
        SettingsEntry(tr(tr("Aniq kesiş (qismni yuklaş)")), tr(tr("Yuklaş › Video va musiqa")), SettingsRoutes.DL_VIDEO, tr(tr("qism kesiş keyframe aniq tez bölak"))),
        SettingsEntry(tr(tr("Xatolik haqida xabar")), tr(tr("Bildirişnomalar")), SettingsRoutes.DL_COMFORT, tr(tr("xato bildirişnoma xabar muvaffaqiyatsiz")), section = tr(tr("Bildirişnomalar"))),
        SettingsEntry(tr(tr("Band joy (video va musiqa hajmi)")), tr(tr("Yuklaş › Fayllar va xotira")), SettingsRoutes.DL_STORAGE, tr(tr("xotira hajm joy megabayt gigabayt")), section = tr(tr("Xotira"))),
        SettingsEntry(tr(tr("Qöşimça yt-dlp argumentlari")), tr(tr("Yuklovçi va yangilaniş")), SettingsRoutes.ENGINE, tr(tr("argument buyruq konsol ilğor qöşimça")), section = tr(tr("Qöşimça argumentlar"))),
        SettingsEntry(tr(tr("Jonli log (yt-dlp çiqişi)")), tr(tr("Yuklovçi va yangilaniş")), SettingsRoutes.ENGINE, tr(tr("log konsol çiqiş jurnal")), section = tr(tr("Jonli log"))),
        SettingsEntry(tr(tr("Sozlamalar qanday tuzilgan (tuşuntiriş)")), tr(tr("Sozlamalar")), SettingsRoutes.MAIN, tr(tr("yordam tuşuntiriş qöllanma bölim nima uçun"))),
        SettingsEntry(tr(tr("Muammolarni tekşiriş")), tr(tr("Yuklovçi va yangilaniş")), SettingsRoutes.DIAG, tr(tr("tekşiriş taşxis muammo ruxsat diagnostika"))),
        SettingsEntry(tr(tr("Telegramda xato yuboriş")), tr(tr("Yuklovçi va yangilaniş")), SettingsRoutes.DIAG, tr(tr("xato yuboriş telegram bot jurnal")), section = tr(tr("Muammolar"))),
        SettingsEntry(tr(tr("Telegram kanal")), tr(tr("Ilova haqida › Yangilanişlar")), SettingsRoutes.ABOUT, tr(tr("telegram kanal yangilik eʼlon aloqa")), section = tr(tr("Yangilanişlar"))),
        SettingsEntry(tr(tr("Loyihani qöllab-quvvatlaş")), tr(tr("Ilova haqida")), SettingsRoutes.ABOUT, tr(tr("qöllab quvvatlaş yordam ulaşiş yulduzça star homiy sponsor donat")), section = tr(tr("Loyihani qöllab-quvvatlaş"))),
        SettingsEntry(tr(tr("Köp söraladigan savollar (FAQ)")), tr(tr("Yuklovçi va yangilaniş")), SettingsRoutes.FAQ, tr(tr("savol javob faq yordam nega yuklanmadi muqova fayl qayerda"))),
        SettingsEntry(tr(tr("Ilovani yangilaş (APK yuklaş)")), tr(tr("Ilova haqida")), SettingsRoutes.ABOUT, tr(tr("yangilaş yangi versiya apk örnatiş yuklab oliş"))),
        SettingsEntry(tr(tr("Oçiq manba litsenziyalari")), tr(tr("Ilova haqida")), SettingsRoutes.LICENSES, tr(tr("litsenziya kutubxona oçiq manba yt-dlp ffmpeg"))),
        SettingsEntry(tr(tr("Maxfiylik: maʼlumotlar qayerda")), tr(tr("Maxfiylik")), SettingsRoutes.PRIVACY, tr(tr("maxfiylik kuzatuv hisob maʼlumot")), section = tr(tr("Dastur maxfiyligi"))),
        SettingsEntry(tr(tr("Statistika: yuklangan fayllar soni")), tr(tr("Ilova haqida")), SettingsRoutes.ABOUT, tr(tr("statistika soni video musiqa yuklangan")), section = tr(tr("Statistika"))),
        SettingsEntry(tr(tr("Versiya tafsiloti (qurilma maʼlumoti)")), tr(tr("Ilova haqida")), SettingsRoutes.ABOUT, tr(tr("versiya build qurilma android tafsilot"))),
        SettingsEntry(tr(tr("Muallif")), tr(tr("Ilova haqida")), SettingsRoutes.ABOUT, tr(tr("muallif vohid github dasturçi")), section = tr(tr("Muallif"))),
        SettingsEntry(tr(tr("Yangiliklar")), tr(tr("Ilova haqida")), SettingsRoutes.ABOUT, tr(tr("yangilik versiya özgarişlar"))),
        SettingsEntry(tr(tr("Ilova yangilanişini tekşiriş")), tr(tr("Ilova haqida")), SettingsRoutes.ABOUT, tr(tr("yangilaniş versiya reliz")), section = tr(tr("Yangilanişlar"))),
        SettingsEntry(tr(tr("Yordam va qöllanma")), tr(tr("Yuklovçi va yangilaniş")), SettingsRoutes.GUIDE, tr(tr("yordam qöllanma yöriqnoma")), section = tr(tr("Muammolar"))),
        SettingsEntry(tr(tr("Xato jurnali")), tr(tr("Yuklovçi va yangilaniş")), SettingsRoutes.DIAG, tr(tr("xato jurnal log")), section = tr(tr("Muammolar"))),
        SettingsEntry(tr(tr("Muammo haqida xabar beriş (Issues)")), tr(tr("Yuklovçi va yangilaniş")), SettingsRoutes.DIAG, tr(tr("issues github xabar taklif muammo")), section = tr(tr("Muammolar"))),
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
