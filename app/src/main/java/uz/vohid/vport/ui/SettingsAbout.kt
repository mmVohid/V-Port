package uz.vohid.vport.ui

import android.content.Intent
import androidx.compose.ui.res.imageResource
import androidx.core.app.ActivityCompat
import android.os.Build
import android.app.Activity
import android.Manifest
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.border
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material3.Card
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.TopAppBar
import uz.vohid.vport.download.CookieStore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import uz.vohid.vport.data.changedPages
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.vohid.vport.BuildConfig
import uz.vohid.vport.data.Quality
import uz.vohid.vport.data.ThemeMode
import uz.vohid.vport.download.DEFAULT_FOLDER
import uz.vohid.vport.download.describeTree
import uz.vohid.vport.download.formatBytes

/** Xato yuborishda va "Versiya haqida" oynasida ko'rinadigan qurilma ma'lumoti. */
internal fun deviceInfo(engineVersion: String?): String = buildString {
    appendLine("V-Port ${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})")
    appendLine("Android ${android.os.Build.VERSION.RELEASE} (SDK ${android.os.Build.VERSION.SDK_INT})")
    appendLine("Qurilma: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
    appendLine("Arxitektura: ${android.os.Build.SUPPORTED_ABIS.firstOrNull() ?: "?"}")
    append("yt-dlp: ${engineVersion ?: "nomaʼlum"}")
}

internal fun copyErrorLog(context: android.content.Context, engineVersion: String?) {
    val log = uz.vohid.vport.download.ErrorLog.read().ifBlank { "Xatolar yöq" }
    context.getSystemService(android.content.ClipboardManager::class.java)
        .setPrimaryClip(android.content.ClipData.newPlainText("V-Port jurnal", deviceInfo(engineVersion) + "\n\n" + log))
}

@Composable
fun AboutScreen(vm: SettingsViewModel, onOpenLicenses: () -> Unit, onOpenDiagnostics: () -> Unit, onBack: () -> Unit) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val engine by vm.engine.collectAsStateWithLifecycle()
    val downloads by uz.vohid.vport.download.DownloadManager.items.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showNews by remember { mutableStateOf(false) }
    var showVersion by remember { mutableStateOf(false) }
    val install by uz.vohid.vport.update.ApkInstaller.state.collectAsStateWithLifecycle()
    // Yuklab bo'lingach o'rnatish oynasi o'zi ochiladi
    LaunchedEffect(install) {
        val s = install
        if (s is uz.vohid.vport.update.ApkInstaller.State.Ready) {
            uz.vohid.vport.update.ApkInstaller.install(context, s.file)
        }
    }
    if (showNews) {
        WhatsNewSheet(onSeen = vm::markNewsSeen, onDismiss = { showNews = false })
    }
    val hasNews = settings.loaded && settings.changelogSeen != Changelog.LATEST_ID
    val doneItems = remember(downloads) { downloads.filter { it.status == uz.vohid.vport.download.Status.DONE && it.savedUri != null } }
    val musicCount = doneItems.count { it.format == uz.vohid.vport.data.MediaFormat.MP3 }
    val videoCount = doneItems.size - musicCount

    if (showVersion) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showVersion = false },
            title = { Text("Versiya haqida") },
            text = { Text(deviceInfo(engine.version), style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    context.getSystemService(android.content.ClipboardManager::class.java)
                        .setPrimaryClip(android.content.ClipData.newPlainText("V-Port versiya", deviceInfo(engine.version)))
                    android.widget.Toast.makeText(context, "Nusxalandi", android.widget.Toast.LENGTH_SHORT).show()
                    showVersion = false
                }) { Text("Nusxalaş") }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { showVersion = false }) { Text("Yopiş") } },
        )
    }
    SettingsPage(title = "Ilova haqida", onBack = onBack) {
        // Tepa karta: bosilsa versiya tafsiloti ochiladi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                .clickable(role = Role.Button) { showVersion = true }
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            androidx.compose.foundation.Image(
                bitmap = androidx.compose.ui.graphics.ImageBitmap.imageResource(uz.vohid.vport.R.drawable.vohid_logo),
                contentDescription = "Vohid logosi",
                modifier = Modifier.size(96.dp),
                filterQuality = androidx.compose.ui.graphics.FilterQuality.None,
            )
            Text("V-Port", style = MaterialTheme.typography.headlineMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text(
                "Video va musiqa yuklovçi",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "Versiya ${BuildConfig.VERSION_NAME} · tafsilot",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }

        val latest = settings.latestVersion
        if (latest != null && uz.vohid.vport.update.UpdateChecker.isNewer(latest, BuildConfig.VERSION_NAME)) {
            UpdateCard(
                version = latest,
                state = install,
                onStart = { uz.vohid.vport.update.ApkInstaller.start(context) },
                onInstall = { f -> uz.vohid.vport.update.ApkInstaller.install(context, f) },
                onRetry = {
                    uz.vohid.vport.update.ApkInstaller.reset()
                    uz.vohid.vport.update.ApkInstaller.start(context)
                },
                onOpenPage = { openUrl(context, "$REPO_URL/releases/latest") },
            )
        }

        if (doneItems.isNotEmpty()) {
            SectionLabel("Statistika")
            SettingsCard {
                Row(Modifier.fillMaxWidth()) {
                    StatTile(videoCount, "video yuklangan", Modifier.weight(1f))
                    StatTile(musicCount, "musiqa yuklangan", Modifier.weight(1f))
                }
            }
            Caption("Yuklaşlar tarixidagi tugagan fayllar. Tarixdan olib taşlangani hisoblanmaydi.")
        }

        SectionLabel("Yordam")
        SettingsCard {
            ActionRow(
                icon = Icons.Rounded.Build,
                title = "Muammolarni tekşiriş",
                subtitle = "Ruxsatlar, internet, xotira, xato jurnali, qöllanma",
                onClick = onOpenDiagnostics,
            )
        }

        SectionLabel("Yangilanişlar")
        SettingsCard {
            val check by vm.updateCheck.collectAsStateWithLifecycle()
            ActionRow(
                icon = Icons.Rounded.Notifications,
                title = "Yangiliklar",
                subtitle = if (hasNews) "Yangi xabar bor" else "Ilovada nimalar özgardi",
                onClick = { showNews = true },
            )
            RowDivider()
            ActionRow(
                icon = Icons.Rounded.Refresh,
                title = "Yangilanişni tekşiriş",
                subtitle = when {
                    check.checking -> "Tekşirilmoqda…"
                    check.message != null -> check.message
                    else -> "Hozirgi versiya: ${BuildConfig.VERSION_NAME}"
                },
                onClick = vm::checkUpdateNow,
                trailing = if (check.checking) {
                    { CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) }
                } else {
                    null
                },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.Notifications,
                title = "Yangi versiya haqida xabar",
                subtitle = "Reliz çiqqanda boş sahifada bildiriladi",
                checked = settings.updateCheck,
                onChange = vm::setUpdateCheck,
            )
            RowDivider()
            ActionRow(
                icon = Icons.Rounded.History,
                title = "Özgarişlar va versiyalar",
                subtitle = "Har bir versiyada nima yangilangani",
                onClick = { openUrl(context, "$REPO_URL/releases") },
                trailing = { OpenInNewIcon() },
            )
        }

        SectionLabel("Aloqa va qöllab-quvvatlaş")
        SettingsCard {
            ActionRow(
                icon = Icons.Rounded.Campaign,
                title = "Telegram kanal",
                subtitle = "Yangiliklar va yangilanişlar eʼloni",
                onClick = { openExternal(context, "https://t.me/Vohidbrend") },
                trailing = null,
            )
            RowDivider()
            ActionRow(
                icon = Icons.Rounded.Star,
                title = "GitHubʼda yulduzça qöyiş",
                subtitle = "Loyiha köproq odamga körinişiga yordam beradi",
                onClick = { openExternal(context, REPO_URL) },
                trailing = null,
            )
            RowDivider()
            ActionRow(
                icon = Icons.Rounded.Share,
                title = "Ilovani ulaşiş",
                subtitle = "Döstlaringizga havolani yuboring",
                onClick = {
                    val send = android.content.Intent(android.content.Intent.ACTION_SEND)
                        .setType("text/plain")
                        .putExtra(android.content.Intent.EXTRA_TEXT, "V-Port: video va musiqa yuklovçi\n$REPO_URL/releases/latest")
                    runCatching { context.startActivity(android.content.Intent.createChooser(send, "Ulaşiş")) }
                },
                trailing = null,
            )
            if (SPONSORS_URL.isNotBlank()) {
                RowDivider()
                ActionRow(
                    icon = Icons.Rounded.Favorite,
                    title = "Moliyaviy yordam",
                    subtitle = "GitHub Sponsors orqali (ixtiyoriy)",
                    onClick = { openExternal(context, SPONSORS_URL) },
                    trailing = null,
                )
            }
        }
        Caption("Ilova bepul va reklamasiz. Yordam ixtiyoriy: ulaşiş va yulduzça ham katta hissa.")

        SectionLabel("Muallif va litsenziyalar")
        SettingsCard {
            ActionRow(
                icon = Icons.Rounded.Info,
                title = "Vohid",
                subtitle = "Backend va Android dasturçi · GitHub",
                onClick = { openExternal(context, "https://github.com/mmVohid") },
                trailing = { OpenInNewIcon() },
            )
            RowDivider()
            ActionRow(
                icon = Icons.Rounded.Code,
                title = "Oçiq manba litsenziyalari",
                subtitle = "yt-dlp, FFmpeg, Media3 va boşqa kutubxonalar",
                onClick = onOpenLicenses,
            )
        }
    }
}

/** Ishlatilgan ochiq manba loyihalari va ularning litsenziyalari. */
internal data class OssItem(val name: String, val license: String, val url: String)

internal val OSS_ITEMS = listOf(
    OssItem("yt-dlp", "Unlicense", "https://github.com/yt-dlp/yt-dlp"),
    OssItem("youtubedl-android", "GPL-3.0", "https://github.com/JunkFood02/youtubedl-android"),
    OssItem("FFmpeg", "LGPL-2.1 / GPL-2.0", "https://ffmpeg.org"),
    OssItem("Python", "PSF License", "https://www.python.org"),
    OssItem("Media3 (ExoPlayer)", "Apache-2.0", "https://github.com/androidx/media"),
    OssItem("Android Jetpack (Compose, Navigation, DataStore, Biometric)", "Apache-2.0", "https://developer.android.com/jetpack"),
    OssItem("Coil", "Apache-2.0", "https://github.com/coil-kt/coil"),
    OssItem("Kotlin va Coroutines", "Apache-2.0", "https://kotlinlang.org"),
)

@Composable
fun LicensesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    SettingsPage(title = "Litsenziyalar", onBack = onBack) {
        SettingsCard {
            OSS_ITEMS.forEachIndexed { i, item ->
                if (i > 0) RowDivider()
                ActionRow(
                    icon = Icons.Rounded.Code,
                    title = item.name,
                    subtitle = item.license,
                    onClick = { openUrl(context, item.url) },
                    trailing = { OpenInNewIcon() },
                )
            }
        }
        Caption("V-Port şu loyihalar asosida işlaydi. Töliq litsenziya matnlari har bir loyihaning sahifasida.")
    }
}

@Composable
internal fun OpenInNewIcon() {
    Icon(
        Icons.AutoMirrored.Rounded.OpenInNew,
        contentDescription = null,
        modifier = Modifier.size(20.dp),
        tint = MaterialTheme.colorScheme.outline,
    )
}

internal const val REPO_URL = "https://github.com/mmVohid/V-Port"

internal fun openUrl(context: android.content.Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure {
        android.widget.Toast.makeText(context, "Brauzer topilmadi", android.widget.Toast.LENGTH_SHORT).show()
    }
}

// ======================= Umumiy qismlar =======================

internal val GUIDE = listOf(
    "1. Yuklaş" to "Havolani nusxalang va «Joylaş» ni bosing, söng «Videoni yuklaş». " +
        "Yoki boşqa ilovada «Ulaşiş» → «V-Port».",
    "2. Tezkor yuklaş" to "Ulaşişda «Tezkor yuklaş» ni tanlasangiz, ilova oçilmasdan fonda yuklanadi: video bölsa MP4, rasm post bölsa barça rasmlar. «Tezkor musiqa yuklaş» MP3 yuklaydi. «Ilovani oçiş» havolani ilovaga qöyadi.",
    "3. Yuklaşlar" to "Pastdagi yuklaşlar ikonkasi röyxatni oçadi. Bir vaqtda 2 ta video yuklanadi, qolganlari " +
        "navbatda kutadi. Tugaganini çapga surib öçirasiz.",
    "4. Video oçilmasa" to "Instagram kabi saytlar uçun Maxfiylik → Cookies bölimida saytga kiring.",
    "5. Xato çiqsa" to "Yuklovçi bölimida yt-dlpʼni yangilang. Hal bölmasa, xatodagi «Nusxalaş» ni bosib yuboring.",
)

@Composable
fun GuideScreen(onBack: () -> Unit) {
    SettingsPage(title = "Foydalaniş qöllanmasi", onBack = onBack) {
        SectionLabel("Tez boşlaş")
        SettingsCard {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                QuickStep(1, Icons.Rounded.ContentCopy, "Havolani nusxalang")
                QuickStep(2, Icons.Rounded.Link, "«Joylaş» ni bosing")
                QuickStep(3, Icons.Rounded.CloudDownload, "Yuklaşni kuzating")
            }
        }
        SectionLabel("Batafsil")
        GUIDE.forEach { (title, text) ->
            SettingsCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

internal fun openExternal(context: android.content.Context, url: String) {
    val i = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(i) }
        .onFailure { android.widget.Toast.makeText(context, "Oçib bölmadi", android.widget.Toast.LENGTH_SHORT).show() }
}

/** GitHub Sponsors sahifasi tayyor bo'lgach shu yerga havola yoziladi (masalan, https://github.com/sponsors/<login>); bo'sh bo'lsa, tugma ko'rinmaydi. */
internal const val SPONSORS_URL = ""

@Composable
internal fun QuickStep(number: Int, icon: ImageVector, text: String) {
    Column(Modifier.width(96.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier.size(56.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(28.dp))
        }
        Text("$number", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun UpdateCard(
    version: String,
    state: uz.vohid.vport.update.ApkInstaller.State,
    onStart: () -> Unit,
    onInstall: (java.io.File) -> Unit,
    onRetry: () -> Unit,
    onOpenPage: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Yangi versiya mavjud", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(
                    "$version · hozir ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
            }
        }
        when (state) {
            is uz.vohid.vport.update.ApkInstaller.State.Downloading -> {
                LinearProgressIndicator(progress = { state.progress }, modifier = Modifier.fillMaxWidth())
                Text("Yuklanmoqda… ${(state.progress * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            is uz.vohid.vport.update.ApkInstaller.State.Ready -> {
                FilledTonalButton(onClick = { onInstall(state.file) }, modifier = Modifier.fillMaxWidth()) { Text("Örnatiş") }
                Text(
                    "Agar söralsa, «Nomaʼlum manbalardan örnatiş» ruxsatini bering va ortga qaytib, yana «Örnatiş» ni bosing",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
            }
            is uz.vohid.vport.update.ApkInstaller.State.Failed -> {
                Text(state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = onRetry) { Text("Qayta uriniş") }
                    androidx.compose.material3.TextButton(onClick = onOpenPage) { Text("Sahifada oçiş") }
                }
            }
            uz.vohid.vport.update.ApkInstaller.State.Idle -> {
                FilledTonalButton(onClick = onStart, modifier = Modifier.fillMaxWidth()) { Text("Yuklab oliş va örnatiş") }
                androidx.compose.material3.TextButton(onClick = onOpenPage) { Text("Nima yangi (GitHub)") }
            }
        }
    }
}

internal val FAQ_ITEMS = listOf(
    "Nega video yuklanmadi?" to "Avval internetni va havola oçiq ekanini tekşiring. Keyin Sozlamalar › Yuklovçi bölimida yt-dlpʼni yangilang: saytlar tez-tez özgaradi. Instagram kabi yoki yoş çeklovi bor videolar uçun Maxfiylik › Cookies orqali saytga kiring. Hal bölmasa, Sozlamalar › Muammolarni tekşiriş › Xato jurnali orqali yuboring.",
    "Qaysi sifatni tanlaş kerak?" to "«Eng yaxşi» eng yuqori sifatni oladi, lekin fayl katta böladi. Telefon uçun odatda 1080p yetarli. Mobil internetda trafikni tejaş uçun 480p yoki 360p tanlang.",
    "MP3 muqovasi qayerda?" to "Sozlamalar › Musiqa bölimida «Muqova rasmi» yoqilgan bölsa, rasm MP3 fayliga joylanadi. Ilovaning musiqa pleerida u körinadi; baʼzi boşqa pleerlar muqovani körsatmasligi mumkin.",
    "Yuklangan fayllar qayerda?" to "Videolar Download/V-Port papkasida, musiqa Download/V-Port/Musiqa papkasida. Sozlamalar › Yuklaş bölimida papkani özingiz tanlaşingiz mumkin.",
    "Playlistni qayta yuklasam nima böladi?" to "«Yuklanganlarini ötkazib yuboriş» yoqilgan bölsa (odatda yoqiq), faqat yangi videolar yuklanadi. Bu inkognito rejimida işlamaydi.",
    "Videoning faqat bir qismini qanday yuklayman?" to "Havolani tekşirgaç, «Faqat bir qismini yuklaş» ni yoqing va boşlaniş hamda tugaş vaqtini 1:20 körinişida yozing. Kesiş joyi bir neça soniyaga farq qilişi mumkin; aniqroq kesiş Sozlamalar › Video bölimida yoqiladi (sekinroq).",
    "Yuklaş fonda töxtab qoladi" to "Telefon ilovani fonda çeklaşi mumkin. Sozlamalar › Muammolarni tekşiriş bölimida «Batareya çeklovisiz işlaş» ni ruxsat bering va bildirişnomalarni yoqing.",
    "Yuklaşlarimni qanday yaşiraman?" to "Maxfiylik bölimida «Inkognito» tarix saqlamaydi, «Yuklaşlarni qulflaş» esa Yuklaşlar sahifasini barmoq izi yoki ekran qulfi bilan yopadi.",
)

@Composable
fun FaqScreen(onBack: () -> Unit) {
    SettingsPage(title = "Köp söraladigan savollar", onBack = onBack) {
        FAQ_ITEMS.forEach { (q, a) ->
            var open by remember { mutableStateOf(false) }
            SettingsCard {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { open = !open }
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(q, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Icon(
                            if (open) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (open) "Yopiş" else "Oçiş",
                            tint = MaterialTheme.colorScheme.outline,
                        )
                    }
                    if (open) {
                        Text(a, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
