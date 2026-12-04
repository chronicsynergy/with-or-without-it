package com.chronicsynergy.withorwithoutit.ui.expressive

import android.graphics.Matrix
import android.graphics.Path as AndroidPath
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
    val polygon = remember { createFourPointSparklePolygon() }
    val primaryPath = remember { AndroidPath() }
    val satellitePath = remember { AndroidPath() }
    val matrix = remember { Matrix() }

    val upwardOffsetDp = remember { Animatable(0f) }
    val scalePulse = remember { Animatable(1f) }
    val rotationKick = remember { Animatable(0f) }

    LaunchedEffect(bounceTrigger) {
        if (bounceTrigger > 0) {
            launch {
                upwardOffsetDp.snapTo(-10f)
                upwardOffsetDp.animateTo(
                    targetValue = 0f,
                    animationSpec = ExpressiveMotionTokens.sparkleBounceSpring(),
                )
            }
            launch {
                scalePulse.snapTo(1.32f)
                scalePulse.animateTo(
                    targetValue = 1f,
                    animationSpec = ExpressiveMotionTokens.sparkleBounceSpring(),
                )
            }
            launch {
                rotationKick.snapTo(-18f)
                rotationKick.animateTo(
                    targetValue = 0f,
                    animationSpec = ExpressiveMotionTokens.sparkleBounceSpring(),
                )
            }
        }
    }

    val vsync by rememberUncappedVsyncClock(active = true)
    val idleLevitation = sin(vsync.elapsedSeconds * 3.1f) * 1.8f
    val shimmerRotation = sin(vsync.elapsedSeconds * 1.9f) * 8f

    Canvas(modifier = modifier) {
        if (size.minDimension <= 0f) return@Canvas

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

        val mainBrush = Brush.linearGradient(colors = listOf(color, accentColor))
        val mainComposePath = primaryPath.asComposePath()
        drawPath(path = mainComposePath, brush = mainBrush, style = Fill)
        drawPath(path = mainComposePath, color = Color.White.copy(alpha = 0.55f), style = Stroke(width = 1.dp.toPx()))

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
