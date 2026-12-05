/**
 * Offline bundled font families (`INV-05`, `0` cloud font downloads; `7` offline `.ttf` binaries)
 * and Material 3 Expressive `1.5.0` `*Emphasized` typography hierarchy (`ENG-EXP-REBUILD`,
 * `ENG-FONT-M0`).
 *
 * Attribution:
 * - Jetpack Compose Material 3 `Typography` (`*Emphasized` scale) & `LineHeightStyle`:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - Bundled offline fonts (`THIRD_PARTY_NOTICES.md` Section 2):
 *   - `sans.ttf` (DejaVu Sans), `serif.ttf` (DejaVu Serif), `mono.ttf` (DejaVu Sans Mono):
 *     Bitstream Vera / Arev / DejaVu Public Domain Dedication;
 *   - `pixel.ttf` (DotGothic16): Fontworks Inc., SIL Open Font License 1.1 (`OFL-1.1`);
 *   - `handwritten.ttf` (Kristi): Birgit Pulk, SIL Open Font License 1.1 (`OFL-1.1`);
 *   - `sinscript.ttf` (Sinscript Regular): First-party CAD typeface (`U+E000`–`U+E07F` PUA);
 *   - `galactic.ttf` (Monocraft `v4.2.1` Standard Galactic subset `U+EB40`–`U+EB5F`):
 *     Copyright (c) 2022, Idrees Hassan (`https://github.com/IdreesInc/Monocraft`),
 *     SIL Open Font License 1.1 (`OFL-1.1`).
 */
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.chronicsynergy.withorwithoutit.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.chronicsynergy.withorwithoutit.R

val SinscriptFontFamily: FontFamily = FontFamily(Font(R.font.sinscript, FontWeight.Normal))

val GalacticFontFamily: FontFamily = FontFamily(Font(R.font.galactic, FontWeight.Normal))

/**
 * Shared line-height style for mixed `mono.ttf`, `sinscript.ttf`, and `galactic.ttf` terminal
 * spans (`Compose 1.13.0` `LineHeightStyle`), paired with `sinscript.ttf`'s `928/-236` vertical
 * metrics matched proportionally to `DejaVu Sans Mono`.
 */
val MixedTerminalLineHeightStyle: LineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Proportional,
    trim = LineHeightStyle.Trim.None,
)

object AppFontFamilies {
    val Serif: FontFamily = runCatching {
        FontFamily(Font(R.font.serif, FontWeight.Normal))
    }.getOrDefault(FontFamily.Serif)

    val Sans: FontFamily = runCatching {
        FontFamily(Font(R.font.sans, FontWeight.Normal))
    }.getOrDefault(FontFamily.SansSerif)

    val Mono: FontFamily = runCatching {
        FontFamily(Font(R.font.mono, FontWeight.Normal))
    }.getOrDefault(FontFamily.Monospace)

    val Pixel: FontFamily = runCatching {
        FontFamily(Font(R.font.pixel, FontWeight.Normal))
    }.getOrDefault(FontFamily.Monospace)

    val Handwritten: FontFamily = runCatching {
        FontFamily(Font(R.font.handwritten, FontWeight.Normal))
    }.getOrDefault(FontFamily.Cursive)

    val Sinscript: FontFamily = SinscriptFontFamily

    val Galactic: FontFamily = GalacticFontFamily

    fun forScriptFontKey(fontKey: String?): FontFamily = when (fontKey?.lowercase()) {
        "serif" -> Serif
        "sans" -> Sans
        "mono" -> Mono
        "pixel" -> Pixel
        "handwritten" -> Handwritten
        "sinscript" -> Sinscript
        "galactic" -> Galactic
        else -> Sans
    }
}

/**
 * Material 3 Expressive `1.5.0` typography scale populating all `15` baseline tokens and all `15`
 * `*Emphasized` tokens across bundled `serif.ttf` (`display*`), `sans.ttf` (`headline*`/`title*`/`body*`),
 * and `mono.ttf` (`label*`).
 */
val ExpressiveOsTypography: Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = AppFontFamilies.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 54.sp,
        lineHeight = 62.sp,
        letterSpacing = (-0.25).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = AppFontFamilies.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 44.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp,
    ),
    displaySmall = TextStyle(
        fontFamily = AppFontFamilies.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 26.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.25.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.2.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.25.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = AppFontFamilies.Mono,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.35.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = AppFontFamilies.Mono,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.45.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = AppFontFamilies.Mono,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
    ),
    displayLargeEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.5).sp,
    ),
    displayMediumEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 46.sp,
        lineHeight = 54.sp,
        letterSpacing = (-0.25).sp,
    ),
    displaySmallEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 38.sp,
        lineHeight = 46.sp,
        letterSpacing = (-0.15).sp,
    ),
    headlineLargeEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.2).sp,
    ),
    headlineMediumEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.15).sp,
    ),
    headlineSmallEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.1).sp,
    ),
    titleLargeEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
    ),
    titleMediumEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp,
    ),
    titleSmallEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLargeEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.2.sp,
    ),
    bodyMediumEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.2.sp,
    ),
    bodySmallEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.25.sp,
    ),
    labelLargeEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Mono,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.4.sp,
    ),
    labelMediumEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Mono,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
    ),
    labelSmallEmphasized = TextStyle(
        fontFamily = AppFontFamilies.Mono,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.55.sp,
    ),
)

/**
 * `OsSkinMode.RetroWin95` typography binding bundled `pixel.ttf` (`DotGothic16`, `OFL-1.1`) across
 * all `30` baseline and `*Emphasized` slots.
 */
val RetroWin95Typography: Typography = ExpressiveOsTypography.copy(
    displayLarge = ExpressiveOsTypography.displayLarge.copy(fontFamily = AppFontFamilies.Pixel),
    displayMedium = ExpressiveOsTypography.displayMedium.copy(fontFamily = AppFontFamilies.Pixel),
    displaySmall = ExpressiveOsTypography.displaySmall.copy(fontFamily = AppFontFamilies.Pixel),
    headlineLarge = ExpressiveOsTypography.headlineLarge.copy(fontFamily = AppFontFamilies.Pixel),
    headlineMedium = ExpressiveOsTypography.headlineMedium.copy(fontFamily = AppFontFamilies.Pixel),
    headlineSmall = ExpressiveOsTypography.headlineSmall.copy(fontFamily = AppFontFamilies.Pixel),
    titleLarge = ExpressiveOsTypography.titleLarge.copy(fontFamily = AppFontFamilies.Pixel),
    titleMedium = ExpressiveOsTypography.titleMedium.copy(fontFamily = AppFontFamilies.Pixel),
    titleSmall = ExpressiveOsTypography.titleSmall.copy(fontFamily = AppFontFamilies.Pixel),
    bodyLarge = ExpressiveOsTypography.bodyLarge.copy(fontFamily = AppFontFamilies.Pixel),
    bodyMedium = ExpressiveOsTypography.bodyMedium.copy(fontFamily = AppFontFamilies.Pixel),
    bodySmall = ExpressiveOsTypography.bodySmall.copy(fontFamily = AppFontFamilies.Pixel),
    labelLarge = ExpressiveOsTypography.labelLarge.copy(fontFamily = AppFontFamilies.Pixel),
    labelMedium = ExpressiveOsTypography.labelMedium.copy(fontFamily = AppFontFamilies.Pixel),
    labelSmall = ExpressiveOsTypography.labelSmall.copy(fontFamily = AppFontFamilies.Pixel),
    displayLargeEmphasized = ExpressiveOsTypography.displayLargeEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    displayMediumEmphasized = ExpressiveOsTypography.displayMediumEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    displaySmallEmphasized = ExpressiveOsTypography.displaySmallEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    headlineLargeEmphasized = ExpressiveOsTypography.headlineLargeEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    headlineMediumEmphasized = ExpressiveOsTypography.headlineMediumEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    headlineSmallEmphasized = ExpressiveOsTypography.headlineSmallEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    titleLargeEmphasized = ExpressiveOsTypography.titleLargeEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    titleMediumEmphasized = ExpressiveOsTypography.titleMediumEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    titleSmallEmphasized = ExpressiveOsTypography.titleSmallEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    bodyLargeEmphasized = ExpressiveOsTypography.bodyLargeEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    bodyMediumEmphasized = ExpressiveOsTypography.bodyMediumEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    bodySmallEmphasized = ExpressiveOsTypography.bodySmallEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    labelLargeEmphasized = ExpressiveOsTypography.labelLargeEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    labelMediumEmphasized = ExpressiveOsTypography.labelMediumEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
    labelSmallEmphasized = ExpressiveOsTypography.labelSmallEmphasized.copy(fontFamily = AppFontFamilies.Pixel),
)
