package net.h00nghaii.h2calendar.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class ThemeMode(val label: String) {
    SYSTEM("Hệ thống"),
    LIGHT("Sáng"),
    DARK("Tối")
}

data class H2CalendarPalette(
    val background: Color,
    val cardBackground: Color,
    val cardBorder: Color,
    val chipBackground: Color,
    val oceanBlue: Color,
    val oceanBlueText: Color,
    val oceanBlueSoft: Color,
    val oceanBlueBorder: Color,
    val moonGold: Color,
    val moonGoldSoft: Color,
    val jadeAccent: Color,
    val jadeSoft: Color,
    val memorialAccent: Color,
    val memorialSoft: Color,
    val memorialBorder: Color,
    val selectedFill: Color,
    val primaryText: Color,
    val subtleText: Color,
    val mutedText: Color,
    val navBarBg: Color,

    // Backward compatibility aliases
    val vermilion: Color = oceanBlue,
    val vermilionText: Color = oceanBlueText,
    val vermilionSoft: Color = oceanBlueSoft,
    val vermilionBorder: Color = oceanBlueBorder,
)

val DarkH2CalendarPalette = H2CalendarPalette(
    background = Color(0xFF0F172A),
    cardBackground = Color(0xFF1E293B),
    cardBorder = Color.White.copy(alpha = 0.09f),
    chipBackground = Color(0xFF162032),
    oceanBlue = Color(0xFF0091EA),
    oceanBlueText = Color(0xFF4FC3F7),
    oceanBlueSoft = Color(0xFF0091EA).copy(alpha = 0.22f),
    oceanBlueBorder = Color(0xFF4FC3F7).copy(alpha = 0.42f),
    moonGold = Color(0xFFFFCC4D),
    moonGoldSoft = Color(0xFFFFBE38).copy(alpha = 0.2f),
    jadeAccent = Color(0xFF5AE8AE),
    jadeSoft = Color(0xFF3BD69F).copy(alpha = 0.2f),
    memorialAccent = Color(0xFFC985FF),
    memorialSoft = Color(0xFFAF63FA).copy(alpha = 0.22f),
    memorialBorder = Color(0xFFC985FF).copy(alpha = 0.4f),
    selectedFill = Color(0xFF0091EA).copy(alpha = 0.25f),
    primaryText = Color.White,
    subtleText = Color.White.copy(alpha = 0.7f),
    mutedText = Color.White.copy(alpha = 0.44f),
    navBarBg = Color(0xFF0B0F19),
)

val LightH2CalendarPalette = H2CalendarPalette(
    background = Color(0xFFF0F6FA),
    cardBackground = Color.White,
    cardBorder = Color(0xFFDCE6F0),
    chipBackground = Color(0xFFE2ECF5),
    oceanBlue = Color(0xFF0277BD),
    oceanBlueText = Color(0xFF0277BD),
    oceanBlueSoft = Color(0xFF0288D1).copy(alpha = 0.12f),
    oceanBlueBorder = Color(0xFF0288D1).copy(alpha = 0.28f),
    moonGold = Color(0xFFB88000),
    moonGoldSoft = Color(0xFFE5A40A).copy(alpha = 0.13f),
    jadeAccent = Color(0xFF0E7C57),
    jadeSoft = Color(0xFF138D61).copy(alpha = 0.12f),
    memorialAccent = Color(0xFF7235C2),
    memorialSoft = Color(0xFF7940CE).copy(alpha = 0.12f),
    memorialBorder = Color(0xFF7940CE).copy(alpha = 0.26f),
    selectedFill = Color(0xFF0288D1).copy(alpha = 0.14f),
    primaryText = Color(0xFF0F172A),
    subtleText = Color(0xFF475569),
    mutedText = Color(0xFF64748B),
    navBarBg = Color.White,
)

val LocalH2CalendarPalette = staticCompositionLocalOf { DarkH2CalendarPalette }

val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = AppDimensions.fontDisplayLarge,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = AppDimensions.fontTitleLarge,
        lineHeight = 26.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = AppDimensions.fontTitleMedium,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = AppDimensions.fontTitleSmall,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = AppDimensions.fontBodyLarge,
        lineHeight = 22.sp,
        letterSpacing = 0.25.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = AppDimensions.fontBodyMedium,
        lineHeight = 18.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = AppDimensions.fontBodySmall,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = AppDimensions.fontLabelLarge,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = AppDimensions.fontLabelMedium,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = AppDimensions.fontLabelSmall,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp
    )
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = AppDimensions.shapeSmall,
    medium = AppDimensions.shapeMedium,
    large = AppDimensions.shapeLarge,
    extraLarge = AppDimensions.shapeXLarge
)

@Composable
fun H2CalendarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkH2CalendarPalette else LightH2CalendarPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.oceanBlue,
            onPrimary = Color.White,
            primaryContainer = palette.oceanBlueSoft,
            onPrimaryContainer = palette.oceanBlueText,
            secondary = palette.memorialAccent,
            onSecondary = Color.White,
            secondaryContainer = palette.memorialSoft,
            onSecondaryContainer = palette.memorialAccent,
            background = palette.background,
            onBackground = palette.primaryText,
            surface = palette.cardBackground,
            onSurface = palette.primaryText,
            surfaceVariant = palette.chipBackground,
            onSurfaceVariant = palette.subtleText,
            outline = palette.cardBorder,
            outlineVariant = palette.oceanBlueBorder
        )
    } else {
        lightColorScheme(
            primary = palette.oceanBlue,
            onPrimary = Color.White,
            primaryContainer = palette.oceanBlueSoft,
            onPrimaryContainer = palette.oceanBlueText,
            secondary = palette.memorialAccent,
            onSecondary = Color.White,
            secondaryContainer = palette.memorialSoft,
            onSecondaryContainer = palette.memorialAccent,
            background = palette.background,
            onBackground = palette.primaryText,
            surface = palette.cardBackground,
            onSurface = palette.primaryText,
            surfaceVariant = palette.chipBackground,
            onSurfaceVariant = palette.subtleText,
            outline = palette.cardBorder,
            outlineVariant = palette.oceanBlueBorder
        )
    }

    CompositionLocalProvider(LocalH2CalendarPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
