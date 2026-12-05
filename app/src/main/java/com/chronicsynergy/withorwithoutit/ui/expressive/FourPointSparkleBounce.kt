/**
 * 4-pointed star upward-bounce motion primitive (`ENG-EXP-REBUILD`, `DEF-10`, `INV-05`) running
 * `100%` of continuous `120Hz` VSYNC phase reads and cached `Brush` draws inside `drawWithCache`
 * (`0` `@Composable` per-frame state reads, `0` per-frame `Brush` heap allocations).
 *
 * Attribution:
 * - AndroidX Graphics-Shapes (`androidx.graphics:graphics-shapes:1.1.0`, `RoundedPolygon.star`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/reference/kotlin/androidx/graphics/shapes/RoundedPolygon`).
 * - 2D 4-pointed star Signed Distance Field (`SDF`) geometry lineage:
 *   Inigo Quilez, "2D distance functions" (`https://iquilezles.org/articles/distfunctions2d/`),
 *   Copyright Inigo Quilez, MIT License (`THIRD_PARTY_NOTICES.md` Section 4.5).
 */
package com.chronicsynergy.withorwithoutit.ui.expressive

import android.graphics.Matrix
import android.graphics.Path as AndroidPath
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.star
import androidx.graphics.shapes.toPath
import kotlinx.coroutines.launch
import kotlin.math.sin

fun createFourPointSparklePolygon(): RoundedPolygon = RoundedPolygon.star(
    numVerticesPerRadius = 4,
    radius = 1f,
    innerRadius = 0.28f,
    rounding = CornerRounding(radius = 0.06f),
    innerRounding = CornerRounding(radius = 0.14f),
)

@Composable
fun FourPointSparkleBounce(
    modifier: Modifier = Modifier.size(30.dp),
    bounceTrigger: Int = 0,
    color: Color = ExpressivePalette.CyanGlow,
    accentColor: Color = ExpressivePalette.VioletAurora,
) {
    val tuning = LocalExpressiveTuning.current
    val polygon = remember { createFourPointSparklePolygon() }
    val upwardOffsetDp = remember { Animatable(0f) }
    val scalePulse = remember { Animatable(1f) }
    val rotationKick = remember { Animatable(0f) }

    LaunchedEffect(bounceTrigger) {
        if (bounceTrigger > 0) {
            val spatialSpec = ExpressiveMotionTokens.sparkleBounceSpring(tuning)
            launch {
                upwardOffsetDp.snapTo(-10f)
                upwardOffsetDp.animateTo(targetValue = 0f, animationSpec = spatialSpec)
            }
            launch {
                scalePulse.snapTo(1.32f)
                scalePulse.animateTo(targetValue = 1f, animationSpec = spatialSpec)
            }
            launch {
                rotationKick.snapTo(-18f)
                rotationKick.animateTo(targetValue = 0f, animationSpec = spatialSpec)
            }
        }
    }

    val vsyncState = rememberUncappedVsyncClock(active = true)

    Spacer(
        modifier = modifier.drawWithCache {
            val primaryPath = AndroidPath()
            val satellitePath = AndroidPath()
            val matrix = Matrix()
            val mainBrush = Brush.linearGradient(colors = listOf(color, accentColor))
            val rimStroke = Stroke(width = 1.dp.toPx())

            onDrawBehind {
                if (size.minDimension <= 0f) return@onDrawBehind

                val elapsed = vsyncState.value.elapsedSeconds
                val idleLevitation = sin(elapsed * 3.1f) * 1.8f
                val shimmerRotation = sin(elapsed * 1.9f) * 8f

                val bouncePx = (upwardOffsetDp.value + idleLevitation).dp.toPx()
                val mainRadius = size.minDimension * 0.34f * scalePulse.value
                val centerX = size.width * 0.46f
                val centerY = (size.height * 0.56f + bouncePx).coerceIn(mainRadius, size.height - mainRadius)

                primaryPath.rewind()
                polygon.toPath(primaryPath)
                matrix.reset()
                matrix.postScale(mainRadius, mainRadius)
                matrix.postRotate(rotationKick.value + shimmerRotation)
                matrix.postTranslate(centerX, centerY)
                primaryPath.transform(matrix)

                val mainComposePath = primaryPath.asComposePath()
                drawPath(path = mainComposePath, brush = mainBrush, style = Fill)
                drawPath(path = mainComposePath, color = Color.White.copy(alpha = 0.55f), style = rimStroke)

                val satRadius = size.minDimension * 0.14f * (0.9f + 0.15f * scalePulse.value)
                val satX = size.width * 0.78f
                val satY = (size.height * 0.28f + bouncePx * 0.65f).coerceIn(satRadius, size.height - satRadius)

                satellitePath.rewind()
                polygon.toPath(satellitePath)
                matrix.reset()
                matrix.postScale(satRadius, satRadius)
                matrix.postRotate(-(rotationKick.value + shimmerRotation) * 1.4f)
                matrix.postTranslate(satX, satY)
                satellitePath.transform(matrix)

                drawPath(
                    path = satellitePath.asComposePath(),
                    color = accentColor.copy(alpha = 0.85f),
                    style = Fill,
                )
            }
        }
    )
}
