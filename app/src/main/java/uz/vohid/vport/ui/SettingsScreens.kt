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
import androidx.compose.material.icons.rounded.Storage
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
import androidx.compose.material.icons.rounded.PlayCircle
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.graphicsLayer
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

/** Sozlamalar sahifalarining yo'llari (navigatsiya manzillari). */
object SettingsRoutes {
    const val MAIN = "settings"
    const val APPEARANCE = "settings/appearance"
    const val ENGINE = "settings/engine"
    const val DOWNLOAD = "settings/download"
    const val DL_VIDEO = "settings/download/video"
    const val DL_NETWORK = "settings/download/network"
    const val DL_LINKS = "settings/download/links"
    const val DL_COMFORT = "settings/download/comfort"
    const val DL_STORAGE = "settings/download/storage"
    const val ABOUT = "settings/about"
    const val ENGINE_LOG = "settings/enginelog"
    const val LICENSES = "settings/licenses"
    const val FAQ = "settings/faq"
    const val DIAG = "settings/diagnostics"
    const val PRIVACY = "settings/privacy"
    const val GUIDE = "settings/guide"
}

// ======================= Asosiy ro'yxat =======================

@Composable
fun SettingsMainScreen(vm: SettingsViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val engine by vm.engine.collectAsStateWithLifecycle()
    val banner by EngineWatch.banner.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var batteryOk by remember { mutableStateOf(isBatteryUnrestricted(context)) }
    LifecycleResumeEffect(Unit) {
        batteryOk = isBatteryUnrestricted(context)
        EngineWatch.check()
        onPauseOrDispose { }
    }

    var query by remember { mutableStateOf("") }
    var showGuide by remember { mutableStateOf(false) }
    if (showGuide) {
        SettingsGuideSheet(
            onDismiss = { showGuide = false },
            onOpen = { route ->
                showGuide = false
                onNavigate(route)
            },
        )
    }
    SettingsPage(
        title = tr("Sozlamalar"),
        onBack = onBack,
        extraActions = {
            // Birinchi kirganda e'tiborni tortadi: nuqta; bir marta ochilgach yo'qoladi
            val unseen = settings.loaded && !settings.settingsGuideSeen
            IconButton(onClick = {
                showGuide = true
                vm.markSettingsGuideSeen()
            }) {
                androidx.compose.material3.BadgedBox(badge = { if (unseen) androidx.compose.material3.Badge() }) {
                    Icon(
                        Icons.Rounded.Help,
                        contentDescription = tr("Sozlamalar nima uçun? Tuşuntiriş"),
                    )
                }
            }
        },
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isGlass()) Modifier.glass(RoundedCornerShape(20.dp)) else Modifier),
            placeholder = { Text(tr("Sozlamalardan qidiriş")) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, contentDescription = tr("Tozalaş")) }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                unfocusedBorderColor = if (isGlass()) Color.Transparent else MaterialTheme.colorScheme.outline,
            ),
        )
        val results = remember(query) { SettingsIndex.search(query) }
        if (query.isNotBlank()) {
            if (results.isEmpty()) {
                Text(
                    text = tr("Heç narsa topilmadi"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            } else {
                CategoryGroup {
                    results.forEachIndexed { i, e ->
                        if (i > 0) CategoryDivider()
                        CategoryRow(
                            icon = searchIcon(e.route),
                            title = e.title,
                            subtitle = e.path,
                            onClick = {
                                SettingsFocus.section = e.section.takeIf { it.isNotBlank() }
                                onNavigate(e.route)
                            },
                        )
                    }
                }
            }
        } else {
        if (!batteryOk) {
            BatteryCard(onAllow = { requestBatteryUnrestricted(context) })
        }
        if (banner.phase != BannerPhase.HIDDEN) {
            EngineBanner(state = banner, onUpdate = EngineWatch::update, onDismiss = EngineWatch::dismiss)
        }
        val networkShort = when (settings.networkMode) {
            uz.vohid.vport.data.NetworkMode.ANY -> tr("Hammasi")
            uz.vohid.vport.data.NetworkMode.WIFI -> tr("Faqat Wi‑Fi")
            uz.vohid.vport.data.NetworkMode.MOBILE -> tr("Faqat mobil")
        }
        val privacySubtitle = buildString {
            append(if (settings.incognito) tr("Inkognito yoqilgan") else tr("Inkognito öçiq"))
            CookieStore.count().takeIf { it > 0 }?.let { append(tr(" · akkauntlar ulangan")) }
        }
        val changedPages = settings.changedPages()

        // Olti bölim: kündalik ehtiyoj yuqorida, sozlash va yordam pastda
        CategoryGroup {
            CategoryRow(
                icon = Icons.Rounded.Notifications,
                tile = TileColors.Pink,
                title = tr("Bildirişnomalar"),
                subtitle = tr("Xabarlar · jim soatlar · tebraniş"),
                onClick = { onNavigate(SettingsRoutes.DL_COMFORT) },
                changed = "comfort" in changedPages,
            )
            CategoryDivider()
            CategoryRow(
                icon = Icons.Rounded.Palette,
                tile = TileColors.Violet,
                title = tr("Taşqi köriniş"),
                subtitle = buildString {
                    append(settings.themeMode.label)
                    append(" · ").append(settings.accent.label)
                    if (settings.amoled && settings.designStyle != uz.vohid.vport.data.DesignStyle.GLASS) append(tr(" · AMOLED"))
                },
                onClick = { onNavigate(SettingsRoutes.APPEARANCE) },
                changed = "appearance" in changedPages,
            )
            CategoryDivider()
            CategoryRow(
                icon = Icons.Rounded.Download,
                tile = TileColors.Green,
                title = tr("Yuklaş va xotira"),
                subtitle = tr("Video · tarmoq · fayllar · xotira"),
                onClick = { onNavigate(SettingsRoutes.DOWNLOAD) },
                changed = listOf("video", "music", "network", "links", "storage").any { it in changedPages },
            )
            CategoryDivider()
            CategoryRow(
                icon = Icons.Rounded.Shield,
                tile = TileColors.Blue,
                title = tr("Maxfiylik va qulf"),
                subtitle = tr("Inkognito · qulf · tarix"),
                onClick = { onNavigate(SettingsRoutes.PRIVACY) },
            )
            CategoryDivider()
            CategoryRow(
                icon = Icons.Rounded.Memory,
                tile = TileColors.Teal,
                title = tr("Yuklovçi va yangilaniş"),
                subtitle = tr("Yangilaş · muammolarni tekşiriş"),
                onClick = { onNavigate(SettingsRoutes.ENGINE) },
                changed = "engine" in changedPages,
            )
            CategoryDivider()
            CategoryRow(
                icon = Icons.Rounded.Info,
                tile = TileColors.Amber,
                title = tr("Ilova haqida"),
                subtitle = tr("Versiya {0} · yangilanişlar", BuildConfig.VERSION_NAME),
                onClick = { onNavigate(SettingsRoutes.ABOUT) },
            )
        }
        var confirmAll by remember { mutableStateOf(false) }
        TextButton(
            onClick = { confirmAll = true },
            enabled = changedPages.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        ) { Text(tr("Hamma sozlamalarni standartga qaytariş")) }
        if (confirmAll) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { confirmAll = false },
                title = { Text(tr("Hammasi standartga qaytarilsinmi?")) },
                text = { Text(tr("Yuklaş, taşqi köriniş va yuklovçi sozlamalari boşlanğiç holatga qaytadi. Papkalar, akkauntlar, maxfiylik sozlamalari va yuklangan fayllarga tegilmaydi.")) },
                confirmButton = {
                    TextButton(onClick = { confirmAll = false; vm.resetAll() }) { Text(tr("Qaytariş")) }
                },
                dismissButton = { TextButton(onClick = { confirmAll = false }) { Text(tr("Bekor qiliş")) } },
            )
        }
        }
    }
}

/** Bo'lim sarlavhasi: ro'yxatni mavzular bo'yicha ajratadi, ko'z tez topadi. */
@Composable
internal fun SettingsSectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(start = 16.dp, top = 8.dp)
            .semantics { heading() },
    )
}

internal fun searchIcon(route: String): ImageVector = when {
    route == SettingsRoutes.DL_VIDEO -> Icons.Rounded.Movie
    route == SettingsRoutes.DL_NETWORK -> Icons.Rounded.Speed
    route == SettingsRoutes.DL_LINKS -> Icons.Rounded.Link
    route == SettingsRoutes.DL_COMFORT -> Icons.Rounded.Notifications
    route == SettingsRoutes.DL_STORAGE -> Icons.Rounded.Storage
    route == SettingsRoutes.PRIVACY -> Icons.Rounded.Shield
    route == SettingsRoutes.APPEARANCE -> Icons.Rounded.Palette
    route == SettingsRoutes.ENGINE -> Icons.Rounded.Memory
    route == SettingsRoutes.ABOUT || route == SettingsRoutes.GUIDE -> Icons.Rounded.Info
    else -> Icons.Rounded.Download
}
