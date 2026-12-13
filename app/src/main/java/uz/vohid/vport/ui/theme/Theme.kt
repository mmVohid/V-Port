package uz.vohid.vport.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import uz.vohid.vport.data.AccentColor
import uz.vohid.vport.data.BackgroundStyle
import uz.vohid.vport.ui.BgSpecs
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import uz.vohid.vport.data.ThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFF111318),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE9EAEE),
    onPrimaryContainer = Color(0xFF111318),
    secondary = Color(0xFF55585F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDEEF1),
    onSecondaryContainer = Color(0xFF1B1D22),
    tertiary = Color(0xFF1B9E5A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC8F4DC),
    onTertiaryContainer = Color(0xFF00391C),
    error = Color(0xFFE5383B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD9),
    onErrorContainer = Color(0xFF410006),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0B0D12),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0B0D12),
    surfaceVariant = Color(0xFFE6E7EB),
    onSurfaceVariant = Color(0xFF494C53),
    outline = Color(0xFF7B7E86),
    outlineVariant = Color(0xFFD8D9DE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8F8FA),
    surfaceContainer = Color(0xFFF3F3F6),
    surfaceContainerHigh = Color(0xFFEDEDF0),
    surfaceContainerHighest = Color(0xFFE7E7EB),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF111318),
    primaryContainer = Color(0xFF2C2E34),
    onPrimaryContainer = Color(0xFFF2F3F6),
    secondary = Color(0xFFC4C6CC),
    onSecondary = Color(0xFF1F2126),
    secondaryContainer = Color(0xFF2A2C32),
    onSecondaryContainer = Color(0xFFE3E4E8),
    tertiary = Color(0xFF4CD38A),
    onTertiary = Color(0xFF00391C),
    tertiaryContainer = Color(0xFF0F5132),
    onTertiaryContainer = Color(0xFFC8F4DC),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF5C0008),
    errorContainer = Color(0xFF8C1D1F),
    onErrorContainer = Color(0xFFFFDAD9),
    background = Color(0xFF050608),
    onBackground = Color(0xFFF2F4F8),
    surface = Color(0xFF050608),
    onSurface = Color(0xFFF2F4F8),
    surfaceVariant = Color(0xFF2B2D33),
    onSurfaceVariant = Color(0xFFB8BAC1),
    outline = Color(0xFF868991),
    outlineVariant = Color(0xFF2F3138),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0D0E10),
    surfaceContainer = Color(0xFF131417),
    surfaceContainerHigh = Color(0xFF1A1B1F),
    surfaceContainerHighest = Color(0xFF222327),
)

/** Aksent rangidan asosiy (primary) ranglar to'plamini hosil qiladi; qolgan ranglar neytral qoladi. */
private fun withAccent(base: ColorScheme, accent: Color, dark: Boolean): ColorScheme {
    val primary = if (dark) lerp(accent, Color.White, 0.18f) else accent
    val onPrimary = if (primary.luminance() > 0.5f) Color(0xFF111318) else Color.White
    val container = if (dark) lerp(base.surface, accent, 0.30f) else lerp(Color.White, accent, 0.16f)
    val onContainer = if (dark) lerp(accent, Color.White, 0.80f) else lerp(accent, Color.Black, 0.60f)
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = container,
        onPrimaryContainer = onContainer,
    )
}

/** Sof qora fon: OLED ekranlarda piksellar o'chadi, batareya tejaladi. */
private fun pureBlack(base: ColorScheme) = base.copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF08090A),
    surfaceContainer = Color(0xFF0E0F11),
    surfaceContainerHigh = Color(0xFF151618),
    surfaceContainerHighest = Color(0xFF1C1D20),
)

/**
 * «Liquid Glass» palitrasi «Yoruğ şisha»: neytral kumuş-kulrang sirtlar va bitta ko'k aksent; fon kontentdan
 * e'tiborni tortmaydi. Qorongı rejim ham qora emas: yengil grafit-kulrang (slate). Matn kontrasti kamida 4.5:1.
 */
/** Ikki rangning WCAG kontrast nisbati (1..21). */
internal fun contrastRatio(a: Color, b: Color): Float {
    val x = a.luminance()
    val y = b.luminance()
    return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
}

/** Aksent ustidagi yozuv rangi: odatdagisi 4.5:1 ga yetmasa, ikkinçisi (oq yoki töq) olinadi. */
internal fun onAccentFor(accent: Color): Color {
    val ink = Color(0xFF101418)
    val usual = if (accent.luminance() > 0.45f) ink else Color.White
    if (contrastRatio(usual, accent) >= 4.5f) return usual
    return if (usual == ink) Color.White else ink
}

/** Fon uslubiga mos ranglar: aksent va sirt rangidan hosil qilingan konteynerlar. */
private fun styleTint(base: ColorScheme, accent: Color, surface: Color, dark: Boolean): ColorScheme {
    val toward = if (dark) Color.White else Color.Black
    fun mix(f: Float) = lerp(surface, toward, f)
    val onAccent = onAccentFor(accent)
    val ink = if (dark) Color(0xFFF4F6FA) else Color(0xFF14171D)
    return base.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = lerp(surface, accent, if (dark) 0.45f else 0.28f),
        onPrimaryContainer = if (dark) Color.White else Color(0xFF101418),
        background = surface,
        surface = surface,
        onSurface = ink,
        onSurfaceVariant = ink.copy(alpha = 0.78f),
        outline = ink.copy(alpha = 0.55f),
        outlineVariant = ink.copy(alpha = 0.25f),
        surfaceContainerLowest = mix(0f),
        surfaceContainerLow = mix(0.04f),
        surfaceContainer = mix(0.08f),
        surfaceContainerHigh = mix(0.12f),
        surfaceContainerHighest = mix(0.17f),
        surfaceVariant = mix(0.1f),
        secondaryContainer = lerp(surface, accent, 0.25f),
        onSecondaryContainer = ink,
    )
}

private fun glassTint(base: ColorScheme, dark: Boolean): ColorScheme = if (dark) {
    base.copy(
        primary = Color(0xFF8DB8FF),
        onPrimary = Color(0xFF06224F),
        primaryContainer = Color(0xFF3A66B8),
        onPrimaryContainer = Color(0xFFFFFFFF),
        secondary = Color(0xFFC5CBDA),
        tertiary = Color(0xFF7EDDA2),
        onTertiary = Color(0xFF052B16),
        error = Color(0xFFFFB4AB),
        errorContainer = Color(0xFF7A2E2B),
        onErrorContainer = Color(0xFFFFE2E0),
        background = Color(0xFF343A47),
        surface = Color(0xFF343A47),
        onSurface = Color(0xFFF4F6FA),
        onSurfaceVariant = Color(0xFFC7CCD8),
        outline = Color(0xFF8F97A8),
        surfaceContainerLowest = Color(0xFF262B35),
        surfaceContainerLow = Color(0xFF30353F),
        surfaceContainer = Color(0xFF3A404C),
        surfaceContainerHigh = Color(0xFF444B58),
        surfaceContainerHighest = Color(0xFF4F5664),
        surfaceVariant = Color(0xFF3F4552),
        outlineVariant = Color(0xFF5C6474),
        secondaryContainer = Color(0xFF565E70),
        onSecondaryContainer = Color(0xFFFFFFFF),
    )
} else {
    base.copy(
        primary = Color(0xFF0A63E0),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDCE8FD),
        onPrimaryContainer = Color(0xFF0A2F73),
        secondary = Color(0xFF5A6277),
        tertiary = Color(0xFF1E8A4C),
        onTertiary = Color.White,
        error = Color(0xFFC4271D),
        errorContainer = Color(0xFFFFE1DE),
        onErrorContainer = Color(0xFF5C0A05),
        background = Color(0xFFEEF1F7),
        surface = Color(0xFFEEF1F7),
        onSurface = Color(0xFF171A21),
        onSurfaceVariant = Color(0xFF565D70),
        outline = Color(0xFF8A91A5),
        surfaceContainerLow = Color(0xFFF6F8FC),
        surfaceContainer = Color(0xFFEFF2F8),
        surfaceContainerHigh = Color(0xFFE8ECF4),
        surfaceContainerHighest = Color(0xFFE1E6F0),
        surfaceVariant = Color(0xFFE6EAF3),
        outlineVariant = Color(0xFFD2D9E6),
        secondaryContainer = Color.White,
        onSecondaryContainer = Color(0xFF171A21),
    )
}

@Composable
fun VPortTheme(
    themeMode: ThemeMode,
    accent: AccentColor = AccentColor.MONO,
    amoled: Boolean = false,
    glass: Boolean = false,
    bgStyle: BackgroundStyle = BackgroundStyle.DEFAULT,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val scheme = remember(dark, accent, amoled, glass, bgStyle) {
        var s = if (dark) DarkColors else LightColors
        if (glass) s = glassTint(s, dark) else if (dark && amoled) s = pureBlack(s)
        val pal = if (glass) BgSpecs.palette(bgStyle, dark) else null
        if (pal != null) s = styleTint(s, pal.accent, pal.surface, dark)
        else accent.argb?.let { s = withAccent(s, Color(it), dark) }
        s
    }

    // Status va navigatsiya paneli ikonkalari mavzuga mos bo'lsin
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }

    MaterialTheme(colorScheme = scheme, content = content)
}
