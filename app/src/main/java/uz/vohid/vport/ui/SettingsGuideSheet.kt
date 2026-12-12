package uz.vohid.vport.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Surface
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** Sozlamalar bo'limi haqida qisqa tushuntirish: nima uchun va ichida nima bor. */
internal data class GuideSection(
    val icon: ImageVector,
    val title: String,
    val purpose: String,
    val inside: List<String>,
    val route: String,
)

internal val SETTINGS_GUIDE = listOf(
    GuideSection(
        Icons.Rounded.Download, "Yuklash",
        "Videolar, musiqa va rasmlar qanday, qayerga va qanday tezlikda yuklanishi.",
        listOf(
            "Video va musiqa sifati, saqlash papkasi",
            "Tarmoq: faqat Wi‑Fi yoki mobil, tezlik chegarasi",
            "Ko'p havola, playlist va fayl nomi",
        ),
        SettingsRoutes.DOWNLOAD,
    ),
    GuideSection(
        Icons.Rounded.Palette, "Tashqi ko'rinish",
        "Ilova qanday ko'rinishi.",
        listOf("Yorug' yoki qorong'i tema", "Asosiy rang", "AMOLED: to'q qora fon"),
        SettingsRoutes.APPEARANCE,
    ),
    GuideSection(
        Icons.Rounded.Notifications, "Bildirishnomalar va xotira",
        "Yuklash tugaganda yoki xato bo'lganda xabar, batareya va band joy.",
        listOf("Tugash va xatolik xabarlari", "Batareya cheklovisiz ishlash", "Keshni tozalash va band joy", "Qo'shimcha: tovush, jim soatlar, xabar ko'rinishi"),
        SettingsRoutes.DL_COMFORT,
    ),
    GuideSection(
        Icons.Rounded.Shield, "Maxfiylik va qulf",
        "Yuklashlaringizni yashirish va (ixtiyoriy) akkauntlar bilan ishlash.",
        listOf(
            "Inkognito: tarix saqlanmaydi",
            "Yuklashlarni barmoq izi yoki ekran qulfi bilan yopish",
            "Cookies: faqat yopiq postlar uchun, ixtiyoriy",
        ),
        SettingsRoutes.PRIVACY,
    ),
    GuideSection(
        Icons.Rounded.Memory, "Ilg'or",
        "Videolarni aslida yuklab beradigan dvigatel (yt-dlp). Video yuklanmasa, avval shu yerda yangilang.",
        listOf("Versiya va yangilash", "Yuklash tezligi (tezlashtirish)", "Yangilanish kanali, oldingi versiyaga qaytish va qo'shimcha buyruqlar"),
        SettingsRoutes.ENGINE,
    ),
    GuideSection(
        Icons.Rounded.Info, "Yordam va haqida",
        "Biror narsa ishlamasa, birinchi shu yerga kiring. Versiya va yangilanishlar ham shu yerda.",
        listOf("Muammolarni tekshirish: ruxsatlar, internet, xotira", "Xato jurnali, qo'llanma va savollar", "Yangi versiya, statistika va litsenziyalar"),
        SettingsRoutes.ABOUT,
    ),
)

@Composable
internal fun SettingsGuideSheet(onDismiss: () -> Unit, onOpen: (String) -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars)) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Sozlamalar qanday tuzilgan", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Yopish")
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        "Har bir bo'lim nima uchun ekanini bilib oling. «Ochish» ni bossangiz, shu bo'limga o'tasiz. Xohlagan narsani yuqoridagi qidiruvdan ham topasiz.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
            SETTINGS_GUIDE.forEach { s ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(s.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(s.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        TextButton(onClick = { onOpen(s.route) }) { Text("Ochish") }
                    }
                    Text(s.purpose, style = MaterialTheme.typography.bodyMedium)
                    s.inside.forEach { line ->
                        Row {
                            Text("•", color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            Text(
                "Maslahat: hamma narsa chalkashib ketsa, asosiy sahifa pastidagi «Hamma sozlamalarni standartga qaytarish» tugmasi bilan boshlang'ich holatga qaytasiz.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
        }
    }
}
