package com.chronicsynergy.withorwithoutit.ui.expressive

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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

@RequiresApi(Build.VERSION_CODES.S)
private object Api31BlurRenderEffectHelper {
    fun createBlurEffect(radiusPx: Float): RenderEffect? {
        if (radiusPx <= 0.5f) return null
        return runCatching {
            AndroidRenderEffect.createBlurEffect(
                radiusPx,
                radiusPx,
                Shader.TileMode.DECAL,
            ).asComposeRenderEffect()
        }.getOrNull()
    }
}

fun Modifier.frostedBackdropBlur(
    blurRadius: Dp = 16.dp,
    sdkInt: Int = Build.VERSION.SDK_INT,
): Modifier {
    if (resolveGlassRenderMode(sdkInt) != GlassRenderMode.API31_HARDWARE_RENDER_EFFECT) {
        return this
    }
    if (blurRadius <= 0.dp) {
        return this
    }
    return this.graphicsLayer {
        val px = blurRadius.toPx()
        if (px > 0.5f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val effect = Api31BlurRenderEffectHelper.createBlurEffect(px)
            if (effect != null) {
                renderEffect = effect
            }
        }
    }
}

@Composable
fun FrostedGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    blurRadius: Dp = 16.dp,
    sdkInt: Int = Build.VERSION.SDK_INT,
    borderColor: Color = ExpressivePalette.GlassRimLight.copy(alpha = 0.44f),
    tintColor: Color = ExpressivePalette.GlassTint,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val renderMode = resolveGlassRenderMode(sdkInt)
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            borderColor,
            borderColor.copy(alpha = 0.18f),
        ),
    )

    Box(
        modifier = modifier
            .clip(shape)
            .border(width = 1.dp, brush = rimBrush, shape = shape),
    ) {
        if (renderMode == GlassRenderMode.API31_HARDWARE_RENDER_EFFECT) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .frostedBackdropBlur(blurRadius = blurRadius, sdkInt = sdkInt)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                tintColor.copy(alpha = 0.72f),
                                tintColor.copy(alpha = 0.84f),
                            ),
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.06f),
                                Color.Transparent,
                                ExpressivePalette.CyanGlow.copy(alpha = 0.04f),
                            ),
                        ),
                    ),
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                tintColor.copy(alpha = 0.90f),
                                tintColor.copy(alpha = 0.95f),
                            ),
                        ),
                    ),
            )
        }

        Box(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}
