/**
 * Specular meniscus borders built with `androidx.compose.ui.graphics.LayerOutsets`,
 * `Modifier.dropShadow`, `Modifier.innerShadow`, and cached draw-phase (`drawWithCache`)
 * directional specular highlights (`ENG-EXP-REBUILD`, `INV-05`, `0` concentric outline loops,
 * `0` per-frame `Brush` or `ShaderBrush` heap allocations).
 *
 * Attribution:
 * - Jetpack Compose UI & UI Graphics `1.13.0` (`LayerOutsets`, `Modifier.dropShadow`,
 *   `Modifier.innerShadow`, `Modifier.drawWithCache`, `ShaderBrush`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose/graphics/draw/shadows`).
 */
package com.chronicsynergy.withorwithoutit.ui.expressive

import android.graphics.Matrix
import android.graphics.SweepGradient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LayerOutsets
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Draw-phase directional specular meniscus border using `LayerOutsets` + `Modifier.dropShadow` +
 * `Modifier.innerShadow` + a single cached `SweepGradient` `ShaderBrush` rotated strictly via
 * `Matrix.setRotate` inside `onDrawWithContent` (`0` concentric loops, `0` per-frame allocations).
 */
fun Modifier.luminousGradientBorder(
    shape: Shape,
    angleDegreesProvider: () -> Float,
    borderWidth: Dp = 1.5.dp,
    glowWidth: Dp = 6.dp,
    colors: List<Color> = ExpressivePalette.LuminousBorderStops,
    enabled: Boolean = true,
): Modifier {
    if (!enabled || colors.size < 2) {
        return this
    }
    val outerShadowColor = colors.firstOrNull { it != ExpressivePalette.IncandescentWhite } ?: colors.first()
    val innerRimColor = Color.White

    return this
        .graphicsLayer {
            outsets = LayerOutsets(glowWidth.coerceAtLeast(2.dp))
        }
        .dropShadow(shape = shape) {
            radius = glowWidth.toPx().coerceAtLeast(1f)
            spread = 0.5.dp.toPx()
            color = outerShadowColor
            alpha = 0.30f
            offset = Offset(0f, 1.5.dp.toPx())
        }
        .innerShadow(shape = shape) {
            radius = (borderWidth * 1.6f).toPx().coerceAtLeast(1f)
            spread = 0f
            color = innerRimColor
            alpha = 0.34f
            offset = Offset(0f, 0.75.dp.toPx())
        }
        .drawWithCache {
            if (size.minDimension <= 0f) {
                return@drawWithCache onDrawWithContent {
                    drawContent()
                }
            }

            val outline = shape.createOutline(size, layoutDirection, this)
            val crispStroke = Stroke(width = borderWidth.toPx().coerceAtLeast(1f))
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val argbStops = IntArray(colors.size) { idx -> colors[idx].toArgb() }
            val sweepShader = SweepGradient(cx, cy, argbStops, null)
            val shaderMatrix = Matrix()
            val cachedBrush = ShaderBrush(sweepShader)

            onDrawWithContent {
                drawContent()
                shaderMatrix.setRotate(angleDegreesProvider(), cx, cy)
                sweepShader.setLocalMatrix(shaderMatrix)
                drawOutline(
                    outline = outline,
                    brush = cachedBrush,
                    alpha = 0.94f,
                    style = crispStroke,
                )
            }
        }
}

/**
 * Static-angle overload delegating to the draw-phase `angleDegreesProvider` specular meniscus border.
 */
fun Modifier.luminousGradientBorder(
    shape: Shape,
    angleDegrees: Float,
    borderWidth: Dp = 1.5.dp,
    glowWidth: Dp = 6.dp,
    colors: List<Color> = ExpressivePalette.LuminousBorderStops,
    enabled: Boolean = true,
): Modifier = luminousGradientBorder(
    shape = shape,
    angleDegreesProvider = { angleDegrees },
    borderWidth = borderWidth,
    glowWidth = glowWidth,
    colors = colors,
    enabled = enabled,
)

@Composable
fun LuminousGradientPill(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    borderWidth: Dp = 1.5.dp,
    glowWidth: Dp = 6.dp,
    colors: List<Color> = ExpressivePalette.LuminousBorderStops,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val vsyncState = rememberUncappedVsyncClock(active = true)

    Box(
        modifier = modifier
            .luminousGradientBorder(
                shape = shape,
                angleDegreesProvider = { (vsyncState.value.elapsedSeconds * 78f) % 360f },
                borderWidth = borderWidth,
                glowWidth = glowWidth,
                colors = colors,
            )
            .clip(shape)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
        content = content,
    )
}
