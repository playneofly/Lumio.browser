package com.lumio.browser.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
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
import com.lumio.browser.data.AccentPreset
import com.lumio.browser.data.AppLanguage

val ChakraPetchFontFamily = FontFamily(
    Font(R.font.chakra_petch, FontWeight.Normal),
    Font(R.font.chakra_petch, FontWeight.Medium),
    Font(R.font.chakra_petch, FontWeight.SemiBold),
    Font(R.font.chakra_petch, FontWeight.Bold)
)

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold),
    Font(R.font.vazirmatn, FontWeight.Bold)
)

@Immutable
data class VortexPalette(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceStroke: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentGlow: Color,
    val onAccent: Color,
    val gridLine: Color,
    val danger: Color,
    val success: Color,
    val warning: Color
)

fun paletteFor(preset: AccentPreset): VortexPalette {
    val accent = Color(preset.hex)
    val onAccent = when (preset) {
        AccentPreset.CYAN, AccentPreset.GREEN -> Color(0xFF060910)
        AccentPreset.CRIMSON, AccentPreset.PURPLE -> Color(0xFFFFFFFF)
    }
    return VortexPalette(
        background = Color(0xFF060910),
        surface = Color(0xFF0E121C),
        surfaceElevated = Color(0xFF161C2B),
        surfaceStroke = Color(0xFF283248),
        textPrimary = Color(0xFFF2F5FA),
        textMuted = Color(0xFF8C96AD),
        accent = accent,
        accentSoft = accent.copy(alpha = 0.16f),
        accentGlow = accent.copy(alpha = 0.42f),
        onAccent = onAccent,
        gridLine = accent.copy(alpha = 0.085f),
        danger = Color(0xFFFF4D6D),
        success = Color(0xFF00E676),
        warning = Color(0xFFFFC107)
    )
}

val LocalVortexPalette = staticCompositionLocalOf { paletteFor(AccentPreset.CRIMSON) }
val LocalVortexEffects = staticCompositionLocalOf { VortexEffectsConfig() }

@Immutable
data class VortexEffectsConfig(
    val effectsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val soundsEnabled: Boolean = false
)

fun vortexTypography(language: AppLanguage): Typography {
    val bodyFont = if (language == AppLanguage.FA) VazirmatnFontFamily else ChakraPetchFontFamily
    val displayFont = if (language == AppLanguage.FA) VazirmatnFontFamily else ChakraPetchFontFamily
    val letterBoost = if (language == AppLanguage.FA) 0.sp else 0.6.sp

    return Typography(
        displayMedium = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 38.sp,
            lineHeight = 42.sp,
            letterSpacing = if (language == AppLanguage.FA) 0.sp else 2.sp
        ),
        displaySmall = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            letterSpacing = if (language == AppLanguage.FA) 0.sp else 1.4.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            letterSpacing = letterBoost
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            letterSpacing = if (language == AppLanguage.FA) 0.sp else 0.4.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 21.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            letterSpacing = if (language == AppLanguage.FA) 0.sp else 0.8.sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.5.sp,
            lineHeight = 15.sp,
            letterSpacing = if (language == AppLanguage.FA) 0.sp else 0.5.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = 10.5.sp,
            lineHeight = 13.sp,
            letterSpacing = if (language == AppLanguage.FA) 0.sp else 0.4.sp
        )
    )
}

@Composable
fun VortexBrowserTheme(
    accentPreset: AccentPreset,
    language: AppLanguage,
    effectsConfig: VortexEffectsConfig,
    content: @Composable () -> Unit
) {
    val palette = paletteFor(accentPreset)
    val colorScheme = darkColorScheme(
        primary = palette.accent,
        onPrimary = palette.onAccent,
        secondary = palette.accent,
        onSecondary = palette.onAccent,
        background = palette.background,
        onBackground = palette.textPrimary,
        surface = palette.surface,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.surfaceElevated,
        onSurfaceVariant = palette.textMuted,
        outline = palette.surfaceStroke,
        error = palette.danger
    )

    CompositionLocalProvider(
        LocalVortexPalette provides palette,
        LocalVortexEffects provides effectsConfig
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = vortexTypography(language),
            shapes = MaterialTheme.shapes.copy(
                small = CutCornerShape(6.dp),
                medium = CutCornerShape(10.dp),
                large = CutCornerShape(14.dp)
            ),
            content = content
        )
    }
}
