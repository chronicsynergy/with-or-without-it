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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.PhoneColors
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ExpressiveMotionSandboxScreen(
    onBack: () -> Unit,
    sdkInt: Int = Build.VERSION.SDK_INT,
) {
    BackHandler(onBack = onBack)

    RequestHighRefreshRateEffect(active = true, targetHz = 120f)
    val vsync by rememberUncappedVsyncClock(active = true)

    var capsuleExpanded by rememberSaveable { mutableStateOf(false) }
    var sparkleTrigger by rememberSaveable { mutableIntStateOf(0) }
    var ghostFlicker by rememberSaveable { mutableStateOf(false) }

    val glassModeLabel = when (resolveGlassRenderMode(sdkInt)) {
        GlassRenderMode.API31_HARDWARE_RENDER_EFFECT -> "RENDER_EFFECT"
        GlassRenderMode.API29_TRANSLUCENT_TONAL_FALLBACK -> "TONAL_FALLBACK"
    }
    val shaderModeLabel = when (resolveShaderRenderMode(sdkInt)) {
        ShaderRenderMode.API33_AGSL_RUNTIME_SHADER -> "AGSL_SHADER"
        ShaderRenderMode.API29_CANVAS_GRADIENT_FALLBACK -> "CANVAS_FALLBACK"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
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

        // 1. Live VSYNC Cadence & API Capability Readout
        FrostedGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sandbox_vsync_readout"),
            sdkInt = sdkInt,
            contentPadding = PaddingValues(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = String.format(
                        Locale.US,
                        "VSYNC: %.1f HZ  |  DELTA: %.2f MS",
                        vsync.smoothedHz,
                        vsync.frameDeltaMillis,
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

        // 2. Luminous Multi-Stop Animated Gradient Pill Border
        LuminousGradientPill(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sandbox_luminous_pill"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(
                text = "LUMINOUS SWEEP BORDER",
                color = PhoneColors.PrimaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        // 3. Scalloped & Starburst RoundedPolygon / Morph Indicators
        FrostedGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sandbox_polygon_morph_row"),
            sdkInt = sdkInt,
            contentPadding = PaddingValues(14.dp),
        ) {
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
                        text = "SCALLOPED",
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
                        text = "STARBURST",
                        color = PhoneColors.SecondaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 10.sp,
                    )
                }
            }
        }

        // 4. Spring-Physics Morphing Capsule
        SpringMorphingCapsule(
            expanded = capsuleExpanded,
            onToggle = { capsuleExpanded = !capsuleExpanded },
            title = "SPRING CAPSULE : TAP TO MORPH",
            subtitle = "LOW-BOUNCY SPATIAL SPRING",
            modifier = Modifier.testTag("sandbox_spring_capsule"),
        ) {
            Text(
                text = "FRAME COUNT: ${vsync.frameCount}  |  BUDGET: 8.33 MS @ 120HZ",
                color = ExpressivePalette.MintSignal,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 10.sp,
            )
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
                    shape = RoundedCornerShape(10.dp),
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

        // 6. API 31+ RenderEffect Frosted Glass Lens Showcase
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ExpressivePalette.DeepObsidian)
                .testTag("sandbox_frosted_glass_card"),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .frostedBackdropBlur(blurRadius = 18.dp, sdkInt = sdkInt),
            ) {
                if (size.minDimension <= 0f) return@Canvas
                val t = vsync.elapsedSeconds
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
                sdkInt = sdkInt,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "FROSTED GLASS LENS ($glassModeLabel)",
                    color = PhoneColors.PrimaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 10.sp,
                )
            }
        }

        // 7. API 33+ AGSL Aurora / Halftone & Ghost Shader Previews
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
                    .clip(RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.BottomStart,
            ) {
                DarkAuroraHalftoneBackdrop(
                    modifier = Modifier.fillMaxSize(),
                    intensity = 1.2f,
                    sdkInt = sdkInt,
                )
                Text(
                    text = "AURORA HALFTONE",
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
                    .clip(RoundedCornerShape(14.dp)),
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
                        text = "GHOST SHADER",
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
