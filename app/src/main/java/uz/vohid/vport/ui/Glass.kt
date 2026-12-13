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
    val bg = if (glass && !amoled) Modifier.glassBackground(dark) else Modifier.background(scheme.surface)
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
        val fill = if (dark) Color.White.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.62f)
        val rim = remember(dark) {
            if (dark) Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.05f)))
            else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.95f), Color.White.copy(alpha = 0.35f)))
        }
        // Yuqori chetda yumshoq yaltiroq (specular) nur: sirtga chuqurlik beradi
        val sheen = remember(dark) {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = if (dark) 0.10f else 0.45f), Color.Transparent), endY = 140f)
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


/** Ilovaning dizayn uslubi (Klassik yoki Liquid Glass). */
val LocalDesignStyle = staticCompositionLocalOf { DesignStyle.GLASS }

@Composable
fun isGlass(): Boolean = LocalDesignStyle.current == DesignStyle.GLASS

/** Yumshoq gradient fon: yuqoridan pastga ko'k-binafsha tus va ikkita nur. */
fun Modifier.glassBackground(dark: Boolean): Modifier = this.drawBehind {
    val w = size.width
    val h = size.height
    // «Iliq quyosh çiqişi» fon: mercan, atirgul va binafşa nurlar (qorongıda uzum rangi asosida)
    val base = if (dark) listOf(Color(0xFF1E0F2E), Color(0xFF12081E), Color(0xFF0D0615))
    else listOf(Color(0xFFFFF1E6), Color(0xFFFFF6F3), Color(0xFFF8F0FA))
    drawRect(Brush.verticalGradient(base))
    val coral = if (dark) Color(0x66FF7A59) else Color(0x66FFB07C)
    val rose = if (dark) Color(0x4DE0457B) else Color(0x40FF9DB4)
    val violet = if (dark) Color(0x4D6B4BDE) else Color(0x40C1A6FF)
    drawRect(Brush.radialGradient(listOf(coral, Color.Transparent), center = Offset(w * 0.25f, 0f), radius = w * 0.95f))
    drawRect(Brush.radialGradient(listOf(rose, Color.Transparent), center = Offset(w * 1.0f, h * 0.40f), radius = w * 0.95f))
    drawRect(Brush.radialGradient(listOf(violet, Color.Transparent), center = Offset(w * 0.0f, h * 1.0f), radius = w * 1.05f))
}

// Plitka ranglari: mercan, yashil, atirgul, binafsha, firuza, amber
private val TILE_COLORS = listOf(
    Color(0xFFFF7A45), Color(0xFF2FB650), Color(0xFFFF375F),
    Color(0xFFAF52DE), Color(0xFF30B0C7), Color(0xFFF5A623),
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
