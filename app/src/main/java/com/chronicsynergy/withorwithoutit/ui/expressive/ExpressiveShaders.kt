/**
 * Continuous `120Hz` draw-phase `AGSL` `"Sleeping Spark"` wallpaper & 2D cellular Slot `22`
 * parity-erosion shaders (`ENG-EXP-REBUILD`, `DEF-08`, `DEF-10`, `INV-05`, `INV-06`).
 *
 * Render-Phase Discipline:
 * - `RuntimeShader` (`API 33+`) and its `ShaderBrush` are instantiated ONCE inside `remember`
 *   (`0` per-frame `ShaderBrush` or `Brush` allocations inside `@Composable` or `DrawScope`).
 * - Continuous `withFrameNanos` float seconds are read strictly inside `drawWithCache`
 *   (`onDrawBehind`) with `0` stepped time quantization and `0` 1D horizontal corruption stripes.
 * - Below `API 33` (or headless JVM), falls back to continuous float-interpolated procedural
 *   `Canvas` rendering driven by the exact same `ExpressiveTuningConfig` parameters.
 *
 * Attribution:
 * - Android Platform `android.graphics.RuntimeShader` (`AGSL`, `API 33+`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/develop/ui/views/graphics/agsl`).
 * - 2D Signed Distance Functions (`sdStar4` 4-pointed star and `sdRoundedBox` 2D cell aperture):
 *   Adapted from Inigo Quilez, "2D distance functions"
 *   (`https://iquilezles.org/articles/distfunctions2d/`), Copyright Inigo Quilez, MIT License
 *   (`THIRD_PARTY_NOTICES.md` Section 4.5).
 */
package com.chronicsynergy.withorwithoutit.ui.expressive

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.unit.dp
import com.chronicsynergy.withorwithoutit.os.ExpressiveTuningConfig
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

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

/**
 * Pure Kotlin mirror of Inigo Quilez's 2D 4-pointed star signed distance function (`sdStar4`),
 * used by the `< API 33` fallback and unit tests (`< 0f` inside star, `> 0f` outside).
 */
fun evaluateFourPointStarSdf2D(
    px: Float,
    py: Float,
    radius: Float,
    concavity: Float = 0.34f,
): Float {
    val ax = abs(px)
    val ay = abs(py)
    // Fold into first octant (y <= x)
    val fx = max(ax, ay)
    val fy = min(ax, ay)
    val tipX = radius.coerceAtLeast(0.001f)
    val tipY = 0f
    val inner = tipX * concavity.coerceIn(0.15f, 0.75f)
    val ex = inner - tipX
    val ey = inner - tipY
    val qx = fx - tipX
    val qy = fy - tipY
    val denom = (ex * ex + ey * ey).coerceAtLeast(1e-6f)
    val h = ((qx * ex + qy * ey) / denom).coerceIn(0f, 1f)
    val dx = qx - ex * h
    val dy = qy - ey * h
    val dist = sqrt(dx * dx + dy * dy)
    val cross = qx * ey - qy * ex
    return if (cross < 0f) -dist else dist
}

/**
 * Pure Kotlin mirror of the continuous `120Hz` 2D cellular Slot `22` parity-erosion field (`DEF-08`),
 * verifying continuous non-quantized float evolution and genuine 2D `(uvX, uvY)` spatial variation.
 */
fun evaluateSlot22ParityField2D(
    uvX: Float,
    uvY: Float,
    timeSeconds: Float,
    speed: Float = 1f,
    flicker: Float = 0.2f,
): Float {
    val gridCols = 7f
    val gridRows = 7f
    val gx = uvX.coerceIn(0f, 0.9999f) * gridCols
    val gy = uvY.coerceIn(0f, 0.9999f) * gridRows
    val cellX = kotlin.math.floor(gx)
    val cellY = kotlin.math.floor(gy)
    val lx = (gx - cellX) - 0.5f
    val ly = (gy - cellY) - 0.5f

    // Continuous 2D phase interference with zero stepped time truncation
    val t = timeSeconds * speed
    val waveA = sin(cellX * 2.13f + cellY * 3.47f + t * 2.4f)
    val waveB = cos(cellX * 3.91f - cellY * 1.83f - t * 1.9f)
    val cellEnergy = 0.5f + 0.25f * (waveA + waveB)

    // Inigo Quilez 2D rounded-box SDF per cell
    val halfExtent = 0.20f + 0.16f * cellEnergy * (0.65f + 0.35f * flicker)
    val qx = abs(lx) - halfExtent
    val qy = abs(ly) - halfExtent
    val outside = hypot(max(qx, 0f), max(qy, 0f))
    val inside = min(max(qx, qy), 0f)
    val sdf = outside + inside - 0.06f
    val mask = (1f - ((sdf + 0.04f) / 0.08f).coerceIn(0f, 1f))
    return (mask * (0.28f + 0.72f * cellEnergy) * (0.55f + 0.45f * flicker)).coerceIn(0f, 1f)
}

/**
 * `"Sleeping Spark"` full-viewport AGSL shader (`API 33+`):
 * - Dormant optical grain & Magic-Pointer magnetic refraction field at rest;
 * - Inigo Quilez 2D 4-pointed star (`sdStar4`) + incandescent white-light structural ignition (`DEF-10`);
 * - Adapts between Dark obsidian incandescent bloom and Light dense daylight glass.
 */
private const val SLEEPING_SPARK_AGSL = """
uniform float2 uResolution;
uniform float uTime;
uniform float2 uPointer;
uniform float uPointerIntensity;
uniform float uIgnition;
uniform float uIgnitionGain;
uniform float uSpeed;
uniform float uIsLight;

// Inigo Quilez 2D 4-pointed star SDF (https://iquilezles.org/articles/distfunctions2d/)
float sdStar4(float2 p, float r, float concavity) {
    float2 a = abs(p);
    float2 f = float2(max(a.x, a.y), min(a.x, a.y));
    float2 tip = float2(r, 0.0);
    float2 inn = float2(r * concavity, r * concavity);
    float2 e = inn - tip;
    float2 q = f - tip;
    float h = clamp(dot(q, e) / max(dot(e, e), 1e-5), 0.0, 1.0);
    float2 d = q - e * h;
    float s = (q.x * e.y - q.y * e.x) < 0.0 ? -1.0 : 1.0;
    return s * length(d);
}

half4 main(float2 fragCoord) {
    float2 res = max(uResolution, float2(1.0, 1.0));
    float2 uv = fragCoord / res;
    float aspect = res.x / res.y;
    float t = uTime * max(uSpeed, 0.1);

    // Continuous 120Hz dormant optical wave + Magic-Pointer field
    float2 pDelta = (uv - uPointer) * float2(aspect, 1.0);
    float pDist = length(pDelta);
    float pointerField = exp(-pDist * 3.1) * clamp(uPointerIntensity, 0.0, 2.0);
    float pointerRipple = 0.5 + 0.5 * sin(pDist * 14.0 - t * 2.6);

    float wave1 = sin(uv.x * 3.2 + t * 0.48 + cos(uv.y * 2.3 - t * 0.34));
    float wave2 = cos(uv.y * 3.8 - t * 0.39 + sin(uv.x * 2.6 + t * 0.25));
    float ribbon = clamp((wave1 * 0.5 + 0.5) * (wave2 * 0.5 + 0.5), 0.0, 1.0);

    // Subtle micro-grain dot matrix at rest
    float2 grid = fract(fragCoord / 20.0) - float2(0.5, 0.5);
    float dotDist = length(grid);
    float dotWave = 0.5 + 0.5 * sin(uv.x * 8.0 + uv.y * 6.0 - t * 1.25);
    float dotRadius = mix(0.045, 0.15, dotWave * ribbon);
    float grain = 1.0 - smoothstep(dotRadius - 0.035, dotRadius + 0.035, dotDist);

    // 4-pointed Inigo Quilez SDF star structural ignition
    float ignitionEnergy = clamp(uIgnition * max(uIgnitionGain, 0.0), 0.0, 2.0);
    float starRadius = mix(0.045, 0.26, clamp(ignitionEnergy, 0.0, 1.0));
    float rot = t * 0.55;
    float cs = cos(rot);
    float sn = sin(rot);
    float2 rotP = float2(pDelta.x * cs - pDelta.y * sn, pDelta.x * sn + pDelta.y * cs);
    float starSdf = sdStar4(rotP, starRadius, 0.34);
    float starCore = 1.0 - smoothstep(-0.008, 0.025, starSdf);
    float starHalo = exp(-max(starSdf, 0.0) * 14.0) * (0.28 + 0.72 * ignitionEnergy);

    float3 darkBase = float3(0.020, 0.024, 0.032);
    float3 lightBase = float3(0.950, 0.965, 0.985);
    float3 cyan = float3(0.16, 0.58, 0.64);
    float3 indigo = float3(0.28, 0.22, 0.62);
    float3 incandescent = float3(0.98, 0.99, 1.00);

    float3 spectral = mix(indigo, cyan, smoothstep(0.18, 0.86, uv.x + 0.22 * wave1));
    float vignette = smoothstep(1.22, 0.14, length(uv - float2(0.5, 0.42)));

    float3 darkCol = darkBase
        + spectral * (0.16 * ribbon * vignette * max(uPointerIntensity, 0.25))
        + spectral * (0.22 * pointerField * (0.65 + 0.35 * pointerRipple))
        + float3(0.32, 0.64, 0.74) * (grain * 0.06 * ribbon)
        + incandescent * (starCore * (0.18 + 0.82 * ignitionEnergy) + starHalo * 0.36);

    float3 lightTint = mix(float3(0.84, 0.91, 0.96), float3(0.88, 0.85, 0.98), ribbon);
    float3 lightCol = mix(lightBase, lightTint, 0.35 * vignette + 0.22 * pointerField)
        - float3(0.04, 0.05, 0.06) * (grain * 0.25)
        + float3(0.12, 0.14, 0.16) * (starCore * ignitionEnergy + starHalo * 0.25);

    float3 finalColor = mix(darkCol, lightCol, clamp(uIsLight, 0.0, 1.0));
    return half4(clamp(finalColor, 0.0, 1.0), 1.0);
}
"""

/**
 * Rebuilt 2D cellular Slot `22` parity-erosion AGSL shader (`API 33+`, `DEF-08`):
 * - `0` 1D horizontal stripes; `0` stepped time truncation;
 * - 2D `7x7` cellular lattice + Inigo Quilez `sdRoundedBox` aperture SDF + continuous `120Hz` 2D interference.
 */
private const val SLOT22_CELLULAR_PARITY_AGSL = """
uniform float2 uResolution;
uniform float uTime;
uniform float uSpeed;
uniform float uFlicker;

// Inigo Quilez 2D rounded-box SDF (https://iquilezles.org/articles/distfunctions2d/)
float sdRoundedBox(float2 p, float2 b, float r) {
    float2 q = abs(p) - b + float2(r, r);
    return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0, 0.0))) - r;
}

half4 main(float2 fragCoord) {
    float2 res = max(uResolution, float2(1.0, 1.0));
    float2 uv = fragCoord / res;
    float t = uTime * max(uSpeed, 0.2);

    float2 gridUv = uv * float2(7.0, 7.0);
    float2 cellId = floor(gridUv);
    float2 localUv = fract(gridUv) - float2(0.5, 0.5);

    // Continuous 2D wave interference across both X and Y cell axes
    float waveA = sin(cellId.x * 2.13 + cellId.y * 3.47 + t * 2.4);
    float waveB = cos(cellId.x * 3.91 - cellId.y * 1.83 - t * 1.9);
    float cellEnergy = 0.5 + 0.25 * (waveA + waveB);

    float2 warp = float2(
        sin(uv.y * 11.0 + t * 1.7) * 0.04 * (0.4 + uFlicker),
        cos(uv.x * 11.0 - t * 1.5) * 0.04 * (0.4 + uFlicker)
    );
    float halfExtent = 0.20 + 0.16 * cellEnergy * (0.65 + 0.35 * uFlicker);
    float boxSdf = sdRoundedBox(localUv + warp, float2(halfExtent, halfExtent), 0.06);
    float cellMask = 1.0 - smoothstep(-0.04, 0.04, boxSdf);

    float edgeDist = min(min(uv.x, 1.0 - uv.x), min(uv.y, 1.0 - uv.y));
    float frameMask = 1.0 - smoothstep(0.03, 0.22, edgeDist);

    float3 base = float3(0.035, 0.044, 0.064);
    float3 parityAccent = float3(0.30, 0.42, 0.58);
    float3 sparkAccent = float3(0.54, 0.72, 0.88);
    float3 col = base
        + parityAccent * (cellMask * cellEnergy * mix(0.32, 0.78, uFlicker))
        + sparkAccent * (frameMask * 0.26 + cellMask * smoothstep(0.72, 0.98, cellEnergy) * uFlicker * 0.45);
    float alpha = clamp(mix(0.34, 0.82, uFlicker) + frameMask * 0.20, 0.0, 0.94);
    return half4(clamp(col, 0.0, 1.0), alpha);
}
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private object Api33AgslShaderHelper {
    fun createShader(source: String): RuntimeShader? = runCatching {
        RuntimeShader(source)
    }.getOrNull()

    fun updateSleepingSparkUniforms(
        shader: RuntimeShader,
        width: Float,
        height: Float,
        elapsedSeconds: Float,
        pointerNormX: Float,
        pointerNormY: Float,
        pointerIntensity: Float,
        ignition: Float,
        ignitionGain: Float,
        speed: Float,
        isLight: Boolean,
    ): Boolean = runCatching {
        shader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        shader.setFloatUniform("uTime", elapsedSeconds)
        shader.setFloatUniform("uPointer", pointerNormX.coerceIn(0f, 1f), pointerNormY.coerceIn(0f, 1f))
        shader.setFloatUniform("uPointerIntensity", pointerIntensity.coerceIn(0f, 2f))
        shader.setFloatUniform("uIgnition", ignition.coerceIn(0f, 1f))
        shader.setFloatUniform("uIgnitionGain", ignitionGain.coerceIn(0f, 2f))
        shader.setFloatUniform("uSpeed", speed.coerceAtLeast(0.1f))
        shader.setFloatUniform("uIsLight", if (isLight) 1f else 0f)
        true
    }.getOrDefault(false)

    fun updateSlot22Uniforms(
        shader: RuntimeShader,
        width: Float,
        height: Float,
        elapsedSeconds: Float,
        speed: Float,
        flicker: Float,
    ): Boolean = runCatching {
        shader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        shader.setFloatUniform("uTime", elapsedSeconds)
        shader.setFloatUniform("uSpeed", speed.coerceAtLeast(0.2f))
        shader.setFloatUniform("uFlicker", flicker.coerceIn(0f, 1f))
        true
    }.getOrDefault(false)
}

/**
 * Full-viewport `"Sleeping Spark"` & Magic-Pointer wallpaper shader (`API 33+` `RuntimeShader`
 * with `< API 33` continuous float-interpolated procedural `Canvas` fallback).
 */
@Composable
fun SleepingSparkBackdrop(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    speed: Float = 1f,
    isLightPolarity: Boolean = false,
    pointerOffsetNormalizedProvider: () -> Offset = { Offset(0.5f, 0.42f) },
    ignitionProgressProvider: () -> Float = { 0f },
    tuning: ExpressiveTuningConfig = LocalExpressiveTuning.current,
    sdkInt: Int = Build.VERSION.SDK_INT,
) {
    val vsyncState = rememberUncappedVsyncClock(active = true)
    val useAgsl = resolveShaderRenderMode(sdkInt) == ShaderRenderMode.API33_AGSL_RUNTIME_SHADER &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    val agslShader = remember(useAgsl) {
        if (useAgsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Api33AgslShaderHelper.createShader(SLEEPING_SPARK_AGSL)
        } else {
            null
        }
    }
    val cachedShaderBrush = remember(agslShader) {
        agslShader?.let(::ShaderBrush)
    }

    val effectivePointerIntensity = (intensity * tuning.pointerFieldIntensity).coerceIn(0f, 2f)
    val effectiveIgnitionGain = tuning.whiteLightIgnitionGain.coerceIn(0f, 2f)

    Spacer(
        modifier = modifier.drawWithCache {
            val starPath = Path()
            val stepPx = 22.dp.toPx().coerceAtLeast(12f)
            val baseBg = if (isLightPolarity) ExpressivePalette.DaylightSurface else ExpressivePalette.DeepObsidian
            val orbPrimary = if (isLightPolarity) ExpressivePalette.DaylightSignalActive else ExpressivePalette.CyanGlow
            val orbSecondary = if (isLightPolarity) Color(0xFF6B53B8) else ExpressivePalette.IndigoPulse

            onDrawBehind {
                if (size.minDimension <= 0f) return@onDrawBehind
                val t = vsyncState.value.elapsedSeconds
                val pointerNorm = pointerOffsetNormalizedProvider()
                val ignition = ignitionProgressProvider().coerceIn(0f, 1f)

                if (agslShader != null && cachedShaderBrush != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val updated = Api33AgslShaderHelper.updateSleepingSparkUniforms(
                        shader = agslShader,
                        width = size.width,
                        height = size.height,
                        elapsedSeconds = t,
                        pointerNormX = pointerNorm.x,
                        pointerNormY = pointerNorm.y,
                        pointerIntensity = effectivePointerIntensity,
                        ignition = ignition,
                        ignitionGain = effectiveIgnitionGain,
                        speed = speed,
                        isLight = isLightPolarity,
                    )
                    if (updated) {
                        val drawn = runCatching {
                            drawRect(brush = cachedShaderBrush, size = size)
                            true
                        }.getOrDefault(false)
                        if (drawn) return@onDrawBehind
                    }
                }

                // API 29-32 (or headless JVM) continuous float-interpolated procedural Canvas fallback
                // Zero per-frame Brush allocations
                drawRect(color = baseBg, size = size)

                val ptrX = size.width * pointerNorm.x.coerceIn(0f, 1f)
                val ptrY = size.height * pointerNorm.y.coerceIn(0f, 1f)
                val orb1X = size.width * (0.30f + 0.14f * sin(t * 0.45f * speed))
                val orb1Y = size.height * (0.26f + 0.08f * cos(t * 0.35f * speed))
                val orb2X = size.width * (0.72f + 0.12f * cos(t * 0.38f * speed))
                val orb2Y = size.height * (0.68f + 0.10f * sin(t * 0.41f * speed))

                val fieldAlpha = (0.12f * effectivePointerIntensity).coerceIn(0f, 0.28f)
                drawCircle(
                    color = orbPrimary.copy(alpha = fieldAlpha),
                    radius = size.minDimension * 0.48f,
                    center = Offset(orb1X, orb1Y),
                )
                drawCircle(
                    color = orbSecondary.copy(alpha = fieldAlpha * 1.05f),
                    radius = size.minDimension * 0.52f,
                    center = Offset(orb2X, orb2Y),
                )
                drawCircle(
                    color = orbPrimary.copy(alpha = (0.14f * effectivePointerIntensity).coerceIn(0f, 0.30f)),
                    radius = size.minDimension * 0.28f,
                    center = Offset(ptrX, ptrY),
                )

                val maxCols = (size.width / stepPx).toInt().coerceAtMost(24)
                val maxRows = (size.height / stepPx).toInt().coerceAtMost(40)
                for (row in 0..maxRows) {
                    val y = row * stepPx + stepPx * 0.5f
                    for (col in 0..maxCols) {
                        val x = col * stepPx + stepPx * 0.5f
                        val wave = 0.5f + 0.5f * sin(col * 0.45f + row * 0.30f - t * 1.4f * speed)
                        val dotRadius = (0.65f + wave * 1.1f).dp.toPx()
                        drawCircle(
                            color = orbPrimary.copy(alpha = (0.03f + 0.05f * wave * effectivePointerIntensity).coerceIn(0f, 0.18f)),
                            radius = dotRadius,
                            center = Offset(x, y),
                        )
                    }
                }

                // 4-pointed star incandescent ignition pulse (DEF-10)
                val sparkEnergy = (ignition * effectiveIgnitionGain).coerceIn(0f, 1.5f)
                if (sparkEnergy > 0.02f) {
                    val outerR = size.minDimension * (0.05f + 0.12f * sparkEnergy.coerceAtMost(1f))
                    val innerR = outerR * 0.34f
                    val rotRad = t * 0.6f * speed
                    starPath.reset()
                    for (i in 0 until 8) {
                        val angle = rotRad + i * (PI.toFloat() / 4f)
                        val r = if (i % 2 == 0) outerR else innerR
                        val sx = ptrX + cos(angle) * r
                        val sy = ptrY + sin(angle) * r
                        if (i == 0) starPath.moveTo(sx, sy) else starPath.lineTo(sx, sy)
                    }
                    starPath.close()
                    drawPath(
                        path = starPath,
                        color = ExpressivePalette.IncandescentWhite.copy(alpha = (0.78f * sparkEnergy).coerceIn(0f, 0.92f)),
                    )
                }
            }
        }
    )
}

/**
 * Compatibility wrapper preserving `DarkAuroraHalftoneBackdrop` call sites while routing `100%`
 * of rendering through the rebuilt continuous `120Hz` `"Sleeping Spark"` shader.
 */
@Composable
fun DarkAuroraHalftoneBackdrop(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    isLightPolarity: Boolean = false,
    pointerOffsetNormalizedProvider: () -> Offset = { Offset(0.5f, 0.42f) },
    ignitionProgressProvider: () -> Float = { 0f },
    sdkInt: Int = Build.VERSION.SDK_INT,
) {
    SleepingSparkBackdrop(
        modifier = modifier,
        intensity = intensity,
        isLightPolarity = isLightPolarity,
        pointerOffsetNormalizedProvider = pointerOffsetNormalizedProvider,
        ignitionProgressProvider = ignitionProgressProvider,
        sdkInt = sdkInt,
    )
}

/**
 * Rebuilt 2D cellular Slot `22` parity-erosion backdrop (`DEF-08`, `0` 1D horizontal stripes,
 * `0` stepped time truncation, `0` per-frame `ShaderBrush` allocations).
 */
@Composable
fun Slot22GhostCorruptionBackdrop(
    modifier: Modifier = Modifier,
    isFlickering: Boolean = false,
    speed: Float = 1f,
    sdkInt: Int = Build.VERSION.SDK_INT,
) {
    val vsyncState = rememberUncappedVsyncClock(active = true)
    val useAgsl = resolveShaderRenderMode(sdkInt) == ShaderRenderMode.API33_AGSL_RUNTIME_SHADER &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    val agslShader = remember(useAgsl) {
        if (useAgsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Api33AgslShaderHelper.createShader(SLOT22_CELLULAR_PARITY_AGSL)
        } else {
            null
        }
    }
    val cachedShaderBrush = remember(agslShader) {
        agslShader?.let(::ShaderBrush)
    }

    Spacer(
        modifier = modifier.drawWithCache {
            val gridCount = 5
            val cellCornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())

            onDrawBehind {
                if (size.minDimension <= 0f) return@onDrawBehind
                val t = vsyncState.value.elapsedSeconds
                val flickerVal = if (isFlickering) 1f else 0.20f

                if (agslShader != null && cachedShaderBrush != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val updated = Api33AgslShaderHelper.updateSlot22Uniforms(
                        shader = agslShader,
                        width = size.width,
                        height = size.height,
                        elapsedSeconds = t,
                        speed = speed,
                        flicker = flickerVal,
                    )
                    if (updated) {
                        val drawn = runCatching {
                            drawRect(brush = cachedShaderBrush, size = size)
                            true
                        }.getOrDefault(false)
                        if (drawn) return@onDrawBehind
                    }
                }

                // API 29-32 (or headless JVM) continuous float-interpolated 2D cellular parity matrix fallback
                drawRect(
                    color = Color(0xFF0A0E16).copy(alpha = if (isFlickering) 0.78f else 0.38f),
                    size = size,
                )
                val cellW = size.width / gridCount
                val cellH = size.height / gridCount
                for (row in 0 until gridCount) {
                    val uvY = (row + 0.5f) / gridCount
                    for (col in 0 until gridCount) {
                        val uvX = (col + 0.5f) / gridCount
                        val energy = evaluateSlot22ParityField2D(
                            uvX = uvX,
                            uvY = uvY,
                            timeSeconds = t,
                            speed = speed,
                            flicker = flickerVal,
                        )
                        val pad = (1f - energy) * 0.24f
                        val drawW = (cellW * (0.76f - pad)).coerceAtLeast(2f)
                        val drawH = (cellH * (0.76f - pad)).coerceAtLeast(2f)
                        val left = col * cellW + (cellW - drawW) * 0.5f
                        val top = row * cellH + (cellH - drawH) * 0.5f
                        drawRoundRect(
                            color = Color(0xFF5D78A0).copy(alpha = (0.14f + 0.62f * energy).coerceIn(0f, 0.85f)),
                            topLeft = Offset(left, top),
                            size = Size(drawW, drawH),
                            cornerRadius = cellCornerRadius,
                        )
                    }
                }
            }
        }
    )
}
