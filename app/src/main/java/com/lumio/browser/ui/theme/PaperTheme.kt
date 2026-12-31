package com.lumio.browser.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumio.browser.R
import com.lumio.browser.data.ThemeMode

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold),
    Font(R.font.vazirmatn, FontWeight.Bold),
    Font(R.font.vazirmatn, FontWeight.ExtraBold)
)

@Immutable
data class PaperPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val ink: Color,
    val inkMuted: Color,
    val shadow: Color,
    val grain: Color,
    val notebookLine: Color,
    val notebookMargin: Color,
    val coral: Color,
    val sky: Color,
    val mint: Color,
    val pink: Color,
    val lavender: Color,
    val yellow: Color,
    val onPastel: Color,
    val tapeAlpha: Float,
    val mascotPaper: Color,
    val mascotFold: Color,
    val mascotCheek: Color
)

val LightPaperPalette = PaperPalette(
    isDark = false,
    background = Color(0xFFFBF4E4),
    surface = Color(0xFFFFFDF7),
    surfaceAlt = Color(0xFFF4EBD4),
    ink = Color(0xFF1C1B18),
    inkMuted = Color(0xFF5D574B),
    shadow = Color(0xFF1C1B18),
    grain = Color(0xFF8C7A5B),
    notebookLine = Color(0xFFC8DCF0),
    notebookMargin = Color(0xFFE78C8C),
    coral = Color(0xFFFF8A7A),
    sky = Color(0xFF84C7F2),
    mint = Color(0xFF8FD9B6),
    pink = Color(0xFFF7A8C4),
    lavender = Color(0xFFC4B5FD),
    yellow = Color(0xFFFFE07D),
    onPastel = Color(0xFF1C1B18),
    tapeAlpha = 0.72f,
    mascotPaper = Color(0xFFFFFDF7),
    mascotFold = Color(0xFFEDE2C9),
    mascotCheek = Color(0xFFFF9482)
)

val DarkPaperPalette = PaperPalette(
    isDark = true,
    background = Color(0xFF161618),
    surface = Color(0xFF232327),
    surfaceAlt = Color(0xFF2E2E34),
    ink = Color(0xFFEEEAE0),
    inkMuted = Color(0xFFB6B0A2),
    shadow = Color(0xFFEEEAE0),
    grain = Color(0xFFEEEAE0),
    notebookLine = Color(0xFF3A4452),
    notebookMargin = Color(0xFFB86B6B),
    coral = Color(0xFFE07466),
    sky = Color(0xFF66A5CC),
    mint = Color(0xFF6DB393),
    pink = Color(0xFFD689A6),
    lavender = Color(0xFF9F91D6),
    yellow = Color(0xFFD9BE62),
    onPastel = Color(0xFF161618),
    tapeAlpha = 0.56f,
    mascotPaper = Color(0xFF2B2B30),
    mascotFold = Color(0xFF3E3E46),
    mascotCheek = Color(0xFFE58274)
)

val LocalPaperPalette = staticCompositionLocalOf { LightPaperPalette }

fun PaperPalette.pastelAt(index: Int): Color = when (((index % 6) + 6) % 6) {
    0 -> coral
    1 -> sky
    2 -> mint
    3 -> pink
    4 -> lavender
    else -> yellow
}

val PaperTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun PaperBrowserTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val palette = if (useDark) DarkPaperPalette else LightPaperPalette

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = palette.yellow,
            onPrimary = palette.onPastel,
            secondary = palette.sky,
            onSecondary = palette.onPastel,
            tertiary = palette.mint,
            background = palette.background,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            surfaceVariant = palette.surfaceAlt,
            onSurfaceVariant = palette.inkMuted,
            outline = palette.ink,
            error = palette.coral
        )
    } else {
        lightColorScheme(
            primary = palette.coral,
            onPrimary = palette.onPastel,
            secondary = palette.sky,
            onSecondary = palette.onPastel,
            tertiary = palette.mint,
            background = palette.background,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            surfaceVariant = palette.surfaceAlt,
            onSurfaceVariant = palette.inkMuted,
            outline = palette.ink,
            error = palette.coral
        )
    }

    CompositionLocalProvider(LocalPaperPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PaperTypography,
            shapes = MaterialTheme.shapes.copy(
                small = RoundedCornerShape(10.dp),
                medium = RoundedCornerShape(14.dp),
                large = RoundedCornerShape(18.dp)
            ),
            content = content
        )
    }
}
