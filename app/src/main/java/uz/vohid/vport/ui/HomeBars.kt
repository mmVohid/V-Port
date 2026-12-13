package uz.vohid.vport.ui

import uz.vohid.vport.tr
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.ui.res.imageResource
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.animation.Crossfade
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox

private val URL_REGEX = Regex("""https?://\S+""")

@Composable
internal fun HomeHeader(engineState: Int, hasNews: Boolean, onNews: () -> Unit, onSettings: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "V-Port",
            style = MaterialTheme.typography.headlineLarge.copy(
                color = scheme.onSurface,
                fontWeight = FontWeight.ExtraBold,
            ),
            modifier = Modifier.weight(1f),
        )
        // Holat faqat muammo bo'lganda ko'rsatiladi
        AnimatedVisibility(visible = engineState == 2, enter = fadeIn(), exit = fadeOut()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .glass(RoundedCornerShape(50), tintAlpha = 0.45f)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(scheme.error))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Yuklovçi xatosi"), style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.width(10.dp))
            }
        }
        NewsButton(hasNews = hasNews, onClick = onNews)
        Spacer(Modifier.width(8.dp))
        // Sozlamalar yuqorida, yangiliklar yonida: pastdagi panel kundalik amallarga qoladi
        Box(
            modifier = Modifier
                .size(48.dp)
                .glass(CircleShape, tint = scheme.primaryContainer, tintAlpha = 0.4f),
            contentAlignment = Alignment.Center,
        ) {
            IconButton(onClick = onSettings, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Settings, contentDescription = tr("Sozlamalar"), tint = scheme.primary, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
internal fun FloatingBar(
    onPaste: () -> Unit,
    onPhotos: () -> Unit,
    onVideos: () -> Unit,
    onMusic: () -> Unit,
    videoActive: Int,
    musicActive: Int,
    photoActive: Int,
    /** null bo'lsa — oddiy panel; bo'lmasa asosiy tugma "yuklash" ga aylanadi. */
    downloadLabel: String?,
    downloadEnabled: Boolean,
    onDownload: () -> Unit,
) {
    val pasteSource = remember { MutableInteractionSource() }
    val downloadSource = remember { MutableInteractionSource() }
    val setSource = remember { MutableInteractionSource() }
    val dlSource = remember { MutableInteractionSource() }
    val photoSource = remember { MutableInteractionSource() }
    val side = adaptiveSidePadding()
    Row(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(start = side, end = side, top = 12.dp, bottom = 16.dp)
            .fillMaxWidth()
            .glass(RoundedCornerShape(32.dp), tintAlpha = 0.88f)
            // Eng tiniq shishada ro'yxat tepasidan o'tayotgan kontent ustida ham tugmalar o'qilishi uchun yengil fon
            .then(if (isGlass()) Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)) else Modifier)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Crossfade(targetState = downloadLabel, modifier = Modifier.weight(1f), label = "mainAction") { label ->
            if (label == null) {
                Button(
                    onClick = onPaste,
                    interactionSource = pasteSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .pressScale(pasteSource),
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        tr("Joylaş"),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Button(
                    onClick = onDownload,
                    enabled = downloadEnabled,
                    interactionSource = downloadSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .pressScale(downloadSource),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(label, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                }
            }
        }
        if (downloadLabel == null) {
            BarAction(Icons.Rounded.PhotoLibrary, tr("Rasm"), photoActive, onPhotos, photoSource, tr("Rasm yuklaşlari"))
            BarAction(Icons.Rounded.LibraryMusic, tr("Musiqa"), musicActive, onMusic, dlSource, tr("Musiqa yuklaşlari"))
            BarAction(Icons.Rounded.VideoLibrary, tr("Video"), videoActive, onVideos, setSource, tr("Video yuklaşlari"))
        }
    }
}

/** Pastki panel amali: ikonka + qisqa yozuv (tanish belgi), 56x52dp tegiş maydoni, bosilganda yumşoq kichrayiş. */
@Composable
private fun BarAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    badge: Int,
    onClick: () -> Unit,
    source: MutableInteractionSource,
    description: String,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .width(56.dp)
            .heightIn(min = 52.dp)
            .pressScale(source)
            .clip(RoundedCornerShape(18.dp))
            .background(scheme.onSurface.copy(alpha = 0.07f))
            .clickable(interactionSource = source, indication = androidx.compose.foundation.LocalIndication.current, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BadgedBox(badge = { if (badge > 0) Badge { Text("$badge") } }) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp), tint = scheme.onSurface)
        }
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Havola domeniga qarab platforma belgisi; noma'lum bo'lsa oddiy havola ikonkasi. */
@Composable
internal fun PlatformBadge(url: String) {
    val scheme = MaterialTheme.colorScheme
    val host = if (url.isBlank()) null else runCatching { Uri.parse(url.trim()).host?.lowercase() }.getOrNull()
    val (color, icon) = when {
        host == null -> null to Icons.Rounded.Link
        "youtube" in host || "youtu.be" in host -> Color(0xFFFF0033) to Icons.Rounded.PlayArrow
        "instagram" in host -> Color(0xFFE1306C) to Icons.Rounded.CameraAlt
        "tiktok" in host -> Color(0xFF00BFB3) to Icons.Rounded.MusicNote
        "facebook" in host || "fb.watch" in host -> Color(0xFF1877F2) to Icons.Rounded.ThumbUp
        "twitter" in host || host == "x.com" || host.endsWith(".x.com") -> Color(0xFF1D9BF0) to Icons.Rounded.Tag
        else -> scheme.primary to Icons.Rounded.Public
    }
    if (color == null) {
        Icon(icon, contentDescription = null)
    } else {
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(color),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
internal fun UpdateBanner(version: String, onDownload: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().glass(
            RoundedCornerShape(20.dp),
            tint = MaterialTheme.colorScheme.primaryContainer,
            tintAlpha = 0.85f,
        ),
        shape = RoundedCornerShape(20.dp),
        colors = glassCardColors(MaterialTheme.colorScheme.onPrimaryContainer),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.SystemUpdate, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(tr("Yangi versiya bor"), style = MaterialTheme.typography.titleSmall)
                Text("v$version", style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onDownload) { Text(tr("Yuklab oliş")) }
            IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = tr("Yopiş")) }
        }
    }
}

internal fun openExternalUrl(context: android.content.Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, tr("Brauzer topilmadi"), Toast.LENGTH_SHORT).show()
    }
}

@Composable
internal fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier.size(172.dp).glass(CircleShape, tint = MaterialTheme.colorScheme.primaryContainer, tintAlpha = 0.35f),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.foundation.Image(
                bitmap = androidx.compose.ui.graphics.ImageBitmap.imageResource(uz.vohid.vport.R.drawable.vohid_logo),
                contentDescription = null,
                modifier = Modifier.size(124.dp),
                // Piksel uslubi tiniq qolishi uchun yumshatilmaydi
                filterQuality = androidx.compose.ui.graphics.FilterQuality.None,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(tr("Havola qöşing"), style = MaterialTheme.typography.titleMedium)
        Text(
            text = tr("Havolani nusxalang va pastdagi tugmani bosing yoki boşqa ilovadan «Ulaşiş» orqali yuboring"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 24.dp),
            textAlign = TextAlign.Center,
        )
        Text(
            text = "YouTube · Instagram · TikTok · Facebook · Pinterest",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(top = 4.dp)
                .glass(RoundedCornerShape(50), tintAlpha = 0.5f)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}
