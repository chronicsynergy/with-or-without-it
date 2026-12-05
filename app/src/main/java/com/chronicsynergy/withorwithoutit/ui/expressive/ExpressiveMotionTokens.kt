/**
 * Material 3 Expressive `1.5.0` Spatial vs. Effects spring physics tokens and `"Sleeping Spark"`
 * palette definitions (`ENG-EXP-REBUILD`, `DEF-09`, `INV-05`).
 *
 * Physics Partition:
 * - Spatial springs (`0.6f` fast / `0.8f` default & slow damping): geometry, bounds, offset,
 *   scale, and shape morph transitions ONLY.
 * - Effects springs (`1.0f` critical damping, `0.0f` overshoot): `alpha`, `color`, and elevation ONLY.
 * - `RetroWin95SnapMotionScheme`: `0ms` instant `snap()` specs when `OsSkinMode.RetroWin95` is active.
 *
 * Attribution:
 * - Jetpack Compose Animation (`Spring`, `SpringSpec`, `spring`, `snap`) and Material 3 Expressive
 *   (`MotionScheme`, `MotionScheme.expressive()`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose/animation`, `https://m3.material.io/`).
 */
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.chronicsynergy.withorwithoutit.ui.expressive

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.material3.MotionScheme
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import com.chronicsynergy.withorwithoutit.os.ExpressiveTuningConfig

object ExpressiveMotionTokens {

    const val SPATIAL_FAST_DAMPING: Float = 0.6f
    const val SPATIAL_DEFAULT_DAMPING: Float = 0.8f
    const val SPATIAL_SLOW_DAMPING: Float = 0.8f
    const val EFFECTS_CRITICAL_DAMPING: Float = Spring.DampingRatioNoBouncy // 1.0f (0.0f overshoot)

    const val SPATIAL_FAST_STIFFNESS: Float = 800f
    const val SPATIAL_DEFAULT_STIFFNESS: Float = 380f
    const val SPATIAL_SLOW_STIFFNESS: Float = 200f

    const val EFFECTS_FAST_STIFFNESS: Float = 3800f
    const val EFFECTS_DEFAULT_STIFFNESS: Float = 1600f
    const val EFFECTS_SLOW_STIFFNESS: Float = 800f

    /** Underdamped Spatial fast spring (`0.6f` default damping) for geometry/bounds/offset/morphs ONLY. */
    fun <T> spatialFastSpring(
        tuning: ExpressiveTuningConfig = ExpressiveTuningConfig(),
        visibilityThreshold: T? = null,
    ): SpringSpec<T> = spring(
        dampingRatio = tuning.spatialFastDamping.coerceIn(0.40f, 1.0f),
        stiffness = SPATIAL_FAST_STIFFNESS,
        visibilityThreshold = visibilityThreshold,
    )

    /** Underdamped Spatial default spring (`0.8f` default damping) for geometry/bounds/offset/morphs ONLY. */
    fun <T> spatialDefaultSpring(
        tuning: ExpressiveTuningConfig = ExpressiveTuningConfig(),
        visibilityThreshold: T? = null,
    ): SpringSpec<T> = spring(
        dampingRatio = tuning.spatialDefaultDamping.coerceIn(0.45f, 1.0f),
        stiffness = SPATIAL_DEFAULT_STIFFNESS,
        visibilityThreshold = visibilityThreshold,
    )

    /** Underdamped Spatial slow spring (`0.8f` default damping) for large container geometry/bounds morphs ONLY. */
    fun <T> spatialSlowSpring(
        tuning: ExpressiveTuningConfig = ExpressiveTuningConfig(),
        visibilityThreshold: T? = null,
    ): SpringSpec<T> = spring(
        dampingRatio = tuning.spatialSlowDamping.coerceIn(0.45f, 1.0f),
        stiffness = SPATIAL_SLOW_STIFFNESS,
        visibilityThreshold = visibilityThreshold,
    )

    /** Shared-element bounds Spatial spring (`0.8f` default damping). */
    val spatialBoundsSpring: SpringSpec<Rect> = spring(
        dampingRatio = SPATIAL_DEFAULT_DAMPING,
        stiffness = SPATIAL_DEFAULT_STIFFNESS,
        visibilityThreshold = Rect(0.5f, 0.5f, 0.5f, 0.5f),
    )

    fun spatialBoundsSpring(tuning: ExpressiveTuningConfig): SpringSpec<Rect> = spring(
        dampingRatio = tuning.spatialDefaultDamping.coerceIn(0.45f, 1.0f),
        stiffness = SPATIAL_DEFAULT_STIFFNESS,
        visibilityThreshold = Rect(0.5f, 0.5f, 0.5f, 0.5f),
    )

    /** Critically damped Effects fast spring (`1.0f` damping, `0.0f` overshoot) for `alpha`/color/elevation ONLY. */
    fun <T> effectsFastSpring(
        visibilityThreshold: T? = null,
    ): SpringSpec<T> = spring(
        dampingRatio = EFFECTS_CRITICAL_DAMPING,
        stiffness = EFFECTS_FAST_STIFFNESS,
        visibilityThreshold = visibilityThreshold,
    )

    /** Critically damped Effects default spring (`1.0f` damping, `0.0f` overshoot) for `alpha`/color/elevation ONLY. */
    fun <T> effectsDefaultSpring(
        visibilityThreshold: T? = null,
    ): SpringSpec<T> = spring(
        dampingRatio = EFFECTS_CRITICAL_DAMPING,
        stiffness = EFFECTS_DEFAULT_STIFFNESS,
        visibilityThreshold = visibilityThreshold,
    )

    /** Critically damped Effects slow spring (`1.0f` damping, `0.0f` overshoot) for `alpha`/color/elevation ONLY. */
    fun <T> effectsSlowSpring(
        visibilityThreshold: T? = null,
    ): SpringSpec<T> = spring(
        dampingRatio = EFFECTS_CRITICAL_DAMPING,
        stiffness = EFFECTS_SLOW_STIFFNESS,
        visibilityThreshold = visibilityThreshold,
    )

    /** Spatial bounce spring (`0.6f` fast damping) for 4-point star geometry/offset/scale bounce ONLY. */
    fun sparkleBounceSpring(
        tuning: ExpressiveTuningConfig = ExpressiveTuningConfig(),
    ): SpringSpec<Float> = spring(
        dampingRatio = tuning.spatialFastDamping.coerceIn(0.40f, 1.0f),
        stiffness = 620f,
    )

    /** `0ms` snap `MotionScheme` active whenever `OsSkinMode.RetroWin95` is selected. */
    val RetroWin95SnapMotionScheme: MotionScheme = object : MotionScheme {
        override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = snap(delayMillis = 0)
        override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = snap(delayMillis = 0)
        override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = snap(delayMillis = 0)
        override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = snap(delayMillis = 0)
        override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = snap(delayMillis = 0)
        override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = snap(delayMillis = 0)
    }

    /** Expressive `MotionScheme` bound to `ExpressiveTuningConfig` Spatial/Effects damping ratios. */
    fun tunedExpressiveMotionScheme(
        tuning: ExpressiveTuningConfig = ExpressiveTuningConfig(),
    ): MotionScheme = object : MotionScheme {
        override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = spatialDefaultSpring(tuning)
        override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = spatialFastSpring(tuning)
        override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = spatialSlowSpring(tuning)
        override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = effectsDefaultSpring()
        override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = effectsFastSpring()
        override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = effectsSlowSpring()
    }
}

object ExpressivePalette {
    val CyanGlow = Color(0xFF5CE1E6)
    val IndigoPulse = Color(0xFF7B61FF)
    val VioletAurora = Color(0xFFB36BFF)
    val MintSignal = Color(0xFF52F2B8)
    val DeepObsidian = Color(0xFF050608)
    val GlassTint = Color(0xFF0D131F)
    val GlassRimLight = Color(0xFF385370)

    // "Sleeping Spark" White-Light ignition & DEF-09 "SIM & Network" accent tokens
    val IncandescentWhite = Color(0xFFF9FBFF)
    val WarmSparkCore = Color(0xFFFFF4DC)
    val DaylightSurface = Color(0xFFF3F6FB)
    val DaylightGlassTint = Color(0xFFE7EEF8)
    val DaylightSignalActive = Color(0xFF006D77)
    val PresetAmber = Color(0xFFFFB347)
    val PresetEmerald = Color(0xFF52F2B8)

    val LuminousBorderStops: List<Color> = listOf(
        IncandescentWhite,
        CyanGlow,
        IndigoPulse,
        VioletAurora,
        MintSignal,
        IncandescentWhite,
    )

    val CustomSeedPresets: List<Pair<String, Int>> = listOf(
        "CYAN" to 0xFF5CE1E6.toInt(),
        "VIOLET" to 0xFFB36BFF.toInt(),
        "AMBER" to 0xFFFFB347.toInt(),
        "EMERALD" to 0xFF52F2B8.toInt(),
    )
}
