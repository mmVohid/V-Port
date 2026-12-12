package uz.vohid.vport.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
            id = "v1.3.0",
            title = "Versiya 1.3.0",
            date = "8-dekabr 2026",
            items = listOf(
                ChangeItem(
                    Icons.Rounded.Tune,
                    "Sozlamalar tartibga solindi",
                    "Hamma sozlamalar bitta röyxatda va mavzular böyiça guruhlangan: Yuklaş, Ilova, Xavfsizlik, Qöşimça va Yordam. Video, Musiqa va boşqa sahifalar endi bir bosişda oçiladi",
                ),
                ChangeItem(
                    Icons.Rounded.Notifications,
                    "Bildirişnomalar topiş oson",
                    "«Qulaylik va xotira» sahifasi «Bildirişnomalar va xotira» deb qayta nomlandi, qidiruvdagi yöllar ham yangilandi",
                ),
            ),
        ),
        ChangeEntry(
            id = "v1.2.0",
            title = "Versiya 1.2.0",
            date = "29-noyabr 2026",
            items = listOf(
                ChangeItem(
                    Icons.Rounded.Tune,
                    "Sozlamalar sodda va tuşunarli",
                    "Uzun sahifalarda ikkinçi darajali bölimlar yiğiladi, nomlar oddiylaştirildi. Sarlavhadagi «?» tugmasi har bir bölim nima uçunligini körsatadi. Pastda «Hamma sozlamalarni standartga qaytariş» tugmasi bor",
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    "Qöllanma va Yangiliklar oynalari",
                    "Töliq ekranda oçiladi va pastga tortilganda siljimaydi: ✕ yoki orqaga tugmasi bilan yopiladi",
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    "Xato xabarlari aniqroq",
                    "Xatoning sababi va qayerda yuz bergani körsatiladi, şuning uçun muammoni tezroq topiş mumkin. Instagram va boşqa saytlardagi yuklaş xatosi tuzatildi",
                ),
                ChangeItem(
                    Icons.Rounded.Speed,
                    "Bildirişnomalar sozlamalari",
                    "Jim soatlar, tugaş va xato tovuşini tanlaş, hamma tugaganda bitta xabar, xabarda Pauza/Bekor qiliş/Davom etiş va Oçiş/Ulaşiş tugmalari",
                ),
                ChangeItem(
                    Icons.Rounded.Speed,
                    "Öz fayl nomi şabloni",
                    "Yuklaş sozlamalarida {uploader} - {title} kabi şablon yozing: oldindan köriş va tez qöşiş tugmalari bor",
                ),
                ChangeItem(
                    Icons.Rounded.Speed,
                    "yt-dlp kanallari va qaytiş",
                    "Barqaror, Nightly yoki Master kanalini tanlang. Yangi versiya buzsa, oldingi versiyaga qaytiş mumkin",
                ),
                ChangeItem(
                    Icons.Rounded.Speed,
                    "cookies.txt import",
                    "Kiriş talab qiladigan saytlar uçun brauzerdan saqlangan cookies.txt faylini qöşing",
                ),
                ChangeItem(
                    Icons.Rounded.Speed,
                    "Ilova tezroq oçiladi",
                    "Oğir yuklovçi dvigatel birinçi ekran çizilgaç işga tuşadi, şuning uçun oçiliş yengilroq",
                ),
                ChangeItem(
                    Icons.Rounded.SystemUpdate,
                    "Ilova içida yangilaş",
                    "Yangi versiya çiqsa, «Ilova haqida» da karta paydo böladi: bitta bosişda yuklab, imzosini tekşirib, örnatişni boşlaydi. Şuningdek: köp söraladigan savollar va vizual «Tez boşlaş»",
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    "Yangilangan «Ilova haqida»",
                    "Çiroyli tepa karta (bosilsa versiya va qurilma maʼlumoti), yuklangan fayllar statistikasi, Telegram kanal, muallif va oçiq manba litsenziyalari. Yordam va aloqa «Muammolarni tekşiriş» ga, maxfiylik izohi «Maxfiylik» ga köçdi",
                ),
                ChangeItem(
                    Icons.Rounded.Shield,
                    "Yuklaşlarni qulflaş",
                    "Maxfiylik bölimida yoqing: Video va Musiqa yuklaşlari sahifasi barmoq izi yoki ekran qulfi bilan oçiladi",
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    "Yuklaşni pauza qiliş",
                    "Yuklanayotgan faylni «Pauza» bilan töxtating va keyin «Davom ettiriş» bosing: yarim fayl saqlanadi, noldan boşlanmaydi",
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    "Ilğor sozlamalar va yordam",
                    "Yuklovçida qöşimça yt-dlp argumentlari va jonli log. «Muammolarni tekşiriş» ruxsatlar, internet, joy va dvigatelni tekşiradi. Xato jurnalini Telegramda yuboriş mumkin. Standartdan farq qilgan sozlamalar nuqta bilan belgilanadi",
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    "Sozlamalarda yangiliklar",
                    "Qidiruvdan kerakli bölimga ötiladi va u ajratib körsatiladi. Har sahifada «Standartga qaytariş» tugmasi, aniq kesiş, xato xabarlari, band joy va Pleer sahifasi bor",
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    "Musiqa pleeri",
                    "Alohida pleer: muqova, navbat, aralaştiriş, takrorlaş, tezlik va uyqu taymeri. Ilovadan çiqsangiz ham, ekran öçsa ham çalinadi; pastdagi mini-pleer va bildirişnomadan boşqariladi",
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    "Videoning bir qismini yuklaş",
                    "Havolani tekşirgaç, boşlaniş va tugaş vaqtini yozing: faqat kerakli lavha tez yuklanadi (kesiş joyi bir neça soniyaga farq qilişi mumkin)",
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    "Yuklaşlarda qidiruv va tanlaş",
                    "Nom yoki muallif böyiça qidiring, tartiblang. Faylni uzoq bosib bir neçtasini tanlang va birdan ulaşing yoki öçiring",
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    "Sozlamalar tartibli va qidiruvli",
                    "Yuklaş bölimi mavzular böyiça bölindi, tepada qidiruv paydo böldi. Musiqa uçun alohida sahifa: MP3 sifati, muqova rasmi va alohida papka.",
                ),
                ChangeItem(
                    Icons.Rounded.MusicNote,
                    "MP3: faqat ovoz",
                    "Ulaşiş menyusidagi «Tezkor musiqa yuklaş» orqali faqat ovozni MP3 qilib yuklang. Musiqalar alohida sahifada körinadi.",
                ),
                ChangeItem(
                    Icons.Rounded.MusicNote,
                    "Video va musiqa alohida",
                    "Pastdagi panelda musiqa va video yuklaşlari uçun alohida tugma bor. Sozlamalar yuqoriga, yangiliklar yoniga köçdi.",
                ),
                ChangeItem(
                    Icons.Rounded.Link,
                    "Yangi ulaşiş variantlari",
                    "Ulaşiş menyusida «Tezkor video yuklaş», «Tezkor musiqa yuklaş» va «Ilovani oçiş» çiqadi.",
                ),
            ),
        ),
        ChangeEntry(
            id = "v1.1.0",
            title = "Versiya 1.1.0: yangi imkoniyatlar",
            date = "28-noyabr 2026",
            items = listOf(
                ChangeItem(
                    Icons.Rounded.PlayCircle,
                    "Ilova içida pleer",
                    "Yuklangan videoni galereyaga ötmay, Yuklaşlar sahifasidagi «Köriş» tugmasi bilan köring.",
                ),
                ChangeItem(
                    Icons.Rounded.PlayCircle,
                    "Boyitilgan pleer",
                    "Ikki marta bosib 10 soniya oldinga yoki orqaga suring, tezlikni 0,5× dan 2× gaça tanlang. Ekran ustida ijro (PiP) va gorizontal töliq ekran ham bor.",
                ),
                ChangeItem(
                    Icons.Rounded.PlaylistAddCheck,
                    "Playlistdan tanlab yuklaş",
                    "Playlistdagi kerakli videolarni belgilab, faqat şularni yuklang.",
                ),
                ChangeItem(
                    Icons.Rounded.Link,
                    "Playlist: faqat yangilari",
                    "Playlistni qayta qöysangiz, avval yuklangan videolar ötkazib yuboriladi. Sozlamalar → Yuklaş bölimida boşqariladi.",
                ),
                ChangeItem(
                    Icons.Rounded.ContentPaste,
                    "Köp havolani birdan joylaş",
                    "Bir neçta havola qöyilsa, röyxat çiqadi. Rejimni Sozlamalar → Yuklaş bölimidan tanlang.",
                ),
                ChangeItem(
                    Icons.Rounded.SwapVert,
                    "Navbatni boşqariş",
                    "Kutayotgan yuklaşlarni sudrab tartiblang yoki «Birinçi» tugmasi bilan oldinga olib çiqing.",
                ),
                ChangeItem(
                    Icons.Rounded.ErrorOutline,
                    "Xatolar tuşunarli",
                    "Xato sababi oddiy tilda yoziladi, yonida esa kerakli joyga olib boradigan tugma çiqadi.",
                ),
                ChangeItem(
                    Icons.Rounded.Link,
                    "Toza havolalar",
                    "Havoladagi kuzatuv qismlari olib taşlanadi, bir xil video qayta yuklanmaydi.",
                ),
                ChangeItem(
                    Icons.Rounded.SystemUpdate,
                    "Yangi versiya haqida xabar",
                    "Yangi reliz çiqsa, boş sahifada bildiriladi.",
                ),
                ChangeItem(
                    Icons.Rounded.Notifications,
                    "Yangiliklar oynasi",
                    "Sarlavhadagi qönğiroqça va Ilova haqida bölimida özgarişlar röyxati.",
                ),
            ),
        ),
        ChangeEntry(
            id = "v1.1.0-improve",
            title = "Versiya 1.1.0: qulaylik va köriniş",
            date = null,
            items = listOf(
                ChangeItem(
                    Icons.Rounded.Palette,
                    "Aksent rang va AMOLED",
                    "Taşqi körinişda ilova rangini tanlang va qoronği rejimda sof qora fonni yoqing.",
                ),
                ChangeItem(
                    Icons.Rounded.Vibration,
                    "Tugaş tebranişi",
                    "Hamma yuklaşlar tugaganda telefon tebranadi. Sozlamalar → Yuklaş bölimida sozlanadi.",
                ),
                ChangeItem(
                    Icons.Rounded.Speed,
                    "Yuklaş tezligi",
                    "Parça oqimlarini 4, 8 yoki 16 qilib tanlang. Bir vaqtda 1–3 ta yuklaş va tezlik çegarasi ham bor.",
                ),
                ChangeItem(
                    Icons.Rounded.Tune,
                    "Fayl nomi şabloni",
                    "Saqlanadigan fayl nomini özingizga moslang. Yuklangan faylni ulaşiş va öçiriş ham mumkin.",
                ),
                ChangeItem(
                    Icons.Rounded.TabletAndroid,
                    "Katta ekran va gorizontal köriniş",
                    "Planşet, katlanuvçi telefon va yotiq holatda kontent markazga yiğiladi.",
                ),
                ChangeItem(
                    Icons.Rounded.Palette,
                    "Yangilangan Sozlamalar",
                    "Tartibli bölimlar, ikonkali qatorlar, mavzu körinişi va yuklovçi holat kartasi.",
                ),
                ChangeItem(
                    Icons.Rounded.ContentPaste,
                    "Qulayroq boş sahifa",
                    "Yuklaş tugmasi pastda, bitta joylaş tugmasi, yuklaniş paytida skelet va toza sarlavha.",
                ),
            ),
        ),
        ChangeEntry(
            id = "v1.1.0-tech",
            title = "Versiya 1.1.0: tezlik va işonçlilik",
            date = null,
            items = listOf(
                ChangeItem(
                    Icons.Rounded.Bolt,
                    "Tezroq va yengilroq",
                    "Ilova silliqroq işlaydi, örnatiş fayli ança kiçraydi.",
                ),
                ChangeItem(
                    Icons.Rounded.Shield,
                    "Play Protect bilan muammo yöq",
                    "Maxsus imkoniyatlar xizmati olib taşlandi: faqat plitka va doimiy tugma qoldi.",
                ),
                ChangeItem(
                    Icons.Rounded.Bolt,
                    "Barqaror işlaş",
                    "Tarix xavfsiz yoziladi, röyxatlar kamroq qayta çiziladi, suriş foni faqat suriş paytida körinadi.",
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
                contentDescription = "Xabarlar",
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

/** Elementlar birin-ketin yumshoq paydo bo'ladi (faqat bir marta, yengil). */
@Composable
private fun Modifier.softReveal(index: Int): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(durationMillis = 420, delayMillis = 60 + index * 70)) }
    return this.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 24.dp.toPx()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsNewSheet(onSeen: () -> Unit, onDismiss: () -> Unit) {
    LaunchedEffect(Unit) { onSeen() }
    val scheme = MaterialTheme.colorScheme
    // To'liq ekranli oyna: pastga surib bo'lmaydi. ✕, «Tushunarli» yoki orqaga tugmasi yopadi.
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
      androidx.compose.material3.Surface(modifier = Modifier.fillMaxSize(), color = scheme.surface) {
        Column(Modifier.fillMaxSize()) {
            // Yumshoq rangli sarlavha
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(scheme.primaryContainer.copy(alpha = 0.45f), Color.Transparent)))
                    // Oyna to'liq ochilganda holat paneli (soat, batareya) ustiga chiqib ketmasligi uchun
                    .statusBarsPadding()
                    .padding(start = 24.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(52.dp).clip(RoundedCornerShape(18.dp)).background(scheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Notifications, contentDescription = null, tint = scheme.onPrimaryContainer, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Yangiliklar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "Ilovada nimalar özgardi",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(scheme.onSurface.copy(alpha = 0.07f))
                            .clickable(role = Role.Button, onClick = onDismiss),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Yopiş",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                itemsIndexed(Changelog.entries, key = { _, e -> e.id }, contentType = { _, _ -> "entry" }) { index, entry ->
                    EntryCard(entry, isLatest = entry.id == Changelog.LATEST_ID, modifier = Modifier.softReveal(index))
                }
            }

            FilledTonalButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .height(52.dp),
            ) {
                Text("Tuşunarli", style = MaterialTheme.typography.titleMedium)
            }
        }
      }
    }
}

@Composable
private fun EntryCard(entry: ChangeEntry, isLatest: Boolean, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(24.dp), tintAlpha = 0.6f)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(entry.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                entry.date?.let {
                    Text(it, style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                }
            }
            if (isLatest) {
                Spacer(Modifier.width(10.dp))
                Text(
                    "Yangi",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onPrimaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(scheme.primaryContainer)
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }
        // Uzun yozuvlarda dastlab bir nechta band ko'rinadi, qolganini "Hammasini ko'rish" ochadi
        var expanded by remember { mutableStateOf(false) }
        val limit = 5
        val shown = if (expanded || entry.items.size <= limit + 1) entry.items else entry.items.take(limit)
        shown.forEach { item ->
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(scheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(item.icon, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.title, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(2.dp))
                    Text(item.text, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                }
            }
        }
        if (entry.items.size > limit + 1) {
            androidx.compose.material3.TextButton(onClick = { expanded = !expanded }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(if (expanded) "Kamroq körsatiş" else "Hammasini köriş (${entry.items.size})")
            }
        }
    }
}
