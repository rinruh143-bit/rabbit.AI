package app.shilex.android.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.shilex.android.R
import app.shilex.android.data.AccentColorOption
import app.shilex.android.data.AppThemePreset
import app.shilex.android.data.FontColorOption
import app.shilex.android.data.FontStyleOption
import app.shilex.android.data.ThemePreference

data class RinGlassTokens(
    val isDark: Boolean,
    val accent: Color,
    val secondaryAccent: Color,
    val backdropTop: Color,
    val backdropBottom: Color,
    val glassFill: Color,
    val glassFillElevated: Color,
    val glassBorder: Color,
    val glassEnabled: Boolean,
    val preset: AppThemePreset = AppThemePreset.COSMIC_CRIMSON,
    val fontStyle: FontStyleOption = FontStyleOption.CASUAL_ROUNDED,
    val fontColorOption: FontColorOption = FontColorOption.AUTO_CONTRAST,
)

private val LocalRinGlass = staticCompositionLocalOf {
    RinGlassTokens(
        isDark = true,
        accent = Color(0xFFFF2E63),
        secondaryAccent = Color(0xFFA855F7),
        backdropTop = Color(0xFF070308),
        backdropBottom = Color(0xFF190713),
        glassFill = Color(0xCC160B17),
        glassFillElevated = Color(0xE0211022),
        glassBorder = Color(0x33FFFFFF),
        glassEnabled = true,
    )
}

val RinDisplayFont = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold),
)

val RinBodyFont = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.noto_sans_bengali, FontWeight.Normal),
)

val RinCasualFont = FontFamily(
    Font(R.font.nunito, FontWeight.Normal),
    Font(R.font.nunito, FontWeight.Medium),
    Font(R.font.nunito, FontWeight.SemiBold),
    Font(R.font.nunito, FontWeight.Bold),
    Font(R.font.noto_sans_bengali, FontWeight.Normal),
)

/** Ensures selected font colors remain clearly legible over dark or light theme backgrounds. */
fun resolveContrastFontColor(option: FontColorOption, isDarkBg: Boolean): Color {
    if (option == FontColorOption.AUTO_CONTRAST) {
        return if (isDarkBg) Color(0xFFF8FAFC) else Color(0xFF0A0A0A)
    }
    val chosen = Color(option.hex)
    val lum = chosen.luminance()
    return when {
        isDarkBg && lum < 0.18f -> Color(0xFFE5E7EB)
        !isDarkBg && lum > 0.72f -> Color(0xFF111827)
        else -> chosen
    }
}

private fun buildPresetDarkScheme(
    preset: AppThemePreset,
    fontColorOption: FontColorOption,
): ColorScheme {
    val primary = Color(preset.primaryHex)
    val secondary = Color(preset.secondaryHex)
    val bgTop = Color(preset.bgTopHex)
    val cardSurf = Color(preset.cardHex)
    val onText = resolveContrastFontColor(fontColorOption, isDarkBg = true)
    val isMono = preset == AppThemePreset.MONOCHROME_BLACK
    val mutedText = if (isMono && fontColorOption == FontColorOption.AUTO_CONTRAST) {
        Color(0xFF808080)
    } else {
        onText.copy(alpha = 0.70f)
    }
    return darkColorScheme(
        primary = primary,
        onPrimary = if (primary.luminance() > 0.55f) Color.Black else Color.White,
        primaryContainer = primary.copy(alpha = if (isMono) 0.14f else 0.18f),
        onPrimaryContainer = onText,
        secondary = secondary,
        onSecondary = if (secondary.luminance() > 0.55f) Color.Black else Color.White,
        secondaryContainer = secondary.copy(alpha = 0.20f),
        onSecondaryContainer = onText,
        tertiary = if (isMono) Color(0xFF808080) else Color(0xFFF59E0B),
        background = bgTop,
        onBackground = onText,
        surface = cardSurf,
        onSurface = onText,
        surfaceVariant = cardSurf,
        onSurfaceVariant = mutedText,
        surfaceContainer = cardSurf,
        outline = if (isMono) Color(0xFF262626) else Color(0xFF42324B),
        outlineVariant = if (isMono) Color(0xFF262626) else Color(0x26FFFFFF),
        error = Color(0xFFFB7185),
    )
}

private fun buildPresetLightScheme(
    preset: AppThemePreset,
    fontColorOption: FontColorOption,
): ColorScheme {
    val primary = Color(preset.primaryHex)
    val secondary = Color(preset.secondaryHex)
    val bgTop = Color(preset.bgTopHex)
    val cardSurf = Color(preset.cardHex)
    val onText = resolveContrastFontColor(fontColorOption, isDarkBg = false)
    val isMono = preset == AppThemePreset.MONOCHROME_WHITE
    val mutedText = if (isMono && fontColorOption == FontColorOption.AUTO_CONTRAST) {
        Color(0xFF666666)
    } else {
        onText.copy(alpha = 0.68f)
    }
    return lightColorScheme(
        primary = primary,
        onPrimary = if (primary.luminance() > 0.55f) Color.Black else Color.White,
        primaryContainer = primary.copy(alpha = 0.12f),
        onPrimaryContainer = onText,
        secondary = secondary,
        onSecondary = Color.White,
        secondaryContainer = secondary.copy(alpha = 0.12f),
        onSecondaryContainer = onText,
        tertiary = if (isMono) Color(0xFF808080) else Color(0xFFD97706),
        background = bgTop,
        onBackground = onText,
        surface = cardSurf,
        onSurface = onText,
        surfaceVariant = cardSurf,
        onSurfaceVariant = mutedText,
        surfaceContainer = cardSurf,
        outline = if (isMono) Color(0xFFD9D9D9) else Color(0xFFCBD5E1),
        outlineVariant = if (isMono) Color(0xFFD9D9D9) else Color(0xFFE2E8F0),
        error = Color(0xFFDC2626),
    )
}

fun buildTypographyFor(style: FontStyleOption): Typography {
    val (display, body) = when (style) {
        FontStyleOption.CASUAL_ROUNDED -> RinCasualFont to RinCasualFont
        FontStyleOption.MODERN_SANS -> RinDisplayFont to RinBodyFont
        FontStyleOption.SYSTEM_CLEAN -> FontFamily.SansSerif to FontFamily.SansSerif
        FontStyleOption.MONO_TECH -> FontFamily.Monospace to FontFamily.Monospace
    }
    return Typography(
        displaySmall = TextStyle(fontFamily = display, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
        headlineSmall = TextStyle(fontFamily = display, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
        titleLarge = TextStyle(fontFamily = display, fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold),
        titleMedium = TextStyle(fontFamily = body, fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
        titleSmall = TextStyle(fontFamily = display, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp),
        bodyLarge = TextStyle(fontFamily = body, fontSize = 16.sp, lineHeight = 23.sp),
        bodyMedium = TextStyle(fontFamily = body, fontSize = 14.sp, lineHeight = 20.sp),
        bodySmall = TextStyle(fontFamily = body, fontSize = 12.sp, lineHeight = 17.sp),
        labelLarge = TextStyle(fontFamily = body, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        labelMedium = TextStyle(fontFamily = body, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp),
    )
}

private val RinShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
)

@Composable
fun ShilexTheme(
    appThemePreset: AppThemePreset = AppThemePreset.COSMIC_CRIMSON,
    fontStyleOption: FontStyleOption = FontStyleOption.CASUAL_ROUNDED,
    fontColorOption: FontColorOption = FontColorOption.AUTO_CONTRAST,
    @Suppress("UNUSED_PARAMETER") themePreference: ThemePreference = ThemePreference.DARK,
    @Suppress("UNUSED_PARAMETER") accentOption: AccentColorOption = AccentColorOption.CRIMSON,
    glassEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val dark = appThemePreset.isDark
    val primary = Color(appThemePreset.primaryHex)
    val secondary = Color(appThemePreset.secondaryHex)
    val scheme = if (dark) {
        buildPresetDarkScheme(appThemePreset, fontColorOption)
    } else {
        buildPresetLightScheme(appThemePreset, fontColorOption)
    }

    val top = Color(appThemePreset.bgTopHex)
    val bottom = Color(appThemePreset.bgBottomHex)
    val card = Color(appThemePreset.cardHex)
    val isMono = appThemePreset == AppThemePreset.MONOCHROME_BLACK || appThemePreset == AppThemePreset.MONOCHROME_WHITE

    val tokens = if (dark) {
        RinGlassTokens(
            isDark = true,
            accent = primary,
            secondaryAccent = secondary,
            backdropTop = top,
            backdropBottom = bottom,
            glassFill = if (glassEnabled && !isMono) card.copy(alpha = 0.78f) else card,
            glassFillElevated = if (glassEnabled && !isMono) card.copy(alpha = 0.90f) else card,
            glassBorder = if (isMono) Color(0xFF262626) else if (glassEnabled) Color(0x2EFFFFFF) else Color(0xFF33293D),
            glassEnabled = glassEnabled && !isMono,
            preset = appThemePreset,
            fontStyle = fontStyleOption,
            fontColorOption = fontColorOption,
        )
    } else {
        RinGlassTokens(
            isDark = false,
            accent = primary,
            secondaryAccent = secondary,
            backdropTop = top,
            backdropBottom = bottom,
            glassFill = if (glassEnabled && !isMono) card.copy(alpha = 0.86f) else card,
            glassFillElevated = if (glassEnabled && !isMono) card.copy(alpha = 0.96f) else card,
            glassBorder = if (isMono) Color(0xFFD9D9D9) else if (glassEnabled) primary.copy(alpha = 0.18f) else Color(0xFFDCE4F0),
            glassEnabled = glassEnabled && !isMono,
            preset = appThemePreset,
            fontStyle = fontStyleOption,
            fontColorOption = fontColorOption,
        )
    }

    CompositionLocalProvider(LocalRinGlass provides tokens) {
        MaterialTheme(
            colorScheme = scheme,
            typography = buildTypographyFor(fontStyleOption),
            shapes = RinShapes,
            content = content,
        )
    }
}

val RinGlass: RinGlassTokens @Composable @ReadOnlyComposable get() = LocalRinGlass.current
val Accent: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primary
val Background: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background
val Surface: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceVariant
val Muted: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurfaceVariant
val Warning: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.tertiary
