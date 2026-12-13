package uz.vohid.vport.ui

import uz.vohid.vport.tr
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TabletAndroid
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.PaddingValues

data class ChangeItem(val icon: ImageVector, val title: String, val text: String)

data class ChangeEntry(val id: String, val title: String, val date: String?, val items: List<ChangeItem>)

/** "Yangiliklar" ro'yxati. Yangi yozuv qo'shilganda [LATEST_ID] o'zgaradi va belgi (nuqta) yana chiqadi. */
object Changelog {
    val entries: List<ChangeEntry> = listOf(
        ChangeEntry(
            id = "v1.4.0",
            title = tr(tr("Versiya 1.4.0")),
            date = tr(tr("12-dekabr 2026")),
            items = listOf(
                ChangeItem(
                    Icons.Rounded.Image,
                    tr(tr("Rasm yuklaş")),
                    tr(tr("TikTok, Instagram va Pinterest rasmlari asl sifatida galereyadagi V-Port albomiga saqlanadi. Akkaunt kerak emas, oçiq postlar yuklanadi")),
                ),
                ChangeItem(
                    Icons.Rounded.Bolt,
                    tr(tr("Tezkor yuklaş avtomatik")),
                    tr(tr("Havola video yoki rasm ekanini ilova özi aniqlaydi. Pastdagi panelda «Rasm» tugmasi paydo böldi")),
                ),
                ChangeItem(
                    Icons.Rounded.Translate,
                    tr(tr("Yangi özbek alifbosi")),
                    tr(tr("Ö, Ğ, Ş, Ç harflari va tutuq belgisi. Qidiruv eski va yangi yozuvda işlaydi")),
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Sozlamalar ixçam")),
                    tr(tr("Yuklaş va xotira 4 bölimga qisqardi: Video va musiqa, Tarmoq va tezlik, Havolalar va playlist, Fayllar va xotira")),
                ),
                ChangeItem(
                    Icons.Rounded.SystemUpdate,
                    tr(tr("Yuklovçi va yangilaniş")),
                    tr(tr("Video va rasm yuklovçisini bir joydan yangilaş mumkin. Muammolarni tekşiriş şu yerda")),
                ),
                ChangeItem(
                    Icons.Rounded.Notifications,
                    tr(tr("Bildirişnomalar sodda")),
                    tr(tr("Batafsil xabar doimiy yoqilgan, ortiqça sozlamalar olib taşlandi")),
                ),
            ),
        ),
        ChangeEntry(
            id = "v1.3.0",
            title = tr(tr("Versiya 1.3.0")),
            date = tr(tr("8-dekabr 2026")),
            items = listOf(
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Sozlamalar tartibga solindi")),
                    tr(tr("Hamma sozlamalar bitta röyxatda va mavzular böyiça guruhlangan: Yuklaş, Ilova, Xavfsizlik, Qöşimça va Yordam. Video, Musiqa va boşqa sahifalar endi bir bosişda oçiladi")),
                ),
                ChangeItem(
                    Icons.Rounded.Notifications,
                    tr(tr("Bildirişnomalar topiş oson")),
                    tr(tr("«Qulaylik va xotira» sahifasi «Bildirişnomalar va xotira» deb qayta nomlandi, qidiruvdagi yöllar ham yangilandi")),
                ),
            ),
        ),
        ChangeEntry(
            id = "v1.2.0",
            title = tr(tr("Versiya 1.2.0")),
            date = tr(tr("29-noyabr 2026")),
            items = listOf(
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Sozlamalar sodda va tuşunarli")),
                    tr(tr("Uzun sahifalarda ikkinçi darajali bölimlar yiğiladi, nomlar oddiylaştirildi. Sarlavhadagi «?» tugmasi har bir bölim nima uçunligini körsatadi. Pastda «Hamma sozlamalarni standartga qaytariş» tugmasi bor")),
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Qöllanma va Yangiliklar oynalari")),
                    tr(tr("Töliq ekranda oçiladi va pastga tortilganda siljimaydi: ✕ yoki orqaga tugmasi bilan yopiladi")),
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Xato xabarlari aniqroq")),
                    tr(tr("Xatoning sababi va qayerda yuz bergani körsatiladi, şuning uçun muammoni tezroq topiş mumkin. Instagram va boşqa saytlardagi yuklaş xatosi tuzatildi")),
                ),
                ChangeItem(
                    Icons.Rounded.Speed,
                    tr(tr("Bildirişnomalar sozlamalari")),
                    tr(tr("Jim soatlar, tugaş va xato tovuşini tanlaş, hamma tugaganda bitta xabar, xabarda Pauza/Bekor qiliş/Davom etiş va Oçiş/Ulaşiş tugmalari")),
                ),
                ChangeItem(
                    Icons.Rounded.Speed,
                    tr(tr("Öz fayl nomi şabloni")),
                    tr(tr("Yuklaş sozlamalarida {uploader} - {title} kabi şablon yozing: oldindan köriş va tez qöşiş tugmalari bor")),
                ),
                ChangeItem(
                    Icons.Rounded.Speed,
                    tr(tr("yt-dlp kanallari va qaytiş")),
                    tr(tr("Barqaror, Nightly yoki Master kanalini tanlang. Yangi versiya buzsa, oldingi versiyaga qaytiş mumkin")),
                ),
                ChangeItem(
                    Icons.Rounded.Speed,
                    tr(tr("cookies.txt import")),
                    tr(tr("Kiriş talab qiladigan saytlar uçun brauzerdan saqlangan cookies.txt faylini qöşing")),
                ),
                ChangeItem(
                    Icons.Rounded.Speed,
                    tr(tr("Ilova tezroq oçiladi")),
                    tr(tr("Oğir yuklovçi dvigatel birinçi ekran çizilgaç işga tuşadi, şuning uçun oçiliş yengilroq")),
                ),
                ChangeItem(
                    Icons.Rounded.SystemUpdate,
                    tr(tr("Ilova içida yangilaş")),
                    tr(tr("Yangi versiya çiqsa, «Ilova haqida» da karta paydo böladi: bitta bosişda yuklab, imzosini tekşirib, örnatişni boşlaydi. Şuningdek: köp söraladigan savollar va vizual «Tez boşlaş»")),
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Yangilangan «Ilova haqida»")),
                    tr(tr("Çiroyli tepa karta (bosilsa versiya va qurilma maʼlumoti), yuklangan fayllar statistikasi, Telegram kanal, muallif va oçiq manba litsenziyalari. Yordam va aloqa «Muammolarni tekşiriş» ga, maxfiylik izohi «Maxfiylik» ga köçdi")),
                ),
                ChangeItem(
                    Icons.Rounded.Shield,
                    tr(tr("Yuklaşlarni qulflaş")),
                    tr(tr("Maxfiylik bölimida yoqing: Video va Musiqa yuklaşlari sahifasi barmoq izi yoki ekran qulfi bilan oçiladi")),
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Yuklaşni pauza qiliş")),
                    tr(tr("Yuklanayotgan faylni «Pauza» bilan töxtating va keyin «Davom ettiriş» bosing: yarim fayl saqlanadi, noldan boşlanmaydi")),
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Ilğor sozlamalar va yordam")),
                    tr(tr("Yuklovçida qöşimça yt-dlp argumentlari va jonli log. «Muammolarni tekşiriş» ruxsatlar, internet, joy va dvigatelni tekşiradi. Xato jurnalini Telegramda yuboriş mumkin. Standartdan farq qilgan sozlamalar nuqta bilan belgilanadi")),
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Sozlamalarda yangiliklar")),
                    tr(tr("Qidiruvdan kerakli bölimga ötiladi va u ajratib körsatiladi. Har sahifada «Standartga qaytariş» tugmasi, aniq kesiş, xato xabarlari, band joy va Pleer sahifasi bor")),
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Musiqa pleeri")),
                    tr(tr("Alohida pleer: muqova, navbat, aralaştiriş, takrorlaş, tezlik va uyqu taymeri. Ilovadan çiqsangiz ham, ekran öçsa ham çalinadi; pastdagi mini-pleer va bildirişnomadan boşqariladi")),
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Videoning bir qismini yuklaş")),
                    tr(tr("Havolani tekşirgaç, boşlaniş va tugaş vaqtini yozing: faqat kerakli lavha tez yuklanadi (kesiş joyi bir neça soniyaga farq qilişi mumkin)")),
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Yuklaşlarda qidiruv va tanlaş")),
                    tr(tr("Nom yoki muallif böyiça qidiring, tartiblang. Faylni uzoq bosib bir neçtasini tanlang va birdan ulaşing yoki öçiring")),
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Sozlamalar tartibli va qidiruvli")),
                    tr(tr("Yuklaş bölimi mavzular böyiça bölindi, tepada qidiruv paydo böldi. Musiqa uçun alohida sahifa: MP3 sifati, muqova rasmi va alohida papka.")),
                ),
                ChangeItem(
                    Icons.Rounded.MusicNote,
                    tr(tr("MP3: faqat ovoz")),
                    tr(tr("Ulaşiş menyusidagi «Tezkor musiqa yuklaş» orqali faqat ovozni MP3 qilib yuklang. Musiqalar alohida sahifada körinadi.")),
                ),
                ChangeItem(
                    Icons.Rounded.MusicNote,
                    tr(tr("Video va musiqa alohida")),
                    tr(tr("Pastdagi panelda musiqa va video yuklaşlari uçun alohida tugma bor. Sozlamalar yuqoriga, yangiliklar yoniga köçdi.")),
                ),
                ChangeItem(
                    Icons.Rounded.Link,
                    tr(tr("Yangi ulaşiş variantlari")),
                    tr(tr("Ulaşiş menyusida «Tezkor video yuklaş», «Tezkor musiqa yuklaş» va «Ilovani oçiş» çiqadi.")),
                ),
            ),
        ),
        ChangeEntry(
            id = "v1.1.0",
            title = tr(tr("Versiya 1.1.0: yangi imkoniyatlar")),
            date = tr(tr("28-noyabr 2026")),
            items = listOf(
                ChangeItem(
                    Icons.Rounded.PlayCircle,
                    tr(tr("Ilova içida pleer")),
                    tr(tr("Yuklangan videoni galereyaga ötmay, Yuklaşlar sahifasidagi «Köriş» tugmasi bilan köring.")),
                ),
                ChangeItem(
                    Icons.Rounded.PlayCircle,
                    tr(tr("Boyitilgan pleer")),
                    tr(tr("Ikki marta bosib 10 soniya oldinga yoki orqaga suring, tezlikni 0,5× dan 2× gaça tanlang. Ekran ustida ijro (PiP) va gorizontal töliq ekran ham bor.")),
                ),
                ChangeItem(
                    Icons.Rounded.PlaylistAddCheck,
                    tr(tr("Playlistdan tanlab yuklaş")),
                    tr(tr("Playlistdagi kerakli videolarni belgilab, faqat şularni yuklang.")),
                ),
                ChangeItem(
                    Icons.Rounded.Link,
                    tr(tr("Playlist: faqat yangilari")),
                    tr(tr("Playlistni qayta qöysangiz, avval yuklangan videolar ötkazib yuboriladi. Sozlamalar → Yuklaş bölimida boşqariladi.")),
                ),
                ChangeItem(
                    Icons.Rounded.ContentPaste,
                    tr(tr("Köp havolani birdan joylaş")),
                    tr(tr("Bir neçta havola qöyilsa, röyxat çiqadi. Rejimni Sozlamalar → Yuklaş bölimidan tanlang.")),
                ),
                ChangeItem(
                    Icons.Rounded.SwapVert,
                    tr(tr("Navbatni boşqariş")),
                    tr(tr("Kutayotgan yuklaşlarni sudrab tartiblang yoki «Birinçi» tugmasi bilan oldinga olib çiqing.")),
                ),
                ChangeItem(
                    Icons.Rounded.ErrorOutline,
                    tr(tr("Xatolar tuşunarli")),
                    tr(tr("Xato sababi oddiy tilda yoziladi, yonida esa kerakli joyga olib boradigan tugma çiqadi.")),
                ),
                ChangeItem(
                    Icons.Rounded.Link,
                    tr(tr("Toza havolalar")),
                    tr(tr("Havoladagi kuzatuv qismlari olib taşlanadi, bir xil video qayta yuklanmaydi.")),
                ),
                ChangeItem(
                    Icons.Rounded.SystemUpdate,
                    tr(tr("Yangi versiya haqida xabar")),
                    tr(tr("Yangi reliz çiqsa, boş sahifada bildiriladi.")),
                ),
                ChangeItem(
                    Icons.Rounded.Notifications,
                    tr(tr("Yangiliklar oynasi")),
                    tr(tr("Sarlavhadagi qönğiroqça va Ilova haqida bölimida özgarişlar röyxati.")),
                ),
            ),
        ),
        ChangeEntry(
            id = "v1.1.0-improve",
            title = tr(tr("Versiya 1.1.0: qulaylik va köriniş")),
            date = null,
            items = listOf(
                ChangeItem(
                    Icons.Rounded.Palette,
                    tr(tr("Aksent rang va AMOLED")),
                    tr(tr("Taşqi körinişda ilova rangini tanlang va qoronği rejimda sof qora fonni yoqing.")),
                ),
                ChangeItem(
                    Icons.Rounded.Vibration,
                    tr(tr("Tugaş tebranişi")),
                    tr(tr("Hamma yuklaşlar tugaganda telefon tebranadi. Sozlamalar → Yuklaş bölimida sozlanadi.")),
                ),
                ChangeItem(
                    Icons.Rounded.Speed,
                    tr(tr("Yuklaş tezligi")),
                    tr(tr("Parça oqimlarini 4, 8 yoki 16 qilib tanlang. Bir vaqtda 1–3 ta yuklaş va tezlik çegarasi ham bor.")),
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    tr(tr("Fayl nomi şabloni")),
                    tr(tr("Saqlanadigan fayl nomini özingizga moslang. Yuklangan faylni ulaşiş va öçiriş ham mumkin.")),
                ),
                ChangeItem(
                    Icons.Rounded.TabletAndroid,
                    tr(tr("Katta ekran va gorizontal köriniş")),
                    tr(tr("Planşet, katlanuvçi telefon va yotiq holatda kontent markazga yiğiladi.")),
                ),
                ChangeItem(
                    Icons.Rounded.Palette,
                    tr(tr("Yangilangan Sozlamalar")),
                    tr(tr("Tartibli bölimlar, ikonkali qatorlar, mavzu körinişi va yuklovçi holat kartasi.")),
                ),
                ChangeItem(
                    Icons.Rounded.ContentPaste,
                    tr(tr("Qulayroq boş sahifa")),
                    tr(tr("Yuklaş tugmasi pastda, bitta joylaş tugmasi, yuklaniş paytida skelet va toza sarlavha.")),
                ),
            ),
        ),
        ChangeEntry(
            id = "v1.1.0-tech",
            title = tr(tr("Versiya 1.1.0: tezlik va işonçlilik")),
            date = null,
            items = listOf(
                ChangeItem(
                    Icons.Rounded.Bolt,
                    tr(tr("Tezroq va yengilroq")),
                    tr(tr("Ilova silliqroq işlaydi, örnatiş fayli ança kiçraydi.")),
                ),
                ChangeItem(
                    Icons.Rounded.Shield,
                    tr(tr("Play Protect bilan muammo yöq")),
                    tr(tr("Maxsus imkoniyatlar xizmati olib taşlandi: faqat plitka va doimiy tugma qoldi.")),
                ),
                ChangeItem(
                    Icons.Rounded.Bolt,
                    tr(tr("Barqaror işlaş")),
                    tr(tr("Tarix xavfsiz yoziladi, röyxatlar kamroq qayta çiziladi, suriş foni faqat suriş paytida körinadi.")),
                ),
            ),
        ),
    )

    val LATEST_ID: String = entries.first().id
}

/** Sarlavhadagi "Yangiliklar" tugmasi: yumshoq shisha doira, yangilik bo'lsa kichik nuqta bilan. */
@Composable
fun NewsButton(hasNews: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Box(modifier.size(44.dp)) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .pressScale(source)
                .glass(CircleShape, tint = scheme.primaryContainer, tintAlpha = 0.4f)
                .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.Notifications,
                contentDescription = tr(tr("Xabarlar")),
                tint = scheme.primary,
                modifier = Modifier.size(22.dp),
            )
        }
        if (hasNews) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 1.dp, end = 1.dp)
                    .size(12.dp)
                    .background(scheme.surface, CircleShape)
                    .padding(2.dp)
                    .background(scheme.primary, CircleShape),
            )
        }
    }
}

/** Uzun yozuvni qısqartiradi: birinçi gap, ko'pi bilan ~130 belgi. */
private fun shortText(text: String): String {
    val first = text.substringBefore(". ").trimEnd('.')
    if (first.length <= 130) return first
    return first.take(130).substringBeforeLast(' ') + "…"
}

@Composable
fun WhatsNewSheet(onSeen: () -> Unit, onDismiss: () -> Unit) {
    LaunchedEffect(Unit) { onSeen() }
    val scheme = MaterialTheme.colorScheme
    // To'liq ekranli oyna: pastga surib bo'lmaydi. ✕ yoki orqaga tugmasi yopadi.
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
        androidx.compose.material3.Surface(modifier = Modifier.fillMaxSize(), color = scheme.surface) {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(tr(tr("Yangiliklar")), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    androidx.compose.material3.IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = tr(tr("Yopiş")), tint = scheme.onSurfaceVariant)
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    itemsIndexed(Changelog.entries, key = { _, e -> e.id }, contentType = { _, _ -> "entry" }) { _, entry ->
                        EntryCard(entry, isLatest = entry.id == Changelog.LATEST_ID)
                    }
                }
            }
        }
    }
}

@Composable
private fun EntryCard(entry: ChangeEntry, isLatest: Boolean, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    // Faqat oxirgi versiya ochiq, eskilari yopiq
    var open by remember { mutableStateOf(isLatest) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(scheme.surfaceContainer)
            .animateContentSize(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { open = !open }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.title, style = MaterialTheme.typography.titleMedium)
                    if (isLatest) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tr(tr("Yangi")),
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onPrimaryContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(scheme.primaryContainer)
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    listOfNotNull(entry.date, "${entry.items.size} ta özgariş").joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
            Icon(
                if (open) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (open) tr(tr("Yopiş")) else tr(tr("Oçiş")),
                tint = scheme.onSurfaceVariant,
            )
        }
        if (open) {
            entry.items.forEach { item ->
                var showText by remember { mutableStateOf(false) }
                androidx.compose.material3.HorizontalDivider(
                    modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                    color = scheme.outlineVariant.copy(alpha = 0.5f),
                )
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { showText = !showText }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(item.icon, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(16.dp))
                        Text(item.title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    }
                    if (showText) {
                        Text(
                            shortText(item.text),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 36.dp, top = 4.dp),
                        )
                    }
                }
            }
        }
    }
}
