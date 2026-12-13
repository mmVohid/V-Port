package uz.vohid.vport.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.Icons
import uz.vohid.vport.data.DesignStyle
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/**
 * Butun ilova uchun toza fon (yorug' rejimda oq, qorong'uda qora).
 * Kartochkalar ustiga yarim shaffof rang qo'yiladi.
 */
@Composable
fun GlassScaffold(content: @Composable BoxScope.() -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val glass = LocalDesignStyle.current == DesignStyle.GLASS
    val dark = scheme.surface.luminance() < 0.5f
    val amoled = dark && scheme.surface == Color.Black
    val style = LocalBgStyle.current
    val bg = if (glass && !amoled) Modifier.bgStyleBackground(style, dark) else Modifier.background(scheme.surface)
    Box(Modifier.fillMaxSize().then(bg)) {
        CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
            Box(Modifier.fillMaxSize(), content = content)
        }
    }
}

/** Bosilganda yumshoq kichrayish (spring) effekti. */
@Composable
fun Modifier.pressScale(source: InteractionSource, pressedScale: Float = 0.95f): Modifier {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) pressedScale else 1f,
        spring(dampingRatio = 0.55f, stiffness = 600f),
        label = "press",
    )
    return this.graphicsLayer { scaleX = scale; scaleY = scale }
}

/** Shisha ko'rinish: yarim shaffof rang + yorug' chegara. Xiralashtirish (blur) yo'q: GPU'ni yuklamaydi. */
@Composable
fun Modifier.glass(
    shape: Shape = RoundedCornerShape(20.dp),
    tint: Color = MaterialTheme.colorScheme.surfaceContainer,
    tintAlpha: Float = 0.9f,
): Modifier {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.surface.luminance() < 0.5f
    if (LocalDesignStyle.current == DesignStyle.GLASS) {
        // Liquid Glass: sutdek yarim shaffof sirt va yorug' chegara
        // Standart fonda 100% shaffof; naqshli fonda matn o'qilishi uchun yengil fon (scrim) qo'yiladi
        val pal = BgSpecs.palette(LocalBgStyle.current, dark)
        val fill = if (pal?.patterned == true) pal.surface.copy(alpha = if (dark) 0.62f else 0.66f) else Color.Transparent
        val rim = remember(dark) {
            if (dark) Brush.linearGradient(listOf(Color.White.copy(alpha = 0.58f), Color.White.copy(alpha = 0.14f)))
            else Brush.linearGradient(listOf(Color.White.copy(alpha = 1f), Color(0x3D2F3A5A)))
        }
        // Yuqori chetda yumshoq yaltiroq (specular) nur: sirtga chuqurlik beradi
        val sheen = remember(dark) {
            Brush.verticalGradient(listOf((if (dark) Color(0xFF7FA6FF) else Color.White).copy(alpha = if (dark) 0.22f else 0.72f), Color.Transparent), endY = 150f)
        }
        return this.clip(shape).background(fill).background(sheen).border(1.dp, rim, shape)
    }
    // Chegara gradienti har qayta chizishda emas, faqat mavzu o'zgarganda yasaladi
    val rimBrush = remember(dark) {
        val rim = if (dark) Color.White else Color.Black
        Brush.linearGradient(listOf(rim.copy(alpha = if (dark) 0.22f else 0.12f), rim.copy(alpha = if (dark) 0.06f else 0.04f)))
    }
    return this
        .clip(shape)
        .background(tint.copy(alpha = tintAlpha))
        .border(1.dp, rimBrush, shape)
}

/** Shisha kartochka ichidagi Card: o'zi shaffof, effekt modifier orqali beriladi. */
@Composable
fun glassCardColors(content: Color = Color.Unspecified) =
    CardDefaults.cardColors(containerColor = Color.Transparent, contentColor = content)


/** Liquid Glass fon uslubi (Kun/Tun rejimi tema bilan birga tanlanadi). */
val LocalBgStyle = staticCompositionLocalOf { uz.vohid.vport.data.BackgroundStyle.DEFAULT }

/** Ilovaning dizayn uslubi (Klassik yoki Liquid Glass). */
val LocalDesignStyle = staticCompositionLocalOf { DesignStyle.GLASS }

@Composable
fun isGlass(): Boolean = LocalDesignStyle.current == DesignStyle.GLASS

/** Yumshoq gradient fon: yuqoridan pastga ko'k-binafsha tus va ikkita nur. */
fun Modifier.glassBackground(dark: Boolean): Modifier = this.drawBehind {
    val w = size.width
    val h = size.height
    // «Yoruğ şisha» fon: neytral kumuş/slate gradient va yumşoq sovuq nurlar (rang kontentdan e'tiborni tortmaydi)
    val base = if (dark) listOf(Color(0xFF414857), Color(0xFF343A47), Color(0xFF2A2F3A))
    else listOf(Color(0xFFF4F6FA), Color(0xFFEEF1F7), Color(0xFFE9EDF4))
    drawRect(Brush.verticalGradient(base))
    val blue = if (dark) Color(0xCC12307F) else Color(0x55B7C7E6)
    val white = if (dark) Color(0xCC102C80) else Color(0x402F63DD) // oq nur o'rniga toq ko'k nur
    val silver = if (dark) Color(0xB30E2468) else Color(0x40D5D0EA)
    drawRect(Brush.radialGradient(listOf(blue, Color.Transparent), center = Offset(w * 0.25f, 0f), radius = w * 1.1f))
    drawRect(Brush.radialGradient(listOf(white, Color.Transparent), center = Offset(w * 1.0f, h * 0.40f), radius = w * 1.1f))
    drawRect(Brush.radialGradient(listOf(silver, Color.Transparent), center = Offset(w * 0.0f, h * 1.0f), radius = w * 1.2f))
}

private val TILE_COLORS = listOf(
    Color(0xFF3B82F6), Color(0xFFEC4899), Color(0xFF22C58B),
    Color(0xFFF59E0B), Color(0xFF8B5CF6), Color(0xFF14B8A6),
)

/** Liquid Glass: qator ikonkasi uchun rangli «plitka» rangi (har bir ikonka uchun bir xil, tasodifsiz). */
fun tileColorFor(icon: androidx.compose.ui.graphics.vector.ImageVector): Color =
    TILE_COLORS[(icon.name.hashCode() and 0x7fffffff) % TILE_COLORS.size]

/** Segment tugmalar: Liquid Glass'da to'liq yumaloq, ramkasiz «tabletka». */
@Composable
fun glassItemShape(index: Int, count: Int): Shape =
    if (isGlass()) RoundedCornerShape(50) else androidx.compose.material3.SegmentedButtonDefaults.itemShape(index, count)

@Composable
fun glassSegmentedColors(): androidx.compose.material3.SegmentedButtonColors {
    if (!isGlass()) return androidx.compose.material3.SegmentedButtonDefaults.colors()
    val scheme = MaterialTheme.colorScheme
    val none = Color.Transparent
    return androidx.compose.material3.SegmentedButtonDefaults.colors(
        activeContainerColor = scheme.secondaryContainer,
        activeContentColor = scheme.onSecondaryContainer,
        activeBorderColor = none,
        inactiveContainerColor = none,
        inactiveContentColor = scheme.onSurfaceVariant,
        inactiveBorderColor = none,
    )
}

/** Segment qatori orqasidagi yumaloq «yo'l» (faqat Liquid Glass'da). */
@Composable
fun Modifier.segmentTrack(): Modifier =
    if (isGlass()) this
        .clip(RoundedCornerShape(50))
        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f))
        .padding(4.dp)
    else this


/** Bo'lim plitkalari uchun aniq ranglar (har bir bo'lim o'z rangida: tez topiladi). */
object TileColors {
    val Blue = Color(0xFF3B82F6)
    val Pink = Color(0xFFEC4899)
    val Green = Color(0xFF22C58B)
    val Amber = Color(0xFFF59E0B)
    val Violet = Color(0xFF8B5CF6)
    val Teal = Color(0xFF14B8A6)
}

/** Orqaga tugmasi: Liquid Glass'da shisha doira (Sozlamalar bilan bir xil), Klassikda oddiy ikonka. */
@Composable
fun GlassBackButton(onClick: () -> Unit) {
    val btn: @Composable () -> Unit = {
        androidx.compose.material3.IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
            androidx.compose.material3.Icon(
                Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = uz.vohid.vport.tr("Orqaga"),
            )
        }
    }
    if (isGlass()) {
        Box(Modifier.size(48.dp).glass(androidx.compose.foundation.shape.CircleShape, tintAlpha = 0.5f)) { btn() }
    } else {
        btn()
    }
}


/**
 * To'liq ekranli Dialog oynasini asosiy ekran bilan bir xil qiladi: chetdan chetgacha, tizim paneli şaffof,
 * navigatsiya tugmalari yaşirin. Aks holda oyna pastga siljib, ro'yxat oxiri ekrandan tashqarida qoladi.
 */
@Composable
fun EdgeToEdgeDialogWindow() {
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.SideEffect {
        val window = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window ?: return@SideEffect
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        @Suppress("DEPRECATION")
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        val c = androidx.core.view.WindowCompat.getInsetsController(window, view)
        c.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        c.hide(androidx.core.view.WindowInsetsCompat.Type.navigationBars())
    }
}
