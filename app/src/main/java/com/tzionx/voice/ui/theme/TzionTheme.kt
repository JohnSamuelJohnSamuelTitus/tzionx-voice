package com.tzionx.voice.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.jemcik.jemrec.ui.theme.JemRecTheme
import com.jemcik.jemrec.ui.theme.LightDark
import com.jemcik.jemrec.ui.theme.LookChoice

/**
 * TzionX Voice design tokens:
 * Premium Dark Navy & Charcoal Material 3 palette with an optional clean Light theme.
 */
@Immutable
data class TzionPalette(
    val navyDeep: Color,
    val navySurface: Color,
    val charcoalCard: Color,
    val charcoalElevated: Color,
    val accentCyan: Color,
    val accentIndigo: Color,
    val emerald: Color,
    val emeraldContainer: Color,
    val amber: Color,
    val amberContainer: Color,
    val coral: Color,
    val coralContainer: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val borderSubtle: Color,
)

private val TzionDarkPalette = TzionPalette(
    navyDeep = Color(0xFF070C17),
    navySurface = Color(0xFF0B1222),
    charcoalCard = Color(0xFF121A2B),
    charcoalElevated = Color(0xFF1A2438),
    accentCyan = Color(0xFF38BDF8),
    accentIndigo = Color(0xFF818CF8),
    emerald = Color(0xFF34D399),
    emeraldContainer = Color(0xFF0B3B2B),
    amber = Color(0xFFFBBF24),
    amberContainer = Color(0xFF3D2A07),
    coral = Color(0xFFF87171),
    coralContainer = Color(0xFF451419),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    borderSubtle = Color(0xFF23304A),
)

private val TzionLightPalette = TzionPalette(
    navyDeep = Color(0xFFF3F6FB),
    navySurface = Color(0xFFF8FAFC),
    charcoalCard = Color(0xFFFFFFFF),
    charcoalElevated = Color(0xFFEFF4FA),
    accentCyan = Color(0xFF0284C7),
    accentIndigo = Color(0xFF4F46E5),
    emerald = Color(0xFF059669),
    emeraldContainer = Color(0xFFD1FAE5),
    amber = Color(0xFFD97706),
    amberContainer = Color(0xFFFEF3C7),
    coral = Color(0xFFDC2626),
    coralContainer = Color(0xFFFEE2E2),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    borderSubtle = Color(0xFFD8E1EE),
)

val LocalTzionPalette = staticCompositionLocalOf { TzionDarkPalette }

object TzionColors {
    val palette: TzionPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalTzionPalette.current
}

private val TzionDarkScheme = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF061B2A),
    primaryContainer = Color(0xFF153759),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = Color(0xFF818CF8),
    onSecondary = Color(0xFF131538),
    secondaryContainer = Color(0xFF232954),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF052E1E),
    tertiaryContainer = Color(0xFF0B3B2B),
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = Color(0xFF070C17),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF0B1222),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF172135),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF060A13),
    surfaceContainerLow = Color(0xFF0E1628),
    surfaceContainer = Color(0xFF121A2B),
    surfaceContainerHigh = Color(0xFF1A2438),
    surfaceContainerHighest = Color(0xFF23304A),
    outline = Color(0xFF3B4B6B),
    outlineVariant = Color(0xFF23304A),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF451419),
    onErrorContainer = Color(0xFFFECACA),
)

private val TzionLightScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = Color(0xFF4F46E5),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF1E1B4B),
    tertiary = Color(0xFF059669),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF064E3B),
    background = Color(0xFFF3F6FB),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF8FAFC),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEFF4FA),
    surfaceContainerHighest = Color(0xFFE2E8F0),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
)

private val TzionTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp,
    ),
)

@Composable
fun TzionVoiceTheme(
    lookChoice: LookChoice,
    content: @Composable () -> Unit,
) {
    val isDark = when (lookChoice.lightDark) {
        LightDark.DARK -> true
        LightDark.LIGHT -> false
        LightDark.PHONE -> isSystemInDarkTheme()
    }
    val palette = if (isDark) TzionDarkPalette else TzionLightPalette
    val scheme = if (isDark) TzionDarkScheme else TzionLightScheme

    JemRecTheme(lookChoice) {
        CompositionLocalProvider(LocalTzionPalette provides palette) {
            MaterialTheme(
                colorScheme = scheme,
                typography = TzionTypography,
                content = content,
            )
        }
    }
}
