/**
 * Edge-to-edge `CompactPhone` Fake OS chrome (`ENG-OS-M2`, `INV-02`, `INV-03`):
 * - `32dp` (`28dp`–`36dp`) top status bar with synthetic clock, `SimPreferencesRepository`
 *   network/SIM indicator, unread `OsNotification` count, and global `isMuted` toggle;
 * - Interactive Notification Shade + Quick Settings (`OsSkinMode`, `OsThemePolarity`, `isMuted`,
 *   Fake OS Settings trigger, `"1 UNOPENED PACK"` -> `Slot 03` `STACK` `Fullscreen` routing)
 *   and vertical swipe-up App Drawer (`Slots 01–04`) driven by `DeferredTransitionState` +
 *   `DeferredAnimatedContent` and `MaterialTheme.motionScheme` (`MotionScheme.expressive()`) springs;
 * - `32dp` (`24dp`–`36dp`) bottom navigation/home gesture bar + static `Recents` open-app cards
 *   (`0` live GPU capture).
 *
 * Attribution:
 * - Jetpack Compose Animation (`DeferredTransitionState`, `rememberDeferredTransition`,
 *   `DeferredAnimatedContent`), Foundation, UI Graphics, and Material 3 (`MotionScheme`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - AndroidX Activity Compose (`BackHandler`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/androidx/releases/activity`).
 */
@file:OptIn(
    androidx.compose.animation.ExperimentalAnimationApi::class,
    androidx.compose.animation.core.ExperimentalTransitionApi::class,
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.chronicsynergy.withorwithoutit.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.DeferredAnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.DeferredTransitionState
import androidx.compose.animation.core.rememberDeferredTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsWorldState
import com.chronicsynergy.withorwithoutit.os.HomeGridIcon
import com.chronicsynergy.withorwithoutit.os.OsNotification
import com.chronicsynergy.withorwithoutit.os.OsOpenWindow
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.OsThemePolarity
import com.chronicsynergy.withorwithoutit.os.StackBinderIcons
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressivePalette
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalExpressiveTuning
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalFakeOsHazeState
import com.chronicsynergy.withorwithoutit.ui.expressive.MaterialShapeStatusBadge
import com.chronicsynergy.withorwithoutit.ui.expressive.Win95Palette
import com.chronicsynergy.withorwithoutit.ui.expressive.expressiveHazeGlass
import com.chronicsynergy.withorwithoutit.ui.expressive.win95BevelBorder
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.PhoneColors

@Immutable
data class CompactOsUmbrellaStyle(
    val isRetroWin95: Boolean,
    val isLightPolarity: Boolean,
    val wallpaperBg: Color,
    val surfaceBg: Color,
    val cardBg: Color,
    val primaryInk: Color,
    val secondaryInk: Color,
    val dimInk: Color,
    val accent: Color,
    val borderColor: Color,
    val containerRadius: Dp,
    val pillRadius: Dp,
    val fontFamily: FontFamily,
)

@Composable
fun rememberCompactOsUmbrellaStyle(
    skinMode: OsSkinMode,
    themePolarity: OsThemePolarity,
): CompactOsUmbrellaStyle {
    val systemDark = isSystemInDarkTheme()
    val isLight = when (themePolarity) {
        OsThemePolarity.ForceLight -> true
        OsThemePolarity.ForceDark -> false
        OsThemePolarity.SystemDynamic -> !systemDark
        is OsThemePolarity.CustomOverride -> false
    }
    val customAccent = (themePolarity as? OsThemePolarity.CustomOverride)?.let { Color(it.seedArgb or 0xFF000000.toInt()) }
    val isRetro = skinMode == OsSkinMode.RetroWin95

    return remember(isRetro, isLight, customAccent) {
        if (isRetro) {
            CompactOsUmbrellaStyle(
                isRetroWin95 = true,
                isLightPolarity = true,
                wallpaperBg = Win95Palette.DesktopTeal,
                surfaceBg = Win95Palette.ChromeSilver,
                cardBg = Win95Palette.ChromeSilver,
                primaryInk = Win95Palette.TextBlack,
                secondaryInk = Color(0xFF222222),
                dimInk = Win95Palette.TextDisabledGrey,
                accent = customAccent ?: Win95Palette.ActiveTitleNavy,
                borderColor = Win95Palette.ShadowGrey,
                containerRadius = 0.dp,
                pillRadius = 0.dp,
                fontFamily = AppFontFamilies.Pixel,
            )
        } else {
            CompactOsUmbrellaStyle(
                isRetroWin95 = false,
                isLightPolarity = isLight,
                wallpaperBg = if (isLight) ExpressivePalette.DaylightSurface else PhoneColors.ScreenBg,
                surfaceBg = if (isLight) ExpressivePalette.DaylightSurface else PhoneColors.ScreenBg,
                cardBg = if (isLight) ExpressivePalette.DaylightGlassTint else PhoneColors.ElevatedSurface,
                primaryInk = if (isLight) Color(0xFF0E141F) else PhoneColors.PrimaryInk,
                secondaryInk = if (isLight) Color(0xFF445166) else PhoneColors.SecondaryInk,
                dimInk = if (isLight) Color(0xFF758298) else PhoneColors.DimInk,
                accent = customAccent ?: if (isLight) ExpressivePalette.DaylightSignalActive else PhoneColors.SignalActive,
                borderColor = if (isLight) Color(0xFFBCC7D8) else PhoneColors.HairlineBorder,
                containerRadius = 28.dp,
                pillRadius = 16.dp,
                fontFamily = AppFontFamilies.Mono,
            )
        }
    }
}

/**
 * Edge-to-edge `CompactPhone` top status bar (`32dp` height inside `28dp`–`36dp`).
 */
@Composable
fun CompactPhoneStatusBar(
    clockText: String,
    badgeCount: Int,
    showSilentBadge: Boolean,
    unreadNotificationCount: Int,
    hasActiveSimSignal: Boolean,
    isMuted: Boolean,
    isPureBlackCanvas: Boolean,
    isDebugBuild: Boolean,
    style: CompactOsUmbrellaStyle,
    onToggleShade: () -> Unit,
    onExpandShade: () -> Unit,
    onPrepareShadeGesture: () -> Unit = {},
    onSimIndicatorClick: () -> Unit,
    onToggleMute: () -> Unit,
    onDebugClockLongPress: () -> Unit,
) {
    val barBg = if (isPureBlackCanvas) {
        Color.Black
    } else {
        style.surfaceBg.copy(alpha = if (style.isRetroWin95) 0.96f else 0.78f)
    }
    val primaryText = if (isPureBlackCanvas) PhoneColors.PrimaryInk else style.primaryInk
    val secondaryText = if (isPureBlackCanvas) PhoneColors.SecondaryInk else style.secondaryInk

    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    val clockModifier = if (isDebugBuild) {
        Modifier
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggleShade,
                onLongClick = onDebugClockLongPress,
            )
            .testTag("status_clock")
    } else {
        Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggleShade,
            )
            .testTag("status_clock")
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .background(barBg)
            .then(
                if (style.isRetroWin95 && !isPureBlackCanvas) {
                    Modifier.win95BevelBorder(sunken = false)
                } else {
                    Modifier
                }
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = {
                        dragAccumulated = 0f
                        onPrepareShadeGesture()
                    },
                    onVerticalDrag = { change, dragAmount ->
                        dragAccumulated += dragAmount
                        if (dragAccumulated > 18f) {
                            change.consume()
                            onExpandShade()
                        }
                    },
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggleShade,
            )
            .padding(horizontal = 14.dp)
            .testTag("phone_status_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = clockText,
                color = primaryText,
                fontFamily = style.fontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = clockModifier,
            )

            if (showSilentBadge) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(style.pillRadius.coerceAtMost(6.dp)))
                        .background(if (isPureBlackCanvas) Color(0xFF0A0A0A) else style.cardBg)
                        .border(
                            width = 1.dp,
                            color = style.borderColor,
                            shape = RoundedCornerShape(style.pillRadius.coerceAtMost(6.dp)),
                        )
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                        .testTag("status_silent_badge"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = secondaryText,
                        fontFamily = style.fontFamily,
                        fontSize = 10.sp,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(style.pillRadius.coerceAtMost(6.dp)))
                    .background(
                        if (unreadNotificationCount > 0) {
                            style.accent.copy(alpha = 0.20f)
                        } else if (isPureBlackCanvas) {
                            Color(0xFF0A0A0A)
                        } else {
                            style.cardBg.copy(alpha = 0.72f)
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = if (unreadNotificationCount > 0) style.accent else style.borderColor,
                        shape = RoundedCornerShape(style.pillRadius.coerceAtMost(6.dp)),
                    )
                    .clickable(onClick = onToggleShade)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
                    .testTag("status_notification_count"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = unreadNotificationCount.toString(),
                    color = if (unreadNotificationCount > 0) primaryText else secondaryText,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(style.pillRadius.coerceAtMost(6.dp)))
                    .clickable(onClick = onSimIndicatorClick)
                    .padding(horizontal = 5.dp, vertical = 2.dp)
                    .testTag("status_sim_indicator"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (!style.isRetroWin95 && !isPureBlackCanvas) {
                    MaterialShapeStatusBadge(
                        selected = hasActiveSimSignal,
                        shapeIndex = 14,
                        color = if (hasActiveSimSignal) style.accent else PhoneColors.SignalLost,
                        modifier = Modifier
                            .size(9.dp)
                            .testTag("status_sim_material_shape_badge"),
                    )
                }
                CompactSimSignalBarsIcon(active = hasActiveSimSignal, activeColor = style.accent)
                Text(
                    text = if (hasActiveSimSignal) "SIM" else "NO SIM",
                    color = if (hasActiveSimSignal) style.accent else PhoneColors.SignalLost,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(style.pillRadius.coerceAtMost(6.dp)))
                    .background(if (isPureBlackCanvas) Color(0xFF0A0A0A) else style.cardBg)
                    .border(
                        width = 1.dp,
                        color = if (isMuted) style.borderColor else secondaryText.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(style.pillRadius.coerceAtMost(6.dp)),
                    )
                    .clickable(onClick = onToggleMute)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
                    .testTag("status_mute_toggle"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isMuted) "MUTED" else "SOUND ON",
                    color = if (isMuted) style.dimInk else primaryText,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                )
            }
        }
    }
}

@Composable
fun CompactSimSignalBarsIcon(
    active: Boolean,
    activeColor: Color = PhoneColors.SignalActive,
) {
    val barColor = if (active) activeColor else PhoneColors.DimInk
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

/**
 * Edge-to-edge `CompactPhone` bottom navigation/home gesture bar (`32dp` height inside `24dp`–`36dp`).
 */
@Composable
fun CompactNavigationGestureBar(
    hasFocusedWindow: Boolean,
    openWindowCount: Int,
    style: CompactOsUmbrellaStyle,
    isPureBlackCanvas: Boolean,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onMinimizeClick: () -> Unit,
    onCloseClick: () -> Unit,
    onRecentsClick: () -> Unit,
    onHomeSwipeUp: () -> Unit,
) {
    val barBg = if (isPureBlackCanvas) {
        Color.Black
    } else {
        style.surfaceBg.copy(alpha = if (style.isRetroWin95) 0.96f else 0.84f)
    }
    val inkColor = if (isPureBlackCanvas) PhoneColors.PrimaryInk else style.primaryInk
    val subInkColor = if (isPureBlackCanvas) PhoneColors.SecondaryInk else style.secondaryInk

    var verticalSwipeAccum by remember { mutableFloatStateOf(0f) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .background(barBg)
            .then(
                if (style.isRetroWin95 && !isPureBlackCanvas) {
                    Modifier.win95BevelBorder(sunken = false)
                } else {
                    Modifier.border(width = 0.5.dp, color = style.borderColor.copy(alpha = 0.45f))
                }
            )
            .padding(horizontal = 12.dp)
            .testTag("compact_navigation_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(style.pillRadius.coerceAtMost(8.dp)))
                .clickable(onClick = onBackClick)
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .testTag("nav_back_button"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "BACK",
                color = subInkColor,
                fontFamily = style.fontFamily,
                fontSize = 10.sp,
            )
        }

        if (hasFocusedWindow) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(style.pillRadius.coerceAtMost(8.dp)))
                    .clickable(onClick = onMinimizeClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("nav_minimize_button"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "MINIMIZE",
                    color = inkColor,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                )
            }
        }

        Box(
            modifier = Modifier
                .height(24.dp)
                .width(88.dp)
                .pointerInput(hasFocusedWindow) {
                    detectVerticalDragGestures(
                        onDragStart = { verticalSwipeAccum = 0f },
                        onVerticalDrag = { change, dragAmount ->
                            verticalSwipeAccum += dragAmount
                            if (verticalSwipeAccum < -18f) {
                                change.consume()
                                onHomeSwipeUp()
                            }
                        },
                    )
                }
                .clip(CircleShape)
                .clickable(onClick = onHomeClick)
                .testTag("nav_home_button"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(4.dp)
                    .clip(if (style.isRetroWin95) RoundedCornerShape(0.dp) else CircleShape)
                    .background(inkColor.copy(alpha = 0.78f)),
            )
        }

        if (hasFocusedWindow) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(style.pillRadius.coerceAtMost(8.dp)))
                    .clickable(onClick = onCloseClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("nav_close_button"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "CLOSE",
                    color = PhoneColors.SignalLost,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(style.pillRadius.coerceAtMost(8.dp)))
                .clickable(onClick = onRecentsClick)
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .testTag("nav_recents_button"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (openWindowCount > 0) "RECENTS($openWindowCount)" else "RECENTS",
                color = subInkColor,
                fontFamily = style.fontFamily,
                fontSize = 10.sp,
            )
        }
    }
}

/**
 * Interactive Notification Shade & Quick Settings host driven by `DeferredTransitionState` +
 * `DeferredAnimatedContent` and `MotionScheme.expressive()` springs.
 */
@Composable
fun CompactNotificationShadeHost(
    isExpanded: Boolean,
    deferredState: DeferredTransitionState<Boolean>,
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    onDismissShade: () -> Unit,
    onSelectSkinMode: (OsSkinMode) -> Unit,
    onSelectPolarity: (OsThemePolarity) -> Unit,
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit,
    onNotificationTapped: (String) -> Unit,
    onNotificationDismissed: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
) {
    LaunchedEffect(isExpanded) {
        deferredState.animateTo(isExpanded)
    }
    val motionScheme = MaterialTheme.motionScheme
    val shadeTransition = rememberDeferredTransition(
        transitionState = deferredState,
        label = "compact_notification_shade",
    )

    shadeTransition.DeferredAnimatedContent(
        transitionSpec = {
            val spatialSpec = motionScheme.defaultSpatialSpec<IntOffset>()
            val effectsSpec = motionScheme.defaultEffectsSpec<Float>()
            (slideInVertically(animationSpec = spatialSpec) { -it / 2 } + fadeIn(effectsSpec)) togetherWith
                (slideOutVertically(animationSpec = spatialSpec) { -it / 2 } + fadeOut(effectsSpec))
        },
    ) { expanded ->
        if (expanded) {
            NotificationShadePanel(
                osWorldState = osWorldState,
                style = style,
                onDismissShade = onDismissShade,
                onSelectSkinMode = onSelectSkinMode,
                onSelectPolarity = onSelectPolarity,
                onToggleMute = onToggleMute,
                onOpenSettings = onOpenSettings,
                onNotificationTapped = onNotificationTapped,
                onNotificationDismissed = onNotificationDismissed,
                onClearAllNotifications = onClearAllNotifications,
            )
        } else {
            Spacer(modifier = Modifier.size(0.dp))
        }
    }
}

@Composable
private fun NotificationShadePanel(
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    onDismissShade: () -> Unit,
    onSelectSkinMode: (OsSkinMode) -> Unit,
    onSelectPolarity: (OsThemePolarity) -> Unit,
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit,
    onNotificationTapped: (String) -> Unit,
    onNotificationDismissed: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
) {
    BackHandler(onBack = onDismissShade)

    val hazeState = LocalFakeOsHazeState.current
    val tuning = LocalExpressiveTuning.current
    var swipeUpAccum by remember { mutableFloatStateOf(0f) }
    val shape = RoundedCornerShape(style.containerRadius)
    val panelSurfaceModifier = if (style.isRetroWin95) {
        Modifier
            .background(Win95Palette.ChromeSilver)
            .win95BevelBorder(sunken = false)
    } else {
        Modifier
            .expressiveHazeGlass(
                hazeState = hazeState,
                shape = shape,
                skinMode = osWorldState.skinMode,
                blurRadius = tuning.backdropBlurRadiusDp.dp,
                tintColor = style.surfaceBg,
                surfaceAlpha = 0.84f,
            )
            .clip(shape)
            .background(style.surfaceBg.copy(alpha = if (hazeState != null) 0.44f else 0.94f))
            .border(1.dp, style.borderColor, shape)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.66f))
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { swipeUpAccum = 0f },
                    onVerticalDrag = { change, dragAmount ->
                        swipeUpAccum += dragAmount
                        if (swipeUpAccum < -36f) {
                            change.consume()
                            onDismissShade()
                        }
                    },
                )
            }
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("compact_notification_shade"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .then(panelSurfaceModifier)
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "QUICK SETTINGS & SHADE",
                    color = style.primaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("qs_open_settings_button"),
                        shape = RoundedCornerShape(style.pillRadius),
                        border = BorderStroke(1.dp, style.accent),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "OS SETTINGS",
                            color = style.accent,
                            fontFamily = style.fontFamily,
                            fontSize = 10.sp,
                        )
                    }

                    TextButton(
                        onClick = onDismissShade,
                        modifier = Modifier.testTag("shade_close_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "CLOSE",
                            color = style.secondaryInk,
                            fontFamily = style.fontFamily,
                            fontSize = 10.sp,
                        )
                    }
                }
            }

            // Skin Mode toggles (`WhiteLightExpressive`, `RetroWin95`)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "SKIN MODE",
                    color = style.secondaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickSettingChip(
                        label = "EXPRESSIVE",
                        selected = osWorldState.skinMode == OsSkinMode.WhiteLightExpressive,
                        style = style,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qs_skin_expressive"),
                        onClick = { onSelectSkinMode(OsSkinMode.WhiteLightExpressive) },
                    )
                    QuickSettingChip(
                        label = "WIN95",
                        selected = osWorldState.skinMode == OsSkinMode.RetroWin95,
                        style = style,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qs_skin_win95"),
                        onClick = { onSelectSkinMode(OsSkinMode.RetroWin95) },
                    )
                }
            }

            // Theme Polarity toggles (`SystemDynamic`, `ForceLight`, `ForceDark`, `CustomOverride`)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "THEME POLARITY",
                    color = style.secondaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    QuickSettingChip(
                        label = "SYSTEM",
                        selected = osWorldState.themePolarity is OsThemePolarity.SystemDynamic,
                        style = style,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qs_polarity_system"),
                        onClick = { onSelectPolarity(OsThemePolarity.SystemDynamic) },
                    )
                    QuickSettingChip(
                        label = "LIGHT",
                        selected = osWorldState.themePolarity is OsThemePolarity.ForceLight,
                        style = style,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qs_polarity_light"),
                        onClick = { onSelectPolarity(OsThemePolarity.ForceLight) },
                    )
                    QuickSettingChip(
                        label = "DARK",
                        selected = osWorldState.themePolarity is OsThemePolarity.ForceDark,
                        style = style,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qs_polarity_dark"),
                        onClick = { onSelectPolarity(OsThemePolarity.ForceDark) },
                    )
                    QuickSettingChip(
                        label = "CUSTOM",
                        selected = osWorldState.themePolarity is OsThemePolarity.CustomOverride,
                        style = style,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qs_polarity_custom"),
                        onClick = {
                            onSelectPolarity(OsThemePolarity.CustomOverride(seedArgb = 0xFF5CE1E6.toInt()))
                        },
                    )
                }
            }

            // Global Mute Quick Setting
            QuickSettingChip(
                label = if (osWorldState.isMuted) "AUDIO: MUTED" else "AUDIO: ACTIVE",
                selected = osWorldState.isMuted,
                style = style,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("qs_mute_toggle"),
                onClick = onToggleMute,
            )

            // Interactive OsNotification List
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "NOTIFICATIONS (${osWorldState.notifications.size})",
                    color = style.secondaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                )
                if (osWorldState.notifications.isNotEmpty()) {
                    TextButton(
                        onClick = onClearAllNotifications,
                        modifier = Modifier.testTag("shade_clear_all_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "CLEAR ALL",
                            color = PhoneColors.SignalLost,
                            fontFamily = style.fontFamily,
                            fontSize = 10.sp,
                        )
                    }
                }
            }

            if (osWorldState.notifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(style.pillRadius))
                        .background(style.cardBg)
                        .border(1.dp, style.borderColor, RoundedCornerShape(style.pillRadius))
                        .padding(14.dp)
                        .testTag("shade_empty_notifications"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "0 UNREAD NOTIFICATIONS",
                        color = style.dimInk,
                        fontFamily = style.fontFamily,
                        fontSize = 11.sp,
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shade_notification_list"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (notification in osWorldState.notifications) {
                        ShadeNotificationCard(
                            notification = notification,
                            style = style,
                            onTap = { onNotificationTapped(notification.id) },
                            onDismiss = { onNotificationDismissed(notification.id) },
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
internal fun QuickSettingChip(
    label: String,
    selected: Boolean,
    style: CompactOsUmbrellaStyle,
    modifier: Modifier = Modifier,
    shapeIndex: Int = 20,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(style.pillRadius)
    val chipSurfaceModifier = if (style.isRetroWin95) {
        Modifier
            .background(if (selected) Win95Palette.LightFace else Win95Palette.ChromeSilver)
            .win95BevelBorder(sunken = selected)
    } else {
        Modifier
            .clip(shape)
            .background(if (selected) style.accent.copy(alpha = 0.22f) else style.cardBg)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) style.accent else style.borderColor,
                shape = shape,
            )
    }
    Row(
        modifier = modifier
            .then(chipSurfaceModifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
    ) {
        if (!style.isRetroWin95) {
            MaterialShapeStatusBadge(
                selected = selected,
                shapeIndex = shapeIndex + label.length,
                color = if (selected) style.accent else style.secondaryInk,
                modifier = Modifier.size(9.dp),
            )
        }
        Text(
            text = label,
            color = if (selected) style.primaryInk else style.secondaryInk,
            fontFamily = style.fontFamily,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ShadeNotificationCard(
    notification: OsNotification,
    style: CompactOsUmbrellaStyle,
    onTap: () -> Unit,
    onDismiss: () -> Unit,
) {
    val shape = RoundedCornerShape(style.pillRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(style.cardBg)
            .border(1.dp, style.borderColor, shape)
            .clickable(onClick = onTap)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("shade_notification_${notification.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = notification.title,
                color = style.primaryInk,
                fontFamily = style.fontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (notification.body.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = notification.body,
                    color = style.secondaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                )
            }
        }

        TextButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("shade_dismiss_${notification.id}"),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
        ) {
            Text(
                text = "DISMISS",
                color = style.secondaryInk,
                fontFamily = style.fontFamily,
                fontSize = 10.sp,
            )
        }
    }
}

/**
 * Vertical swipe-up App Drawer host listing unlocked `Slots 01–04` (`DeferredTransitionState` +
 * `DeferredAnimatedContent` and `MotionScheme.expressive()` springs).
 */
@Composable
fun CompactAppDrawerHost(
    isOpen: Boolean,
    deferredState: DeferredTransitionState<Boolean>,
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    onDismissDrawer: () -> Unit,
    onLaunchUnlockedApp: (String) -> Unit,
) {
    LaunchedEffect(isOpen) {
        deferredState.animateTo(isOpen)
    }
    val motionScheme = MaterialTheme.motionScheme
    val drawerTransition = rememberDeferredTransition(
        transitionState = deferredState,
        label = "compact_app_drawer",
    )

    drawerTransition.DeferredAnimatedContent(
        transitionSpec = {
            val spatialSpec = motionScheme.defaultSpatialSpec<IntOffset>()
            val effectsSpec = motionScheme.defaultEffectsSpec<Float>()
            (slideInVertically(animationSpec = spatialSpec) { it / 2 } + fadeIn(effectsSpec)) togetherWith
                (slideOutVertically(animationSpec = spatialSpec) { it / 2 } + fadeOut(effectsSpec))
        },
    ) { open ->
        if (open) {
            CompactAppDrawerSheet(
                osWorldState = osWorldState,
                style = style,
                onDismissDrawer = onDismissDrawer,
                onLaunchUnlockedApp = onLaunchUnlockedApp,
            )
        } else {
            Spacer(modifier = Modifier.size(0.dp))
        }
    }
}

@Composable
private fun CompactAppDrawerSheet(
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    onDismissDrawer: () -> Unit,
    onLaunchUnlockedApp: (String) -> Unit,
) {
    BackHandler(onBack = onDismissDrawer)

    val hazeState = LocalFakeOsHazeState.current
    val tuning = LocalExpressiveTuning.current
    var swipeDownAccum by remember { mutableFloatStateOf(0f) }
    val shape = RoundedCornerShape(topStart = style.containerRadius, topEnd = style.containerRadius)
    val drawerSurfaceModifier = if (style.isRetroWin95) {
        Modifier
            .background(Win95Palette.ChromeSilver)
            .win95BevelBorder(sunken = false)
    } else {
        Modifier
            .expressiveHazeGlass(
                hazeState = hazeState,
                shape = shape,
                skinMode = osWorldState.skinMode,
                blurRadius = tuning.backdropBlurRadiusDp.dp,
                tintColor = style.surfaceBg,
                surfaceAlpha = 0.86f,
            )
            .clip(shape)
            .background(style.surfaceBg.copy(alpha = if (hazeState != null) 0.48f else 0.96f))
            .border(1.dp, style.borderColor, shape)
    }
    val unlockedIcons: List<HomeGridIcon> = remember(osWorldState.homeGridIcons) {
        listOf(
            FakeOsGridDefaults.ID_APP_01,
            FakeOsGridDefaults.ID_APP_02,
            FakeOsGridDefaults.ID_APP_03,
            FakeOsGridDefaults.ID_SIM_NETWORK,
        ).mapNotNull { osWorldState.homeGridIcons[it] }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { swipeDownAccum = 0f },
                    onVerticalDrag = { change, dragAmount ->
                        swipeDownAccum += dragAmount
                        if (swipeDownAccum > 36f) {
                            change.consume()
                            onDismissDrawer()
                        }
                    },
                )
            }
            .padding(top = 24.dp)
            .testTag("compact_app_drawer"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(drawerSurfaceModifier)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (style.isRetroWin95) {
                            Modifier
                                .background(style.accent)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        } else {
                            Modifier
                        }
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (style.isRetroWin95) "START MENU" else "ALL APPS",
                    color = if (style.isRetroWin95) Color.White else style.primaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                TextButton(
                    onClick = onDismissDrawer,
                    modifier = Modifier.testTag("drawer_close_button"),
                ) {
                    Text(
                        text = "CLOSE",
                        color = if (style.isRetroWin95) Color.White else style.secondaryInk,
                        fontFamily = style.fontFamily,
                        fontSize = 11.sp,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (icon in unlockedIcons) {
                    DrawerAppRow(
                        icon = icon,
                        style = style,
                        onClick = { onLaunchUnlockedApp(icon.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerAppRow(
    icon: HomeGridIcon,
    style: CompactOsUmbrellaStyle,
    onClick: () -> Unit,
) {
    val rowShape = RoundedCornerShape(style.pillRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(style.cardBg)
            .border(1.dp, style.borderColor, rowShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("drawer_app_${icon.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        UnlockedAppMiniBadge(icon = icon)

        Column(modifier = Modifier.weight(1f)) {
            if (icon.label.isNotEmpty()) {
                Text(
                    text = icon.label,
                    color = style.primaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            } else {
                Spacer(modifier = Modifier.height(14.dp))
            }
            if (!icon.counterText.isNullOrEmpty()) {
                Text(
                    text = icon.counterText,
                    color = style.secondaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                )
            }
        }

        if (icon.hasUnopenedPackBadge) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }
}

/**
 * Static `Recents` open-app cards (`0` live GPU capture per `/docs/ARCHITECTURE_BLUEPRINT.md`).
 */
@Composable
fun CompactRecentsStaticOverlay(
    openWindows: List<OsOpenWindow>,
    style: CompactOsUmbrellaStyle,
    onDismiss: () -> Unit,
    onResumeApp: (String) -> Unit,
    onCloseApp: (String) -> Unit,
) {
    BackHandler(onBack = onDismiss)
    val cardShape = RoundedCornerShape(style.containerRadius)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .padding(18.dp)
            .testTag("compact_recents_overlay"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .expressiveHazeGlass(
                    hazeState = LocalFakeOsHazeState.current,
                    shape = cardShape,
                    skinMode = if (style.isRetroWin95) OsSkinMode.RetroWin95 else OsSkinMode.WhiteLightExpressive,
                    tintColor = style.surfaceBg,
                    surfaceAlpha = if (style.isRetroWin95) 0.98f else 0.78f,
                )
                .then(
                    if (style.isRetroWin95) {
                        Modifier.background(style.surfaceBg).win95BevelBorder(sunken = false)
                    } else {
                        Modifier.border(1.dp, style.borderColor, cardShape)
                    },
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "RECENT APPS",
                    color = style.primaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("recents_close_overlay_button"),
                ) {
                    Text(
                        text = "DONE",
                        color = style.secondaryInk,
                        fontFamily = style.fontFamily,
                        fontSize = 10.sp,
                    )
                }
            }

            if (openWindows.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "NO RECENT APPS",
                        color = style.dimInk,
                        fontFamily = style.fontFamily,
                        fontSize = 11.sp,
                    )
                }
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (win in openWindows) {
                        val title = when (win.appId) {
                            FakeOsGridDefaults.ID_APP_01 -> "SLOT 01"
                            FakeOsGridDefaults.ID_APP_02 -> "SYS.MIRROR"
                            FakeOsGridDefaults.ID_APP_03 -> "STACK"
                            FakeOsGridDefaults.ID_SIM_NETWORK -> "SIM & Network"
                            else -> win.appId
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(style.pillRadius))
                                .background(style.cardBg)
                                .border(1.dp, style.borderColor, RoundedCornerShape(style.pillRadius))
                                .clickable { onResumeApp(win.appId) }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("recent_card_${win.appId}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = title,
                                color = style.primaryInk,
                                fontFamily = style.fontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            OutlinedButton(
                                onClick = { onCloseApp(win.appId) },
                                modifier = Modifier.testTag("recent_close_${win.appId}"),
                                shape = RoundedCornerShape(style.pillRadius),
                                border = BorderStroke(1.dp, PhoneColors.SignalLost.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = PhoneColors.SignalLost,
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = "CLOSE",
                                    fontFamily = style.fontFamily,
                                    fontSize = 10.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UnlockedAppMiniBadge(
    icon: HomeGridIcon,
    sizeDp: Dp = 38.dp,
) {
    val tileShape = RoundedCornerShape(10.dp)
    when (icon.id) {
        FakeOsGridDefaults.ID_APP_01 -> {
            Box(
                modifier = Modifier
                    .size(sizeDp)
                    .clip(tileShape)
                    .background(Color.Black)
                    .border(1.dp, PhoneColors.HairlineBorder, tileShape),
                contentAlignment = Alignment.Center,
            ) {
                Slot01DarkBubbleGlyph(glyphSize = 18.dp)
            }
        }

        FakeOsGridDefaults.ID_APP_02 -> {
            Box(
                modifier = Modifier
                    .size(sizeDp)
                    .clip(tileShape)
                    .background(Color.Black)
                    .border(1.dp, PhoneColors.SignalActive.copy(alpha = 0.65f), tileShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = ">_",
                    color = PhoneColors.SignalActive,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        FakeOsGridDefaults.ID_APP_03 -> {
            Box(
                modifier = Modifier
                    .size(sizeDp)
                    .clip(tileShape)
                    .background(Color(0xFF0A0A0C))
                    .border(1.dp, Color(0xFFEDEDED).copy(alpha = 0.55f), tileShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = StackBinderIcons.BinderGrid2x2,
                    contentDescription = "STACK",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        else -> {
            Box(
                modifier = Modifier
                    .size(sizeDp)
                    .clip(tileShape)
                    .background(PhoneColors.ElevatedSurface)
                    .border(1.dp, PhoneColors.SignalActive.copy(alpha = 0.45f), tileShape),
                contentAlignment = Alignment.Center,
            ) {
                SimCardSlotGlyph(glyphSize = 18.dp)
            }
        }
    }
}

@Composable
fun Slot01DarkBubbleGlyph(glyphSize: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(glyphSize)) {
        if (size.minDimension <= 0f) return@Canvas
        val bubbleWidth = size.width * 0.84f
        val bubbleHeight = size.height * 0.68f
        val left = (size.width - bubbleWidth) / 2f
        val top = size.height * 0.12f

        drawRoundRect(
            color = Color(0xFF090B10),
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
fun SimCardSlotGlyph(glyphSize: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(glyphSize)) {
        if (size.minDimension <= 0f) return@Canvas
        val left = size.width * 0.20f
        val right = size.width * 0.80f
        val top = size.height * 0.12f
        val bottom = size.height * 0.88f
        val notch = size.width * 0.20f

        val cardOutline = Path().apply {
            moveTo(left, top)
            lineTo(right - notch, top)
            lineTo(right, top + notch)
            lineTo(right, bottom)
            lineTo(left, bottom)
            close()
        }
        drawPath(
            path = cardOutline,
            color = PhoneColors.SignalActive,
            style = Stroke(width = 1.75f),
        )
        drawRoundRect(
            color = PhoneColors.SignalActive.copy(alpha = 0.72f),
            topLeft = Offset(size.width * 0.34f, size.height * 0.44f),
            size = Size(size.width * 0.32f, size.height * 0.28f),
            cornerRadius = CornerRadius(2f, 2f),
            style = Stroke(width = 1.4f),
        )
    }
}
