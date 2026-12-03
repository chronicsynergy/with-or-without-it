package com.chronicsynergy.withorwithoutit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

object PhoneColors {
    val DesktopBackdrop = Color(0xFF020305)
    val PhoneBezel = Color(0xFF0A0D14)
    val PhoneBezelStroke = Color(0xFF232A38)
    val ScreenBg = Color(0xFF050608)
    val ElevatedSurface = Color(0xFF0D1118)
    val SubtleSurface = Color(0xFF131924)
    val HairlineBorder = Color(0xFF1F2736)
    val PrimaryInk = Color(0xFFE6ECF5)
    val SecondaryInk = Color(0xFF8A95A8)
    val DimInk = Color(0xFF4B5568)
    val GhostStroke = Color(0xFF232B3A)
    val GhostFlickerStroke = Color(0xFF56657F)
    val SignalActive = Color(0xFF5CE1E6)
    val SignalLost = Color(0xFFD96B6B)
}

private val DarkPhoneColorScheme = darkColorScheme(
    primary = PhoneColors.SignalActive,
    onPrimary = Color(0xFF041014),
    background = PhoneColors.ScreenBg,
    onBackground = PhoneColors.PrimaryInk,
    surface = PhoneColors.ElevatedSurface,
    onSurface = PhoneColors.PrimaryInk,
    surfaceVariant = PhoneColors.SubtleSurface,
    onSurfaceVariant = PhoneColors.SecondaryInk,
    error = PhoneColors.SignalLost,
)

private val DarkPhoneTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = AppFontFamilies.Mono,
        fontSize = 42.sp,
        letterSpacing = 2.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = AppFontFamilies.Mono,
        fontSize = 15.sp,
        letterSpacing = 1.2.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = AppFontFamilies.Mono,
        fontSize = 10.sp,
        letterSpacing = 0.8.sp,
    ),
)

@Composable
fun FakePhoneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkPhoneColorScheme,
        typography = DarkPhoneTypography,
        content = content,
    )
}
