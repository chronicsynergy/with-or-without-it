package com.chronicsynergy.withorwithoutit.ui.expressive

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color

object ExpressiveMotionTokens {

    fun <T> spatialFastSpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    fun <T> spatialDefaultSpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = 700f,
    )

    fun <T> spatialSlowSpring(): SpringSpec<T> = spring(
        dampingRatio = 0.62f,
        stiffness = Spring.StiffnessLow,
    )

    val spatialBoundsSpring: SpringSpec<Rect> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = 650f,
        visibilityThreshold = Rect(0.5f, 0.5f, 0.5f, 0.5f),
    )

    fun <T> effectsFastSpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 1600f,
    )

    fun <T> effectsDefaultSpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 800f,
    )

    fun sparkleBounceSpring(): SpringSpec<Float> = spring(
        dampingRatio = 0.48f,
        stiffness = 520f,
    )
}

object ExpressivePalette {
    val CyanGlow = Color(0xFF5CE1E6)
    val IndigoPulse = Color(0xFF7B61FF)
    val VioletAurora = Color(0xFFB36BFF)
    val MintSignal = Color(0xFF52F2B8)
    val DeepObsidian = Color(0xFF050608)
    val GlassTint = Color(0xFF0D131F)
    val GlassRimLight = Color(0xFF385370)
    val LuminousBorderStops: List<Color> = listOf(
        CyanGlow,
        IndigoPulse,
        VioletAurora,
        MintSignal,
        CyanGlow,
    )
}
