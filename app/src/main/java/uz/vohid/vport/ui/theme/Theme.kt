package uz.vohid.vport.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import uz.vohid.vport.data.AccentColor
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
 * «Liquid Glass» palitrasi: Apple tizim ranglariga yaqin (systemBlue, systemGreen, systemRed), sovuq kulrang-ko'k
 * sirtlar va past to'yinganlikdagi fon. Matn kontrasti: kamida 4.5:1 (asosiy tugma matni ham).
 */
private fun glassTint(base: ColorScheme, dark: Boolean): ColorScheme = if (dark) {
    base.copy(
        primary = Color(0xFF4A93FF),
        onPrimary = Color(0xFF04122E),
        primaryContainer = Color(0xFF123B7A),
        onPrimaryContainer = Color(0xFFD6E6FF),
        secondary = Color(0xFFB4BACB),
        tertiary = Color(0xFF32D74B),
        onTertiary = Color(0xFF00220A),
        error = Color(0xFFFF6B63),
        errorContainer = Color(0xFF4D1D1C),
        onErrorContainer = Color(0xFFFFDAD6),
        background = Color(0xFF060B1C),
        surface = Color(0xFF060B1C),
        onSurface = Color(0xFFF5F6FA),
        onSurfaceVariant = Color(0xFFAEB5C8),
        outline = Color(0xFF6F7792),
        surfaceContainerLowest = Color(0xFF040817),
        surfaceContainerLow = Color(0xFF0B1226),
        surfaceContainer = Color(0xFF101935),
        surfaceContainerHigh = Color(0xFF172245),
        surfaceContainerHighest = Color(0xFF1E2A52),
        surfaceVariant = Color(0xFF1A2442),
        outlineVariant = Color(0xFF2B3760),
        secondaryContainer = Color(0xFF26335A),
        onSecondaryContainer = Color(0xFFF2F4F8),
    )
} else {
    base.copy(
        primary = Color(0xFF0A6CFF),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDCEAFF),
        onPrimaryContainer = Color(0xFF0A3A8C),
        secondary = Color(0xFF5E6477),
        tertiary = Color(0xFF248A3D),
        onTertiary = Color.White,
        error = Color(0xFFD92D20),
        errorContainer = Color(0xFFFFE4E1),
        onErrorContainer = Color(0xFF6E0C06),
        onSurface = Color(0xFF14161C),
        onSurfaceVariant = Color(0xFF5A6074),
        outline = Color(0xFF8A90A6),
        surfaceContainerLow = Color(0xFFF5F8FE),
        surfaceContainer = Color(0xFFEFF3FB),
        surfaceContainerHigh = Color(0xFFE8EEF9),
        surfaceContainerHighest = Color(0xFFE1E8F6),
        surfaceVariant = Color(0xFFE4EAF7),
        outlineVariant = Color(0xFFD3DBEE),
        secondaryContainer = Color.White,
        onSecondaryContainer = Color(0xFF0B0D12),
    )
}

@Composable
fun VPortTheme(
    themeMode: ThemeMode,
    accent: AccentColor = AccentColor.MONO,
    amoled: Boolean = false,
    glass: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val scheme = remember(dark, accent, amoled, glass) {
        var s = if (dark) DarkColors else LightColors
        if (dark && amoled) s = pureBlack(s) else if (glass) s = glassTint(s, dark)
        accent.argb?.let { s = withAccent(s, Color(it), dark) }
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
