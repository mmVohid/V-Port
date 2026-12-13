package uz.vohid.vport.ui

import uz.vohid.vport.tr
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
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
        Icons.Rounded.Notifications, tr(tr("Bildirişnomalar")),
        tr(tr("Yuklaş tugaganda yoki xato bölganda qanday xabar kelişi.")),
        listOf(tr(tr("Tugaş va xato xabarlari")), tr(tr("Jim soatlar")), tr(tr("Tebraniş"))),
        SettingsRoutes.DL_COMFORT,
    ),
    GuideSection(
        Icons.Rounded.Palette, tr(tr("Taşqi köriniş")),
        tr(tr("Ilova qanday körinişi.")),
        listOf(tr(tr("Dizayn uslubi")), tr(tr("Tema")), tr(tr("Asosiy rang")), "AMOLED"),
        SettingsRoutes.APPEARANCE,
    ),
    GuideSection(
        Icons.Rounded.Download, tr(tr("Yuklaş va xotira")),
        tr(tr("Videolar, musiqa va rasmlar qanday, qayerga va qanday tezlikda yuklanişi, hamda band joy.")),
        listOf(tr(tr("Video va musiqa")), tr(tr("Tarmoq va tezlik")), tr(tr("Havolalar")), tr(tr("Fayllar va xotira"))),
        SettingsRoutes.DOWNLOAD,
    ),
    GuideSection(
        Icons.Rounded.Shield, tr(tr("Maxfiylik va qulf")),
        tr(tr("Yuklaşlaringizni yaşiriş va qulflaş.")),
        listOf(tr(tr("Inkognito")), tr(tr("Qulf")), tr(tr("Tarix"))),
        SettingsRoutes.PRIVACY,
    ),
    GuideSection(
        Icons.Rounded.Memory, tr(tr("Yuklovçi va yangilaniş")),
        tr(tr("Yuklab beradigan dvigatellar: yt-dlp (video, musiqa) va gallery-dl (rasm). Biror narsa yuklanmasa, avval şu yerda yangilang.")),
        listOf(tr(tr("Video va rasm yuklovçisini yangilaş")), tr(tr("Muammolarni tekşiriş"))),
        SettingsRoutes.ENGINE,
    ),
    GuideSection(
        Icons.Rounded.Info, tr(tr("Ilova haqida")),
        tr(tr("Ilova versiyasi, yangiliklar va yangilanişlar.")),
        listOf(tr(tr("Yangilanişlar")), tr(tr("Özgarişlar tarixi")), tr(tr("Litsenziyalar"))),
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
                    Text(tr(tr("Sozlamalar qanday tuzilgan")), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = tr(tr("Yopiş")))
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        tr(tr("Bölimni bossangiz, şu yerga ötasiz. Qidiruv ham bor.")),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer),
                    ) {
                        SETTINGS_GUIDE.forEachIndexed { i, sec ->
                            if (i > 0) {
                                androidx.compose.material3.HorizontalDivider(
                                    modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                )
                            }
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable(role = androidx.compose.ui.semantics.Role.Button) { onOpen(sec.route) }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(sec.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(22.dp))
                                }
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(sec.title, style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        sec.inside.joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                    )
                                }
                                Icon(
                                    Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Text(
                        tr(tr("Çalkaşib ketsa, asosiy sahifa pastidagi «Hamma sozlamalarni standartga qaytariş» yordam beradi.")),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
            }
        }
    }
}
