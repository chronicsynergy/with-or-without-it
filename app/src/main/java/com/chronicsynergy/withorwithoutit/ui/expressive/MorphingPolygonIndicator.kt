package com.chronicsynergy.withorwithoutit.ui.expressive

import android.graphics.Matrix
import android.graphics.Path as AndroidPath
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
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
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.circle
import androidx.graphics.shapes.pillStar
import androidx.graphics.shapes.star
import androidx.graphics.shapes.toPath
import kotlin.math.PI
import kotlin.math.sin

enum class ExpressivePolygonPreset {
    SCALLOPED_ORBIT,
    STARBURST_PULSE,
}

fun createExpressiveMorph(preset: ExpressivePolygonPreset): Morph {
    return when (preset) {
        ExpressivePolygonPreset.SCALLOPED_ORBIT -> {
            val scalloped = RoundedPolygon.star(
                numVerticesPerRadius = 12,
                radius = 1f,
                innerRadius = 0.78f,
                rounding = CornerRounding(radius = 0.28f),
                innerRounding = CornerRounding(radius = 0.28f),
            )
            val circle = RoundedPolygon.circle(
                numVertices = 12,
                radius = 1f,
            )
            Morph(start = scalloped, end = circle)
        }

        ExpressivePolygonPreset.STARBURST_PULSE -> {
            val starburst = RoundedPolygon.star(
                numVerticesPerRadius = 8,
                radius = 1f,
                innerRadius = 0.52f,
                rounding = CornerRounding(radius = 0.12f),
                innerRounding = CornerRounding(radius = 0.18f),
            )
            val softStar = RoundedPolygon.pillStar(
                width = 1.0f,
                height = 0.86f,
                numVerticesPerRadius = 8,
                innerRadiusRatio = 0.72f,
                rounding = CornerRounding(radius = 0.22f),
                innerRounding = CornerRounding(radius = 0.22f),
            )
            Morph(start = starburst, end = softStar)
        }
    }
}

@Composable
fun MorphingPolygonIndicator(
    modifier: Modifier = Modifier.size(28.dp),
    preset: ExpressivePolygonPreset = ExpressivePolygonPreset.SCALLOPED_ORBIT,
    primaryColor: Color = ExpressivePalette.CyanGlow,
    secondaryColor: Color = ExpressivePalette.VioletAurora,
    strokeOnly: Boolean = false,
) {
    val morph = remember(preset) { createExpressiveMorph(preset) }
    val androidPath = remember { AndroidPath() }
    val transformMatrix = remember { Matrix() }
    val vsync by rememberUncappedVsyncClock(active = true)

    val phase = vsync.elapsedSeconds
    val morphProgress = ((sin(phase * 2.4f - (PI.toFloat() * 0.5f)) + 1f) * 0.5f).coerceIn(0f, 1f)
    val rotationDegrees = (phase * 42f) % 360f

    Canvas(modifier = modifier) {
        if (size.minDimension <= 0f) return@Canvas

        androidPath.rewind()
        morph.toPath(progress = morphProgress, path = androidPath)

        val scale = size.minDimension * 0.44f
        transformMatrix.reset()
        transformMatrix.postScale(scale, scale)
        transformMatrix.postRotate(rotationDegrees)
        transformMatrix.postTranslate(size.width * 0.5f, size.height * 0.5f)
        androidPath.transform(transformMatrix)

        val composePath = androidPath.asComposePath()
        val brush = Brush.linearGradient(
            colors = listOf(primaryColor, secondaryColor),
        )

        if (strokeOnly) {
            drawPath(
                path = composePath,
                brush = brush,
                style = Stroke(width = 2.dp.toPx()),
            )
        } else {
            drawPath(
                path = composePath,
                brush = brush,
                alpha = 0.28f,
                style = Fill,
            )
            drawPath(
                path = composePath,
                brush = brush,
                style = Stroke(width = 1.6.dp.toPx()),
            )
        }
    }
}
