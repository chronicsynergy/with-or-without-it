/**
 * `Haze 2.1.0` live backdrop refraction glass containment surfaces (`ENG-EXP-REBUILD`, `INV-02`, `INV-03`).
 *
 * Replaces `100%` of legacy foreground-only blur fakes with genuine `dev.chrisbanes.haze:haze:2.1.0`
 * + `dev.chrisbanes.haze:haze-glass:2.1.0` backdrop sampling (`HazeInput.Sources(hazeState)` +
 * `Modifier.hazeGlass`) when `OsSkinMode.WhiteLightExpressive` is active, and applies `0` Haze blur
 * plus crisp `2dp` `win95BevelBorder` when `OsSkinMode.RetroWin95` is active.
 *
 * Attribution:
 * - Chris Banes `Haze` (`dev.chrisbanes.haze:haze:2.1.0`, `dev.chrisbanes.haze:haze-glass:2.1.0`;
 *   `HazeState`, `HazeInput.Sources`, `Modifier.hazeGlass`, `GlassStyle`, `OpticalSizeValue`):
 *   Copyright (C) Chris Banes, Apache License 2.0 (`https://github.com/chrisbanes/haze`).
 * - Jetpack Compose UI / Foundation / Semantics:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 */
package com.chronicsynergy.withorwithoutit.ui.expressive

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chronicsynergy.withorwithoutit.os.ExpressiveTuningConfig
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.hazeGlass

val LocalFakeOsHazeState = compositionLocalOf<HazeState?> { null }
val LocalOsSkinMode = compositionLocalOf { OsSkinMode.WhiteLightExpressive }
val LocalExpressiveTuning = compositionLocalOf { ExpressiveTuningConfig() }

val HazeGlassActiveSemanticsKey = SemanticsPropertyKey<Boolean>("HazeGlassActive")

enum class GlassRenderMode {
    API31_HARDWARE_RENDER_EFFECT,
    API29_TRANSLUCENT_TONAL_FALLBACK,
}

fun resolveGlassRenderMode(sdkInt: Int = Build.VERSION.SDK_INT): GlassRenderMode {
    return if (sdkInt >= Build.VERSION_CODES.S) {
        GlassRenderMode.API31_HARDWARE_RENDER_EFFECT
    } else {
        GlassRenderMode.API29_TRANSLUCENT_TONAL_FALLBACK
    }
}

/**
 * Applies genuine `Haze 2.1.0` `Modifier.hazeGlass(input = HazeInput.Sources(hazeState), ...)`
 * when `skinMode == OsSkinMode.WhiteLightExpressive` and a live `HazeState` is present.
 * Applies `0` Haze blur nodes when `skinMode == OsSkinMode.RetroWin95`.
 */
fun Modifier.expressiveHazeGlass(
    hazeState: HazeState?,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    skinMode: OsSkinMode = OsSkinMode.WhiteLightExpressive,
    blurRadius: Dp = 24.dp,
    tintColor: Color = ExpressivePalette.GlassTint,
    surfaceAlpha: Float = 0.72f,
    specularIntensity: Float = 0.55f,
    sdkInt: Int = Build.VERSION.SDK_INT,
): Modifier {
    if (skinMode == OsSkinMode.RetroWin95) {
        return this
    }
    if (hazeState == null || blurRadius <= 0.dp) {
        return this
    }
    val style = GlassStyle.regular.then {
        shape(shape)
        optics {
            copy(blurRadius = OpticalSizeValue.Fixed(blurRadius))
        }
        backgroundColor(tintColor.copy(alpha = surfaceAlpha.coerceIn(0f, 1f)))
        tint(tintColor.copy(alpha = (surfaceAlpha * 0.35f).coerceIn(0f, 0.55f)))
        specularIntensity(
            if (resolveGlassRenderMode(sdkInt) == GlassRenderMode.API31_HARDWARE_RENDER_EFFECT) {
                specularIntensity
            } else {
                specularIntensity * 0.5f
            }
        )
    }
    return this
        .semantics {
            set(HazeGlassActiveSemanticsKey, true)
        }
        .hazeGlass(
            input = HazeInput.Sources(hazeState),
            style = style,
        )
}

@Composable
fun FrostedGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    blurRadius: Dp = LocalExpressiveTuning.current.backdropBlurRadiusDp.dp,
    sdkInt: Int = Build.VERSION.SDK_INT,
    borderColor: Color = ExpressivePalette.GlassRimLight.copy(alpha = 0.44f),
    tintColor: Color = ExpressivePalette.GlassTint,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    hazeState: HazeState? = LocalFakeOsHazeState.current,
    skinMode: OsSkinMode = LocalOsSkinMode.current,
    content: @Composable BoxScope.() -> Unit,
) {
    if (skinMode == OsSkinMode.RetroWin95) {
        Box(
            modifier = modifier
                .background(Win95Palette.ChromeSilver)
                .win95BevelBorder(sunken = false)
                .padding(contentPadding),
            content = content,
        )
        return
    }

    val roundedShape = (shape as? RoundedCornerShape) ?: RoundedCornerShape(20.dp)
    val renderMode = resolveGlassRenderMode(sdkInt)
    val fallbackAlpha = if (renderMode == GlassRenderMode.API31_HARDWARE_RENDER_EFFECT) 0.72f else 0.90f

    val glassModifier = if (hazeState != null && blurRadius > 0.dp) {
        Modifier
            .expressiveHazeGlass(
                hazeState = hazeState,
                shape = roundedShape,
                skinMode = skinMode,
                blurRadius = blurRadius,
                tintColor = tintColor,
                surfaceAlpha = fallbackAlpha,
                sdkInt = sdkInt,
            )
            .clip(shape)
    } else {
        Modifier
            .clip(shape)
            .background(tintColor.copy(alpha = fallbackAlpha))
    }

    val borderModifier = if (borderColor != Color.Transparent) {
        Modifier.border(width = 1.dp, color = borderColor, shape = shape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(glassModifier)
            .then(borderModifier)
            .padding(contentPadding),
        content = content,
    )
}
