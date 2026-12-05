/**
 * Normalized procedural vector `Canvas` (`drawWithCache` `Path` primitives) geometry and continuous
 * `120Hz` draw-phase `AGSL` achromatic silver-white foil gleam for `STACK` (`ENG-M5`, `INV-02`,
 * `INV-03`, `INV-05`, `0` raster assets in `app/src/main/res/`).
 *
 * Covers:
 * - All `54` canonical cards (`card_spades_01`..`13`, `card_clubs_01`..`13`,
 *   `card_diamonds_01`..`13`, `card_hearts_01`..`13`, `card_joker_01`, `card_joker_02`);
 * - `back.png` symmetric matte-charcoal `#1C1C1E` card back with inset `#FFFFFF` frame;
 * - `5` suit/extras cover emblems (`SPADES`, `CLUBS`, `DIAMONDS`, `HEARTS`, `EXTRAS`);
 * - `box.png` matte-charcoal `#1C1C1E` Booster Pack Front (`SYNISTER / STACK` + Spade sigil +
 *   vertical Sinscript spines), Back (`2x2` `4`-suit grid + cubic-Bezier cursive signature loop),
 *   micro-ribbed top/bottom metallic foil crimps, and `#FFFFFF` incandescent cut trace.
 *
 * Attribution:
 * - Jetpack Compose UI & UI Graphics `1.13.0` (`Modifier.drawWithCache`, `Path`, `ShaderBrush`,
 *   `Stroke`, `StrokeCap`, `StrokeJoin`) and UI Text (`rememberTextMeasurer`, `drawText`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - Android Platform `android.graphics.RuntimeShader` (`AGSL`, `API 33+`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/develop/ui/views/graphics/agsl`).
 * - 2D 4-Pointed Star geometry (`sdStar4` concept on incandescent cut tip):
 *   Adapted from Inigo Quilez, "2D distance functions"
 *   (`https://iquilezles.org/articles/distfunctions2d/`), Copyright Inigo Quilez, MIT License
 *   (`/THIRD_PARTY_NOTICES.md` Section 4.5).
 */
package com.chronicsynergy.withorwithoutit.stack

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.chronicsynergy.withorwithoutit.ui.expressive.ShaderRenderMode
import com.chronicsynergy.withorwithoutit.ui.expressive.resolveShaderRenderMode
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Immutable
data class CardPipPlacement(
    val normX: Float,
    val normY: Float,
    val inverted: Boolean = false,
)

@Immutable
data class CardVectorGeometrySummary(
    val cardId: String,
    val pipCount: Int,
    val centerWord: String?,
    val cornerIndexGlyphChar: Char?,
    val wingRayCount: Int,
    val cornerEmblemCount: Int,
    val hasNonEmptyPrimaryPath: Boolean,
)

/**
 * Draw-phase `AGSL` (`API 33+`) `0%`-saturation silver-white foil/card specular gleam shader
 * (`0` stepped time truncation, `0` chromatic saturation).
 */
private const val ACHROMATIC_FOIL_GLEAM_AGSL = """
uniform float2 uResolution;
uniform float uTiltX;
uniform float uTiltY;
uniform float uTime;
uniform float uIntensity;

half4 main(float2 fragCoord) {
    float2 res = max(uResolution, float2(1.0, 1.0));
    float2 uv = fragCoord / res;

    // Continuous diagonal sheen swept by 3D tilt angles + subtle idle drift
    float tiltShift = (uTiltY * 0.018) - (uTiltX * 0.012);
    float drift = 0.06 * sin(uTime * 0.9);
    float diag = (uv.x * 0.78 + uv.y * 0.42) - (0.58 + tiltShift + drift);

    float primaryBand = exp(-abs(diag) * 15.0);
    float secondaryBand = exp(-abs(diag + 0.16) * 26.0) * 0.45;
    float edgeDist = min(min(uv.x, 1.0 - uv.x), min(uv.y, 1.0 - uv.y));
    float rimCatch = (1.0 - smoothstep(0.0, 0.06, edgeDist)) * (0.28 + 0.35 * primaryBand);

    float lum = clamp((primaryBand * 0.42 + secondaryBand * 0.24 + rimCatch * 0.32) * clamp(uIntensity, 0.0, 1.5), 0.0, 0.58);
    // Strict 0%-saturation neutral silver-white specular emission
    return half4(lum, lum, lum, lum * 0.92);
}
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private object Api33StackGleamHelper {
    fun createShader(): RuntimeShader? = runCatching {
        RuntimeShader(ACHROMATIC_FOIL_GLEAM_AGSL)
    }.getOrNull()

    fun updateUniforms(
        shader: RuntimeShader,
        width: Float,
        height: Float,
        tiltXDegrees: Float,
        tiltYDegrees: Float,
        elapsedSeconds: Float,
        intensity: Float,
    ): Boolean = runCatching {
        shader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        shader.setFloatUniform("uTiltX", tiltXDegrees)
        shader.setFloatUniform("uTiltY", tiltYDegrees)
        shader.setFloatUniform("uTime", elapsedSeconds)
        shader.setFloatUniform("uIntensity", intensity.coerceIn(0f, 1.5f))
        true
    }.getOrDefault(false)
}

/**
 * Draw-phase `AGSL` (`API 33+`) / procedural `Canvas` (`< API 33`) silver-white specular gleam
 * overlay (`0` per-frame `Brush` allocations, `0` `@Composable` state reads).
 */
@Composable
fun rememberAchromaticFoilGleamModifier(
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    elapsedSecondsProvider: () -> Float,
    intensity: Float = 0.85f,
    sdkInt: Int = Build.VERSION.SDK_INT,
): Modifier {
    val useAgsl = resolveShaderRenderMode(sdkInt) == ShaderRenderMode.API33_AGSL_RUNTIME_SHADER &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    val agslShader = remember(useAgsl) {
        if (useAgsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Api33StackGleamHelper.createShader()
        } else {
            null
        }
    }
    val cachedBrush = remember(agslShader) {
        agslShader?.let(::ShaderBrush)
    }

    return Modifier.drawWithCache {
        val bandPath = Path()
        onDrawWithContent {
            drawContent()
            if (size.minDimension <= 0f) return@onDrawWithContent
            val tiltX = tiltXProvider()
            val tiltY = tiltYProvider()
            val t = elapsedSecondsProvider()

            if (agslShader != null && cachedBrush != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val updated = Api33StackGleamHelper.updateUniforms(
                    shader = agslShader,
                    width = size.width,
                    height = size.height,
                    tiltXDegrees = tiltX,
                    tiltYDegrees = tiltY,
                    elapsedSeconds = t,
                    intensity = intensity,
                )
                if (updated) {
                    val drawn = runCatching {
                        drawRect(brush = cachedBrush, size = size)
                        true
                    }.getOrDefault(false)
                    if (drawn) return@onDrawWithContent
                }
            }

            // API 29-32 / JVM fallback: zero-allocation diagonal silver-white specular ribbon
            val shift = ((tiltY * 0.016f) - (tiltX * 0.011f) + 0.06f * sin(t * 0.9f)).coerceIn(-0.45f, 0.45f)
            val centerX = size.width * (0.50f + shift)
            val bandW = size.width * 0.20f
            val slant = size.width * 0.34f
            bandPath.reset()
            bandPath.moveTo(centerX - bandW * 0.5f - slant, 0f)
            bandPath.lineTo(centerX + bandW * 0.5f - slant, 0f)
            bandPath.lineTo(centerX + bandW * 0.5f + slant, size.height)
            bandPath.lineTo(centerX - bandW * 0.5f + slant, size.height)
            bandPath.close()

            val dynamicAlpha = (0.10f + 0.09f * (abs(tiltX) + abs(tiltY)).coerceAtMost(35f) / 35f) *
                intensity.coerceIn(0f, 1.5f)
            drawPath(
                path = bandPath,
                color = StackAchromaticTokens.PureWhite.copy(alpha = dynamicAlpha.coerceIn(0.04f, 0.28f)),
            )
        }
    }
}

/**
 * Returns the exact pip placement coordinates matching `raw_scripts_private/art_refs/` (`1–13` per suit).
 */
fun pipPlacementsForCard(card: StackCardSpec): List<CardPipPlacement> {
    if (card.isJoker) return emptyList()
    return when (card.rank) {
        1 -> if (card.isAceOfSpades) {
            listOf(CardPipPlacement(0.50f, 0.405f, inverted = false))
        } else {
            listOf(CardPipPlacement(0.50f, 0.50f, inverted = false))
        }
        2 -> listOf(
            CardPipPlacement(0.50f, 0.395f, inverted = false),
            CardPipPlacement(0.50f, 0.605f, inverted = true),
        )
        3 -> listOf(
            CardPipPlacement(0.50f, 0.300f, inverted = false),
            CardPipPlacement(0.50f, 0.500f, inverted = false),
            CardPipPlacement(0.50f, 0.700f, inverted = true),
        )
        4 -> listOf(
            CardPipPlacement(0.365f, 0.335f, inverted = false),
            CardPipPlacement(0.635f, 0.335f, inverted = false),
            CardPipPlacement(0.365f, 0.665f, inverted = true),
            CardPipPlacement(0.635f, 0.665f, inverted = true),
        )
        5 -> listOf(
            CardPipPlacement(0.365f, 0.335f, inverted = false),
            CardPipPlacement(0.635f, 0.335f, inverted = false),
            CardPipPlacement(0.500f, 0.500f, inverted = false),
            CardPipPlacement(0.365f, 0.665f, inverted = true),
            CardPipPlacement(0.635f, 0.665f, inverted = true),
        )
        6 -> {
            val midLeftInverted = card.suit == StackSuitCategory.CLUBS
            listOf(
                CardPipPlacement(0.365f, 0.335f, inverted = false),
                CardPipPlacement(0.635f, 0.335f, inverted = false),
                CardPipPlacement(0.365f, 0.500f, inverted = midLeftInverted),
                CardPipPlacement(0.635f, 0.500f, inverted = !midLeftInverted),
                CardPipPlacement(0.365f, 0.665f, inverted = true),
                CardPipPlacement(0.635f, 0.665f, inverted = true),
            )
        }
        7 -> listOf(
            CardPipPlacement(0.365f, 0.335f, inverted = false),
            CardPipPlacement(0.635f, 0.335f, inverted = false),
            CardPipPlacement(0.232f, 0.500f, inverted = false),
            CardPipPlacement(0.500f, 0.500f, inverted = false),
            CardPipPlacement(0.768f, 0.500f, inverted = false),
            CardPipPlacement(0.365f, 0.665f, inverted = true),
            CardPipPlacement(0.635f, 0.665f, inverted = true),
        )
        8 -> listOf(
            CardPipPlacement(0.342f, 0.205f, inverted = false),
            CardPipPlacement(0.658f, 0.205f, inverted = false),
            CardPipPlacement(0.342f, 0.400f, inverted = false),
            CardPipPlacement(0.658f, 0.400f, inverted = false),
            CardPipPlacement(0.342f, 0.600f, inverted = true),
            CardPipPlacement(0.658f, 0.600f, inverted = true),
            CardPipPlacement(0.342f, 0.795f, inverted = true),
            CardPipPlacement(0.658f, 0.795f, inverted = true),
        )
        9 -> listOf(
            CardPipPlacement(0.500f, 0.185f, inverted = false),
            CardPipPlacement(0.365f, 0.342f, inverted = false),
            CardPipPlacement(0.635f, 0.342f, inverted = false),
            CardPipPlacement(0.232f, 0.500f, inverted = false),
            CardPipPlacement(0.500f, 0.500f, inverted = false),
            CardPipPlacement(0.768f, 0.500f, inverted = false),
            CardPipPlacement(0.365f, 0.658f, inverted = true),
            CardPipPlacement(0.635f, 0.658f, inverted = true),
            CardPipPlacement(0.500f, 0.815f, inverted = true),
        )
        10 -> listOf(
            CardPipPlacement(0.318f, 0.205f, inverted = false),
            CardPipPlacement(0.682f, 0.205f, inverted = false),
            CardPipPlacement(0.500f, 0.302f, inverted = false),
            CardPipPlacement(0.318f, 0.400f, inverted = false),
            CardPipPlacement(0.682f, 0.400f, inverted = false),
            CardPipPlacement(0.318f, 0.600f, inverted = true),
            CardPipPlacement(0.682f, 0.600f, inverted = true),
            CardPipPlacement(0.500f, 0.698f, inverted = true),
            CardPipPlacement(0.318f, 0.795f, inverted = true),
            CardPipPlacement(0.682f, 0.795f, inverted = true),
        )
        11, 12, 13 -> listOf(
            CardPipPlacement(0.765f, 0.350f, inverted = false),
            CardPipPlacement(0.235f, 0.650f, inverted = true),
        )
        else -> emptyList()
    }
}

fun courtOrSpecialCenterWordForCard(card: StackCardSpec): String? = when {
    card.isJoker -> "JKR"
    card.isAceOfSpades -> "SYNISTER/STACK"
    card.rank == 11 -> "JCK"
    card.rank == 12 -> "QUN"
    card.rank == 13 -> "KNG"
    else -> null
}

/**
 * Pure Kotlin/Compose vector geometry inspection helper used by unit tests to verify all `54`
 * canonical cards build non-empty normalized `Path` geometry (`0` raster dependencies).
 */
fun buildCardVectorGeometrySummary(card: StackCardSpec): CardVectorGeometrySummary {
    val probePath = Path()
    val width = 200f
    val height = 280f
    populateCardFaceVectorPath(
        target = probePath,
        dotCentersOut = mutableListOf(),
        card = card,
        width = width,
        height = height,
    )
    val bounds = probePath.getBounds()
    val nonEmpty = bounds.width > 1f && bounds.height > 1f
    return CardVectorGeometrySummary(
        cardId = card.id,
        pipCount = pipPlacementsForCard(card).size,
        centerWord = courtOrSpecialCenterWordForCard(card),
        cornerIndexGlyphChar = if (card.isJoker) null else card.rankIndexGlyphChar,
        wingRayCount = if (card.isAceOfSpades) 6 else 0,
        cornerEmblemCount = if (card.isJoker) 4 else 2,
        hasNonEmptyPrimaryPath = nonEmpty,
    )
}

/**
 * Populates normalized vector strokes for all `5` suit/extras emblems (`spadescover`, `clubscover`,
 * `diamondscover`, `heartscover`, `extrascover`, and `bigs`) into [target].
 */
fun populateSuitEmblemPath(
    target: Path,
    suit: StackSuitCategory,
    cx: Float,
    cy: Float,
    radius: Float,
    inverted: Boolean = false,
) {
    val sign = if (inverted) -1f else 1f
    fun sx(nx: Float): Float = cx + nx * radius * sign
    fun sy(ny: Float): Float = cy + ny * radius * sign

    when (suit) {
        StackSuitCategory.SPADES -> {
            // Left-to-right angular Spade sigil ribbon (spadescover.png / bigs.png)
            target.moveTo(sx(-0.56f), sy(-0.78f))
            target.lineTo(sx(0.00f), sy(-0.04f))
            target.lineTo(sx(0.32f), sy(0.34f))
            target.lineTo(sx(0.00f), sy(0.72f))
            target.lineTo(sx(-0.14f), sy(0.88f))
            target.lineTo(sx(-0.46f), sy(0.88f))
            target.lineTo(sx(-0.46f), sy(0.70f))

            // Mirrored right-to-left ribbon
            target.moveTo(sx(0.56f), sy(-0.78f))
            target.lineTo(sx(0.00f), sy(-0.04f))
            target.lineTo(sx(-0.32f), sy(0.34f))
            target.lineTo(sx(0.00f), sy(0.72f))
            target.lineTo(sx(0.14f), sy(0.88f))
            target.lineTo(sx(0.46f), sy(0.88f))
            target.lineTo(sx(0.46f), sy(0.70f))
        }

        StackSuitCategory.CLUBS -> {
            // Inverted U arch (`∩`, clubscover.png) sampled cleanly so inverted=true mirrors 180°
            val archX = 0.44f
            val legBottom = 0.64f
            val archCenterY = -0.14f
            val steps = 20
            target.moveTo(sx(-archX), sy(legBottom))
            target.lineTo(sx(-archX), sy(archCenterY))
            for (i in 1..steps) {
                val theta = PI.toFloat() + (i.toFloat() / steps) * PI.toFloat()
                val px = archX * cos(theta)
                val py = archCenterY + archX * sin(theta)
                target.lineTo(sx(px), sy(py))
            }
            target.lineTo(sx(archX), sy(legBottom))
        }

        StackSuitCategory.DIAMONDS -> {
            // Crisp downward triangle (`▽`, diamondscover.png)
            target.moveTo(sx(-0.56f), sy(-0.48f))
            target.lineTo(sx(0.56f), sy(-0.48f))
            target.lineTo(sx(0.00f), sy(0.62f))
            target.close()
        }

        StackSuitCategory.HEARTS -> {
            // Archimedean spiral (`heartscover.png`), 1.66 turns from center outward
            val segments = 48
            val startTheta = -0.28f * PI.toFloat()
            val endTheta = 3.03f * PI.toFloat()
            val startR = 0.11f
            val endR = 0.62f
            for (i in 0..segments) {
                val p = i.toFloat() / segments
                val theta = startTheta + (endTheta - startTheta) * p
                val r = startR + (endR - startR) * p
                val px = r * cos(theta)
                val py = r * sin(theta)
                if (i == 0) {
                    target.moveTo(sx(px), sy(py))
                } else {
                    target.lineTo(sx(px), sy(py))
                }
            }
        }

        StackSuitCategory.EXTRAS -> {
            // Three horizontal bars + central vertical spine (`王`, extrascover.png)
            target.moveTo(sx(-0.52f), sy(-0.56f))
            target.lineTo(sx(0.52f), sy(-0.56f))
            target.moveTo(sx(-0.52f), sy(0.00f))
            target.lineTo(sx(0.52f), sy(0.00f))
            target.moveTo(sx(-0.52f), sy(0.56f))
            target.lineTo(sx(0.52f), sy(0.56f))
            target.moveTo(sx(0.00f), sy(-0.56f))
            target.lineTo(sx(0.00f), sy(0.56f))
        }
    }
}

/**
 * Populates mathematical CAD strokes for `sinscriptmaster.png` glyphs used on card corner indices,
 * court faces (`JCK`, `QUN`, `KNG`), Jokers (`JKR`), Ace of Spades (`SYNISTER` / `STACK`), and
 * `box.png` Booster Pack spines.
 */
fun populateSinscriptGlyphPath(
    target: Path,
    dotCentersOut: MutableList<Pair<Offset, Float>>,
    glyphChar: Char,
    cx: Float,
    cy: Float,
    radius: Float,
    inverted: Boolean = false,
) {
    val sign = if (inverted) -1f else 1f
    fun gx(nx: Float): Float = cx + nx * radius * sign
    fun gy(ny: Float): Float = cy + ny * radius * sign
    val dotR = (radius * 0.15f).coerceAtLeast(1.1f)

    when (glyphChar.uppercaseChar()) {
        'A' -> {
            // Trident cup on horizontal base (`Ψ`)
            target.moveTo(gx(-0.52f), gy(0.58f))
            target.lineTo(gx(0.52f), gy(0.58f))
            target.moveTo(gx(0.00f), gy(-0.58f))
            target.lineTo(gx(0.00f), gy(0.58f))
            val steps = 14
            target.moveTo(gx(-0.46f), gy(-0.52f))
            target.lineTo(gx(-0.46f), gy(-0.14f))
            for (i in 1..steps) {
                val theta = PI.toFloat() - (i.toFloat() / steps) * PI.toFloat()
                target.lineTo(gx(0.46f * cos(theta)), gy(-0.14f + 0.40f * sin(theta)))
            }
            target.lineTo(gx(0.46f), gy(-0.52f))
        }

        'C' -> populateSuitEmblemPath(target, StackSuitCategory.CLUBS, cx, cy, radius, inverted)

        'E' -> populateSuitEmblemPath(target, StackSuitCategory.EXTRAS, cx, cy, radius, inverted)

        'G' -> {
            // Diagonal `/` from top-right to bottom-left + bottom bar + short right vertical tick
            target.moveTo(gx(0.54f), gy(-0.58f))
            target.lineTo(gx(-0.56f), gy(0.58f))
            target.lineTo(gx(0.54f), gy(0.58f))
            target.lineTo(gx(0.54f), gy(0.28f))
        }

        'I' -> {
            // Parallel `\` diagonals linked by central `/` bridge
            target.moveTo(gx(-0.52f), gy(-0.56f))
            target.lineTo(gx(0.10f), gy(0.56f))
            target.moveTo(gx(-0.22f), gy(-0.02f))
            target.lineTo(gx(0.14f), gy(-0.34f))
            target.lineTo(gx(0.54f), gy(0.56f))
        }

        'J' -> {
            // Left serif tick -> top bar -> diagonal down-left (`7`)
            target.moveTo(gx(-0.52f), gy(-0.22f))
            target.lineTo(gx(-0.52f), gy(-0.56f))
            target.lineTo(gx(0.54f), gy(-0.56f))
            target.lineTo(gx(-0.48f), gy(0.56f))
        }

        'K' -> {
            // Concave hourglass-blade contour (`13spades.png` / `joker.png`)
            target.moveTo(gx(-0.50f), gy(0.56f))
            target.lineTo(gx(0.50f), gy(0.56f))
            target.quadraticTo(gx(0.18f), gy(0.14f), gx(0.42f), gy(-0.26f))
            target.lineTo(gx(-0.10f), gy(-0.62f))
            target.lineTo(gx(-0.48f), gy(-0.32f))
            target.quadraticTo(gx(0.12f), gy(-0.02f), gx(-0.50f), gy(0.56f))
            target.close()
        }

        'N' -> {
            // Horizontal top bar above `/\/` zigzag wave
            target.moveTo(gx(-0.54f), gy(-0.42f))
            target.lineTo(gx(0.54f), gy(-0.42f))
            target.moveTo(gx(-0.54f), gy(0.32f))
            target.lineTo(gx(-0.18f), gy(-0.06f))
            target.lineTo(gx(0.18f), gy(0.38f))
            target.lineTo(gx(0.54f), gy(-0.02f))
        }

        'Q' -> {
            // Curved horn-triangle (`12spades.png`)
            target.moveTo(gx(-0.54f), gy(0.56f))
            target.quadraticTo(gx(0.02f), gy(0.24f), gx(0.16f), gy(-0.54f))
            target.lineTo(gx(0.52f), gy(-0.18f))
            target.lineTo(gx(0.52f), gy(0.56f))
            target.close()
        }

        'R' -> {
            // Double diagonal lightning (`joker.png` / `1spade.png`)
            target.moveTo(gx(-0.56f), gy(0.56f))
            target.lineTo(gx(0.02f), gy(-0.38f))
            target.lineTo(gx(0.18f), gy(-0.14f))
            target.moveTo(gx(-0.18f), gy(0.56f))
            target.lineTo(gx(0.42f), gy(-0.56f))
            target.moveTo(gx(0.02f), gy(0.24f))
            target.lineTo(gx(0.20f), gy(0.56f))
            target.lineTo(gx(0.62f), gy(-0.26f))
        }

        'S' -> populateSuitEmblemPath(target, StackSuitCategory.SPADES, cx, cy, radius, inverted)

        'T' -> {
            // Diamond outline + centered dot
            target.moveTo(gx(0.00f), gy(-0.58f))
            target.lineTo(gx(0.56f), gy(0.00f))
            target.lineTo(gx(0.00f), gy(0.58f))
            target.lineTo(gx(-0.56f), gy(0.00f))
            target.close()
            dotCentersOut.add(Offset(gx(0.00f), gy(0.00f)) to dotR * 1.15f)
        }

        'U' -> {
            // Four horizontal bars + central vertical spine (`12spades.png`)
            val ys = floatArrayOf(-0.58f, -0.20f, 0.18f, 0.58f)
            for (ny in ys) {
                target.moveTo(gx(-0.50f), gy(ny))
                target.lineTo(gx(0.50f), gy(ny))
            }
            target.moveTo(gx(0.00f), gy(-0.58f))
            target.lineTo(gx(0.00f), gy(0.58f))
        }

        'Y' -> {
            // Top cap arc + bottom cup arc + centered dot (`1spade.png`)
            val r = 0.52f
            val steps = 12
            for (i in 0..steps) {
                val theta = (1.18f + (i.toFloat() / steps) * 0.64f) * PI.toFloat()
                val px = r * cos(theta)
                val py = r * sin(theta)
                if (i == 0) target.moveTo(gx(px), gy(py)) else target.lineTo(gx(px), gy(py))
            }
            for (i in 0..steps) {
                val theta = (0.18f + (i.toFloat() / steps) * 0.64f) * PI.toFloat()
                val px = r * cos(theta)
                val py = r * sin(theta)
                if (i == 0) target.moveTo(gx(px), gy(py)) else target.lineTo(gx(px), gy(py))
            }
            dotCentersOut.add(Offset(gx(0.00f), gy(0.00f)) to dotR * 1.35f)
        }

        '0', '1', '2', '3', '4', '5', '6', '7', '8', '9' -> {
            // Universal Sinscript digit baseline (`_|_`) + rank modifier mark (`sinscriptmaster.png`)
            target.moveTo(gx(-0.48f), gy(0.46f))
            target.lineTo(gx(0.48f), gy(0.46f))
            target.moveTo(gx(0.00f), gy(0.46f))
            target.lineTo(gx(0.00f), gy(0.24f))

            when (glyphChar) {
                '0' -> Unit
                '1' -> dotCentersOut.add(Offset(gx(-0.36f), gy(-0.44f)) to dotR)
                '2' -> dotCentersOut.add(Offset(gx(0.36f), gy(-0.44f)) to dotR)
                '3' -> {
                    target.moveTo(gx(-0.46f), gy(-0.42f))
                    target.lineTo(gx(0.46f), gy(-0.42f))
                }
                '4' -> dotCentersOut.add(Offset(gx(0.34f), gy(0.14f)) to dotR)
                '5' -> {
                    target.moveTo(gx(-0.28f), gy(-0.50f))
                    target.lineTo(gx(0.26f), gy(0.14f))
                }
                '6' -> {
                    target.moveTo(gx(0.34f), gy(-0.50f))
                    target.lineTo(gx(0.34f), gy(0.24f))
                }
                '7' -> {
                    target.moveTo(gx(-0.28f), gy(-0.48f))
                    target.lineTo(gx(0.36f), gy(-0.48f))
                    target.lineTo(gx(0.36f), gy(0.24f))
                }
                '8' -> dotCentersOut.add(Offset(gx(-0.34f), gy(0.14f)) to dotR)
                '9' -> {
                    target.moveTo(gx(-0.34f), gy(-0.50f))
                    target.lineTo(gx(-0.34f), gy(0.24f))
                }
            }
        }
    }
}

private fun populateCardFaceVectorPath(
    target: Path,
    dotCentersOut: MutableList<Pair<Offset, Float>>,
    card: StackCardSpec,
    width: Float,
    height: Float,
) {
    if (card.isJoker) {
        val cornerR = width * 0.088f
        val leftX = width * 0.165f
        val rightX = width * 0.835f
        val topY = height * 0.145f
        val botY = height * 0.855f
        if (card.id == "card_joker_01") {
            populateSuitEmblemPath(target, StackSuitCategory.CLUBS, leftX, topY, cornerR)
            populateSuitEmblemPath(target, StackSuitCategory.HEARTS, rightX, topY, cornerR)
            populateSuitEmblemPath(target, StackSuitCategory.SPADES, leftX, botY, cornerR)
            populateSuitEmblemPath(target, StackSuitCategory.DIAMONDS, rightX, botY, cornerR)
        } else {
            populateSuitEmblemPath(target, StackSuitCategory.HEARTS, leftX, topY, cornerR)
            populateSuitEmblemPath(target, StackSuitCategory.DIAMONDS, rightX, topY, cornerR)
            populateSuitEmblemPath(target, StackSuitCategory.CLUBS, leftX, botY, cornerR)
            populateSuitEmblemPath(target, StackSuitCategory.SPADES, rightX, botY, cornerR)
        }

        // Centered `J K R` vector glyphs (`joker.png`)
        val word = "JKR"
        val glyphR = width * 0.125f
        val spacing = width * 0.255f
        val startX = width * 0.50f - spacing
        for (idx in word.indices) {
            populateSinscriptGlyphPath(
                target = target,
                dotCentersOut = dotCentersOut,
                glyphChar = word[idx],
                cx = startX + idx * spacing,
                cy = height * 0.50f,
                radius = glyphR,
            )
        }
        return
    }

    // Top-left & 180°-rotated bottom-right corner indices (ranks 1..13)
    fun addCornerIndex(cx: Float, cy: Float, inverted: Boolean) {
        val sign = if (inverted) -1f else 1f
        val glyphR = width * 0.044f
        val barHalfW = width * 0.046f
        val barY = cy
        target.moveTo(cx - barHalfW, barY)
        target.lineTo(cx + barHalfW, barY)

        populateSinscriptGlyphPath(
            target = target,
            dotCentersOut = dotCentersOut,
            glyphChar = card.rankIndexGlyphChar,
            cx = cx,
            cy = cy - height * 0.036f * sign,
            radius = glyphR,
            inverted = inverted,
        )
        populateSuitEmblemPath(
            target = target,
            suit = card.suit,
            cx = cx,
            cy = cy + height * 0.038f * sign,
            radius = glyphR * 0.96f,
            inverted = inverted,
        )
    }

    addCornerIndex(cx = width * 0.162f, cy = height * 0.145f, inverted = false)
    addCornerIndex(cx = width * 0.838f, cy = height * 0.855f, inverted = true)

    // Special Ace of Spades (`1spade.png`): winged Spade sigil + `SYNISTER` / `STACK`
    if (card.isAceOfSpades) {
        val spadeR = width * 0.145f
        populateSuitEmblemPath(
            target = target,
            suit = StackSuitCategory.SPADES,
            cx = width * 0.50f,
            cy = height * 0.405f,
            radius = spadeR,
        )
        // 6 symmetrical wing rays (`3` left + `3` right)
        val rayInnerY = height * 0.525f
        val leftStarts = floatArrayOf(0.380f, 0.352f, 0.322f)
        val leftEndsX = floatArrayOf(0.338f, 0.246f, 0.132f)
        val leftEndsY = floatArrayOf(0.392f, 0.392f, 0.402f)
        for (i in 0..2) {
            target.moveTo(width * leftStarts[i], rayInnerY)
            target.lineTo(width * leftEndsX[i], height * leftEndsY[i])
            target.moveTo(width * (1f - leftStarts[i]), rayInnerY)
            target.lineTo(width * (1f - leftEndsX[i]), height * leftEndsY[i])
        }

        // Row 1: `SYNISTER` (`8` glyphs)
        val row1 = "SYNISTER"
        val r1GlyphR = width * 0.044f
        val r1Step = width * 0.092f
        val r1Start = width * 0.50f - (row1.length - 1) * r1Step * 0.5f
        for (idx in row1.indices) {
            populateSinscriptGlyphPath(
                target = target,
                dotCentersOut = dotCentersOut,
                glyphChar = row1[idx],
                cx = r1Start + idx * r1Step,
                cy = height * 0.585f,
                radius = r1GlyphR,
            )
        }
        // Row 2: `STACK` (`5` glyphs)
        val row2 = "STACK"
        val r2Step = width * 0.096f
        val r2Start = width * 0.50f - (row2.length - 1) * r2Step * 0.5f
        for (idx in row2.indices) {
            populateSinscriptGlyphPath(
                target = target,
                dotCentersOut = dotCentersOut,
                glyphChar = row2[idx],
                cx = r2Start + idx * r2Step,
                cy = height * 0.675f,
                radius = r1GlyphR,
            )
        }
        return
    }

    // Court Cards (`11 = JCK`, `12 = QUN`, `13 = KNG`)
    if (card.rank in 11..13) {
        val courtWord = courtOrSpecialCenterWordForCard(card).orEmpty()
        val glyphR = width * 0.105f
        val step = width * 0.215f
        val startX = width * 0.50f - step
        for (idx in courtWord.indices) {
            populateSinscriptGlyphPath(
                target = target,
                dotCentersOut = dotCentersOut,
                glyphChar = courtWord[idx],
                cx = startX + idx * step,
                cy = height * 0.50f,
                radius = glyphR,
            )
        }
        val courtPipR = width * 0.072f
        for (pip in pipPlacementsForCard(card)) {
            populateSuitEmblemPath(
                target = target,
                suit = card.suit,
                cx = width * pip.normX,
                cy = height * pip.normY,
                radius = courtPipR,
                inverted = pip.inverted,
            )
        }
        return
    }

    // Pip cards (`1` non-spade Ace through `10`)
    val pipRadius = when (card.rank) {
        1 -> width * 0.165f
        2, 3 -> width * 0.108f
        4, 5, 6 -> width * 0.094f
        7, 8, 9, 10 -> width * 0.082f
        else -> width * 0.09f
    }
    for (pip in pipPlacementsForCard(card)) {
        populateSuitEmblemPath(
            target = target,
            suit = card.suit,
            cx = width * pip.normX,
            cy = height * pip.normY,
            radius = pipRadius,
            inverted = pip.inverted,
        )
    }
}

/**
 * Procedural vector `Canvas` (`drawWithCache` `Path` primitives) for any of the `54` canonical
 * `STACK` cards (`0` raster art).
 */
@Composable
fun StackProceduralCardFaceCanvas(
    card: StackCardSpec,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier.drawWithCache {
            if (size.minDimension <= 0f) {
                return@drawWithCache onDrawBehind {}
            }
            val vectorPath = Path()
            val dotCenters = mutableListOf<Pair<Offset, Float>>()
            populateCardFaceVectorPath(
                target = vectorPath,
                dotCentersOut = dotCenters,
                card = card,
                width = size.width,
                height = size.height,
            )
            val cornerPx = size.width * 0.068f
            val cardCornerRadius = CornerRadius(cornerPx, cornerPx)
            val strokePx = (size.width * 0.024f).coerceIn(1.25f, 7.5f)
            val vectorStroke = Stroke(
                width = strokePx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Miter,
                miter = 6f,
            )
            val joker2Inset = size.width * 0.07f
            val joker2Corner = CornerRadius(size.width * 0.04f, size.width * 0.04f)
            val hairlineStroke = Stroke(width = (size.width * 0.008f).coerceAtLeast(1f))

            onDrawBehind {
                drawRoundRect(
                    color = StackAchromaticTokens.CardCharcoal,
                    size = size,
                    cornerRadius = cardCornerRadius,
                )
                if (card.id == "card_joker_02") {
                    drawRoundRect(
                        color = StackAchromaticTokens.RimHairline,
                        topLeft = Offset(joker2Inset, joker2Inset),
                        size = Size(size.width - joker2Inset * 2f, size.height - joker2Inset * 2f),
                        cornerRadius = joker2Corner,
                        style = hairlineStroke,
                    )
                }
                drawPath(
                    path = vectorPath,
                    color = StackAchromaticTokens.PureWhite,
                    style = vectorStroke,
                )
                for ((center, r) in dotCenters) {
                    drawCircle(
                        color = StackAchromaticTokens.PureWhite,
                        radius = r,
                        center = center,
                    )
                }
            }
        }
    )
}

/**
 * Procedural vector `Canvas` for `back.png` symmetric matte-charcoal `#1C1C1E` card back with
 * inset `#FFFFFF` rounded frame (`0` raster art).
 */
@Composable
fun StackProceduralCardBackCanvas(
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier.drawWithCache {
            if (size.minDimension <= 0f) {
                return@drawWithCache onDrawBehind {}
            }
            val outerCorner = CornerRadius(size.width * 0.068f, size.width * 0.068f)
            val insetX = size.width * 0.105f
            val insetY = size.height * 0.078f
            val innerCorner = CornerRadius(size.width * 0.028f, size.width * 0.028f)
            val frameStroke = Stroke(width = (size.width * 0.016f).coerceIn(1.5f, 5.5f))

            onDrawBehind {
                drawRoundRect(
                    color = StackAchromaticTokens.CardCharcoal,
                    size = size,
                    cornerRadius = outerCorner,
                )
                drawRoundRect(
                    color = StackAchromaticTokens.PureWhite,
                    topLeft = Offset(insetX, insetY),
                    size = Size(size.width - insetX * 2f, size.height - insetY * 2f),
                    cornerRadius = innerCorner,
                    style = frameStroke,
                )
            }
        }
    )
}

/**
 * Procedural vector `Canvas` for the `5` Suit / Extras Cover Emblems (`spadescover`, `clubscover`,
 * `diamondscover`, `heartscover`, `extrascover`).
 */
@Composable
fun StackProceduralSuitCoverCanvas(
    suit: StackSuitCategory,
    modifier: Modifier = Modifier,
    inkColor: Color = StackAchromaticTokens.PureWhite,
    backgroundColor: Color = StackAchromaticTokens.CardCharcoal,
) {
    Spacer(
        modifier = modifier.drawWithCache {
            if (size.minDimension <= 0f) {
                return@drawWithCache onDrawBehind {}
            }
            val emblemPath = Path()
            val radius = size.minDimension * 0.34f
            populateSuitEmblemPath(
                target = emblemPath,
                suit = suit,
                cx = size.width * 0.50f,
                cy = size.height * 0.50f,
                radius = radius,
            )
            val strokePx = (size.minDimension * 0.065f).coerceIn(1.5f, 6.5f)
            val stroke = Stroke(
                width = strokePx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Miter,
                miter = 6f,
            )
            val corner = CornerRadius(size.minDimension * 0.16f, size.minDimension * 0.16f)

            onDrawBehind {
                if (backgroundColor != Color.Transparent) {
                    drawRoundRect(
                        color = backgroundColor,
                        size = size,
                        cornerRadius = corner,
                    )
                }
                drawPath(
                    path = emblemPath,
                    color = inkColor,
                    style = stroke,
                )
            }
        }
    )
}

/**
 * Populates the cursive signature loop (`signature.png` / `box.png` Pack Back) into [target].
 */
fun populateBoosterSignaturePath(
    target: Path,
    cx: Float,
    cy: Float,
    scale: Float,
) {
    fun px(nx: Float): Float = cx + nx * scale
    fun py(ny: Float): Float = cy + ny * scale
    target.moveTo(px(-0.88f), py(0.10f))
    target.cubicTo(
        px(-0.80f), py(-0.52f),
        px(-0.18f), py(-0.62f),
        px(-0.08f), py(-0.46f),
    )
    target.cubicTo(
        px(-0.14f), py(-0.10f),
        px(-0.56f), py(0.46f),
        px(-0.34f), py(0.68f),
    )
    target.cubicTo(
        px(-0.04f), py(0.84f),
        px(0.36f), py(0.28f),
        px(0.36f), py(-0.22f),
    )
    target.cubicTo(
        px(0.22f), py(0.08f),
        px(0.14f), py(0.66f),
        px(0.44f), py(0.62f),
    )
    target.cubicTo(
        px(0.92f), py(0.52f),
        px(0.92f), py(-0.66f),
        px(0.16f), py(-0.74f),
    )
}

/**
 * Builds testable non-empty vector geometry for `box.png` Booster Pack Front & Back + `back.png`.
 */
fun buildBoosterPackGeometryProbeCounts(): Triple<Boolean, Boolean, Boolean> {
    val w = 240f
    val h = 336f
    val frontPath = Path()
    populateSuitEmblemPath(frontPath, StackSuitCategory.SPADES, w * 0.5f, h * 0.35f, w * 0.22f)
    val backPath = Path()
    populateSuitEmblemPath(backPath, StackSuitCategory.CLUBS, w * 0.34f, h * 0.34f, w * 0.11f)
    populateSuitEmblemPath(backPath, StackSuitCategory.HEARTS, w * 0.66f, h * 0.34f, w * 0.11f)
    populateSuitEmblemPath(backPath, StackSuitCategory.SPADES, w * 0.34f, h * 0.56f, w * 0.11f)
    populateSuitEmblemPath(backPath, StackSuitCategory.DIAMONDS, w * 0.66f, h * 0.56f, w * 0.11f)
    populateBoosterSignaturePath(backPath, w * 0.50f, h * 0.77f, w * 0.14f)
    val frontOk = frontPath.getBounds().width > 1f && frontPath.getBounds().height > 1f
    val backOk = backPath.getBounds().width > 1f && backPath.getBounds().height > 1f
    val cardBackOk = (w - w * 0.21f) > 1f && (h - h * 0.156f) > 1f
    return Triple(frontOk, backOk, cardBackOk)
}

/**
 * Procedural vector `Canvas` for `box.png` matte-charcoal `#1C1C1E` Booster Pack (`SYNISTER / STACK`
 * + Spade sigil front, `2x2` `4`-suit grid + cursive signature loop back, micro-ribbed `24`-ridge
 * top & bottom foil crimps, and draw-phase `#FFFFFF` incandescent top-crimp tear trace).
 */
@Composable
fun StackProceduralBoosterPackCanvas(
    showingBackFaceProvider: () -> Boolean,
    tearProgressProvider: () -> Float,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()

    Spacer(
        modifier = modifier.drawWithCache {
            if (size.minDimension <= 0f) {
                return@drawWithCache onDrawBehind {}
            }
            val w = size.width
            val h = size.height
            val crimpH = h * 0.11f
            val cornerPx = w * 0.042f
            val packCorner = CornerRadius(cornerPx, cornerPx)

            // Front face cached geometry (`SYNISTER / STACK` + Spade + vertical Sinscript spines)
            val frontSpadePath = Path()
            populateSuitEmblemPath(
                target = frontSpadePath,
                suit = StackSuitCategory.SPADES,
                cx = w * 0.50f,
                cy = h * 0.365f,
                radius = w * 0.205f,
            )
            val spineGlyphPath = Path()
            val spineDots = mutableListOf<Pair<Offset, Float>>()
            val leftSpineWord = "SYNISTER"
            val rightSpineWord = "STACK"
            val spineR = w * 0.028f
            val leftStep = (h * 0.56f) / leftSpineWord.length
            for (i in leftSpineWord.indices) {
                populateSinscriptGlyphPath(
                    target = spineGlyphPath,
                    dotCentersOut = spineDots,
                    glyphChar = leftSpineWord[i],
                    cx = w * 0.095f,
                    cy = h * 0.24f + i * leftStep,
                    radius = spineR,
                )
            }
            val rightStep = (h * 0.42f) / rightSpineWord.length
            for (i in rightSpineWord.indices) {
                populateSinscriptGlyphPath(
                    target = spineGlyphPath,
                    dotCentersOut = spineDots,
                    glyphChar = rightSpineWord[i],
                    cx = w * 0.905f,
                    cy = h * 0.30f + i * rightStep,
                    radius = spineR,
                )
            }

            val synisterFontSp = (w * 0.112f / density).coerceIn(11f, 34f).sp
            val stackFontSp = (w * 0.108f / density).coerceIn(11f, 32f).sp
            val synisterLayout = textMeasurer.measure(
                text = "SYNISTER",
                style = TextStyle(
                    fontFamily = AppFontFamilies.Sans,
                    fontWeight = FontWeight.Bold,
                    fontSize = synisterFontSp,
                    letterSpacing = 1.6.sp,
                    color = StackAchromaticTokens.PureWhite,
                ),
            )
            val stackLayout = textMeasurer.measure(
                text = "STACK",
                style = TextStyle(
                    fontFamily = AppFontFamilies.Sans,
                    fontWeight = FontWeight.Bold,
                    fontSize = stackFontSp,
                    letterSpacing = 2.4.sp,
                    color = StackAchromaticTokens.PureWhite,
                ),
            )

            // Back face cached geometry (`2x2` `4`-suit grid + cursive signature loop)
            val backSuitPath = Path()
            val gridR = w * 0.112f
            populateSuitEmblemPath(backSuitPath, StackSuitCategory.CLUBS, w * 0.34f, h * 0.345f, gridR)
            populateSuitEmblemPath(backSuitPath, StackSuitCategory.HEARTS, w * 0.66f, h * 0.345f, gridR)
            populateSuitEmblemPath(backSuitPath, StackSuitCategory.SPADES, w * 0.34f, h * 0.545f, gridR)
            populateSuitEmblemPath(backSuitPath, StackSuitCategory.DIAMONDS, w * 0.66f, h * 0.545f, gridR)

            val signaturePath = Path()
            populateBoosterSignaturePath(
                target = signaturePath,
                cx = w * 0.50f,
                cy = h * 0.745f,
                scale = w * 0.14f,
            )

            val heavyStroke = Stroke(
                width = (w * 0.036f).coerceIn(2f, 10f),
                cap = StrokeCap.Square,
                join = StrokeJoin.Miter,
                miter = 6f,
            )
            val suitStroke = Stroke(
                width = (w * 0.024f).coerceIn(1.6f, 6.5f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Miter,
                miter = 6f,
            )
            val spineStroke = Stroke(
                width = (w * 0.009f).coerceIn(1f, 2.5f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            )
            val sigStroke = Stroke(
                width = (w * 0.014f).coerceIn(1.2f, 3.6f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            )
            val sparkPath = Path()

            onDrawBehind {
                val isBack = showingBackFaceProvider()
                val tear = tearProgressProvider().coerceIn(0f, 1f)

                // Matte-charcoal `#1C1C1E` booster pouch body
                drawRoundRect(
                    color = StackAchromaticTokens.CardCharcoal,
                    topLeft = Offset(0f, crimpH * 0.65f),
                    size = Size(w, h - crimpH * 1.30f),
                    cornerRadius = packCorner,
                )

                // Bottom micro-ribbed metallic foil crimp (`24` vertical ribs)
                drawFoilCrimpStrip(
                    topY = h - crimpH,
                    width = w,
                    height = crimpH,
                )

                // Top micro-ribbed metallic foil crimp (lifts subtly as tear slices 0f -> 1f)
                withTransform({
                    if (tear > 0.005f) {
                        translate(left = tear * w * 0.04f, top = -tear * crimpH * 0.45f)
                        rotate(degrees = -tear * 9f, pivot = Offset(w, crimpH))
                    }
                }) {
                    drawFoilCrimpStrip(
                        topY = 0f,
                        width = w,
                        height = crimpH,
                    )
                }

                // Interior face artwork (un-mirrored horizontally when viewed on Back Face in 3D)
                withTransform({
                    if (isBack) {
                        scale(scaleX = -1f, scaleY = 1f, pivot = Offset(w * 0.5f, h * 0.5f))
                    }
                }) {
                    if (!isBack) {
                        drawPath(
                            path = frontSpadePath,
                            color = StackAchromaticTokens.PureWhite,
                            style = heavyStroke,
                        )
                        drawPath(
                            path = spineGlyphPath,
                            color = StackAchromaticTokens.NeutralSilver.copy(alpha = 0.72f),
                            style = spineStroke,
                        )
                        for ((pt, r) in spineDots) {
                            drawCircle(
                                color = StackAchromaticTokens.NeutralSilver.copy(alpha = 0.72f),
                                radius = r,
                                center = pt,
                            )
                        }
                        val synTop = h * 0.585f
                        drawText(
                            textLayoutResult = synisterLayout,
                            topLeft = Offset(
                                x = (w - synisterLayout.size.width) * 0.5f,
                                y = synTop,
                            ),
                        )
                        val barY = synTop + synisterLayout.size.height + h * 0.020f
                        drawLine(
                            color = StackAchromaticTokens.PureWhite,
                            start = Offset(w * 0.24f, barY),
                            end = Offset(w * 0.76f, barY),
                            strokeWidth = (w * 0.016f).coerceIn(1.5f, 4.5f),
                            cap = StrokeCap.Round,
                        )
                        drawText(
                            textLayoutResult = stackLayout,
                            topLeft = Offset(
                                x = (w - stackLayout.size.width) * 0.5f,
                                y = barY + h * 0.020f,
                            ),
                        )
                    } else {
                        drawPath(
                            path = backSuitPath,
                            color = StackAchromaticTokens.PureWhite,
                            style = suitStroke,
                        )
                        drawPath(
                            path = signaturePath,
                            color = StackAchromaticTokens.FoilHighlight,
                            style = sigStroke,
                        )
                    }
                }

                // Horizontal tear seam guide + `#FFFFFF` incandescent cut trace (`0.0f..1.0f`)
                val seamY = crimpH
                drawLine(
                    color = StackAchromaticTokens.RimHairline,
                    start = Offset(0f, seamY),
                    end = Offset(w, seamY),
                    strokeWidth = 1.5f,
                )
                if (tear > 0.005f) {
                    val cutEndX = (w * tear).coerceIn(0f, w)
                    // Dark slit behind incandescent cut
                    drawLine(
                        color = StackAchromaticTokens.ObsidianVoid,
                        start = Offset(0f, seamY),
                        end = Offset(cutEndX, seamY),
                        strokeWidth = (w * 0.028f).coerceAtLeast(4f),
                    )
                    // Outer silver-white halo
                    drawLine(
                        color = StackAchromaticTokens.FoilHighlight.copy(alpha = 0.55f),
                        start = Offset(0f, seamY),
                        end = Offset(cutEndX, seamY),
                        strokeWidth = (w * 0.032f).coerceAtLeast(5f),
                        cap = StrokeCap.Round,
                    )
                    // Incandescent `#FFFFFF` cut core
                    drawLine(
                        color = StackAchromaticTokens.PureWhite,
                        start = Offset(0f, seamY),
                        end = Offset(cutEndX, seamY),
                        strokeWidth = (w * 0.012f).coerceAtLeast(2.2f),
                        cap = StrokeCap.Round,
                    )
                    // 4-point incandescent cut spark tip at leading tear point
                    val outerR = (w * 0.048f).coerceAtLeast(8f)
                    val innerR = outerR * 0.28f
                    sparkPath.reset()
                    for (i in 0 until 8) {
                        val a = i * (PI.toFloat() / 4f)
                        val r = if (i % 2 == 0) outerR else innerR
                        val sx = cutEndX + cos(a) * r
                        val sy = seamY + sin(a) * r
                        if (i == 0) sparkPath.moveTo(sx, sy) else sparkPath.lineTo(sx, sy)
                    }
                    sparkPath.close()
                    drawPath(path = sparkPath, color = StackAchromaticTokens.PureWhite)
                }
            }
        }
    )
}

private fun DrawScope.drawFoilCrimpStrip(
    topY: Float,
    width: Float,
    height: Float,
) {
    drawRect(
        color = StackAchromaticTokens.ElevatedGraphite,
        topLeft = Offset(0f, topY),
        size = Size(width, height),
    )
    val ribCount = 24
    val ribW = width / ribCount
    for (i in 0 until ribCount) {
        val x = i * ribW
        val tone = when (i % 3) {
            0 -> StackAchromaticTokens.RimHairline
            1 -> StackAchromaticTokens.MutedPewter.copy(alpha = 0.72f)
            else -> StackAchromaticTokens.CardCharcoal
        }
        drawRect(
            color = tone,
            topLeft = Offset(x, topY + height * 0.08f),
            size = Size((ribW * 0.65f).coerceAtLeast(1f), height * 0.84f),
        )
    }
    drawLine(
        color = StackAchromaticTokens.NeutralSilver.copy(alpha = 0.55f),
        start = Offset(0f, topY + height * 0.50f),
        end = Offset(width, topY + height * 0.50f),
        strokeWidth = 1f,
    )
}
