/**
 * Material 3 Expressive `1.5.0` `35`-polygon `MaterialShapes` catalog and draw-phase `120Hz`
 * morphing polygon indicators for Quick Settings tiles and OS status badges (`ENG-EXP-REBUILD`,
 * `INV-05`, `0` `@Composable` per-frame state reads, `0` per-frame `Brush` allocations).
 *
 * Attribution:
 * - Jetpack Compose Material 3 Expressive `MaterialShapes` (`androidx.compose.material3:1.5.0`)
 *   and AndroidX Graphics-Shapes (`androidx.graphics:graphics-shapes:1.1.0`, `RoundedPolygon`,
 *   `Morph`, `toPath`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/reference/kotlin/androidx/compose/material3/MaterialShapes`).
 */
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.chronicsynergy.withorwithoutit.ui.expressive

import android.graphics.Matrix
import android.graphics.Path as AndroidPath
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath
import kotlin.math.PI
import kotlin.math.sin

/**
 * Full `35`-polygon `MaterialShapes` catalog provided by `androidx.compose.material3:material3:1.5.0`.
 */
val ALL_35_MATERIAL_SHAPES: List<RoundedPolygon> by lazy {
    listOf(
        MaterialShapes.Circle,
        MaterialShapes.Square,
        MaterialShapes.Slanted,
        MaterialShapes.Arch,
        MaterialShapes.Fan,
        MaterialShapes.Arrow,
        MaterialShapes.SemiCircle,
        MaterialShapes.Oval,
        MaterialShapes.Pill,
        MaterialShapes.Triangle,
        MaterialShapes.Diamond,
        MaterialShapes.ClamShell,
        MaterialShapes.Pentagon,
        MaterialShapes.Gem,
        MaterialShapes.Sunny,
        MaterialShapes.VerySunny,
        MaterialShapes.Cookie4Sided,
        MaterialShapes.Cookie6Sided,
        MaterialShapes.Cookie7Sided,
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Cookie12Sided,
        MaterialShapes.Ghostish,
        MaterialShapes.Clover4Leaf,
        MaterialShapes.Clover8Leaf,
        MaterialShapes.Burst,
        MaterialShapes.SoftBurst,
        MaterialShapes.Boom,
        MaterialShapes.SoftBoom,
        MaterialShapes.Flower,
        MaterialShapes.Puffy,
        MaterialShapes.PuffyDiamond,
        MaterialShapes.PixelCircle,
        MaterialShapes.PixelTriangle,
        MaterialShapes.Bun,
        MaterialShapes.Heart,
    )
}

enum class ExpressivePolygonPreset {
    SCALLOPED_ORBIT,
    STARBURST_PULSE,
}

fun createExpressiveMorph(preset: ExpressivePolygonPreset): Morph {
    return when (preset) {
        ExpressivePolygonPreset.SCALLOPED_ORBIT -> Morph(
            start = MaterialShapes.Cookie12Sided,
            end = MaterialShapes.Circle,
        )

        ExpressivePolygonPreset.STARBURST_PULSE -> Morph(
            start = MaterialShapes.SoftBurst,
            end = MaterialShapes.Sunny,
        )
    }
}

fun createMaterialShapeBadgeMorph(shapeIndex: Int): Morph {
    val shapes = ALL_35_MATERIAL_SHAPES
    val safeStart = shapes[shapeIndex.floorMod(shapes.size)]
    val safeEnd = shapes[(shapeIndex + 1).floorMod(shapes.size)]
    return Morph(start = safeStart, end = safeEnd)
}

private fun Int.floorMod(modulus: Int): Int = ((this % modulus) + modulus) % modulus

@Composable
fun MorphingPolygonIndicator(
    modifier: Modifier = Modifier.size(28.dp),
    preset: ExpressivePolygonPreset = ExpressivePolygonPreset.SCALLOPED_ORBIT,
    primaryColor: Color = ExpressivePalette.CyanGlow,
    secondaryColor: Color = ExpressivePalette.VioletAurora,
) {
    val morph = remember(preset) { createExpressiveMorph(preset) }
    val vsyncState = rememberUncappedVsyncClock(active = true)

    Spacer(
        modifier = modifier.drawWithCache {
            val androidPath = AndroidPath()
            val transformMatrix = Matrix()
            val cachedBrush = Brush.linearGradient(colors = listOf(primaryColor, secondaryColor))
            val stroke = Stroke(width = 1.6.dp.toPx())

            onDrawBehind {
                if (size.minDimension <= 0f) return@onDrawBehind
                val phase = vsyncState.value.elapsedSeconds
                val morphProgress = ((sin(phase * 2.4f - (PI.toFloat() * 0.5f)) + 1f) * 0.5f).coerceIn(0f, 1f)
                val rotationDegrees = (phase * 42f) % 360f

                androidPath.rewind()
                morph.toPath(progress = morphProgress, path = androidPath)

                // MaterialShapes polygons live in [0, 1] x [0, 1]; center at (0, 0) before scaling/rotating.
                val scale = size.minDimension * 0.88f
                transformMatrix.reset()
                transformMatrix.postTranslate(-0.5f, -0.5f)
                transformMatrix.postScale(scale, scale)
                transformMatrix.postRotate(rotationDegrees)
                transformMatrix.postTranslate(size.width * 0.5f, size.height * 0.5f)
                androidPath.transform(transformMatrix)

                val composePath = androidPath.asComposePath()
                drawPath(
                    path = composePath,
                    brush = cachedBrush,
                    alpha = 0.28f,
                    style = Fill,
                )
                drawPath(
                    path = composePath,
                    brush = cachedBrush,
                    style = stroke,
                )
            }
        }
    )
}

/**
 * Spatial-spring-driven `MaterialShapes` morph indicator used on Quick Settings tiles and OS
 * status badges in `OsSkinMode.WhiteLightExpressive`.
 */
@Composable
fun MaterialShapeStatusBadge(
    selected: Boolean,
    shapeIndex: Int,
    color: Color,
    modifier: Modifier = Modifier.size(10.dp),
) {
    val tuning = LocalExpressiveTuning.current
    val morph = remember(shapeIndex) { createMaterialShapeBadgeMorph(shapeIndex) }
    val progressState = animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = ExpressiveMotionTokens.spatialFastSpring(tuning),
        label = "material_shape_badge_morph",
    )

    Spacer(
        modifier = modifier.drawWithCache {
            val androidPath = AndroidPath()
            val transformMatrix = Matrix()
            val stroke = Stroke(width = 1.1.dp.toPx())

            onDrawBehind {
                if (size.minDimension <= 0f) return@onDrawBehind
                val progress = progressState.value.coerceIn(0f, 1f)
                androidPath.rewind()
                morph.toPath(progress = progress, path = androidPath)

                val scale = size.minDimension * 0.90f
                transformMatrix.reset()
                transformMatrix.postTranslate(-0.5f, -0.5f)
                transformMatrix.postScale(scale, scale)
                transformMatrix.postRotate(progress * 45f)
                transformMatrix.postTranslate(size.width * 0.5f, size.height * 0.5f)
                androidPath.transform(transformMatrix)

                val composePath = androidPath.asComposePath()
                if (selected) {
                    drawPath(path = composePath, color = color, style = Fill)
                } else {
                    drawPath(path = composePath, color = color.copy(alpha = 0.65f), style = stroke)
                }
            }
        }
    )
}
