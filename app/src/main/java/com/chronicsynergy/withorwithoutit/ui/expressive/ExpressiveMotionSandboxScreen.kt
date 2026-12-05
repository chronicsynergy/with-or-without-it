/**
 * Debug-only `120Hz` Material 3 Expressive `1.5.0`, `Haze 2.1.0` backdrop glass, `MaterialShapes`,
 * `LinearWavyProgressIndicator`, `LoadingIndicator`, and `"Sleeping Spark"` / 2D Slot `22` shader
 * diagnostic sandbox (`BuildConfig.DEBUG` gated; `0` public home-grid icons).
 *
 * Attribution:
 * - Jetpack Compose Material 3 Expressive (`LinearWavyProgressIndicator`, `LoadingIndicator`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - Chris Banes `Haze` (`rememberHazeState`, `Modifier.hazeSource`, `Modifier.hazeGlass`):
 *   Copyright (C) Chris Banes, Apache License 2.0 (`https://github.com/chrisbanes/haze`).
 */
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.chronicsynergy.withorwithoutit.ui.expressive

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.PhoneColors
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ExpressiveMotionSandboxScreen(
    onBack: () -> Unit,
    sdkInt: Int = Build.VERSION.SDK_INT,
) {
    BackHandler(onBack = onBack)

    RequestHighRefreshRateEffect(active = true)
    val vsyncState = rememberUncappedVsyncClock(active = true)
    val sandboxCardHazeState = rememberHazeState()

    var capsuleExpanded by rememberSaveable { mutableStateOf(false) }
    var sparkleTrigger by rememberSaveable { mutableIntStateOf(0) }
    var ghostFlicker by rememberSaveable { mutableStateOf(false) }

    val glassModeLabel = when (resolveGlassRenderMode(sdkInt)) {
        GlassRenderMode.API31_HARDWARE_RENDER_EFFECT -> "HAZE_2_1_GLASS"
        GlassRenderMode.API29_TRANSLUCENT_TONAL_FALLBACK -> "TONAL_FALLBACK"
    }
    val shaderModeLabel = when (resolveShaderRenderMode(sdkInt)) {
        ShaderRenderMode.API33_AGSL_RUNTIME_SHADER -> "AGSL_SHADER"
        ShaderRenderMode.API29_CANVAS_GRADIENT_FALLBACK -> "CANVAS_FALLBACK"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .preferredHighFrameRate(active = true)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("debug_motion_sandbox_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "SANDBOX : 120HZ MOTION",
                color = PhoneColors.PrimaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )

            TextButton(
                onClick = onBack,
                modifier = Modifier.testTag("sandbox_back_button"),
            ) {
                Text(
                    text = "BACK",
                    color = ExpressivePalette.CyanGlow,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 11.sp,
                )
            }
        }

        // 1. Live VSYNC Cadence & API Capability Readout (isolated readout scope)
        FrostedGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sandbox_vsync_readout"),
            sdkInt = sdkInt,
            contentPadding = PaddingValues(14.dp),
        ) {
            SandboxVsyncReadoutBody(
                vsyncProvider = { vsyncState.value },
                sdkInt = sdkInt,
                glassModeLabel = glassModeLabel,
                shaderModeLabel = shaderModeLabel,
            )
        }

        // 2. Luminous Specular Meniscus Pill Border (`LayerOutsets` + `dropShadow` + `innerShadow`)
        LuminousGradientPill(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sandbox_luminous_pill"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(
                text = "SPECULAR MENISCUS BORDER",
                color = PhoneColors.PrimaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        // 3. MaterialShapes (`35`-polygon catalog) + LoadingIndicator + LinearWavyProgressIndicator
        FrostedGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sandbox_polygon_morph_row"),
            sdkInt = sdkInt,
            contentPadding = PaddingValues(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MorphingPolygonIndicator(
                            modifier = Modifier.size(44.dp),
                            preset = ExpressivePolygonPreset.SCALLOPED_ORBIT,
                            primaryColor = ExpressivePalette.CyanGlow,
                            secondaryColor = ExpressivePalette.IndigoPulse,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "COOKIE12",
                            color = PhoneColors.SecondaryInk,
                            fontFamily = AppFontFamilies.Mono,
                            fontSize = 10.sp,
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LoadingIndicator(
                            modifier = Modifier.size(38.dp),
                            color = ExpressivePalette.CyanGlow,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "M3E 1.5",
                            color = PhoneColors.SecondaryInk,
                            fontFamily = AppFontFamilies.Mono,
                            fontSize = 10.sp,
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MorphingPolygonIndicator(
                            modifier = Modifier.size(44.dp),
                            preset = ExpressivePolygonPreset.STARBURST_PULSE,
                            primaryColor = ExpressivePalette.VioletAurora,
                            secondaryColor = ExpressivePalette.MintSignal,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "SOFTBURST",
                            color = PhoneColors.SecondaryInk,
                            fontFamily = AppFontFamilies.Mono,
                            fontSize = 10.sp,
                        )
                    }
                }
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = ExpressivePalette.CyanGlow,
                    trackColor = PhoneColors.SubtleSurface,
                )
            }
        }

        // 4. Spring-Physics Morphing Capsule (`0.6f` fast / `0.8f` default Spatial springs)
        SpringMorphingCapsule(
            expanded = capsuleExpanded,
            onToggle = { capsuleExpanded = !capsuleExpanded },
            title = "SPRING CAPSULE : TAP TO MORPH",
            subtitle = "SPATIAL 0.6F FAST / 0.8F DEFAULT",
            modifier = Modifier.testTag("sandbox_spring_capsule"),
        ) {
            SandboxFrameCountCaption(vsyncProvider = { vsyncState.value })
        }

        // 5. Four-Point Sparkle Upward-Bounce Motion Primitive
        FrostedGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sandbox_sparkle_bounce"),
            sdkInt = sdkInt,
            contentPadding = PaddingValues(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FourPointSparkleBounce(
                        modifier = Modifier.size(38.dp),
                        bounceTrigger = sparkleTrigger,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "SPARKLE BOUNCE",
                        color = PhoneColors.PrimaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 11.sp,
                    )
                }

                OutlinedButton(
                    onClick = { sparkleTrigger += 1 },
                    modifier = Modifier.testTag("sandbox_trigger_sparkle_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "PULSE",
                        color = ExpressivePalette.CyanGlow,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 10.sp,
                    )
                }
            }
        }

        // 6. Live `Haze 2.1.0` Backdrop Refraction Lens Showcase (`hazeSource` + `hazeGlass`)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(ExpressivePalette.DeepObsidian)
                .testTag("sandbox_frosted_glass_card"),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = sandboxCardHazeState),
            ) {
                if (size.minDimension <= 0f) return@Canvas
                val t = vsyncState.value.elapsedSeconds
                drawCircle(
                    color = ExpressivePalette.CyanGlow.copy(alpha = 0.55f),
                    radius = size.height * 0.42f,
                    center = Offset(size.width * (0.30f + 0.18f * sin(t * 1.2f)), size.height * 0.5f),
                )
                drawCircle(
                    color = ExpressivePalette.VioletAurora.copy(alpha = 0.50f),
                    radius = size.height * 0.38f,
                    center = Offset(size.width * (0.70f + 0.16f * cos(t * 1.0f)), size.height * 0.5f),
                )
            }

            FrostedGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                shape = RoundedCornerShape(16.dp),
                hazeState = sandboxCardHazeState,
                sdkInt = sdkInt,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "HAZE 2.1.0 GLASS LENS ($glassModeLabel)",
                    color = PhoneColors.PrimaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 10.sp,
                )
            }
        }

        // 7. Continuous 120Hz AGSL "Sleeping Spark" & 2D Cellular Slot 22 Shader Previews
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sandbox_shader_preview_row"),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(74.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.BottomStart,
            ) {
                SleepingSparkBackdrop(
                    modifier = Modifier.fillMaxSize(),
                    intensity = 1.2f,
                    ignitionProgressProvider = { if (sparkleTrigger > 0) 0.8f else 0.25f },
                    sdkInt = sdkInt,
                )
                Text(
                    text = "SLEEPING SPARK",
                    color = PhoneColors.PrimaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(8.dp),
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(74.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.BottomStart,
            ) {
                Slot22GhostCorruptionBackdrop(
                    modifier = Modifier.fillMaxSize(),
                    isFlickering = ghostFlicker,
                    sdkInt = sdkInt,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "2D PARITY",
                        color = PhoneColors.PrimaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 9.sp,
                    )
                    TextButton(
                        onClick = { ghostFlicker = !ghostFlicker },
                        modifier = Modifier.testTag("sandbox_toggle_flicker_button"),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = if (ghostFlicker) "ON" else "OFF",
                            color = ExpressivePalette.CyanGlow,
                            fontFamily = AppFontFamilies.Mono,
                            fontSize = 9.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SandboxVsyncReadoutBody(
    vsyncProvider: () -> VsyncFrameSample,
    sdkInt: Int,
    glassModeLabel: String,
    shaderModeLabel: String,
) {
    val sample = vsyncProvider()
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = String.format(
                Locale.US,
                "VSYNC: %.1f HZ  |  DELTA: %.2f MS",
                sample.smoothedHz,
                sample.frameDeltaMillis,
            ),
            color = ExpressivePalette.CyanGlow,
            fontFamily = AppFontFamilies.Mono,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = "API $sdkInt  |  GLASS: $glassModeLabel  |  SHADER: $shaderModeLabel",
            color = PhoneColors.SecondaryInk,
            fontFamily = AppFontFamilies.Mono,
            fontSize = 10.sp,
        )
    }
}

@Composable
private fun SandboxFrameCountCaption(
    vsyncProvider: () -> VsyncFrameSample,
) {
    val sample = vsyncProvider()
    Text(
        text = "FRAME COUNT: ${sample.frameCount}  |  BUDGET: 8.33 MS @ 120HZ",
        color = ExpressivePalette.MintSignal,
        fontFamily = AppFontFamilies.Mono,
        fontSize = 10.sp,
    )
}
