package com.chronicsynergy.withorwithoutit.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.chronicsynergy.withorwithoutit.model.AppSlotConfig
import com.chronicsynergy.withorwithoutit.model.SlotState
import com.chronicsynergy.withorwithoutit.ui.PhoneRoute
import com.chronicsynergy.withorwithoutit.ui.PhoneShellUiState
import com.chronicsynergy.withorwithoutit.ui.RejectedSlotPulse
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.PhoneColors
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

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
) {
    ResponsivePhoneFrame {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PhoneColors.ScreenBg)
        ) {
            PhoneStatusBar(
                clockText = uiState.clockText,
                badgeCount = uiState.badgeCount,
                showSilentBadge = uiState.showSilentBadge,
                hasActiveCloudSignal = uiState.hasActiveCloudSignal,
                isMuted = uiState.isMuted,
                onSimIndicatorClick = onOpenSimSettings,
                onToggleMute = onToggleMute,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (uiState.route) {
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
                            onValidateSimKey = onValidateSimKey,
                            onRemoveSimKey = onRemoveSimKey,
                            onToggleMute = onToggleMute,
                            onBackToHome = onNavigateBackToHome,
                        )
                    }

                    PhoneRoute.StageReadyApp01 -> {
                        StagePlaceholderScreen(
                            stageBanner = "[M3 STAGE READY: APP_01]",
                            testTagName = "stage_ready_app_01",
                            onBackToHome = onNavigateBackToHome,
                        )
                    }

                    PhoneRoute.StageReadyApp02 -> {
                        StagePlaceholderScreen(
                            stageBanner = "[M4 STAGE READY: SYS.MIRROR]",
                            testTagName = "stage_ready_app_02",
                            onBackToHome = onNavigateBackToHome,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResponsivePhoneFrame(
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PhoneColors.DesktopBackdrop),
        contentAlignment = Alignment.Center,
    ) {
        val isDesktopOrLandscape = maxWidth >= 600.dp || maxWidth > maxHeight * 0.85f

        if (!isDesktopOrLandscape) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PhoneColors.ScreenBg)
                    .systemBarsPadding()
                    .testTag("portrait_phone_viewport")
            ) {
                content()
            }
        } else {
            val maxFrameHeight = (maxHeight - 32.dp).coerceAtLeast(320.dp).coerceAtMost(880.dp)
            val proportionalWidth = (maxFrameHeight * 0.49f).coerceIn(320.dp, 420.dp)
            val frameWidth = proportionalWidth.coerceAtMost((maxWidth - 32.dp).coerceAtLeast(280.dp))

            Surface(
                modifier = Modifier
                    .width(frameWidth)
                    .height(maxFrameHeight)
                    .testTag("desktop_phone_frame"),
                shape = RoundedCornerShape(30.dp),
                color = PhoneColors.PhoneBezel,
                border = BorderStroke(1.dp, PhoneColors.PhoneBezelStroke),
                shadowElevation = 18.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .width(52.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(PhoneColors.HairlineBorder)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(PhoneColors.ScreenBg)
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneStatusBar(
    clockText: String,
    badgeCount: Int,
    showSilentBadge: Boolean,
    hasActiveCloudSignal: Boolean,
    isMuted: Boolean,
    onSimIndicatorClick: () -> Unit,
    onToggleMute: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PhoneColors.ScreenBg)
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
                modifier = Modifier.testTag("status_clock"),
            )

            if (showSilentBadge) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(PhoneColors.SubtleSurface)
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
                    .background(PhoneColors.SubtleSurface)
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PhoneColors.ScreenBg)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { accumulatedDrag = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        accumulatedDrag += dragAmount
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
                .padding(top = 48.dp),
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
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(PhoneColors.ElevatedSurface)
                        .border(1.dp, PhoneColors.HairlineBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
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
            modifier = Modifier.align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(PhoneColors.SecondaryInk.copy(alpha = 0.5f))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "SWIPE OR TAP TO UNLOCK",
                color = PhoneColors.SecondaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 11.sp,
                letterSpacing = 1.4.sp,
            )
        }
    }
}

@Composable
private fun HomeGridScreen(
    uiState: PhoneShellUiState,
    onSlotTapped: (Int) -> Unit,
    onOpenSimSettings: () -> Unit,
    onLock: () -> Unit,
) {
    val columns = 4
    val totalCells = uiState.shellConfig.totalGridCells(minCells = 24, columns = columns)
    val rows = totalCells / columns
    val slotsByPos = remember(uiState.shellConfig) { uiState.shellConfig.slotsByPosition() }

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
                                    rejectedPulse = uiState.rejectedSlotPulse,
                                    ghostFlickerCount = uiState.ghostFlickerCount,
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

        // Diegetic Fake Phone OS Bottom Dock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(PhoneColors.ElevatedSurface)
                .border(1.dp, PhoneColors.HairlineBorder, RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onOpenSimSettings,
                modifier = Modifier.testTag("dock_sim_settings_button"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, PhoneColors.HairlineBorder),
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

@Composable
private fun HomeAppSlotTile(
    slot: AppSlotConfig,
    rejectedPulse: RejectedSlotPulse?,
    ghostFlickerCount: Int,
    onTap: () -> Unit,
) {
    val shakeOffset = remember { Animatable(0f) }
    val pulseSequence = if (rejectedPulse?.slotNumber == slot.slotNumber) rejectedPulse.sequence else 0

    LaunchedEffect(pulseSequence) {
        if (pulseSequence > 0) {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(-5f, tween(durationMillis = 40))
            shakeOffset.animateTo(5f, tween(durationMillis = 45))
            shakeOffset.animateTo(-3f, tween(durationMillis = 40))
            shakeOffset.animateTo(0f, tween(durationMillis = 40))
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
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(PhoneColors.ElevatedSurface)
                        .border(1.dp, PhoneColors.HairlineBorder, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (slot.icon == "terminal") {
                        Text(
                            text = ">_",
                            color = PhoneColors.SignalActive,
                            fontFamily = AppFontFamilies.Mono,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    } else {
                        DarkBubbleGlyph()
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
        } else {
            Spacer(modifier = Modifier.height(11.dp))
        }
    }
}

@Composable
private fun DarkBubbleGlyph() {
    Canvas(modifier = Modifier.size(24.dp)) {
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

    Canvas(
        modifier = Modifier
            .size(50.dp)
            .alpha(if (isFlickering) 0.62f else 0.26f)
    ) {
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
            .background(PhoneColors.ScreenBg)
            .padding(24.dp)
            .testTag("no_network_gate_screen"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(PhoneColors.ElevatedSurface)
                .border(1.dp, PhoneColors.SignalLost.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(22.dp),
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

@Composable
private fun SimNetworkSettingsScreen(
    uiState: PhoneShellUiState,
    onValidateSimKey: (String) -> Unit,
    onRemoveSimKey: () -> Unit,
    onToggleMute: () -> Unit,
    onBackToHome: () -> Unit,
) {
    BackHandler(onBack = onBackToHome)

    var keyInput by rememberSaveable { mutableStateOf("") }
    var revealInput by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PhoneColors.ScreenBg)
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

        // SIM Signal Status Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(PhoneColors.ElevatedSurface)
                .border(1.dp, PhoneColors.HairlineBorder, RoundedCornerShape(14.dp))
                .padding(16.dp),
        ) {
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
                .testTag("sim_validate_button"),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PhoneColors.SignalActive,
                contentColor = Color(0xFF041014),
            ),
        ) {
            if (uiState.isValidatingKey) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = Color(0xFF041014),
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

        // Sound & Haptics toggle inside Settings as well
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(PhoneColors.ElevatedSurface)
                .border(1.dp, PhoneColors.HairlineBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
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
}

@Composable
private fun StagePlaceholderScreen(
    stageBanner: String,
    testTagName: String,
    onBackToHome: () -> Unit,
) {
    BackHandler(onBack = onBackToHome)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PhoneColors.ScreenBg)
            .padding(24.dp)
            .testTag(testTagName),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(PhoneColors.ElevatedSurface)
                .border(1.dp, PhoneColors.HairlineBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 20.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stageBanner,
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
}
