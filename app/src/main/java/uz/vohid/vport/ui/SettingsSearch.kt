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
        SettingsEntry(tr("Standart video sifati"), tr("Yuklaş › Video va musiqa"), SettingsRoutes.DL_VIDEO, tr("1080p 720p 480p 360p sifat video")),
        SettingsEntry(tr("Video papkasi"), tr("Yuklaş › Video va musiqa"), SettingsRoutes.DL_VIDEO, tr("papka joy fayl saqlaş"), section = tr("Saqlaş joyi")),
        SettingsEntry(tr("MP3 sifati"), tr("Yuklaş › Video va musiqa"), SettingsRoutes.DL_VIDEO, tr("musiqa mp3 bitrate kbps 320 192 128 audio ovoz")),
        SettingsEntry(tr("Muqova rasmi"), tr("Yuklaş › Video va musiqa"), SettingsRoutes.DL_VIDEO, tr("musiqa mp3 rasm cover muqova metadata nom ijroçi")),
        SettingsEntry(tr("Musiqa papkasi"), tr("Yuklaş › Video va musiqa"), SettingsRoutes.DL_VIDEO, tr("musiqa mp3 papka joy saqlaş")),
        SettingsEntry(tr("Tarmoq: Wi-Fi yoki mobil"), tr("Yuklaş › Tarmoq va tezlik"), SettingsRoutes.DL_NETWORK, tr("wifi mobil internet tarmoq"), section = tr("Tarmoq")),
        SettingsEntry(tr("Bir vaqtda yuklaşlar soni"), tr("Yuklaş › Tarmoq va tezlik"), SettingsRoutes.DL_NETWORK, tr("parallel navbat tezlik"), section = tr("Tarmoq")),
        SettingsEntry(tr("Tezlik çegarasi"), tr("Yuklaş › Tarmoq va tezlik"), SettingsRoutes.DL_NETWORK, tr("limit tezlik sekin"), section = tr("Tezlik")),
        SettingsEntry(tr("Parça oqimlari (tezlaştiriş)"), tr("Yuklaş › Tarmoq va tezlik"), SettingsRoutes.DL_NETWORK, tr("fragment oqim 4 8 16 tezlik tezlaştiriş"), section = tr("Tezlik")),
        SettingsEntry(tr("Köp havola rejimi"), tr("Yuklaş › Havolalar va playlist"), SettingsRoutes.DL_LINKS, tr("bulk bir neçta havola joylaş"), section = tr("Köp havola")),
        SettingsEntry(tr("Playlist: yuklanganlarini ötkaziş"), tr("Yuklaş › Havolalar va playlist"), SettingsRoutes.DL_LINKS, tr("playlist arxiv yangi video takror"), section = "Playlist"),
        SettingsEntry(tr("Yodlangan videolarni tozalaş"), tr("Yuklaş › Havolalar va playlist"), SettingsRoutes.DL_LINKS, tr("playlist arxiv tozalaş"), section = "Playlist"),
        SettingsEntry(tr("Fayl nomi şabloni"), tr("Yuklaş › Fayllar va xotira"), SettingsRoutes.DL_STORAGE, tr("nom şablon fayl"), section = tr("Fayl nomi")),
        SettingsEntry(tr("Batareya çeklovisiz işlaş"), tr("Yuklaş › Tarmoq va tezlik"), SettingsRoutes.DL_NETWORK, tr("batareya optimallaştiriş fon"), section = tr("Fon rejimi")),
        SettingsEntry(tr("Bildirişnomada «Buferdan yuklaş»"), tr("Bildirişnomalar"), SettingsRoutes.DL_COMFORT, tr("bildirişnoma bufer tugma plitka")),
        SettingsEntry(tr("Bildirişnomalar"), tr("Bildirişnomalar"), SettingsRoutes.DL_COMFORT, tr("xabar bildirişnoma ruxsat"), section = tr("Bildirişnomalar")),
        SettingsEntry(tr("Jim soatlar"), tr("Bildirişnomalar"), SettingsRoutes.DL_COMFORT, tr("jim tun uyqu bezovta qilmang tovuşsiz vaqt")),
        SettingsEntry(tr("Tugaş signali (tebraniş)"), tr("Bildirişnomalar"), SettingsRoutes.DL_COMFORT, tr("vibratsiya tebraniş signal")),
        SettingsEntry(tr("Keşni tozalaş"), tr("Yuklaş › Fayllar va xotira"), SettingsRoutes.DL_STORAGE, tr("keş xotira tozalaş vaqtinçalik"), section = tr("Xotira")),
        SettingsEntry(tr("Inkognito rejimi"), tr("Maxfiylik"), SettingsRoutes.PRIVACY, tr("inkognito maxfiy tarix")),
        SettingsEntry(tr("Tarixni saqlaş muddati"), tr("Maxfiylik"), SettingsRoutes.PRIVACY, tr("tarix muddat öçiriş"), section = tr("Tarix")),
        SettingsEntry(tr("Yuklaşlarni qulflaş"), tr("Maxfiylik"), SettingsRoutes.PRIVACY, tr("qulf pin barmoq izi parol biometrik himoya"), section = tr("Qulf")),
        SettingsEntry(tr("Mavzu: yoruğ yoki qoronği"), tr("Taşqi köriniş"), SettingsRoutes.APPEARANCE, tr("mavzu tema qoronği yoruğ dark")),
        SettingsEntry(tr("Fon uslubi"), tr("Taşqi köriniş"), SettingsRoutes.APPEARANCE, tr("fon uslub rang kun tun shisha"), section = tr("Fon uslubi")),
        SettingsEntry(tr("Aksent rangi"), tr("Taşqi köriniş"), SettingsRoutes.APPEARANCE, tr("rang aksent kök yaşil"), section = tr("Aksent rangi")),
        SettingsEntry(tr("Dizayn uslubi (Klassik, Liquid Glass)"), tr("Taşqi köriniş"), SettingsRoutes.APPEARANCE, tr("liquid glass shisha klassik uslub dizayn")),
        SettingsEntry(tr("AMOLED (sof qora fon)"), tr("Taşqi köriniş"), SettingsRoutes.APPEARANCE, tr("amoled qora fon"), section = tr("Qoronği rejim")),
        SettingsEntry(tr("Yangilaniş kanali (Barqaror / Nightly / Master)"), tr("Yuklovçi va yangilaniş"), SettingsRoutes.ENGINE, tr("kanal nightly master barqaror stable yt-dlp"), section = tr("Yangilaniş kanali")),
        SettingsEntry(tr("Oldingi yt-dlp versiyasiga qaytiş"), tr("Yuklovçi va yangilaniş"), SettingsRoutes.ENGINE, tr("qaytiş rollback eski versiya yt-dlp"), section = tr("Yangilaniş kanali")),
        SettingsEntry(tr("yt-dlp yangilaş"), tr("Yuklovçi va yangilaniş"), SettingsRoutes.ENGINE, tr("dvigatel yuklovçi yangilaş versiya yt-dlp"), section = tr("Yangilaniş")),
        SettingsEntry(tr("gallery-dl yangilaş (rasm yuklovçisi)"), tr("Yuklovçi va yangilaniş"), SettingsRoutes.ENGINE, tr("rasm foto gallery-dl yuklovçi dvigatel yangilaş versiya instagram tiktok")),
        SettingsEntry(tr("Aniq kesiş (qismni yuklaş)"), tr("Yuklaş › Video va musiqa"), SettingsRoutes.DL_VIDEO, tr("qism kesiş keyframe aniq tez bölak")),
        SettingsEntry(tr("Xatolik haqida xabar"), tr("Bildirişnomalar"), SettingsRoutes.DL_COMFORT, tr("xato bildirişnoma xabar muvaffaqiyatsiz"), section = tr("Bildirişnomalar")),
        SettingsEntry(tr("Band joy (video va musiqa hajmi)"), tr("Yuklaş › Fayllar va xotira"), SettingsRoutes.DL_STORAGE, tr("xotira hajm joy megabayt gigabayt"), section = tr("Xotira")),
        SettingsEntry(tr("Qöşimça yt-dlp argumentlari"), tr("Yuklovçi va yangilaniş"), SettingsRoutes.ENGINE, tr("argument buyruq konsol ilğor qöşimça"), section = tr("Qöşimça argumentlar")),
        SettingsEntry(tr("Jonli log (yt-dlp çiqişi)"), tr("Yuklovçi va yangilaniş"), SettingsRoutes.ENGINE, tr("log konsol çiqiş jurnal"), section = tr("Jonli log")),
        SettingsEntry(tr("Sozlamalar qanday tuzilgan (tuşuntiriş)"), tr("Sozlamalar"), SettingsRoutes.MAIN, tr("yordam tuşuntiriş qöllanma bölim nima uçun")),
        SettingsEntry(tr("Muammolarni tekşiriş"), tr("Yuklovçi va yangilaniş"), SettingsRoutes.DIAG, tr("tekşiriş taşxis muammo ruxsat diagnostika")),
        SettingsEntry(tr("Telegramda xato yuboriş"), tr("Yuklovçi va yangilaniş"), SettingsRoutes.DIAG, tr("xato yuboriş telegram bot jurnal"), section = tr("Muammolar")),
        SettingsEntry(tr("Telegram kanal"), tr("Ilova haqida › Yangilanişlar"), SettingsRoutes.ABOUT, tr("telegram kanal yangilik eʼlon aloqa"), section = tr("Yangilanişlar")),
        SettingsEntry(tr("Loyihani qöllab-quvvatlaş"), tr("Ilova haqida"), SettingsRoutes.ABOUT, tr("qöllab quvvatlaş yordam ulaşiş yulduzça star homiy sponsor donat"), section = tr("Loyihani qöllab-quvvatlaş")),
        SettingsEntry(tr("Köp söraladigan savollar (FAQ)"), tr("Yuklovçi va yangilaniş"), SettingsRoutes.FAQ, tr("savol javob faq yordam nega yuklanmadi muqova fayl qayerda")),
        SettingsEntry(tr("Ilovani yangilaş (APK yuklaş)"), tr("Ilova haqida"), SettingsRoutes.ABOUT, tr("yangilaş yangi versiya apk örnatiş yuklab oliş")),
        SettingsEntry(tr("Oçiq manba litsenziyalari"), tr("Ilova haqida"), SettingsRoutes.LICENSES, tr("litsenziya kutubxona oçiq manba yt-dlp ffmpeg")),
        SettingsEntry(tr("Maxfiylik: maʼlumotlar qayerda"), tr("Maxfiylik"), SettingsRoutes.PRIVACY, tr("maxfiylik kuzatuv hisob maʼlumot"), section = tr("Dastur maxfiyligi")),
        SettingsEntry(tr("Statistika: yuklangan fayllar soni"), tr("Ilova haqida"), SettingsRoutes.ABOUT, tr("statistika soni video musiqa yuklangan"), section = tr("Statistika")),
        SettingsEntry(tr("Versiya tafsiloti (qurilma maʼlumoti)"), tr("Ilova haqida"), SettingsRoutes.ABOUT, tr("versiya build qurilma android tafsilot")),
        SettingsEntry(tr("Muallif"), tr("Ilova haqida"), SettingsRoutes.ABOUT, tr("muallif vohid github dasturçi"), section = tr("Muallif")),
        SettingsEntry(tr("Yangiliklar"), tr("Ilova haqida"), SettingsRoutes.ABOUT, tr("yangilik versiya özgarişlar")),
        SettingsEntry(tr("Ilova yangilanişini tekşiriş"), tr("Ilova haqida"), SettingsRoutes.ABOUT, tr("yangilaniş versiya reliz"), section = tr("Yangilanişlar")),
        SettingsEntry(tr("Yordam va qöllanma"), tr("Yuklovçi va yangilaniş"), SettingsRoutes.GUIDE, tr("yordam qöllanma yöriqnoma"), section = tr("Muammolar")),
        SettingsEntry(tr("Xato jurnali"), tr("Yuklovçi va yangilaniş"), SettingsRoutes.DIAG, tr("xato jurnal log"), section = tr("Muammolar")),
        SettingsEntry(tr("Muammo haqida xabar beriş (Issues)"), tr("Yuklovçi va yangilaniş"), SettingsRoutes.DIAG, tr("issues github xabar taklif muammo"), section = tr("Muammolar")),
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
