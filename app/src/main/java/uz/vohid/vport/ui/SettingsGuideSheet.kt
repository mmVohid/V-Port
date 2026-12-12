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
        Icons.Rounded.Notifications, "Bildirişnomalar",
        "Yuklaş tugaganda yoki xato bölganda qanday xabar kelişi.",
        listOf("Tugaş va xatolik xabarlari", "«Buferdan yuklaş» tugmasi", "Tovuş, tebraniş va jim soatlar", "Xabar körinişi"),
        SettingsRoutes.DL_COMFORT,
    ),
    GuideSection(
        Icons.Rounded.Palette, "Taşqi köriniş",
        "Ilova qanday körinişi.",
        listOf("Yoruğ yoki qoronği tema", "Asosiy rang", "AMOLED: töq qora fon"),
        SettingsRoutes.APPEARANCE,
    ),
    GuideSection(
        Icons.Rounded.Download, "Yuklaş va xotira",
        "Videolar, musiqa va rasmlar qanday, qayerga va qanday tezlikda yuklanişi, hamda band joy.",
        listOf(
            "Video va musiqa sifati, saqlaş papkasi",
            "Tarmoq: faqat Wi‑Fi yoki mobil, tezlik çegarasi",
            "Köp havola, playlist va fayl nomi",
            "Xotira: band joy, keşni tozalaş, batareya",
        ),
        SettingsRoutes.DOWNLOAD,
    ),
    GuideSection(
        Icons.Rounded.Shield, "Maxfiylik va qulf",
        "Yuklaşlaringizni yaşiriş va (ixtiyoriy) akkauntlar bilan işlaş.",
        listOf(
            "Inkognito: tarix saqlanmaydi",
            "Yuklaşlarni barmoq izi yoki ekran qulfi bilan yopiş",
            "Cookies: faqat yopiq postlar uçun, ixtiyoriy",
        ),
        SettingsRoutes.PRIVACY,
    ),
    GuideSection(
        Icons.Rounded.Memory, "Ilğor",
        "Videolarni aslida yuklab beradigan dvigatel (yt-dlp). Video yuklanmasa, avval şu yerda yangilang.",
        listOf("Versiya va yangilaş", "Yuklaş tezligi (tezlaştiriş)", "Yangilaniş kanali, oldingi versiyaga qaytiş va qöşimça buyruqlar"),
        SettingsRoutes.ENGINE,
    ),
    GuideSection(
        Icons.Rounded.Info, "Yordam va haqida",
        "Biror narsa işlamasa, birinçi şu yerga kiring. Versiya va yangilanişlar ham şu yerda.",
        listOf("Muammolarni tekşiriş: ruxsatlar, internet, xotira", "Xato jurnali, qöllanma va savollar", "Yangi versiya, statistika va litsenziyalar"),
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
                        Icon(Icons.Rounded.Close, contentDescription = "Yopiş")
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
                        "Har bir bölim nima uçun ekanini bilib oling. «Oçiş» ni bossangiz, şu bölimga ötasiz. Xohlagan narsani yuqoridagi qidiruvdan ham topasiz.",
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
                        TextButton(onClick = { onOpen(s.route) }) { Text("Oçiş") }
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
                "Maslahat: hamma narsa çalkaşib ketsa, asosiy sahifa pastidagi «Hamma sozlamalarni standartga qaytariş» tugmasi bilan boşlanğiç holatga qaytasiz.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
        }
    }
}
