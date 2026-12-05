/**
 * Material 3 Expressive `1.5.0` Fake OS Umbrella theme host (`ENG-EXP-REBUILD`, `INV-02`, `DEF-09`):
 * - Wraps `OsSkinMode.WhiteLightExpressive` in `MaterialExpressiveTheme` configured with
 *   `MotionScheme.expressive()`, expanded corner tokens (`20dp`, `32dp`, `48dp`), `*Emphasized`
 *   typography across `sans.ttf` / `serif.ttf` / `mono.ttf`, and `OsThemePolarity` color schemes
 *   (`SystemDynamic`, `ForceLight`, `ForceDark`, `CustomOverride(seedArgb)`);
 * - Switches `OsSkinMode.RetroWin95` to `#008080` / `#C0C0C0` / `#000080`, `0dp` corners, `pixel.ttf`,
 *   and `0ms` snap `MotionScheme`.
 *
 * Attribution:
 * - Jetpack Compose Material 3 Expressive (`MaterialExpressiveTheme`, `MaterialTheme`, `MotionScheme`,
 *   `Shapes`, `dynamicDarkColorScheme`, `dynamicLightColorScheme`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose/designsystems/material3`).
 */
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.chronicsynergy.withorwithoutit.ui.theme

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.chronicsynergy.withorwithoutit.os.ExpressiveTuningConfig
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.OsThemePolarity
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressiveMotionTokens
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressivePalette
import java.util.Locale

object PhoneColors {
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

/**
 * Expanded Material 3 Expressive `1.5.0` corner hierarchy (`20dp`, `32dp`, `48dp`).
 */
val ExpressiveOsShapes: Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)

/**
 * Sharp `0dp` corner tokens for `OsSkinMode.RetroWin95`.
 */
val RetroWin95Shapes: Shapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    largeIncreased = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp),
    extraLargeIncreased = RoundedCornerShape(0.dp),
    extraExtraLarge = RoundedCornerShape(0.dp),
)

val DarkPhoneColorScheme: ColorScheme = darkColorScheme(
    primary = PhoneColors.SignalActive,
    onPrimary = Color(0xFF041014),
    primaryContainer = Color(0xFF12323B),
    onPrimaryContainer = Color(0xFFB5F4F7),
    secondary = ExpressivePalette.VioletAurora,
    onSecondary = Color(0xFF170826),
    secondaryContainer = Color(0xFF2A1944),
    onSecondaryContainer = Color(0xFFEAD7FF),
    tertiary = ExpressivePalette.MintSignal,
    onTertiary = Color(0xFF041A13),
    background = PhoneColors.ScreenBg,
    onBackground = PhoneColors.PrimaryInk,
    surface = PhoneColors.ElevatedSurface,
    onSurface = PhoneColors.PrimaryInk,
    surfaceVariant = PhoneColors.SubtleSurface,
    onSurfaceVariant = PhoneColors.SecondaryInk,
    outline = PhoneColors.HairlineBorder,
    error = PhoneColors.SignalLost,
    onError = Color(0xFF2B0606),
)

val LightPhoneColorScheme: ColorScheme = lightColorScheme(
    primary = ExpressivePalette.DaylightSignalActive,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC5ECEF),
    onPrimaryContainer = Color(0xFF002023),
    secondary = Color(0xFF5A42A6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6DEFF),
    onSecondaryContainer = Color(0xFF1C0C4A),
    tertiary = Color(0xFF146B50),
    onTertiary = Color.White,
    background = ExpressivePalette.DaylightSurface,
    onBackground = Color(0xFF0E141F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0E141F),
    surfaceVariant = ExpressivePalette.DaylightGlassTint,
    onSurfaceVariant = Color(0xFF445166),
    outline = Color(0xFFBCC7D8),
    error = Color(0xFFB3261E),
    onError = Color.White,
)

val RetroWin95ColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF000080),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC0C0C0),
    onPrimaryContainer = Color.Black,
    secondary = Color(0xFF008080),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFDFDF),
    onSecondaryContainer = Color.Black,
    tertiary = Color(0xFF808080),
    onTertiary = Color.White,
    background = Color(0xFF008080),
    onBackground = Color.Black,
    surface = Color(0xFFC0C0C0),
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFDFDFDF),
    onSurfaceVariant = Color(0xFF222222),
    outline = Color(0xFF808080),
    error = Color(0xFF800000),
    onError = Color.White,
)

/**
 * Parses `#RRGGBB`, `RRGGBB`, or `#AARRGGBB` custom hex input into an opaque `0xFFRRGGBB` ARGB integer.
 */
fun parseCustomHexArgbOrNull(rawInput: String): Int? {
    val clean = rawInput.trim().removePrefix("#").removePrefix("0x").removePrefix("0X")
    val normalized = when (clean.length) {
        6 -> "FF$clean"
        8 -> clean
        else -> return null
    }
    if (!normalized.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
        return null
    }
    return runCatching {
        normalized.toLong(16).toInt() or 0xFF000000.toInt()
    }.getOrNull()
}

fun formatArgbAsHex(argb: Int): String =
    String.format(Locale.US, "#%06X", argb and 0x00FFFFFF)

/**
 * Derives a deterministic `OsThemePolarity.CustomOverride(seedArgb)` Material 3 `ColorScheme`
 * from any user-selected ARGB seed using HSV tonal shifts.
 */
fun buildCustomOverrideColorScheme(seedArgb: Int): ColorScheme {
    val opaqueSeed = seedArgb or 0xFF000000.toInt()
    val seedColor = Color(opaqueSeed)
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(opaqueSeed, hsv)

    val secondaryColor = Color(
        AndroidColor.HSVToColor(
            floatArrayOf(
                (hsv[0] + 42f) % 360f,
                (hsv[1] * 0.88f).coerceIn(0.25f, 1f),
                (hsv[2].coerceAtLeast(0.68f)).coerceIn(0.68f, 1f),
            )
        )
    )
    val tertiaryColor = Color(
        AndroidColor.HSVToColor(
            floatArrayOf(
                (hsv[0] + 150f) % 360f,
                (hsv[1] * 0.78f).coerceIn(0.20f, 0.95f),
                (hsv[2].coerceAtLeast(0.65f)).coerceIn(0.65f, 1f),
            )
        )
    )
    val primaryContainer = Color(
        AndroidColor.HSVToColor(
            floatArrayOf(
                hsv[0],
                (hsv[1] * 0.65f).coerceIn(0.18f, 0.75f),
                0.22f,
            )
        )
    )
    val surfaceContainer = Color(
        AndroidColor.HSVToColor(
            floatArrayOf(
                hsv[0],
                (hsv[1] * 0.28f).coerceIn(0.06f, 0.25f),
                0.10f,
            )
        )
    )
    val surfaceVariant = Color(
        AndroidColor.HSVToColor(
            floatArrayOf(
                hsv[0],
                (hsv[1] * 0.30f).coerceIn(0.08f, 0.28f),
                0.15f,
            )
        )
    )
    val outline = Color(
        AndroidColor.HSVToColor(
            floatArrayOf(
                hsv[0],
                (hsv[1] * 0.42f).coerceIn(0.14f, 0.45f),
                0.38f,
            )
        )
    )
    val onPrimary = if (seedColor.luminance() > 0.42f) Color(0xFF061014) else Color(0xFFF6FAFF)

    return darkColorScheme(
        primary = seedColor,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = Color(0xFFF2F7FF),
        secondary = secondaryColor,
        onSecondary = Color(0xFF0A0D14),
        tertiary = tertiaryColor,
        onTertiary = Color(0xFF061410),
        background = Color(0xFF06070B),
        onBackground = PhoneColors.PrimaryInk,
        surface = surfaceContainer,
        onSurface = PhoneColors.PrimaryInk,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = PhoneColors.SecondaryInk,
        outline = outline,
        error = PhoneColors.SignalLost,
        onError = Color(0xFF2B0606),
    )
}

@RequiresApi(Build.VERSION_CODES.S)
private object Api31DynamicColorHelper {
    fun resolve(context: Context, dark: Boolean): ColorScheme? = runCatching {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }.getOrNull()
}

fun resolveOsColorScheme(
    skinMode: OsSkinMode,
    polarity: OsThemePolarity,
    systemDark: Boolean,
    context: Context? = null,
    sdkInt: Int = Build.VERSION.SDK_INT,
): ColorScheme {
    if (skinMode == OsSkinMode.RetroWin95) {
        val customAccent = (polarity as? OsThemePolarity.CustomOverride)?.let { Color(it.seedArgb or 0xFF000000.toInt()) }
        return if (customAccent != null) {
            RetroWin95ColorScheme.copy(primary = customAccent)
        } else {
            RetroWin95ColorScheme
        }
    }

    return when (polarity) {
        OsThemePolarity.ForceDark -> DarkPhoneColorScheme
        OsThemePolarity.ForceLight -> LightPhoneColorScheme
        is OsThemePolarity.CustomOverride -> buildCustomOverrideColorScheme(polarity.seedArgb)
        OsThemePolarity.SystemDynamic -> {
            if (context != null && sdkInt >= Build.VERSION_CODES.S && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Api31DynamicColorHelper.resolve(context = context, dark = systemDark)
                    ?: if (systemDark) DarkPhoneColorScheme else LightPhoneColorScheme
            } else {
                if (systemDark) DarkPhoneColorScheme else LightPhoneColorScheme
            }
        }
    }
}

@Composable
fun FakePhoneTheme(
    skinMode: OsSkinMode = OsSkinMode.WhiteLightExpressive,
    themePolarity: OsThemePolarity = OsThemePolarity.ForceDark,
    expressiveTuning: ExpressiveTuningConfig = ExpressiveTuningConfig(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val colorScheme = remember(skinMode, themePolarity, systemDark, context) {
        resolveOsColorScheme(
            skinMode = skinMode,
            polarity = themePolarity,
            systemDark = systemDark,
            context = context,
        )
    }

    if (skinMode == OsSkinMode.RetroWin95) {
        MaterialTheme(
            colorScheme = colorScheme,
            motionScheme = ExpressiveMotionTokens.RetroWin95SnapMotionScheme,
            shapes = RetroWin95Shapes,
            typography = RetroWin95Typography,
            content = content,
        )
    } else {
        val motionScheme = remember(expressiveTuning) {
            if (expressiveTuning == ExpressiveTuningConfig()) {
                MotionScheme.expressive()
            } else {
                ExpressiveMotionTokens.tunedExpressiveMotionScheme(expressiveTuning)
            }
        }
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = motionScheme,
            shapes = ExpressiveOsShapes,
            typography = ExpressiveOsTypography,
            content = content,
        )
    }
}
