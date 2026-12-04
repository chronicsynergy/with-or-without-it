package com.chronicsynergy.withorwithoutit.ui.expressive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

fun Modifier.luminousGradientBorder(
    shape: Shape,
    angleDegrees: Float,
    borderWidth: Dp = 1.5.dp,
    glowWidth: Dp = 6.dp,
    colors: List<Color> = ExpressivePalette.LuminousBorderStops,
    enabled: Boolean = true,
): Modifier = this.drawWithCache {
    if (!enabled || size.minDimension <= 0f || colors.size < 2) {
        return@drawWithCache onDrawWithContent {
            drawContent()
        }
    }

    val outline = shape.createOutline(size, layoutDirection, this)
    val crispStroke = Stroke(width = borderWidth.toPx())
    val midGlowStroke = Stroke(width = (borderWidth + glowWidth * 0.5f).toPx())
    val outerGlowStroke = Stroke(width = (borderWidth + glowWidth).toPx())
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val radius = hypot(size.width, size.height) * 0.52f

    onDrawWithContent {
        drawContent()

        val rad = angleDegrees * (PI.toFloat() / 180f)
        val dx = cos(rad) * radius
        val dy = sin(rad) * radius
        val gradientBrush = Brush.linearGradient(
            colors = colors,
            start = Offset(cx - dx, cy - dy),
            end = Offset(cx + dx, cy + dy),
        )

        drawOutline(
            outline = outline,
            brush = gradientBrush,
            alpha = 0.16f,
            style = outerGlowStroke,
        )
        drawOutline(
            outline = outline,
            brush = gradientBrush,
            alpha = 0.34f,
            style = midGlowStroke,
        )
        drawOutline(
            outline = outline,
            brush = gradientBrush,
            alpha = 0.96f,
            style = crispStroke,
        )
    }
}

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
    val vsync by rememberUncappedVsyncClock(active = true)
    val angleDegrees = (vsync.elapsedSeconds * 78f) % 360f

    Box(
        modifier = modifier
            .luminousGradientBorder(
                shape = shape,
                angleDegrees = angleDegrees,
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
