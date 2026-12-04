package com.chronicsynergy.withorwithoutit.ui.expressive

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

enum class ShaderRenderMode {
    API33_AGSL_RUNTIME_SHADER,
    API29_CANVAS_GRADIENT_FALLBACK,
}

fun resolveShaderRenderMode(sdkInt: Int = Build.VERSION.SDK_INT): ShaderRenderMode {
    return if (sdkInt >= Build.VERSION_CODES.TIRAMISU) {
        ShaderRenderMode.API33_AGSL_RUNTIME_SHADER
    } else {
        ShaderRenderMode.API29_CANVAS_GRADIENT_FALLBACK
    }
}

private const val AURORA_HALFTONE_AGSL = """
uniform float2 uResolution;
uniform float uTime;
uniform float uIntensity;

half4 main(float2 fragCoord) {
    float2 res = max(uResolution, float2(1.0, 1.0));
    float2 uv = fragCoord / res;

    float wave1 = sin(uv.x * 3.4 + uTime * 0.55 + cos(uv.y * 2.1 - uTime * 0.35));
    float wave2 = cos(uv.y * 4.2 - uTime * 0.42 + sin(uv.x * 2.8 + uTime * 0.28));
    float ribbon = clamp((wave1 * 0.5 + 0.5) * (wave2 * 0.5 + 0.5), 0.0, 1.0);

    float2 grid = fract(fragCoord / 18.0) - float2(0.5, 0.5);
    float dotDist = length(grid);
    float dotWave = 0.5 + 0.5 * sin(uv.x * 9.0 + uv.y * 6.0 - uTime * 1.4);
    float dotRadius = mix(0.06, 0.20, dotWave * ribbon);
    float halftone = 1.0 - smoothstep(dotRadius - 0.04, dotRadius + 0.04, dotDist);

    float3 base = float3(0.020, 0.024, 0.032);
    float3 cyan = float3(0.11, 0.42, 0.46);
    float3 indigo = float3(0.20, 0.14, 0.48);
    float3 aurora = mix(indigo, cyan, smoothstep(0.2, 0.85, uv.x + 0.25 * wave1));

    float vignette = smoothstep(1.15, 0.15, length(uv - float2(0.5, 0.38)));
    float3 color = base + aurora * (0.24 * ribbon * vignette * uIntensity);
    color += float3(0.22, 0.55, 0.65) * (halftone * 0.10 * ribbon * uIntensity);

    return half4(clamp(color, 0.0, 1.0), 1.0);
}
"""

private const val GHOST_CORRUPTION_AGSL = """
uniform float2 uResolution;
uniform float uTime;
uniform float uFlicker;

half4 main(float2 fragCoord) {
    float2 res = max(uResolution, float2(1.0, 1.0));
    float2 uv = fragCoord / res;

    float band = floor(uv.y * 14.0);
    float noise = fract(sin(band * 43.17 + floor(uTime * 16.0) * 19.31) * 43758.5453);
    float shift = (noise - 0.5) * mix(0.04, 0.22, uFlicker);
    float scan = 0.5 + 0.5 * sin((uv.y + shift) * 42.0 + uTime * 9.0);
    float edgeDist = min(min(uv.x, 1.0 - uv.x), min(uv.y, 1.0 - uv.y));
    float borderMask = 1.0 - smoothstep(0.03, 0.24, edgeDist);

    float3 base = float3(0.035, 0.045, 0.068);
    float3 accent = float3(0.24, 0.34, 0.48);
    float glitchBar = smoothstep(0.76, 0.96, noise) * mix(0.20, 0.72, uFlicker);

    float3 col = base + accent * (borderMask * 0.42 + scan * 0.14 + glitchBar);
    float alpha = clamp(mix(0.32, 0.78, uFlicker) + borderMask * 0.22, 0.0, 0.92);
    return half4(clamp(col, 0.0, 1.0), alpha);
}
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private object Api33AgslShaderHelper {
    fun createShader(source: String): RuntimeShader? = runCatching {
        RuntimeShader(source)
    }.getOrNull()

    fun updateAuroraUniforms(
        shader: RuntimeShader,
        width: Float,
        height: Float,
        elapsedSeconds: Float,
        intensity: Float,
    ): Boolean = runCatching {
        shader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        shader.setFloatUniform("uTime", elapsedSeconds)
        shader.setFloatUniform("uIntensity", intensity)
        true
    }.getOrDefault(false)

    fun updateGhostUniforms(
        shader: RuntimeShader,
        width: Float,
        height: Float,
        elapsedSeconds: Float,
        flicker: Float,
    ): Boolean = runCatching {
        shader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        shader.setFloatUniform("uTime", elapsedSeconds)
        shader.setFloatUniform("uFlicker", flicker)
        true
    }.getOrDefault(false)
}

@Composable
fun DarkAuroraHalftoneBackdrop(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    sdkInt: Int = Build.VERSION.SDK_INT,
) {
    val vsync by rememberUncappedVsyncClock(active = true)
    val useAgsl = resolveShaderRenderMode(sdkInt) == ShaderRenderMode.API33_AGSL_RUNTIME_SHADER &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    val agslShader = remember(useAgsl) {
        if (useAgsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Api33AgslShaderHelper.createShader(AURORA_HALFTONE_AGSL)
        } else {
            null
        }
    }

    Canvas(modifier = modifier) {
        if (size.minDimension <= 0f) return@Canvas
        val t = vsync.elapsedSeconds

        if (agslShader != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val updated = Api33AgslShaderHelper.updateAuroraUniforms(
                shader = agslShader,
                width = size.width,
                height = size.height,
                elapsedSeconds = t,
                intensity = intensity,
            )
            if (updated) {
                val drawn = runCatching {
                    drawRect(brush = ShaderBrush(agslShader), size = size)
                    true
                }.getOrDefault(false)
                if (drawn) return@Canvas
            }
        }

        // API 29-32 (or headless JVM) Canvas gradient + halftone dot-wave fallback
        drawRect(color = ExpressivePalette.DeepObsidian, size = size)

        val orb1X = size.width * (0.30f + 0.16f * sin(t * 0.45f))
        val orb1Y = size.height * (0.24f + 0.08f * cos(t * 0.35f))
        val orb2X = size.width * (0.72f + 0.14f * cos(t * 0.38f))
        val orb2Y = size.height * (0.68f + 0.10f * sin(t * 0.41f))

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    ExpressivePalette.CyanGlow.copy(alpha = 0.16f * intensity),
                    Color.Transparent,
                ),
                center = Offset(orb1X, orb1Y),
                radius = size.maxDimension * 0.65f,
            ),
            size = size,
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    ExpressivePalette.IndigoPulse.copy(alpha = 0.18f * intensity),
                    Color.Transparent,
                ),
                center = Offset(orb2X, orb2Y),
                radius = size.maxDimension * 0.70f,
            ),
            size = size,
        )

        val stepPx = 18.dp.toPx().coerceAtLeast(10f)
        val maxCols = (size.width / stepPx).toInt().coerceAtMost(28)
        val maxRows = (size.height / stepPx).toInt().coerceAtMost(48)
        for (row in 0..maxRows) {
            val y = row * stepPx + stepPx * 0.5f
            for (col in 0..maxCols) {
                val x = col * stepPx + stepPx * 0.5f
                val wave = 0.5f + 0.5f * sin(col * 0.45f + row * 0.30f - t * 1.6f)
                val dotRadius = (0.7f + wave * 1.4f).dp.toPx()
                drawCircle(
                    color = ExpressivePalette.CyanGlow.copy(alpha = 0.04f + 0.06f * wave * intensity),
                    radius = dotRadius,
                    center = Offset(x, y),
                )
            }
        }
    }
}

@Composable
fun Slot22GhostCorruptionBackdrop(
    modifier: Modifier = Modifier,
    isFlickering: Boolean = false,
    sdkInt: Int = Build.VERSION.SDK_INT,
) {
    val vsync by rememberUncappedVsyncClock(active = true)
    val useAgsl = resolveShaderRenderMode(sdkInt) == ShaderRenderMode.API33_AGSL_RUNTIME_SHADER &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    val agslShader = remember(useAgsl) {
        if (useAgsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Api33AgslShaderHelper.createShader(GHOST_CORRUPTION_AGSL)
        } else {
            null
        }
    }

    Canvas(modifier = modifier) {
        if (size.minDimension <= 0f) return@Canvas
        val t = vsync.elapsedSeconds
        val flickerVal = if (isFlickering) 1f else 0.15f

        if (agslShader != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val updated = Api33AgslShaderHelper.updateGhostUniforms(
                shader = agslShader,
                width = size.width,
                height = size.height,
                elapsedSeconds = t,
                flicker = flickerVal,
            )
            if (updated) {
                val drawn = runCatching {
                    drawRect(brush = ShaderBrush(agslShader), size = size)
                    true
                }.getOrDefault(false)
                if (drawn) return@Canvas
            }
        }

        // API 29-32 (or headless JVM) Canvas scanline & corruption band fallback
        drawRect(
            color = Color(0xFF0A0E16).copy(alpha = if (isFlickering) 0.72f else 0.34f),
            size = size,
        )
        val bandCount = 7
        val bandHeight = size.height / bandCount
        for (i in 0 until bandCount) {
            val phase = sin(t * 7.5f + i * 2.1f)
            val jitterX = phase * (if (isFlickering) 5.dp.toPx() else 1.5.dp.toPx())
            val barAlpha = if (isFlickering) 0.36f else 0.14f
            drawRect(
                color = Color(0xFF4F6280).copy(alpha = barAlpha * (0.5f + 0.5f * phase)),
                topLeft = Offset(jitterX.coerceAtLeast(0f), i * bandHeight + bandHeight * 0.25f),
                size = Size((size.width - kotlin.math.abs(jitterX)).coerceAtLeast(2f), bandHeight * 0.38f),
            )
        }
    }
}
