/**
 * Full-viewport edge-to-edge Fake OS Compose host (`INV-03`, `0` `420dp` phone bezels) and
 * `INV-02` micro-app stage routing (`Micro App 01`, `SYS.MIRROR`, `STACK`).
 *
 * Attribution:
 * - Jetpack Compose Foundation, Animation (`SharedTransitionLayout`), Material 3, and WindowInsets:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 */
package com.chronicsynergy.withorwithoutit.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicsynergy.withorwithoutit.BuildConfig
import com.chronicsynergy.withorwithoutit.model.AppSlotConfig
import com.chronicsynergy.withorwithoutit.model.SlotState
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsWorldState
import com.chronicsynergy.withorwithoutit.os.StackBinderIcons
import com.chronicsynergy.withorwithoutit.ui.PhoneRoute
import com.chronicsynergy.withorwithoutit.ui.PhoneShellUiState
import com.chronicsynergy.withorwithoutit.ui.RejectedSlotPulse
import com.chronicsynergy.withorwithoutit.ui.expressive.DarkAuroraHalftoneBackdrop
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressiveMotionSandboxScreen
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressiveMotionTokens
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressivePalette
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressivePolygonPreset
import com.chronicsynergy.withorwithoutit.ui.expressive.FourPointSparkleBounce
import com.chronicsynergy.withorwithoutit.ui.expressive.FrostedGlassSurface
import com.chronicsynergy.withorwithoutit.ui.expressive.LuminousGradientPill
import com.chronicsynergy.withorwithoutit.ui.expressive.MorphingPolygonIndicator
import com.chronicsynergy.withorwithoutit.ui.expressive.RequestHighRefreshRateEffect
import com.chronicsynergy.withorwithoutit.ui.expressive.Slot22GhostCorruptionBackdrop
import com.chronicsynergy.withorwithoutit.ui.expressive.expressiveSharedBounds
import com.chronicsynergy.withorwithoutit.ui.expressive.luminousGradientBorder
import com.chronicsynergy.withorwithoutit.ui.expressive.rememberUncappedVsyncClock
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.PhoneColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun FakePhoneShellApp(
    uiState: PhoneShellUiState,
    onUnlock: () -> Unit,
    onLock: () -> Unit,
    onToggleMute: () -> Unit,
    onSlotTapped: (Int) -> Unit,
    onOpenSimSettings: () -> Unit,
    onNavigateBackToHome: () -> Unit,
    onValidateSimKey: (String) -> Unit,
    onRemoveSimKey: () -> Unit,
    onOpenDebugSandbox: () -> Unit = {},
    isDebugBuild: Boolean = BuildConfig.DEBUG,
    osWorldState: FakeOsWorldState = FakeOsWorldState(),
) {
    RequestHighRefreshRateEffect(active = true)
    val isMicroApp01Active = uiState.route == PhoneRoute.StageReadyApp01
    val isStackBinderActive = uiState.route == PhoneRoute.StageReadyApp03
    val isIsolatedMicroApp = isMicroApp01Active || isStackBinderActive
    val rootBgColor = when {
        isMicroApp01Active -> Color.Black
        isStackBinderActive -> Color(0xFF0A0A0C)
        else -> PhoneColors.ScreenBg
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(rootBgColor)
            .testTag("full_viewport_root"),
    ) {
        if (!isIsolatedMicroApp) {
            DarkAuroraHalftoneBackdrop(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("shell_aurora_backdrop"),
                intensity = 0.85f,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            PhoneStatusBar(
                clockText = uiState.clockText,
                badgeCount = uiState.badgeCount,
                showSilentBadge = uiState.showSilentBadge,
                hasActiveCloudSignal = uiState.hasActiveCloudSignal,
                isMuted = uiState.isMuted,
                isPureBlackCanvas = isIsolatedMicroApp,
                isDebugBuild = isDebugBuild,
                onSimIndicatorClick = onOpenSimSettings,
                onToggleMute = onToggleMute,
                onDebugClockLongPress = onOpenDebugSandbox,
            )

            SharedTransitionLayout(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                AnimatedContent(
                    targetState = uiState.route,
                    transitionSpec = {
                        fadeIn(animationSpec = ExpressiveMotionTokens.effectsFastSpring()) togetherWith
                            fadeOut(animationSpec = ExpressiveMotionTokens.effectsFastSpring())
                    },
                    label = "phone_route_transition",
                ) { route ->
                    when (route) {
                        PhoneRoute.LockScreen -> {
                            LockScreenView(
                                clockText = uiState.clockText,
                                badgeCount = uiState.badgeCount,
                                showSilentBadge = uiState.showSilentBadge,
                                onUnlock = onUnlock,
                            )
                        }

                        PhoneRoute.HomeGrid -> {
                            HomeGridScreen(
                                uiState = uiState,
                                osWorldState = osWorldState,
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this@AnimatedContent,
                                onSlotTapped = onSlotTapped,
                                onOpenSimSettings = onOpenSimSettings,
                                onLock = onLock,
                            )
                        }

                        is PhoneRoute.NoNetworkGate -> {
                            NoNetworkGateScreen(
                                isNetworkOnline = uiState.isNetworkOnline,
                                isSimValidated = uiState.isSimValidated,
                                onOpenSimSettings = onOpenSimSettings,
                                onBackToHome = onNavigateBackToHome,
                            )
                        }

                        PhoneRoute.SettingsSimNetwork -> {
                            SimNetworkSettingsScreen(
                                uiState = uiState,
                                isDebugBuild = isDebugBuild,
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this@AnimatedContent,
                                onValidateSimKey = onValidateSimKey,
                                onRemoveSimKey = onRemoveSimKey,
                                onToggleMute = onToggleMute,
                                onOpenDebugSandbox = onOpenDebugSandbox,
                                onBackToHome = onNavigateBackToHome,
                            )
                        }

                        PhoneRoute.StageReadyApp01 -> {
                            MicroApp01StagePlaceholder(
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this@AnimatedContent,
                                onBackToHome = onNavigateBackToHome,
                            )
                        }

                        PhoneRoute.StageReadyApp02 -> {
                            SysMirrorStagePlaceholder(
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this@AnimatedContent,
                                onBackToHome = onNavigateBackToHome,
                            )
                        }

                        PhoneRoute.StageReadyApp03 -> {
                            StackStagePlaceholder(
                                stackCounterText = osWorldState.stackCounterText,
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this@AnimatedContent,
                                onBackToHome = onNavigateBackToHome,
                            )
                        }

                        PhoneRoute.DebugMotionSandbox -> {
                            if (isDebugBuild) {
                                ExpressiveMotionSandboxScreen(
                                    onBack = onNavigateBackToHome,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhoneStatusBar(
    clockText: String,
    badgeCount: Int,
    showSilentBadge: Boolean,
    hasActiveCloudSignal: Boolean,
    isMuted: Boolean,
    isPureBlackCanvas: Boolean,
    isDebugBuild: Boolean,
    onSimIndicatorClick: () -> Unit,
    onToggleMute: () -> Unit,
    onDebugClockLongPress: () -> Unit,
) {
    val barBg = if (isPureBlackCanvas) Color.Black else PhoneColors.ScreenBg.copy(alpha = 0.72f)
    val clockModifier = if (isDebugBuild) {
        Modifier
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onLongClick = onDebugClockLongPress,
            )
            .testTag("status_clock")
    } else {
        Modifier.testTag("status_clock")
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(barBg)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("phone_status_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = clockText,
                color = PhoneColors.PrimaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = clockModifier,
            )

            if (showSilentBadge) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isPureBlackCanvas) Color(0xFF0A0A0A) else PhoneColors.SubtleSurface)
                        .border(1.dp, PhoneColors.HairlineBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                        .testTag("status_silent_badge"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = PhoneColors.SecondaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 10.sp,
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onSimIndicatorClick)
                    .padding(horizontal = 6.dp, vertical = 3.dp)
                    .testTag("status_sim_indicator"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                SimSignalBarsIcon(active = hasActiveCloudSignal)
                Text(
                    text = if (hasActiveCloudSignal) "SIM" else "NO SIM",
                    color = if (hasActiveCloudSignal) PhoneColors.SignalActive else PhoneColors.SignalLost,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 10.sp,
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isPureBlackCanvas) Color(0xFF0A0A0A) else PhoneColors.SubtleSurface)
                    .border(
                        width = 1.dp,
                        color = if (isMuted) PhoneColors.HairlineBorder else PhoneColors.SecondaryInk.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(6.dp),
                    )
                    .clickable(onClick = onToggleMute)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
                    .testTag("status_mute_toggle"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isMuted) "MUTED" else "SOUND ON",
                    color = if (isMuted) PhoneColors.DimInk else PhoneColors.PrimaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 10.sp,
                )
            }
        }
    }
}

@Composable
private fun SimSignalBarsIcon(active: Boolean) {
    val barColor = if (active) PhoneColors.SignalActive else PhoneColors.DimInk
    Canvas(modifier = Modifier.size(width = 14.dp, height = 11.dp)) {
        if (size.minDimension <= 0f) return@Canvas
        val barWidth = size.width / 6f
        val gap = barWidth * 0.5f
        for (i in 0 until 4) {
            val fraction = (i + 1) / 4f
            val barHeight = size.height * fraction
            val x = i * (barWidth + gap)
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(1f, 1f),
            )
        }
        if (!active) {
            drawLine(
                color = PhoneColors.SignalLost,
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun LockScreenView(
    clockText: String,
    badgeCount: Int,
    showSilentBadge: Boolean,
    onUnlock: () -> Unit,
) {
    var accumulatedDrag by remember { mutableStateOf(0f) }
    val dragOffsetY = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { accumulatedDrag = 0f },
                    onDragEnd = {
                        coroutineScope.launch {
                            dragOffsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = ExpressiveMotionTokens.spatialFastSpring(),
                            )
                        }
                    },
                    onDragCancel = {
                        coroutineScope.launch {
                            dragOffsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = ExpressiveMotionTokens.spatialFastSpring(),
                            )
                        }
                    },
                    onVerticalDrag = { _, dragAmount ->
                        accumulatedDrag += dragAmount
                        coroutineScope.launch {
                            dragOffsetY.snapTo((accumulatedDrag * 0.35f).coerceIn(-64f, 18f))
                        }
                        if (accumulatedDrag < -48f) {
                            onUnlock()
                        }
                    },
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onUnlock,
            )
            .padding(horizontal = 24.dp, vertical = 36.dp)
            .testTag("lock_screen"),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp)
                .offset { IntOffset(0, dragOffsetY.value.roundToInt()) },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = clockText,
                color = PhoneColors.PrimaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 54.sp,
                letterSpacing = 3.sp,
            )

            if (showSilentBadge) {
                Spacer(modifier = Modifier.height(14.dp))
                FrostedGlassSurface(
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = PhoneColors.SecondaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset { IntOffset(0, (dragOffsetY.value * 0.5f).roundToInt()) },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(ExpressivePalette.CyanGlow.copy(alpha = 0.62f))
            )
            Spacer(modifier = Modifier.height(12.dp))
            LuminousGradientPill(
                shape = CircleShape,
                borderWidth = 1.2.dp,
                glowWidth = 5.dp,
                contentPadding = PaddingValues(0.dp),
            ) {
                FrostedGlassSurface(
                    shape = CircleShape,
                    borderColor = Color.Transparent,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = "SWIPE OR TAP TO UNLOCK",
                        color = PhoneColors.PrimaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun HomeGridScreen(
    uiState: PhoneShellUiState,
    osWorldState: FakeOsWorldState,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onSlotTapped: (Int) -> Unit,
    onOpenSimSettings: () -> Unit,
    onLock: () -> Unit,
) {
    val columns = 4
    val totalCells = uiState.shellConfig.totalGridCells(minCells = 24, columns = columns)
    val rows = totalCells / columns
    val slotsByPos = remember(uiState.shellConfig) { uiState.shellConfig.slotsByPosition() }
    val stackIconMeta = osWorldState.homeGridIcons[FakeOsGridDefaults.ID_APP_03]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("home_grid_screen"),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            for (rowIndex in 0 until rows) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (colIndex in 0 until columns) {
                        val gridPosition = rowIndex * columns + colIndex + 1
                        val slot = slotsByPos[gridPosition]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (slot != null) {
                                HomeAppSlotTile(
                                    slot = slot,
                                    stackCounterText = stackIconMeta?.counterText,
                                    hasUnopenedPackBadge = stackIconMeta?.hasUnopenedPackBadge == true,
                                    rejectedPulse = uiState.rejectedSlotPulse,
                                    ghostFlickerCount = uiState.ghostFlickerCount,
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    onTap = { onSlotTapped(slot.slotNumber) },
                                )
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .testTag("grid_empty_$gridPosition")
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Diegetic Fake Phone OS Bottom Dock with Frosted Glass Chrome
        FrostedGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onOpenSimSettings,
                    modifier = Modifier
                        .expressiveSharedBounds(
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            key = "sim_settings_bounds",
                            clipShape = RoundedCornerShape(12.dp),
                        )
                        .testTag("dock_sim_settings_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ExpressivePalette.GlassRimLight.copy(alpha = 0.65f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "SIM & NETWORK",
                        color = PhoneColors.PrimaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 11.sp,
                    )
                }

                TextButton(
                    onClick = onLock,
                    modifier = Modifier.testTag("dock_lock_button"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "LOCK",
                        color = PhoneColors.SecondaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun HomeAppSlotTile(
    slot: AppSlotConfig,
    stackCounterText: String?,
    hasUnopenedPackBadge: Boolean,
    rejectedPulse: RejectedSlotPulse?,
    ghostFlickerCount: Int,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onTap: () -> Unit,
) {
    val shakeOffset = remember { Animatable(0f) }
    val pulseSequence = if (rejectedPulse?.slotNumber == slot.slotNumber) rejectedPulse.sequence else 0

    LaunchedEffect(pulseSequence) {
        if (pulseSequence > 0) {
            shakeOffset.snapTo(-6f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = ExpressiveMotionTokens.spatialFastSpring(),
            )
        }
    }

    var ghostLit by remember { mutableStateOf(false) }
    LaunchedEffect(ghostFlickerCount) {
        if (slot.state == SlotState.GHOST && ghostFlickerCount > 0) {
            ghostLit = true
            delay(130L)
            ghostLit = false
        }
    }

    val labelText = slot.displayLabel
    val sharedBoundsKey = when {
        slot.state == SlotState.ACTIVE && (slot.appId == "app_01_end_reader" || slot.slotNumber == 1) -> "slot_01_bounds"
        slot.state == SlotState.ACTIVE && (slot.appId == "app_02_live_terminal" || slot.slotNumber == 2) -> "slot_02_bounds"
        slot.state == SlotState.ACTIVE && (slot.appId == "app_03_stack" || slot.slotNumber == 3) -> "slot_03_bounds"
        else -> null
    }
    val vsync by rememberUncappedVsyncClock(active = slot.state == SlotState.ACTIVE && slot.icon == "terminal")

    Column(
        modifier = Modifier
            .offset { IntOffset(shakeOffset.value.dp.roundToPx(), 0) }
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTap,
            )
            .padding(horizontal = 2.dp, vertical = 2.dp)
            .testTag("app_slot_${slot.slot}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (slot.state) {
            SlotState.ACTIVE -> {
                val tileShape = RoundedCornerShape(14.dp)
                val baseTileModifier = if (sharedBoundsKey != null) {
                    Modifier
                        .size(50.dp)
                        .expressiveSharedBounds(
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            key = sharedBoundsKey,
                            clipShape = tileShape,
                        )
                } else {
                    Modifier.size(50.dp)
                }

                when (slot.icon) {
                    "terminal" -> {
                        Box(
                            modifier = baseTileModifier
                                .luminousGradientBorder(
                                    shape = tileShape,
                                    angleDegrees = (vsync.elapsedSeconds * 64f) % 360f,
                                    borderWidth = 1.2.dp,
                                    glowWidth = 4.dp,
                                )
                                .clip(tileShape)
                                .background(ExpressivePalette.GlassTint.copy(alpha = 0.90f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = ">_",
                                color = PhoneColors.SignalActive,
                                fontFamily = AppFontFamilies.Mono,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    "stack" -> {
                        Box(
                            modifier = baseTileModifier
                                .clip(tileShape)
                                .background(Color(0xFF0A0A0C))
                                .border(1.dp, Color(0xFFEDEDED).copy(alpha = 0.55f), tileShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = StackBinderIcons.BinderGrid2x2,
                                contentDescription = "STACK",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                            if (hasUnopenedPackBadge) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(5.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .testTag("slot_03_unopened_pack_badge"),
                                )
                            }
                        }
                    }

                    else -> {
                        Box(
                            modifier = baseTileModifier
                                .clip(tileShape)
                                .background(PhoneColors.ElevatedSurface)
                                .border(1.dp, PhoneColors.HairlineBorder, tileShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            DarkBubbleGlyph()
                        }
                    }
                }
            }

            SlotState.LOCKED -> {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .alpha(0.46f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(PhoneColors.ElevatedSurface)
                        .border(1.dp, PhoneColors.HairlineBorder, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    LockedGlyph()
                }
            }

            SlotState.GHOST -> {
                GhostCorruptedOutline(isFlickering = ghostLit)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (labelText.isNotEmpty()) {
            Text(
                text = labelText,
                color = if (slot.state == SlotState.LOCKED) PhoneColors.DimInk else PhoneColors.SecondaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            if (slot.icon == "stack" && !stackCounterText.isNullOrEmpty()) {
                Text(
                    text = stackCounterText,
                    color = Color(0xFFB8B8BE),
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 8.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            Spacer(modifier = Modifier.height(11.dp))
        }
    }
}

@Composable
private fun DarkBubbleGlyph() {
    Canvas(modifier = Modifier.size(24.dp)) {
        if (size.minDimension <= 0f) return@Canvas
        val bubbleWidth = size.width * 0.84f
        val bubbleHeight = size.height * 0.68f
        val left = (size.width - bubbleWidth) / 2f
        val top = size.height * 0.12f

        drawRoundRect(
            color = PhoneColors.SubtleSurface,
            topLeft = Offset(left, top),
            size = Size(bubbleWidth, bubbleHeight),
            cornerRadius = CornerRadius(8f, 8f),
        )
        drawRoundRect(
            color = PhoneColors.SecondaryInk.copy(alpha = 0.55f),
            topLeft = Offset(left, top),
            size = Size(bubbleWidth, bubbleHeight),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(width = 1.8f),
        )
        val tail = Path().apply {
            moveTo(left + bubbleWidth * 0.26f, top + bubbleHeight)
            lineTo(left + bubbleWidth * 0.16f, size.height * 0.92f)
            lineTo(left + bubbleWidth * 0.44f, top + bubbleHeight)
            close()
        }
        drawPath(path = tail, color = PhoneColors.SecondaryInk.copy(alpha = 0.55f))
    }
}

@Composable
private fun LockedGlyph() {
    Canvas(modifier = Modifier.size(20.dp)) {
        if (size.minDimension <= 0f) return@Canvas
        val bodyWidth = size.width * 0.68f
        val bodyHeight = size.height * 0.50f
        val bodyLeft = (size.width - bodyWidth) / 2f
        val bodyTop = size.height * 0.42f

        drawArc(
            color = PhoneColors.SecondaryInk,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(size.width * 0.28f, size.height * 0.12f),
            size = Size(size.width * 0.44f, size.height * 0.52f),
            style = Stroke(width = 1.8f),
        )
        drawRoundRect(
            color = PhoneColors.SecondaryInk,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 1.8f),
        )
    }
}

@Composable
private fun GhostCorruptedOutline(isFlickering: Boolean) {
    val strokeColor = if (isFlickering) PhoneColors.GhostFlickerStroke else PhoneColors.GhostStroke
    val jitter = if (isFlickering) 2.5f else 0.8f
    val slotShape = RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(slotShape),
        contentAlignment = Alignment.Center,
    ) {
        Slot22GhostCorruptionBackdrop(
            modifier = Modifier.fillMaxSize(),
            isFlickering = isFlickering,
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (isFlickering) 0.72f else 0.34f)
        ) {
            if (size.minDimension <= 0f) return@Canvas
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 6f), phase = if (isFlickering) 4f else 0f)
            drawRoundRect(
                color = strokeColor,
                topLeft = Offset(2f, 2f),
                size = Size(size.width - 4f, size.height - 4f),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(width = 1.2f, pathEffect = dashEffect),
            )
            drawLine(
                color = strokeColor,
                start = Offset(size.width * 0.22f - jitter, size.height * 0.38f),
                end = Offset(size.width * 0.78f + jitter, size.height * 0.38f),
                strokeWidth = 1f,
            )
            drawLine(
                color = strokeColor,
                start = Offset(size.width * 0.30f + jitter, size.height * 0.62f),
                end = Offset(size.width * 0.66f - jitter, size.height * 0.62f),
                strokeWidth = 1f,
            )
        }
    }
}

@Composable
private fun NoNetworkGateScreen(
    isNetworkOnline: Boolean,
    isSimValidated: Boolean,
    onOpenSimSettings: () -> Unit,
    onBackToHome: () -> Unit,
) {
    BackHandler(onBack = onBackToHome)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("no_network_gate_screen"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FrostedGlassSurface(
            shape = RoundedCornerShape(16.dp),
            borderColor = PhoneColors.SignalLost.copy(alpha = 0.55f),
            contentPadding = PaddingValues(22.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "NO NETWORK SIGNAL — INSERT SIM KEY IN SETTINGS",
                    color = PhoneColors.PrimaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isSimValidated && !isNetworkOnline) {
                        "STATUS: NETWORK CONNECTION OFFLINE"
                    } else {
                        "STATUS: VALIDATED CLOUD AI SIM KEY REQUIRED"
                    },
                    color = PhoneColors.SecondaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onOpenSimSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gate_open_sim_settings_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PhoneColors.SignalActive,
                        contentColor = Color(0xFF041014),
                    ),
                ) {
                    Text(
                        text = "SIM & NETWORK",
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onBackToHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gate_back_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PhoneColors.HairlineBorder),
                ) {
                    Text(
                        text = "BACK",
                        color = PhoneColors.SecondaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 12.sp,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SimNetworkSettingsScreen(
    uiState: PhoneShellUiState,
    isDebugBuild: Boolean,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onValidateSimKey: (String) -> Unit,
    onRemoveSimKey: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenDebugSandbox: () -> Unit,
    onBackToHome: () -> Unit,
) {
    BackHandler(onBack = onBackToHome)

    var keyInput by rememberSaveable { mutableStateOf("") }
    var revealInput by rememberSaveable { mutableStateOf(false) }
    val vsync by rememberUncappedVsyncClock(active = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .expressiveSharedBounds(
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                key = "sim_settings_bounds",
                clipShape = RoundedCornerShape(16.dp),
            )
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
            .testTag("sim_settings_screen"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "SETTINGS : SIM & NETWORK",
                color = PhoneColors.PrimaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )

            TextButton(
                onClick = onBackToHome,
                modifier = Modifier.testTag("settings_back_button"),
            ) {
                Text(
                    text = "BACK",
                    color = PhoneColors.SignalActive,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 11.sp,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // SIM Signal Status Card with Frosted Glass & Morphing Indicator
        FrostedGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            uiState.hasActiveCloudSignal -> "CARRIER: CLOUD AI ACTIVE"
                            uiState.isSimValidated && !uiState.isNetworkOnline -> "CARRIER: SIM READY (DEVICE OFFLINE)"
                            else -> "CARRIER: NO SIM KEY ACTIVE"
                        },
                        color = if (uiState.hasActiveCloudSignal) PhoneColors.SignalActive else PhoneColors.SignalLost,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )

                    if (uiState.maskedSimKey != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "STORED SIM: ${uiState.maskedSimKey}",
                            color = PhoneColors.SecondaryInk,
                            fontFamily = AppFontFamilies.Mono,
                            fontSize = 11.sp,
                        )
                    }
                }

                if (uiState.hasActiveCloudSignal || uiState.isValidatingKey) {
                    Spacer(modifier = Modifier.width(10.dp))
                    MorphingPolygonIndicator(
                        modifier = Modifier.size(26.dp),
                        preset = if (uiState.isValidatingKey) {
                            ExpressivePolygonPreset.STARBURST_PULSE
                        } else {
                            ExpressivePolygonPreset.SCALLOPED_ORBIT
                        },
                        primaryColor = ExpressivePalette.CyanGlow,
                        secondaryColor = ExpressivePalette.MintSignal,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = keyInput,
            onValueChange = { keyInput = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sim_key_input"),
            singleLine = true,
            label = {
                Text(
                    text = "GEMINI API SIM KEY",
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 11.sp,
                )
            },
            visualTransformation = if (revealInput) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                TextButton(onClick = { revealInput = !revealInput }) {
                    Text(
                        text = if (revealInput) "HIDE" else "SHOW",
                        color = PhoneColors.SecondaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 10.sp,
                    )
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = PhoneColors.PrimaryInk,
                unfocusedTextColor = PhoneColors.PrimaryInk,
                focusedBorderColor = PhoneColors.SignalActive,
                unfocusedBorderColor = PhoneColors.HairlineBorder,
                focusedLabelColor = PhoneColors.SignalActive,
                unfocusedLabelColor = PhoneColors.SecondaryInk,
            ),
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = { onValidateSimKey(keyInput) },
            enabled = !uiState.isValidatingKey,
            modifier = Modifier
                .fillMaxWidth()
                .luminousGradientBorder(
                    shape = RoundedCornerShape(10.dp),
                    angleDegrees = (vsync.elapsedSeconds * 70f) % 360f,
                    borderWidth = 1.2.dp,
                    glowWidth = 4.dp,
                )
                .testTag("sim_validate_button"),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PhoneColors.SignalActive,
                contentColor = Color(0xFF041014),
            ),
        ) {
            if (uiState.isValidatingKey) {
                MorphingPolygonIndicator(
                    modifier = Modifier.size(18.dp),
                    preset = ExpressivePolygonPreset.STARBURST_PULSE,
                    primaryColor = Color(0xFF041014),
                    secondaryColor = Color(0xFF173545),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "VALIDATING...",
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 12.sp,
                )
            } else {
                Text(
                    text = "VALIDATE & SAVE SIM KEY",
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                keyInput = ""
                onRemoveSimKey()
            },
            enabled = uiState.hasStoredSimKey && !uiState.isValidatingKey,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sim_remove_button"),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, PhoneColors.HairlineBorder),
        ) {
            Text(
                text = "REMOVE SIM KEY",
                color = if (uiState.hasStoredSimKey) PhoneColors.SignalLost else PhoneColors.DimInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 12.sp,
            )
        }

        if (!uiState.simStatusMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = uiState.simStatusMessage,
                color = if (uiState.hasActiveCloudSignal) PhoneColors.SignalActive else PhoneColors.SecondaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 11.sp,
                modifier = Modifier.testTag("sim_status_message"),
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Sound & Haptics toggle inside Settings
        FrostedGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "MUTE SOUND & HAPTICS",
                    color = PhoneColors.PrimaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 11.sp,
                )
                Switch(
                    checked = uiState.isMuted,
                    onCheckedChange = { onToggleMute() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PhoneColors.PrimaryInk,
                        checkedTrackColor = PhoneColors.SubtleSurface,
                        uncheckedThumbColor = PhoneColors.SignalActive,
                        uncheckedTrackColor = PhoneColors.SubtleSurface,
                    ),
                )
            }
        }

        if (isDebugBuild) {
            Spacer(modifier = Modifier.height(18.dp))
            OutlinedButton(
                onClick = onOpenDebugSandbox,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("debug_open_motion_sandbox_button"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ExpressivePalette.VioletAurora.copy(alpha = 0.55f)),
            ) {
                Text(
                    text = "DEV : 120HZ MOTION SANDBOX",
                    color = ExpressivePalette.CyanGlow,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

/**
 * INV-02: Micro App 01 preserves a pure #000000 pitch-black canvas with 0 frosted-glass,
 * 0 aurora/halftone chrome, 0 luminous borders, 0 contact headers, and 0 avatars.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun MicroApp01StagePlaceholder(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onBackToHome: () -> Unit,
) {
    BackHandler(onBack = onBackToHome)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .expressiveSharedBounds(
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                key = "slot_01_bounds",
                clipShape = RoundedCornerShape(0.dp),
            )
            .background(Color.Black)
            .padding(24.dp)
            .testTag("stage_ready_app_01"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .background(Color.Black)
                .padding(horizontal = 20.dp, vertical = 28.dp)
                .testTag("app01_pure_black_canvas"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "[M3 STAGE READY: APP_01]",
                color = PhoneColors.PrimaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(22.dp))

            OutlinedButton(
                onClick = onBackToHome,
                modifier = Modifier.testTag("stage_back_button"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, PhoneColors.HairlineBorder),
            ) {
                Text(
                    text = "BACK TO HOME",
                    color = PhoneColors.PrimaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

/**
 * Micro App 02 (SYS.MIRROR) stage placeholder styled with Liquid Expressive chrome
 * while preserving the ENG-M2 [M4 STAGE READY: SYS.MIRROR] placeholder (0% story prose).
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SysMirrorStagePlaceholder(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onBackToHome: () -> Unit,
) {
    BackHandler(onBack = onBackToHome)
    var sparkleCount by rememberSaveable { mutableIntStateOf(0) }
    val vsync by rememberUncappedVsyncClock(active = true)
    val cardShape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .expressiveSharedBounds(
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                key = "slot_02_bounds",
                clipShape = RoundedCornerShape(18.dp),
            )
            .padding(24.dp)
            .testTag("stage_ready_app_02"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FrostedGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .luminousGradientBorder(
                    shape = cardShape,
                    angleDegrees = (vsync.elapsedSeconds * 68f) % 360f,
                    borderWidth = 1.4.dp,
                    glowWidth = 6.dp,
                )
                .testTag("sys_mirror_expressive_chrome"),
            shape = cardShape,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 26.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MorphingPolygonIndicator(
                        modifier = Modifier.size(30.dp),
                        preset = ExpressivePolygonPreset.SCALLOPED_ORBIT,
                    )
                    FourPointSparkleBounce(
                        modifier = Modifier
                            .size(32.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { sparkleCount += 1 },
                            ),
                        bounceTrigger = sparkleCount,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "[M4 STAGE READY: SYS.MIRROR]",
                    color = PhoneColors.SignalActive,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(22.dp))

                OutlinedButton(
                    onClick = onBackToHome,
                    modifier = Modifier.testTag("stage_back_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ExpressivePalette.GlassRimLight.copy(alpha = 0.65f)),
                ) {
                    Text(
                        text = "BACK TO HOME",
                        color = PhoneColors.PrimaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 12.sp,
                    )
                }
            }
        }
    }
}

/**
 * INV-02: Slot 03 (`STACK`) preserves a 0%-saturation `#0A0A0C`–`#FFFFFF` achromatic canvas
 * prior to full `54`-card procedural binder and `3D` pack opener assembly in `ENG-M5`.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun StackStagePlaceholder(
    stackCounterText: String,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onBackToHome: () -> Unit,
) {
    BackHandler(onBack = onBackToHome)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .expressiveSharedBounds(
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                key = "slot_03_bounds",
                clipShape = RoundedCornerShape(0.dp),
            )
            .background(Color(0xFF0A0A0C))
            .padding(24.dp)
            .testTag("stage_ready_app_03"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = StackBinderIcons.BinderGrid2x2,
            contentDescription = "STACK",
            tint = Color.White,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "[ENG-M5 STAGE READY: STACK $stackCounterText]",
            color = Color.White,
            fontFamily = AppFontFamilies.Mono,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(22.dp))
        OutlinedButton(
            onClick = onBackToHome,
            modifier = Modifier.testTag("stage_back_button"),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, Color(0xFF3A3A40)),
        ) {
            Text(
                text = "BACK TO HOME",
                color = Color.White,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 12.sp,
            )
        }
    }
}
