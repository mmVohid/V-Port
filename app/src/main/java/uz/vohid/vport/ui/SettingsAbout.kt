package uz.vohid.vport.ui

import uz.vohid.vport.tr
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
    appendLine(tr(tr("V-Port {0} (build {1})"), BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE))
    appendLine(tr(tr("Android {0} (SDK {1})"), android.os.Build.VERSION.RELEASE, android.os.Build.VERSION.SDK_INT))
    appendLine(tr(tr("Qurilma: {0} {1}"), android.os.Build.MANUFACTURER, android.os.Build.MODEL))
    appendLine(tr(tr("Arxitektura: {0}"), (android.os.Build.SUPPORTED_ABIS.firstOrNull() ?: "?")))
    append(tr(tr("yt-dlp: {0}"), (engineVersion ?: tr(tr("nomaʼlum")))))
}

internal fun copyErrorLog(context: android.content.Context, engineVersion: String?) {
    val log = uz.vohid.vport.download.ErrorLog.read().ifBlank { "Xatolar yöq" }
    context.getSystemService(android.content.ClipboardManager::class.java)
        .setPrimaryClip(android.content.ClipData.newPlainText(tr(tr("V-Port jurnal")), deviceInfo(engineVersion) + "\n\n" + log))
}

@Composable
fun AboutScreen(vm: SettingsViewModel, onOpenLicenses: () -> Unit, onBack: () -> Unit) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val engine by vm.engine.collectAsStateWithLifecycle()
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

    if (showVersion) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showVersion = false },
            title = { Text(tr(tr("Versiya haqida"))) },
            text = { Text(deviceInfo(engine.version), style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    context.getSystemService(android.content.ClipboardManager::class.java)
                        .setPrimaryClip(android.content.ClipData.newPlainText(tr(tr("V-Port versiya")), deviceInfo(engine.version)))
                    android.widget.Toast.makeText(context, tr(tr("Nusxalandi")), android.widget.Toast.LENGTH_SHORT).show()
                    showVersion = false
                }) { Text(tr(tr("Nusxalaş"))) }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { showVersion = false }) { Text(tr(tr("Yopiş"))) } },
        )
    }
    SettingsPage(title = tr(tr("Ilova haqida")), onBack = onBack) {
        // Tepa karta: yozuv bosilsa versiya tafsiloti ochiladi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { showVersion = true }
                    .padding(start = 24.dp, end = 24.dp, bottom = 24.dp, top = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("V-Port", style = MaterialTheme.typography.headlineMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Text(
                    tr(tr("Versiya {0} · tafsilot"), BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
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

        SectionLabel(tr(tr("Yangilanişlar")))
        SettingsCard {
            val check by vm.updateCheck.collectAsStateWithLifecycle()
            ActionRow(
                icon = Icons.Rounded.Notifications,
                title = tr(tr("Yangiliklar")),
                subtitle = if (hasNews) tr(tr("Yangi xabar bor")) else tr(tr("Ilovada nimalar özgardi")),
                onClick = { showNews = true },
            )
            RowDivider()
            ActionRow(
                icon = Icons.Rounded.Refresh,
                title = tr(tr("Yangilanişni tekşiriş")),
                subtitle = when {
                    check.checking -> tr(tr("Tekşirilmoqda…"))
                    check.message != null -> check.message
                    else -> tr(tr("Hozirgi versiya: {0}"), BuildConfig.VERSION_NAME)
                },
                onClick = vm::checkUpdateNow,
                trailing = if (check.checking) {
                    { CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) }
                } else {
                    null
                },
            )
            RowDivider()
            ActionRow(
                icon = Icons.Rounded.History,
                title = tr(tr("Özgarişlar va versiyalar")),
                subtitle = tr(tr("Har bir versiyada nima yangilangani")),
                onClick = { openUrl(context, "$REPO_URL/releases") },
                trailing = { OpenInNewIcon() },
            )
        }

        SectionLabel(tr(tr("Qöllab-quvvatlaş")))
        SettingsCard {
            ActionRow(
                icon = Icons.Rounded.StarBorder,
                title = tr(tr("GitHubda yulduzça bosing")),
                subtitle = tr(tr("Loyiha ochiq: yulduzça bosişingiz ilovani rivojlantiriş uçun ruhlantiradi")),
                onClick = { openUrl(context, REPO_URL) },
                trailing = { OpenInNewIcon() },
            )
        }

        SectionLabel(tr(tr("Litsenziyalar")))
        SettingsCard {
            ActionRow(
                icon = Icons.Rounded.Code,
                title = tr(tr("Oçiq manba litsenziyalari")),
                subtitle = tr(tr("yt-dlp, gallery-dl, FFmpeg, Media3 va boşqa kutubxonalar")),
                onClick = onOpenLicenses,
            )
        }
    }
}

/** Ishlatilgan ochiq manba loyihalari va ularning litsenziyalari. */
internal data class OssItem(val name: String, val license: String, val url: String)

internal val OSS_ITEMS = listOf(
    OssItem("yt-dlp", "Unlicense", "https://github.com/yt-dlp/yt-dlp"),
    OssItem("gallery-dl", "GPL-2.0", "https://github.com/mikf/gallery-dl"),
    OssItem("youtubedl-android", "GPL-3.0", "https://github.com/JunkFood02/youtubedl-android"),
    OssItem("FFmpeg", tr(tr("LGPL-2.1 / GPL-2.0")), "https://ffmpeg.org"),
    OssItem("Python", tr(tr("PSF License")), "https://www.python.org"),
    OssItem(tr(tr("Media3 (ExoPlayer)")), "Apache-2.0", "https://github.com/androidx/media"),
    OssItem(tr(tr("Android Jetpack (Compose, Navigation, DataStore, Biometric)")), "Apache-2.0", "https://developer.android.com/jetpack"),
    OssItem("Coil", "Apache-2.0", "https://github.com/coil-kt/coil"),
    OssItem(tr(tr("Kotlin va Coroutines")), "Apache-2.0", "https://kotlinlang.org"),
)

@Composable
fun LicensesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    SettingsPage(title = tr(tr("Litsenziyalar")), onBack = onBack) {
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
        Caption(tr(tr("V-Port şu loyihalar asosida işlaydi. Töliq litsenziya matnlari har bir loyihaning sahifasida.")))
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
        android.widget.Toast.makeText(context, tr(tr("Brauzer topilmadi")), android.widget.Toast.LENGTH_SHORT).show()
    }
}

// ======================= Umumiy qismlar =======================

internal val GUIDE = listOf(
    tr(tr("1. Yuklaş")) to tr(tr("Havolani nusxalang va «Joylaş» ni bosing, söng «Videoni yuklaş». ")) +
        tr(tr("Yoki boşqa ilovada «Ulaşiş» → «V-Port».")),
    tr(tr("2. Tezkor yuklaş")) to tr(tr("Ulaşişda «Tezkor yuklaş» ni tanlasangiz, ilova oçilmasdan fonda yuklanadi: video bölsa MP4, rasm post bölsa barça rasmlar. «Tezkor musiqa yuklaş» MP3 yuklaydi. «Ilovani oçiş» havolani ilovaga qöyadi.")),
    tr(tr("3. Yuklaşlar")) to tr(tr("Pastdagi yuklaşlar ikonkasi röyxatni oçadi. Bir vaqtda 2 ta video yuklanadi, qolganlari ")) +
        tr(tr("navbatda kutadi. Tugaganini çapga surib öçirasiz.")),
    tr(tr("4. Video oçilmasa")) to tr(tr("Instagram kabi saytlar uçun Maxfiylik → Cookies bölimida saytga kiring.")),
    tr(tr("5. Xato çiqsa")) to tr(tr("Yuklovçi bölimida yt-dlpʼni yangilang. Hal bölmasa, xatodagi «Nusxalaş» ni bosib yuboring.")),
)

@Composable
fun GuideScreen(onBack: () -> Unit) {
    SettingsPage(title = tr(tr("Foydalaniş qöllanmasi")), onBack = onBack) {
        SectionLabel(tr(tr("Tez boşlaş")))
        SettingsCard {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                QuickStep(1, Icons.Rounded.ContentCopy, tr(tr("Havolani nusxalang")))
                QuickStep(2, Icons.Rounded.Link, tr(tr("«Joylaş» ni bosing")))
                QuickStep(3, Icons.Rounded.CloudDownload, tr(tr("Yuklaşni kuzating")))
            }
        }
        SectionLabel(tr(tr("Batafsil")))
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
        .onFailure { android.widget.Toast.makeText(context, tr(tr("Oçib bölmadi")), android.widget.Toast.LENGTH_SHORT).show() }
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
                Text(tr(tr("Yangi versiya mavjud")), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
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
                Text(tr(tr("Yuklanmoqda… {0}%"), ((state.progress * 100).toInt())), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            is uz.vohid.vport.update.ApkInstaller.State.Ready -> {
                FilledTonalButton(onClick = { onInstall(state.file) }, modifier = Modifier.fillMaxWidth()) { Text(tr(tr("Örnatiş"))) }
                Text(
                    tr(tr("Agar söralsa, «Nomaʼlum manbalardan örnatiş» ruxsatini bering va ortga qaytib, yana «Örnatiş» ni bosing")),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
            }
            is uz.vohid.vport.update.ApkInstaller.State.Failed -> {
                Text(state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = onRetry) { Text(tr(tr("Qayta uriniş"))) }
                    androidx.compose.material3.TextButton(onClick = onOpenPage) { Text(tr(tr("Sahifada oçiş"))) }
                }
            }
            uz.vohid.vport.update.ApkInstaller.State.Idle -> {
                FilledTonalButton(onClick = onStart, modifier = Modifier.fillMaxWidth()) { Text(tr(tr("Yuklab oliş va örnatiş"))) }
                androidx.compose.material3.TextButton(onClick = onOpenPage) { Text(tr(tr("Nima yangi (GitHub)"))) }
            }
        }
    }
}

internal val FAQ_ITEMS = listOf(
    tr(tr("Nega video yuklanmadi?")) to tr(tr("Avval internetni va havola oçiq ekanini tekşiring. Keyin Sozlamalar › Yuklovçi bölimida yt-dlpʼni yangilang: saytlar tez-tez özgaradi. Instagram kabi yoki yoş çeklovi bor videolar uçun Maxfiylik › Cookies orqali saytga kiring. Hal bölmasa, Sozlamalar › Muammolarni tekşiriş › Xato jurnali orqali yuboring.")),
    tr(tr("Qaysi sifatni tanlaş kerak?")) to tr(tr("«Eng yaxşi» eng yuqori sifatni oladi, lekin fayl katta böladi. Telefon uçun odatda 1080p yetarli. Mobil internetda trafikni tejaş uçun 480p yoki 360p tanlang.")),
    tr(tr("MP3 muqovasi qayerda?")) to tr(tr("Sozlamalar › Musiqa bölimida «Muqova rasmi» yoqilgan bölsa, rasm MP3 fayliga joylanadi. Ilovaning musiqa pleerida u körinadi; baʼzi boşqa pleerlar muqovani körsatmasligi mumkin.")),
    tr(tr("Yuklangan fayllar qayerda?")) to tr(tr("Videolar Download/V-Port papkasida, musiqa Download/V-Port/Musiqa papkasida. Sozlamalar › Yuklaş bölimida papkani özingiz tanlaşingiz mumkin.")),
    tr(tr("Playlistni qayta yuklasam nima böladi?")) to tr(tr("«Yuklanganlarini ötkazib yuboriş» yoqilgan bölsa (odatda yoqiq), faqat yangi videolar yuklanadi. Bu inkognito rejimida işlamaydi.")),
    tr(tr("Videoning faqat bir qismini qanday yuklayman?")) to tr(tr("Havolani tekşirgaç, «Faqat bir qismini yuklaş» ni yoqing va boşlaniş hamda tugaş vaqtini 1:20 körinişida yozing. Kesiş joyi bir neça soniyaga farq qilişi mumkin; aniqroq kesiş Sozlamalar › Video bölimida yoqiladi (sekinroq).")),
    tr(tr("Yuklaş fonda töxtab qoladi")) to tr(tr("Telefon ilovani fonda çeklaşi mumkin. Sozlamalar › Muammolarni tekşiriş bölimida «Batareya çeklovisiz işlaş» ni ruxsat bering va bildirişnomalarni yoqing.")),
    tr(tr("Yuklaşlarimni qanday yaşiraman?")) to tr(tr("Maxfiylik bölimida «Inkognito» tarix saqlamaydi, «Yuklaşlarni qulflaş» esa Yuklaşlar sahifasini barmoq izi yoki ekran qulfi bilan yopadi.")),
)

@Composable
fun FaqScreen(onBack: () -> Unit) {
    SettingsPage(title = tr(tr("Köp söraladigan savollar")), onBack = onBack) {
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
                            contentDescription = if (open) tr(tr("Yopiş")) else tr(tr("Oçiş")),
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
