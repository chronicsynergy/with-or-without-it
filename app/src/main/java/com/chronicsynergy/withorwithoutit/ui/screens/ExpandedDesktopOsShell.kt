/**
 * `ExpandedDesktop` (`width >= 840dp`) full-viewport Fake OS workspace chrome, freeform
 * `WindowSlotMode.DesktopWindow` multi-window manager (`1..4` concurrent windows, `zIndex` focus
 * promotion, title-bar drag, `16dp`–`24dp` edge/corner resize handles enforcing `>= 320dp` x
 * `>= 260dp`, `Minimize`, `Maximize / Restore`, `Close`), click-outside dismissible Notification
 * Center (`DEF-07`) + App Launcher popovers, `PointerIcon` cursor ergonomics, `INV-02` client-area
 * isolation, and centered `HorizontalFloatingToolbar` (`56dp`–`68dp`) taskbar dock (`ENG-OS-M4`,
 * `INV-02`, `INV-03`, `INV-07`).
 *
 * Attribution:
 * - Jetpack Compose Material 3 Expressive (`HorizontalFloatingToolbar`, `FloatingToolbarDefaults`),
 *   Foundation (`awaitEachGesture`, `awaitFirstDown`, `detectDragGestures`), and UI Input/Semantics
 *   (`PointerIcon`, `pointerHoverIcon`, `PointerEventPass`, `SemanticsPropertyKey`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - AndroidX Activity Compose (`BackHandler`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/androidx/releases/activity`).
 */
@file:OptIn(
    androidx.compose.animation.ExperimentalSharedTransitionApi::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.chronicsynergy.withorwithoutit.ui.screens

import android.view.PointerIcon as AndroidPointerIcon
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.chronicsynergy.withorwithoutit.os.DesktopResizeEdge
import com.chronicsynergy.withorwithoutit.os.FakeOsDesktopDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsWorldState
import com.chronicsynergy.withorwithoutit.os.GridCoordinate
import com.chronicsynergy.withorwithoutit.os.HomeGridIcon
import com.chronicsynergy.withorwithoutit.os.NormalizedWindowBounds
import com.chronicsynergy.withorwithoutit.os.OsNotification
import com.chronicsynergy.withorwithoutit.os.OsOpenWindow
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.OsThemePolarity
import com.chronicsynergy.withorwithoutit.os.WindowSlotMode
import com.chronicsynergy.withorwithoutit.ui.PhoneRoute
import com.chronicsynergy.withorwithoutit.ui.PhoneShellUiState
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressiveMotionSandboxScreen
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalExpressiveTuning
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalFakeOsHazeState
import com.chronicsynergy.withorwithoutit.ui.expressive.Win95FlagGlyph
import com.chronicsynergy.withorwithoutit.ui.expressive.Win95Palette
import com.chronicsynergy.withorwithoutit.ui.expressive.expressiveHazeGlass
import com.chronicsynergy.withorwithoutit.ui.expressive.luminousGradientBorder
import com.chronicsynergy.withorwithoutit.ui.expressive.win95BevelBorder
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.PhoneColors
import dev.chrisbanes.haze.hazeSource

internal val DesktopPointerIconSemanticsKey =
    SemanticsPropertyKey<PointerIcon>("DesktopAssignedPointerIcon")

internal val DesktopClientBgArgbSemanticsKey =
    SemanticsPropertyKey<Int>("DesktopClientBgArgb")

internal object DesktopPointerIcons {
    val TitleBarMove: PointerIcon = PointerIcon(AndroidPointerIcon.TYPE_ALL_SCROLL)
    val InteractiveControl: PointerIcon = PointerIcon.Hand
    val ResizeHorizontal: PointerIcon = PointerIcon(AndroidPointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW)
    val ResizeVertical: PointerIcon = PointerIcon(AndroidPointerIcon.TYPE_VERTICAL_DOUBLE_ARROW)
    val ResizeDiagonalNwSe: PointerIcon =
        PointerIcon(AndroidPointerIcon.TYPE_TOP_LEFT_DIAGONAL_DOUBLE_ARROW)
    val ResizeDiagonalNeSw: PointerIcon =
        PointerIcon(AndroidPointerIcon.TYPE_TOP_RIGHT_DIAGONAL_DOUBLE_ARROW)

    fun forResizeEdge(edge: DesktopResizeEdge): PointerIcon = when (edge) {
        DesktopResizeEdge.Left,
        DesktopResizeEdge.Right,
        -> ResizeHorizontal

        DesktopResizeEdge.Top,
        DesktopResizeEdge.Bottom,
        -> ResizeVertical

        DesktopResizeEdge.TopLeft,
        DesktopResizeEdge.BottomRight,
        -> ResizeDiagonalNwSe

        DesktopResizeEdge.TopRight,
        DesktopResizeEdge.BottomLeft,
        -> ResizeDiagonalNeSw
    }
}

/**
 * `INV-02` client-area background isolation:
 * - `#000000` for `Micro App 01` (`app_01`) and `SYS.MIRROR` (`app_02`);
 * - `#0A0A0C` (`0%`-saturation greyscale spectrum `#0A0A0C`–`#FFFFFF`) for `STACK` (`app_03`);
 * - Fake OS Umbrella `surfaceBg` strictly for `"SIM & Network"` (`os_sim_network`).
 */
internal fun isolatedDesktopClientBgColor(
    appId: String,
    umbrellaSurfaceBg: Color,
): Color = when (FakeOsGridDefaults.normalizeIconId(appId)) {
    FakeOsGridDefaults.ID_APP_01,
    FakeOsGridDefaults.ID_APP_02,
    -> Color.Black

    FakeOsGridDefaults.ID_APP_03 -> Color(0xFF0A0A0C)
    FakeOsGridDefaults.ID_SIM_NETWORK -> umbrellaSurfaceBg
    else -> Color.Black
}

@Composable
internal fun ExpandedDesktopScreen(
    uiState: PhoneShellUiState,
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    effectiveSimSignal: Boolean,
    effectiveMuted: Boolean,
    isDebugBuild: Boolean,
    onUnlock: () -> Unit,
    onToggleMute: () -> Unit,
    onSelectSkinMode: (OsSkinMode) -> Unit,
    onSelectPolarity: (OsThemePolarity) -> Unit,
    onOpenSimSettingsWindow: () -> Unit,
    onOpenDebugSandbox: () -> Unit,
    onNavigateBackToHome: () -> Unit,
    onIconTapped: (HomeGridIcon) -> Unit,
    onBoltedDragRejected: (String) -> Unit,
    onDropHomeGridItem: (String, GridCoordinate) -> Unit,
    onDissolveFolder: (String) -> Unit,
    onToggleNotificationPopover: () -> Unit,
    onToggleAppLauncherPopover: () -> Unit,
    onDismissPopovers: () -> Unit,
    onLaunchAppFromLauncher: (String) -> Unit,
    onDockAppClicked: (String) -> Unit,
    onShowDesktopClicked: () -> Unit,
    onFocusWindow: (String) -> Unit,
    onMinimizeWindow: (String) -> Unit,
    onToggleMaximizeWindow: (String) -> Unit,
    onCloseWindow: (String) -> Unit,
    onMoveWindow: (appId: String, targetX: Float, targetY: Float, usableWidthDp: Float, usableHeightDp: Float) -> Unit,
    onResizeWindow: (
        appId: String,
        startBounds: NormalizedWindowBounds,
        edge: DesktopResizeEdge,
        deltaNormalizedX: Float,
        deltaNormalizedY: Float,
        usableWidthDp: Float,
        usableHeightDp: Float,
    ) -> Unit,
    onNotificationTapped: (String) -> Unit,
    onNotificationDismissed: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
    renderViewportContent: @Composable (appId: String, onClose: () -> Unit) -> Unit,
) {
    val isNotificationPopoverOpen = osWorldState.transientUi.isShadeExpanded
    val isLauncherPopoverOpen = osWorldState.transientUi.isAppDrawerOpen
    val isAnyPopoverOpen = isNotificationPopoverOpen || isLauncherPopoverOpen

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { keyEvent ->
                if (isAnyPopoverOpen &&
                    keyEvent.type == KeyEventType.KeyDown &&
                    keyEvent.key == Key.Escape
                ) {
                    onDismissPopovers()
                    true
                } else {
                    false
                }
            }
            .testTag("expanded_desktop_screen"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // (a) `36dp` (`32dp`–`40dp`) Top Desktop Status Rail
            DesktopTopStatusRail(
                clockText = uiState.clockText,
                badgeCount = uiState.badgeCount,
                showSilentBadge = uiState.showSilentBadge,
                unreadNotificationCount = osWorldState.notifications.size,
                isNotificationPopoverOpen = isNotificationPopoverOpen,
                hasActiveSimSignal = effectiveSimSignal,
                isMuted = effectiveMuted,
                skinMode = osWorldState.skinMode,
                isDebugBuild = isDebugBuild,
                style = style,
                onSimBadgeClick = onOpenSimSettingsWindow,
                onToggleNotificationPopover = onToggleNotificationPopover,
                onToggleMute = onToggleMute,
                onQuickSwitchSkinMode = {
                    val nextSkin = if (osWorldState.skinMode == OsSkinMode.WhiteLightExpressive) {
                        OsSkinMode.RetroWin95
                    } else {
                        OsSkinMode.WhiteLightExpressive
                    }
                    onSelectSkinMode(nextSkin)
                },
                onDebugClockLongPress = {
                    if (isDebugBuild) {
                        onOpenDebugSandbox()
                    }
                },
            )

            // (b) Desktop Workspace Stage: Home Icon Canvas + Freeform `DesktopWindow` Layer (`1..4`)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
                    .testTag("desktop_workspace_stage"),
            ) {
                when {
                    uiState.route == PhoneRoute.DebugMotionSandbox && isDebugBuild -> {
                        ExpressiveMotionSandboxScreen(onBack = onNavigateBackToHome)
                    }

                    uiState.route == PhoneRoute.LockScreen && osWorldState.openWindows.isEmpty() -> {
                        DesktopLockStage(
                            clockText = uiState.clockText,
                            badgeCount = uiState.badgeCount,
                            showSilentBadge = uiState.showSilentBadge,
                            style = style,
                            onUnlock = onUnlock,
                        )
                    }

                    else -> {
                        DesktopHomeIconCanvas(
                            uiState = uiState,
                            osWorldState = osWorldState,
                            style = style,
                            onIconTapped = onIconTapped,
                            onBoltedDragRejected = onBoltedDragRejected,
                            onDropHomeGridItem = onDropHomeGridItem,
                            onDissolveFolder = onDissolveFolder,
                        )

                        DesktopMultiWindowHost(
                            openWindows = osWorldState.openWindows,
                            style = style,
                            onFocusWindow = onFocusWindow,
                            onMinimizeWindow = onMinimizeWindow,
                            onToggleMaximizeWindow = onToggleMaximizeWindow,
                            onCloseWindow = onCloseWindow,
                            onMoveWindow = onMoveWindow,
                            onResizeWindow = onResizeWindow,
                            renderViewportContent = renderViewportContent,
                        )
                    }
                }
            }

            // (c) Bottom Centered `HorizontalFloatingToolbar` (`62dp` in `56dp`–`68dp`) Desktop Dock
            if (uiState.route != PhoneRoute.LockScreen || osWorldState.openWindows.isNotEmpty()) {
                DesktopFloatingTaskbarDock(
                    osWorldState = osWorldState,
                    style = style,
                    isLauncherOpen = isLauncherPopoverOpen,
                    onToggleLauncher = onToggleAppLauncherPopover,
                    onShowDesktop = onShowDesktopClicked,
                    onDockAppClick = onDockAppClicked,
                )
            }
        }

        // Click-outside dismissal scrim + Desktop Popovers (`Notification Center` & `App Launcher`)
        if (isAnyPopoverOpen) {
            BackHandler(onBack = onDismissPopovers)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(9_000f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissPopovers,
                    )
                    .testTag("desktop_popover_scrim"),
            ) {
                if (isNotificationPopoverOpen) {
                    DesktopNotificationCenterPopover(
                        osWorldState = osWorldState,
                        style = style,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 42.dp, end = 16.dp),
                        onDismiss = onDismissPopovers,
                        onSelectSkinMode = onSelectSkinMode,
                        onSelectPolarity = onSelectPolarity,
                        onToggleMute = onToggleMute,
                        onOpenSettings = {
                            onDismissPopovers()
                            onOpenSimSettingsWindow()
                        },
                        onNotificationTapped = onNotificationTapped,
                        onNotificationDismissed = onNotificationDismissed,
                        onClearAllNotifications = onClearAllNotifications,
                    )
                }

                if (isLauncherPopoverOpen) {
                    DesktopAppLauncherPopover(
                        osWorldState = osWorldState,
                        style = style,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 78.dp),
                        onDismiss = onDismissPopovers,
                        onLaunchApp = { appId ->
                            onDismissPopovers()
                            onLaunchAppFromLauncher(appId)
                        },
                    )
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun DesktopTopStatusRail(
    clockText: String,
    badgeCount: Int,
    showSilentBadge: Boolean,
    unreadNotificationCount: Int,
    isNotificationPopoverOpen: Boolean,
    hasActiveSimSignal: Boolean,
    isMuted: Boolean,
    skinMode: OsSkinMode,
    isDebugBuild: Boolean,
    style: CompactOsUmbrellaStyle,
    onSimBadgeClick: () -> Unit,
    onToggleNotificationPopover: () -> Unit,
    onToggleMute: () -> Unit,
    onQuickSwitchSkinMode: () -> Unit,
    onDebugClockLongPress: () -> Unit,
) {
    val railBg = style.surfaceBg.copy(alpha = if (style.isRetroWin95) 0.98f else 0.88f)
    val pillRadius = if (style.isRetroWin95) 0.dp else 8.dp

    val clockModifier = if (isDebugBuild) {
        Modifier
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onLongClick = onDebugClockLongPress,
            )
            .testTag("desktop_status_clock")
    } else {
        Modifier.testTag("desktop_status_clock")
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .background(if (style.isRetroWin95) Win95Palette.ChromeSilver else railBg)
            .then(
                if (style.isRetroWin95) {
                    Modifier.win95BevelBorder(sunken = false)
                } else {
                    Modifier.border(width = 0.5.dp, color = style.borderColor.copy(alpha = 0.65f))
                }
            )
            .padding(horizontal = 16.dp)
            .testTag("desktop_status_rail"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = clockText,
                color = style.primaryInk,
                fontFamily = style.fontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = clockModifier,
            )

            if (showSilentBadge) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(pillRadius))
                        .background(style.cardBg)
                        .border(1.dp, style.borderColor, RoundedCornerShape(pillRadius))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .testTag("desktop_silent_badge"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = style.secondaryInk,
                        fontFamily = style.fontFamily,
                        fontSize = 10.sp,
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // `OsSkinMode` quick-switch
            RailPillButton(
                label = if (skinMode == OsSkinMode.RetroWin95) "SKIN: WIN95" else "SKIN: EXPRESSIVE",
                active = skinMode == OsSkinMode.RetroWin95,
                style = style,
                testTag = "desktop_skin_switch",
                onClick = onQuickSwitchSkinMode,
            )

            // Network / SIM badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(pillRadius))
                    .background(style.cardBg.copy(alpha = 0.85f))
                    .border(
                        width = 1.dp,
                        color = if (hasActiveSimSignal) style.accent else style.borderColor,
                        shape = RoundedCornerShape(pillRadius),
                    )
                    .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                    .semantics {
                        set(DesktopPointerIconSemanticsKey, DesktopPointerIcons.InteractiveControl)
                    }
                    .clickable(onClick = onSimBadgeClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("desktop_sim_badge"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                CompactSimSignalBarsIcon(active = hasActiveSimSignal, activeColor = style.accent)
                Text(
                    text = if (hasActiveSimSignal) "SIM" else "NO SIM",
                    color = if (hasActiveSimSignal) style.accent else PhoneColors.SignalLost,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            // Global `isMuted` toggle
            RailPillButton(
                label = if (isMuted) "MUTED" else "SOUND ON",
                active = isMuted,
                style = style,
                testTag = "desktop_mute_toggle",
                onClick = onToggleMute,
            )

            // Notification Center popover toggle
            RailPillButton(
                label = "NOTIFICATIONS ($unreadNotificationCount)",
                active = isNotificationPopoverOpen || unreadNotificationCount > 0,
                style = style,
                testTag = "desktop_notification_toggle",
                onClick = onToggleNotificationPopover,
            )
        }
    }
}

@Composable
private fun RailPillButton(
    label: String,
    active: Boolean,
    style: CompactOsUmbrellaStyle,
    testTag: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 8.dp)
    val pillSurfaceModifier = if (style.isRetroWin95) {
        Modifier
            .background(if (active) Win95Palette.LightFace else Win95Palette.ChromeSilver)
            .win95BevelBorder(sunken = active)
    } else {
        Modifier
            .clip(shape)
            .background(if (active) style.accent.copy(alpha = 0.20f) else style.cardBg.copy(alpha = 0.85f))
            .border(
                width = 1.dp,
                color = if (active) style.accent else style.borderColor,
                shape = shape,
            )
    }
    Box(
        modifier = Modifier
            .then(pillSurfaceModifier)
            .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
            .semantics {
                set(DesktopPointerIconSemanticsKey, DesktopPointerIcons.InteractiveControl)
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (active) style.primaryInk else style.secondaryInk,
            fontFamily = style.fontFamily,
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun DesktopLockStage(
    clockText: String,
    badgeCount: Int,
    showSilentBadge: Boolean,
    style: CompactOsUmbrellaStyle,
    onUnlock: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
            .clickable(onClick = onUnlock)
            .testTag("lock_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = clockText,
                color = style.primaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 52.sp,
                letterSpacing = 3.sp,
            )
            if (showSilentBadge) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = badgeCount.toString(),
                    color = style.secondaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 12.sp,
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "CLICK OR TAP TO UNLOCK DESKTOP",
                color = style.secondaryInk,
                fontFamily = style.fontFamily,
                fontSize = 11.sp,
            )
        }
    }
}

/**
 * Multi-column (`6x4 = 24` canonical slots) desktop home icon canvas preserving movable
 * `Slots 01–04`, `HomeFolder` grouping, and bolted `Slots 18, 21, 22`.
 */
@Composable
private fun DesktopHomeIconCanvas(
    uiState: PhoneShellUiState,
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    onIconTapped: (HomeGridIcon) -> Unit,
    onBoltedDragRejected: (String) -> Unit,
    onDropHomeGridItem: (String, GridCoordinate) -> Unit,
    onDissolveFolder: (String) -> Unit,
) {
    val columns = FakeOsDesktopDefaults.DESKTOP_GRID_COLUMNS
    val rows = FakeOsDesktopDefaults.DESKTOP_GRID_ROWS

    val folderedIds = remember(osWorldState.folders) {
        osWorldState.folders.flatMap { it.memberIconIds }.toSet()
    }
    val foldersBySlot = remember(osWorldState.folders) {
        osWorldState.folders.associateBy { it.coordinate.toSlotNumber() }
    }
    val iconsBySlot = remember(osWorldState.homeGridIcons, folderedIds) {
        osWorldState.homeGridIcons.values
            .filter { it.id !in folderedIds }
            .associateBy { it.coordinate.toSlotNumber() }
    }

    val hazeState = LocalFakeOsHazeState.current
    val gridSourceModifier = if (hazeState != null && !style.isRetroWin95) {
        Modifier.hazeSource(state = hazeState, zIndex = 1f)
    } else {
        Modifier
    }

    var rootBoxOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var gridBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var activeDragIconId by remember { mutableStateOf<String?>(null) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }
    var expandedFolderId by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootBoxOriginInRoot = coords.positionInRoot()
            }
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .testTag("home_grid_screen"),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            if (!osWorldState.boltedSlotFeedback.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(style.pillRadius.coerceAtMost(8.dp)))
                            .background(style.cardBg.copy(alpha = 0.92f))
                            .border(
                                width = 1.dp,
                                color = style.borderColor,
                                shape = RoundedCornerShape(style.pillRadius.coerceAtMost(8.dp)),
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = osWorldState.boltedSlotFeedback,
                            color = style.secondaryInk,
                            fontFamily = style.fontFamily,
                            fontSize = 10.sp,
                            modifier = Modifier.testTag("bolted_slot_status_feedback"),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .then(gridSourceModifier)
                    .onGloballyPositioned { coords ->
                        gridBoundsInRoot = coords.boundsInRoot()
                    }
                    .testTag("desktop_home_icon_canvas"),
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                for (rowIndex in 0 until rows) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("desktop_home_row_$rowIndex"),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (colIndex in 0 until columns) {
                            val slotPosition = rowIndex * columns + colIndex + 1
                            val folderAtCell = foldersBySlot[slotPosition]
                            val iconAtCell = iconsBySlot[slotPosition]

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center,
                            ) {
                                when {
                                    folderAtCell != null -> {
                                        Box(
                                            modifier = Modifier.pointerHoverIcon(
                                                DesktopPointerIcons.InteractiveControl,
                                            ),
                                        ) {
                                            HomeFolderCellTile(
                                                folder = folderAtCell,
                                                allIcons = osWorldState.homeGridIcons,
                                                style = style,
                                                onTap = { expandedFolderId = folderAtCell.folderId },
                                            )
                                        }
                                    }

                                    iconAtCell != null -> {
                                        val hoverModifier = if (!iconAtCell.isLocked) {
                                            Modifier.pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                                        } else {
                                            Modifier
                                        }
                                        Box(modifier = hoverModifier) {
                                            DraggableHomeAppSlotTile(
                                                icon = iconAtCell,
                                                style = style,
                                                isDragging = activeDragIconId == iconAtCell.id,
                                                rejectedPulse = uiState.rejectedSlotPulse,
                                                ghostFlickerCount = uiState.ghostFlickerCount,
                                                onTap = { onIconTapped(iconAtCell) },
                                                onBoltedDragRejected = {
                                                    onBoltedDragRejected(iconAtCell.id)
                                                },
                                                onMovableDragStart = { startRootOffset ->
                                                    activeDragIconId = iconAtCell.id
                                                    dragPointerInRoot = startRootOffset
                                                },
                                                onMovableDragBy = { delta ->
                                                    dragPointerInRoot += delta
                                                },
                                                onMovableDragEnd = {
                                                    val draggedId = activeDragIconId
                                                    val finalRootPos = dragPointerInRoot
                                                    activeDragIconId = null
                                                    if (draggedId != null &&
                                                        gridBoundsInRoot.width > 0f &&
                                                        gridBoundsInRoot.height > 0f
                                                    ) {
                                                        val desktopCell = resolveGridCoordinateFromRoot(
                                                            rootOffset = finalRootPos,
                                                            gridBounds = gridBoundsInRoot,
                                                            columns = columns,
                                                            rows = rows,
                                                        )
                                                        val targetSlot = desktopCell.row * columns + desktopCell.column + 1
                                                        val canonicalCoord = GridCoordinate.fromSlotNumber(targetSlot)
                                                        onDropHomeGridItem(draggedId, canonicalCoord)
                                                    }
                                                },
                                                onMovableDragCancel = {
                                                    activeDragIconId = null
                                                },
                                            )
                                        }
                                    }

                                    else -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .testTag("grid_empty_$slotPosition"),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val activeDraggedIcon = activeDragIconId?.let { osWorldState.homeGridIcons[it] }
        if (activeDraggedIcon != null) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val halfSizePx = 24.dp.toPx()
                        translationX = (dragPointerInRoot.x - rootBoxOriginInRoot.x) - halfSizePx
                        translationY = (dragPointerInRoot.y - rootBoxOriginInRoot.y) - halfSizePx
                        alpha = 0.88f
                    }
                    .testTag("active_drag_preview_${activeDraggedIcon.id}"),
            ) {
                UnlockedAppMiniBadge(icon = activeDraggedIcon, sizeDp = 48.dp)
            }
        }

        val activeExpandedFolder = expandedFolderId?.let { id ->
            osWorldState.folders.firstOrNull { it.folderId == id }
        }
        if (activeExpandedFolder != null) {
            ExpandedHomeFolderModal(
                folder = activeExpandedFolder,
                allIcons = osWorldState.homeGridIcons,
                style = style,
                onDismiss = { expandedFolderId = null },
                onLaunchMember = { memberIcon ->
                    expandedFolderId = null
                    onIconTapped(memberIcon)
                },
                onUngroup = {
                    val targetFolderId = activeExpandedFolder.folderId
                    expandedFolderId = null
                    onDissolveFolder(targetFolderId)
                },
            )
        }
    }
}

/**
 * Freeform `WindowSlotMode.DesktopWindow` host supporting `1..4` concurrent windows ordered by
 * `zIndex`, pointer-down focus promotion, title-bar drag, `Minimize` / `Maximize / Restore` / `Close`,
 * and `16dp`–`24dp` edge/corner resize handles clamped to `>= 320dp` width x `>= 260dp` height.
 */
@Composable
private fun DesktopMultiWindowHost(
    openWindows: List<OsOpenWindow>,
    style: CompactOsUmbrellaStyle,
    onFocusWindow: (String) -> Unit,
    onMinimizeWindow: (String) -> Unit,
    onToggleMaximizeWindow: (String) -> Unit,
    onCloseWindow: (String) -> Unit,
    onMoveWindow: (appId: String, targetX: Float, targetY: Float, usableWidthDp: Float, usableHeightDp: Float) -> Unit,
    onResizeWindow: (
        appId: String,
        startBounds: NormalizedWindowBounds,
        edge: DesktopResizeEdge,
        deltaNormalizedX: Float,
        deltaNormalizedY: Float,
        usableWidthDp: Float,
        usableHeightDp: Float,
    ) -> Unit,
    renderViewportContent: @Composable (appId: String, onClose: () -> Unit) -> Unit,
) {
    val visibleDesktopWindows = remember(openWindows) {
        openWindows
            .filter { win ->
                val mode = win.slotMode
                mode is WindowSlotMode.DesktopWindow && !mode.isMinimized
            }
            .takeLast(FakeOsDesktopDefaults.MAX_CONCURRENT_DESKTOP_WINDOWS)
    }

    if (visibleDesktopWindows.isEmpty()) return

    val topFocusedWindow = remember(visibleDesktopWindows) {
        visibleDesktopWindows.lastOrNull { it.isFocused }
            ?: visibleDesktopWindows.maxByOrNull { (it.slotMode as WindowSlotMode.DesktopWindow).zIndex }
    }
    BackHandler(enabled = topFocusedWindow != null) {
        topFocusedWindow?.let { onCloseWindow(it.appId) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("desktop_multi_window_layer"),
    ) {
        val usableWidth = maxWidth
        val usableHeight = maxHeight
        val usableWidthDp = usableWidth.value.coerceAtLeast(1f)
        val usableHeightDp = usableHeight.value.coerceAtLeast(1f)

        for (window in visibleDesktopWindows) {
            key(window.appId) {
                val desktopMode = window.slotMode as WindowSlotMode.DesktopWindow
                DesktopWindowFrame(
                    window = window,
                    desktopMode = desktopMode,
                    usableWidth = usableWidth,
                    usableHeight = usableHeight,
                    usableWidthDp = usableWidthDp,
                    usableHeightDp = usableHeightDp,
                    style = style,
                    onFocusWindow = { onFocusWindow(window.appId) },
                    onMinimizeWindow = { onMinimizeWindow(window.appId) },
                    onToggleMaximizeWindow = { onToggleMaximizeWindow(window.appId) },
                    onCloseWindow = { onCloseWindow(window.appId) },
                    onMoveWindow = { targetX, targetY ->
                        onMoveWindow(window.appId, targetX, targetY, usableWidthDp, usableHeightDp)
                    },
                    onResizeWindow = { startBounds, edge, deltaNormX, deltaNormY ->
                        onResizeWindow(
                            window.appId,
                            startBounds,
                            edge,
                            deltaNormX,
                            deltaNormY,
                            usableWidthDp,
                            usableHeightDp,
                        )
                    },
                    renderViewportContent = renderViewportContent,
                )
            }
        }
    }
}

@Composable
private fun DesktopWindowFrame(
    window: OsOpenWindow,
    desktopMode: WindowSlotMode.DesktopWindow,
    usableWidth: androidx.compose.ui.unit.Dp,
    usableHeight: androidx.compose.ui.unit.Dp,
    usableWidthDp: Float,
    usableHeightDp: Float,
    style: CompactOsUmbrellaStyle,
    onFocusWindow: () -> Unit,
    onMinimizeWindow: () -> Unit,
    onToggleMaximizeWindow: () -> Unit,
    onCloseWindow: () -> Unit,
    onMoveWindow: (targetX: Float, targetY: Float) -> Unit,
    onResizeWindow: (
        startBounds: NormalizedWindowBounds,
        edge: DesktopResizeEdge,
        deltaNormalizedX: Float,
        deltaNormalizedY: Float,
    ) -> Unit,
    renderViewportContent: @Composable (appId: String, onClose: () -> Unit) -> Unit,
) {
    val density = LocalDensity.current
    val usableWidthPx = with(density) { usableWidth.toPx() }.coerceAtLeast(1f)
    val usableHeightPx = with(density) { usableHeight.toPx() }.coerceAtLeast(1f)

    val effectiveBounds = if (desktopMode.isMaximized) {
        NormalizedWindowBounds(x = 0f, y = 0f, width = 1f, height = 1f)
    } else {
        FakeOsDesktopDefaults.clampDesktopBoundsForViewport(
            bounds = desktopMode.bounds,
            usableWidthDp = usableWidthDp,
            usableHeightDp = usableHeightDp,
        )
    }

    val minWindowWidth = FakeOsDesktopDefaults.MIN_DESKTOP_WINDOW_WIDTH_DP.dp.coerceAtMost(usableWidth)
    val minWindowHeight = FakeOsDesktopDefaults.MIN_DESKTOP_WINDOW_HEIGHT_DP.dp.coerceAtMost(usableHeight)
    val winWidthDp = (usableWidth * effectiveBounds.width).coerceIn(minWindowWidth, usableWidth)
    val winHeightDp = (usableHeight * effectiveBounds.height).coerceIn(minWindowHeight, usableHeight)
    val maxOffsetX = (usableWidth - winWidthDp).coerceAtLeast(0.dp)
    val maxOffsetY = (usableHeight - winHeightDp).coerceAtLeast(0.dp)
    val winXDp = (usableWidth * effectiveBounds.x).coerceIn(0.dp, maxOffsetX)
    val winYDp = (usableHeight * effectiveBounds.y).coerceIn(0.dp, maxOffsetY)

    val hazeState = LocalFakeOsHazeState.current
    val tuning = LocalExpressiveTuning.current
    val frameRadius = when {
        style.isRetroWin95 || desktopMode.isMaximized -> 0.dp
        else -> 20.dp
    }
    val frameShape = RoundedCornerShape(frameRadius)
    val frameBorderColor = if (window.isFocused) style.accent else style.borderColor
    val clientBgColor = isolatedDesktopClientBgColor(
        appId = window.appId,
        umbrellaSurfaceBg = style.surfaceBg,
    )
    val windowOuterChromeModifier = if (style.isRetroWin95) {
        Modifier
            .background(Win95Palette.ChromeSilver)
            .win95BevelBorder(sunken = false)
    } else {
        Modifier
            .luminousGradientBorder(
                shape = frameShape,
                angleDegrees = if (window.isFocused) 45f else 0f,
                borderWidth = if (window.isFocused) 1.5.dp else 1.dp,
                glowWidth = if (window.isFocused) 6.dp else 2.dp,
                enabled = window.isFocused && !desktopMode.isMaximized,
            )
            .clip(frameShape)
            .border(
                width = if (window.isFocused) 1.5.dp else 1.dp,
                color = frameBorderColor,
                shape = frameShape,
            )
    }
    val titleBarChromeModifier = if (style.isRetroWin95) {
        Modifier.background(
            if (window.isFocused) style.accent else Win95Palette.InactiveTitleGrey,
        )
    } else {
        Modifier
            .expressiveHazeGlass(
                hazeState = hazeState,
                shape = RoundedCornerShape(topStart = frameRadius, topEnd = frameRadius),
                skinMode = OsSkinMode.WhiteLightExpressive,
                blurRadius = tuning.backdropBlurRadiusDp.dp,
                tintColor = if (window.isFocused) style.cardBg else style.surfaceBg,
                surfaceAlpha = 0.80f,
            )
            .background(
                if (window.isFocused) {
                    style.cardBg.copy(alpha = if (hazeState != null) 0.52f else 0.98f)
                } else {
                    style.surfaceBg.copy(alpha = if (hazeState != null) 0.48f else 0.96f)
                }
            )
    }
    val titleTextColor = when {
        style.isRetroWin95 -> Color.White
        window.isFocused -> style.primaryInk
        else -> style.secondaryInk
    }

    val onFocusState = rememberUpdatedState(onFocusWindow)
    val currentBoundsState = rememberUpdatedState(effectiveBounds)
    val usableWidthPxState = rememberUpdatedState(usableWidthPx)
    val usableHeightPxState = rememberUpdatedState(usableHeightPx)
    val onMoveState = rememberUpdatedState(onMoveWindow)
    val onResizeState = rememberUpdatedState(onResizeWindow)

    var titleBarCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    Box(
        modifier = Modifier
            .offset { IntOffset(winXDp.roundToPx(), winYDp.roundToPx()) }
            .size(width = winWidthDp, height = winHeightDp)
            .zIndex(desktopMode.zIndex.toFloat())
            .pointerInput(window.appId) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    onFocusState.value()
                }
            }
            .then(windowOuterChromeModifier)
            .testTag("desktop_window_${window.appId}"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // `38dp` (`32dp`–`40dp`) Desktop Window Title Bar
            var dragStartBounds by remember { mutableStateOf(effectiveBounds) }
            var dragStartRoot by remember { mutableStateOf<Offset?>(null) }
            var needsOverSlopAnchor by remember { mutableStateOf(false) }
            var fallbackDragAccum by remember { mutableStateOf(Offset.Zero) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .then(titleBarChromeModifier)
                    .onGloballyPositioned { coords ->
                        titleBarCoords = coords
                    }
                    .pointerHoverIcon(DesktopPointerIcons.TitleBarMove)
                    .semantics {
                        set(DesktopPointerIconSemanticsKey, DesktopPointerIcons.TitleBarMove)
                    }
                    .pointerInput(window.appId) {
                        detectDragGestures(
                            onDragStart = { startLocal ->
                                dragStartBounds = currentBoundsState.value
                                dragStartRoot = titleBarCoords?.localToRoot(startLocal)
                                needsOverSlopAnchor = true
                                fallbackDragAccum = Offset.Zero
                            },
                            onDragEnd = {
                                dragStartRoot = null
                                needsOverSlopAnchor = false
                                fallbackDragAccum = Offset.Zero
                            },
                            onDragCancel = {
                                dragStartRoot = null
                                needsOverSlopAnchor = false
                                fallbackDragAccum = Offset.Zero
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val currentRoot = titleBarCoords?.localToRoot(change.position)
                                if (needsOverSlopAnchor) {
                                    if (currentRoot != null) {
                                        dragStartRoot = currentRoot - dragAmount
                                    }
                                    needsOverSlopAnchor = false
                                }
                                val startRoot = dragStartRoot
                                val totalDeltaPx = if (currentRoot != null && startRoot != null) {
                                    currentRoot - startRoot
                                } else {
                                    fallbackDragAccum += dragAmount
                                    fallbackDragAccum
                                }
                                val deltaNormX = totalDeltaPx.x / usableWidthPxState.value
                                val deltaNormY = totalDeltaPx.y / usableHeightPxState.value
                                onMoveState.value(
                                    dragStartBounds.x + deltaNormX,
                                    dragStartBounds.y + deltaNormY,
                                )
                            },
                        )
                    }
                    .padding(start = 20.dp, end = 20.dp)
                    .testTag("desktop_window_title_bar_${window.appId}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = displayTitleForAppId(window.appId),
                    color = titleTextColor,
                    fontFamily = style.fontFamily,
                    fontSize = 11.sp,
                    fontWeight = if (window.isFocused) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("desktop_window_title_${window.appId}"),
                )

                DesktopWindowControlButton(
                    label = "MIN",
                    color = style.primaryInk,
                    borderColor = style.borderColor,
                    style = style,
                    testTag = "desktop_window_minimize_${window.appId}",
                    onClick = onMinimizeWindow,
                )

                DesktopWindowControlButton(
                    label = if (desktopMode.isMaximized) "RESTORE" else "MAX",
                    color = style.accent,
                    borderColor = style.accent.copy(alpha = 0.65f),
                    style = style,
                    testTag = "desktop_window_maximize_${window.appId}",
                    onClick = onToggleMaximizeWindow,
                )

                DesktopWindowControlButton(
                    label = "CLOSE",
                    color = PhoneColors.SignalLost,
                    borderColor = PhoneColors.SignalLost.copy(alpha = 0.65f),
                    style = style,
                    testTag = "desktop_window_close_${window.appId}",
                    onClick = onCloseWindow,
                )
            }

            // `1dp` separator between OS window frame chrome and `INV-02` isolated client viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(style.borderColor.copy(alpha = 0.72f)),
            )

            // `INV-02` isolated inner cartridge client viewport (`0` OS color bleed)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(clientBgColor)
                    .clipToBounds()
                    .semantics {
                        set(DesktopClientBgArgbSemanticsKey, clientBgColor.toArgb())
                    }
                    .testTag("desktop_window_client_${window.appId}"),
            ) {
                renderViewportContent(window.appId, onCloseWindow)
            }
        }

        // Edge & Corner Resize Handles (`16dp`–`24dp` hit zones) when unmaximized
        if (!desktopMode.isMaximized) {
            // Left edge (`16dp` width)
            DesktopResizeHandleZone(
                appId = window.appId,
                edge = DesktopResizeEdge.Left,
                testTag = "desktop_resize_l_${window.appId}",
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(top = 38.dp, bottom = 20.dp)
                    .width(16.dp)
                    .fillMaxHeight(),
                currentBoundsProvider = { currentBoundsState.value },
                usableWidthPxProvider = { usableWidthPxState.value },
                usableHeightPxProvider = { usableHeightPxState.value },
                onResize = { start, edge, dx, dy -> onResizeState.value(start, edge, dx, dy) },
            )

            // Right edge (`16dp` width)
            DesktopResizeHandleZone(
                appId = window.appId,
                edge = DesktopResizeEdge.Right,
                testTag = "desktop_resize_r_${window.appId}",
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(top = 38.dp, bottom = 20.dp)
                    .width(16.dp)
                    .fillMaxHeight(),
                currentBoundsProvider = { currentBoundsState.value },
                usableWidthPxProvider = { usableWidthPxState.value },
                usableHeightPxProvider = { usableHeightPxState.value },
                onResize = { start, edge, dx, dy -> onResizeState.value(start, edge, dx, dy) },
            )

            // Top edge (`16dp` height, clear of right-side title-bar buttons)
            DesktopResizeHandleZone(
                appId = window.appId,
                edge = DesktopResizeEdge.Top,
                testTag = "desktop_resize_t_${window.appId}",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 18.dp, end = 188.dp)
                    .fillMaxWidth()
                    .height(16.dp),
                currentBoundsProvider = { currentBoundsState.value },
                usableWidthPxProvider = { usableWidthPxState.value },
                usableHeightPxProvider = { usableHeightPxState.value },
                onResize = { start, edge, dx, dy -> onResizeState.value(start, edge, dx, dy) },
            )

            // Bottom edge (`16dp` height)
            DesktopResizeHandleZone(
                appId = window.appId,
                edge = DesktopResizeEdge.Bottom,
                testTag = "desktop_resize_b_${window.appId}",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(16.dp),
                currentBoundsProvider = { currentBoundsState.value },
                usableWidthPxProvider = { usableWidthPxState.value },
                usableHeightPxProvider = { usableHeightPxState.value },
                onResize = { start, edge, dx, dy -> onResizeState.value(start, edge, dx, dy) },
            )

            // Top-Left corner (`18dp x 18dp`)
            DesktopResizeHandleZone(
                appId = window.appId,
                edge = DesktopResizeEdge.TopLeft,
                testTag = "desktop_resize_tl_${window.appId}",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(18.dp),
                currentBoundsProvider = { currentBoundsState.value },
                usableWidthPxProvider = { usableWidthPxState.value },
                usableHeightPxProvider = { usableHeightPxState.value },
                onResize = { start, edge, dx, dy -> onResizeState.value(start, edge, dx, dy) },
            )

            // Top-Right corner (`18dp x 18dp`)
            DesktopResizeHandleZone(
                appId = window.appId,
                edge = DesktopResizeEdge.TopRight,
                testTag = "desktop_resize_tr_${window.appId}",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp),
                currentBoundsProvider = { currentBoundsState.value },
                usableWidthPxProvider = { usableWidthPxState.value },
                usableHeightPxProvider = { usableHeightPxState.value },
                onResize = { start, edge, dx, dy -> onResizeState.value(start, edge, dx, dy) },
            )

            // Bottom-Left corner (`20dp x 20dp`)
            DesktopResizeHandleZone(
                appId = window.appId,
                edge = DesktopResizeEdge.BottomLeft,
                testTag = "desktop_resize_bl_${window.appId}",
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(20.dp),
                currentBoundsProvider = { currentBoundsState.value },
                usableWidthPxProvider = { usableWidthPxState.value },
                usableHeightPxProvider = { usableHeightPxState.value },
                onResize = { start, edge, dx, dy -> onResizeState.value(start, edge, dx, dy) },
            )

            // Bottom-Right corner (`20dp x 20dp` with procedural resize grip)
            DesktopResizeHandleZone(
                appId = window.appId,
                edge = DesktopResizeEdge.BottomRight,
                testTag = "desktop_resize_br_${window.appId}",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(20.dp),
                currentBoundsProvider = { currentBoundsState.value },
                usableWidthPxProvider = { usableWidthPxState.value },
                usableHeightPxProvider = { usableHeightPxState.value },
                onResize = { start, edge, dx, dy -> onResizeState.value(start, edge, dx, dy) },
                drawCornerGrip = true,
                gripColor = style.secondaryInk.copy(alpha = 0.65f),
            )
        }
    }
}

@Composable
private fun DesktopResizeHandleZone(
    appId: String,
    edge: DesktopResizeEdge,
    testTag: String,
    modifier: Modifier,
    currentBoundsProvider: () -> NormalizedWindowBounds,
    usableWidthPxProvider: () -> Float,
    usableHeightPxProvider: () -> Float,
    onResize: (
        startBounds: NormalizedWindowBounds,
        edge: DesktopResizeEdge,
        deltaNormalizedX: Float,
        deltaNormalizedY: Float,
    ) -> Unit,
    drawCornerGrip: Boolean = false,
    gripColor: Color = Color.Transparent,
) {
    val pointerIcon = DesktopPointerIcons.forResizeEdge(edge)
    var handleCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var resizeStartBounds by remember { mutableStateOf(NormalizedWindowBounds()) }
    var resizeStartRoot by remember { mutableStateOf<Offset?>(null) }
    var needsOverSlopAnchor by remember { mutableStateOf(false) }
    var fallbackResizeAccum by remember { mutableStateOf(Offset.Zero) }

    val boundsProviderState = rememberUpdatedState(currentBoundsProvider)
    val widthPxProviderState = rememberUpdatedState(usableWidthPxProvider)
    val heightPxProviderState = rememberUpdatedState(usableHeightPxProvider)
    val onResizeCallbackState = rememberUpdatedState(onResize)

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                handleCoords = coords
            }
            .pointerHoverIcon(pointerIcon)
            .semantics {
                set(DesktopPointerIconSemanticsKey, pointerIcon)
            }
            .pointerInput(appId, edge) {
                detectDragGestures(
                    onDragStart = { startLocal ->
                        resizeStartBounds = boundsProviderState.value()
                        resizeStartRoot = handleCoords?.localToRoot(startLocal)
                        needsOverSlopAnchor = true
                        fallbackResizeAccum = Offset.Zero
                    },
                    onDragEnd = {
                        resizeStartRoot = null
                        needsOverSlopAnchor = false
                        fallbackResizeAccum = Offset.Zero
                    },
                    onDragCancel = {
                        resizeStartRoot = null
                        needsOverSlopAnchor = false
                        fallbackResizeAccum = Offset.Zero
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val currentRoot = handleCoords?.localToRoot(change.position)
                        if (needsOverSlopAnchor) {
                            if (currentRoot != null) {
                                resizeStartRoot = currentRoot - dragAmount
                            }
                            needsOverSlopAnchor = false
                        }
                        val startRoot = resizeStartRoot
                        val totalDeltaPx = if (currentRoot != null && startRoot != null) {
                            currentRoot - startRoot
                        } else {
                            fallbackResizeAccum += dragAmount
                            fallbackResizeAccum
                        }
                        val deltaNormX = totalDeltaPx.x / widthPxProviderState.value().coerceAtLeast(1f)
                        val deltaNormY = totalDeltaPx.y / heightPxProviderState.value().coerceAtLeast(1f)
                        onResizeCallbackState.value(resizeStartBounds, edge, deltaNormX, deltaNormY)
                    },
                )
            }
            .testTag(testTag),
        contentAlignment = Alignment.BottomEnd,
    ) {
        if (drawCornerGrip) {
            Canvas(
                modifier = Modifier
                    .size(12.dp)
                    .padding(2.dp),
            ) {
                if (size.minDimension <= 0f) return@Canvas
                drawLine(
                    color = gripColor,
                    start = Offset(size.width * 0.35f, size.height),
                    end = Offset(size.width, size.height * 0.35f),
                    strokeWidth = 1.4f,
                )
                drawLine(
                    color = gripColor,
                    start = Offset(size.width * 0.70f, size.height),
                    end = Offset(size.width, size.height * 0.70f),
                    strokeWidth = 1.4f,
                )
            }
        }
    }
}

@Composable
private fun DesktopWindowControlButton(
    label: String,
    color: Color,
    borderColor: Color,
    style: CompactOsUmbrellaStyle,
    testTag: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 7.dp)
    val btnSurfaceModifier = if (style.isRetroWin95) {
        Modifier
            .background(Win95Palette.ChromeSilver)
            .win95BevelBorder(sunken = false)
    } else {
        Modifier
            .clip(shape)
            .background(style.surfaceBg.copy(alpha = 0.80f))
            .border(1.dp, borderColor, shape)
    }
    Box(
        modifier = Modifier
            .height(24.dp)
            .then(btnSurfaceModifier)
            .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
            .semantics {
                set(DesktopPointerIconSemanticsKey, DesktopPointerIcons.InteractiveControl)
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = color,
            fontFamily = style.fontFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/**
 * Bottom centered `HorizontalFloatingToolbar` (`62dp` height inside `56dp`–`68dp`) desktop dock
 * displaying pinned unlocked apps + open windows with `5dp` (`4dp`–`6dp`) active/minimized dots.
 */
@Composable
private fun DesktopFloatingTaskbarDock(
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    isLauncherOpen: Boolean,
    onToggleLauncher: () -> Unit,
    onShowDesktop: () -> Unit,
    onDockAppClick: (String) -> Unit,
) {
    val pinnedIds = remember {
        listOf(
            FakeOsGridDefaults.ID_APP_01,
            FakeOsGridDefaults.ID_APP_02,
            FakeOsGridDefaults.ID_APP_03,
            FakeOsGridDefaults.ID_SIM_NETWORK,
        )
    }
    val dockAppIds = remember(osWorldState.openWindows) {
        val dynamicExtras = osWorldState.openWindows
            .map { it.appId }
            .filterNot { it in pinnedIds }
        pinnedIds + dynamicExtras.distinct()
    }
    val openWindowMap = remember(osWorldState.openWindows) {
        osWorldState.openWindows.associateBy { it.appId }
    }
    val hasUnminimizedWindows = remember(osWorldState.openWindows) {
        osWorldState.openWindows.any { win ->
            val mode = win.slotMode
            mode !is WindowSlotMode.DesktopWindow || !mode.isMinimized
        }
    }

    val hazeState = LocalFakeOsHazeState.current
    val tuning = LocalExpressiveTuning.current
    val dockShape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 32.dp)
    val toolbarColors = FloatingToolbarDefaults.standardFloatingToolbarColors(
        toolbarContainerColor = if (style.isRetroWin95) {
            Win95Palette.ChromeSilver
        } else {
            style.cardBg.copy(alpha = if (hazeState != null) 0.56f else 0.95f)
        },
        toolbarContentColor = style.primaryInk,
    )
    val dockChromeMod = if (style.isRetroWin95) {
        Modifier.win95BevelBorder(sunken = false)
    } else {
        Modifier
            .expressiveHazeGlass(
                hazeState = hazeState,
                shape = dockShape,
                skinMode = osWorldState.skinMode,
                blurRadius = tuning.backdropBlurRadiusDp.dp,
                tintColor = style.cardBg,
                surfaceAlpha = 0.72f,
            )
            .border(1.dp, style.borderColor, dockShape)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        HorizontalFloatingToolbar(
            expanded = true,
            modifier = Modifier
                .height(62.dp)
                .then(dockChromeMod)
                .testTag("desktop_floating_dock"),
            colors = toolbarColors,
            shape = dockShape,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            leadingContent = {
                DesktopDockPillButton(
                    label = if (style.isRetroWin95) "START" else "APPS",
                    active = isLauncherOpen,
                    style = style,
                    showWin95Flag = style.isRetroWin95,
                    testTag = "desktop_dock_launcher_button",
                    onClick = onToggleLauncher,
                )
                Spacer(modifier = Modifier.width(6.dp))
                DesktopDockPillButton(
                    label = "DESKTOP",
                    active = !hasUnminimizedWindows,
                    style = style,
                    testTag = "desktop_dock_show_desktop_button",
                    onClick = onShowDesktop,
                )
                Spacer(modifier = Modifier.width(8.dp))
            },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (appId in dockAppIds) {
                    val icon = osWorldState.homeGridIcons[appId] ?: HomeGridIcon(
                        id = appId,
                        defaultSlotNumber = 5,
                        label = appId,
                        coordinate = GridCoordinate(column = 0, row = 0),
                        isMovable = false,
                        isLocked = false,
                    )
                    val openWindow = openWindowMap[appId]
                    val isMinimized = (openWindow?.slotMode as? WindowSlotMode.DesktopWindow)?.isMinimized == true
                    val isFocused = openWindow?.isFocused == true && !isMinimized

                    DesktopDockAppSlotButton(
                        appId = appId,
                        icon = icon,
                        isOpen = openWindow != null,
                        isMinimized = isMinimized,
                        isFocused = isFocused,
                        style = style,
                        onClick = { onDockAppClick(appId) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DesktopDockPillButton(
    label: String,
    active: Boolean,
    style: CompactOsUmbrellaStyle,
    testTag: String,
    showWin95Flag: Boolean = false,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 14.dp)
    val pillSurfaceMod = if (style.isRetroWin95) {
        Modifier
            .background(if (active) Win95Palette.LightFace else Win95Palette.ChromeSilver)
            .win95BevelBorder(sunken = active)
    } else {
        Modifier
            .clip(shape)
            .background(if (active) style.accent.copy(alpha = 0.24f) else style.surfaceBg.copy(alpha = 0.76f))
            .border(
                width = 1.dp,
                color = if (active) style.accent else style.borderColor,
                shape = shape,
            )
    }
    Row(
        modifier = Modifier
            .height(40.dp)
            .then(pillSurfaceMod)
            .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
            .semantics {
                set(DesktopPointerIconSemanticsKey, DesktopPointerIcons.InteractiveControl)
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
    ) {
        if (showWin95Flag) {
            Win95FlagGlyph(sizeDp = 13.dp)
        }
        Text(
            text = label,
            color = if (active || style.isRetroWin95) style.primaryInk else style.secondaryInk,
            fontFamily = style.fontFamily,
            fontSize = 10.sp,
            fontWeight = if (active || showWin95Flag) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun DesktopDockAppSlotButton(
    appId: String,
    icon: HomeGridIcon,
    isOpen: Boolean,
    isMinimized: Boolean,
    isFocused: Boolean,
    style: CompactOsUmbrellaStyle,
    onClick: () -> Unit,
) {
    val outerShape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 12.dp)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(outerShape)
            .background(
                if (isFocused) {
                    style.accent.copy(alpha = 0.20f)
                } else {
                    Color.Transparent
                }
            )
            .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
            .semantics {
                set(DesktopPointerIconSemanticsKey, DesktopPointerIcons.InteractiveControl)
            }
            .clickable(onClick = onClick)
            .testTag("desktop_dock_app_$appId"),
        contentAlignment = Alignment.Center,
    ) {
        UnlockedAppMiniBadge(icon = icon, sizeDp = 36.dp)

        if (icon.hasUnopenedPackBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .testTag("desktop_dock_pack_badge_$appId"),
            )
        }

        if (isOpen) {
            val dotStateLabel = when {
                isMinimized -> "minimized"
                isFocused -> "focused"
                else -> "active"
            }
            val dotFill = when {
                isMinimized -> Color.Transparent
                isFocused -> style.accent
                else -> style.primaryInk
            }
            val dotBorderColor = if (isMinimized) style.dimInk else Color.Transparent

            // `5dp` (`4dp`–`6dp`) active / minimized indicator dot
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 1.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(dotFill)
                    .border(
                        width = if (isMinimized) 1.dp else 0.dp,
                        color = dotBorderColor,
                        shape = CircleShape,
                    )
                    .semantics {
                        stateDescription = dotStateLabel
                    }
                    .testTag("desktop_dock_dot_$appId"),
            )
        }
    }
}

/**
 * Desktop Notification Center Popover (`DEF-07` flyout layout + Quick Settings + live `OsNotification` list).
 */
@Composable
private fun DesktopNotificationCenterPopover(
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    onSelectSkinMode: (OsSkinMode) -> Unit,
    onSelectPolarity: (OsThemePolarity) -> Unit,
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit,
    onNotificationTapped: (String) -> Unit,
    onNotificationDismissed: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
) {
    val hazeState = LocalFakeOsHazeState.current
    val tuning = LocalExpressiveTuning.current
    val shape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 20.dp)
    val popoverSurfaceMod = if (style.isRetroWin95) {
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
    Column(
        modifier = modifier
            .widthIn(max = 380.dp)
            .fillMaxWidth()
            .then(popoverSurfaceMod)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("desktop_notification_popover"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "NOTIFICATION CENTER",
                color = style.primaryInk,
                fontFamily = style.fontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                        .testTag("desktop_popover_open_settings"),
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
                    onClick = onDismiss,
                    modifier = Modifier
                        .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                        .testTag("desktop_popover_close_notifications"),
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            QuickSettingChip(
                label = "EXPRESSIVE",
                selected = osWorldState.skinMode == OsSkinMode.WhiteLightExpressive,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                    .testTag("desktop_qs_skin_expressive"),
                onClick = { onSelectSkinMode(OsSkinMode.WhiteLightExpressive) },
            )
            QuickSettingChip(
                label = "WIN95",
                selected = osWorldState.skinMode == OsSkinMode.RetroWin95,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                    .testTag("desktop_qs_skin_win95"),
                onClick = { onSelectSkinMode(OsSkinMode.RetroWin95) },
            )
            QuickSettingChip(
                label = if (osWorldState.isMuted) "MUTED" else "SOUND ON",
                selected = osWorldState.isMuted,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                    .testTag("desktop_qs_mute_toggle"),
                onClick = onToggleMute,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            QuickSettingChip(
                label = "AUTO",
                selected = osWorldState.themePolarity is OsThemePolarity.SystemDynamic,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                    .testTag("desktop_qs_polarity_system"),
                onClick = { onSelectPolarity(OsThemePolarity.SystemDynamic) },
            )
            QuickSettingChip(
                label = "LIGHT",
                selected = osWorldState.themePolarity is OsThemePolarity.ForceLight,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                    .testTag("desktop_qs_polarity_light"),
                onClick = { onSelectPolarity(OsThemePolarity.ForceLight) },
            )
            QuickSettingChip(
                label = "DARK",
                selected = osWorldState.themePolarity is OsThemePolarity.ForceDark,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                    .testTag("desktop_qs_polarity_dark"),
                onClick = { onSelectPolarity(OsThemePolarity.ForceDark) },
            )
        }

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
                    modifier = Modifier
                        .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                        .testTag("desktop_clear_all_notifications"),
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
                    .testTag("desktop_empty_notifications"),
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
            for (notification in osWorldState.notifications) {
                DesktopNotificationCard(
                    notification = notification,
                    style = style,
                    onTap = { onNotificationTapped(notification.id) },
                    onDismiss = { onNotificationDismissed(notification.id) },
                )
            }
        }
    }
}

@Composable
private fun DesktopNotificationCard(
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
            .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
            .clickable(onClick = onTap)
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag("desktop_notification_${notification.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = notification.title,
                color = style.primaryInk,
                fontFamily = style.fontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (notification.body.isNotEmpty()) {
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
            modifier = Modifier
                .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                .testTag("desktop_dismiss_notification_${notification.id}"),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
        ) {
            Text(
                text = "DISMISS",
                color = style.secondaryInk,
                fontFamily = style.fontFamily,
                fontSize = 9.sp,
            )
        }
    }
}

/**
 * Desktop App Launcher / Start Menu Popover listing unlocked `Slots 01–04`.
 */
@Composable
private fun DesktopAppLauncherPopover(
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    onLaunchApp: (String) -> Unit,
) {
    val hazeState = LocalFakeOsHazeState.current
    val tuning = LocalExpressiveTuning.current
    val shape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 20.dp)
    val launcherSurfaceMod = if (style.isRetroWin95) {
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
    val unlockedIcons = remember(osWorldState.homeGridIcons) {
        listOf(
            FakeOsGridDefaults.ID_APP_01,
            FakeOsGridDefaults.ID_APP_02,
            FakeOsGridDefaults.ID_APP_03,
            FakeOsGridDefaults.ID_SIM_NETWORK,
        ).mapNotNull { osWorldState.homeGridIcons[it] }
    }

    Column(
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .then(launcherSurfaceMod)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .padding(16.dp)
            .testTag("desktop_app_launcher_popover"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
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
                text = if (style.isRetroWin95) "START MENU" else "APP LAUNCHER",
                color = if (style.isRetroWin95) Color.White else style.primaryInk,
                fontFamily = style.fontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                    .testTag("desktop_launcher_close_button"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "CLOSE",
                    color = if (style.isRetroWin95) Color.White else style.secondaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                )
            }
        }

        for (icon in unlockedIcons) {
            val rowShape = RoundedCornerShape(style.pillRadius)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(rowShape)
                    .background(style.cardBg)
                    .border(1.dp, style.borderColor, rowShape)
                    .pointerHoverIcon(DesktopPointerIcons.InteractiveControl)
                    .clickable { onLaunchApp(icon.id) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("desktop_launcher_app_${icon.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                UnlockedAppMiniBadge(icon = icon, sizeDp = 36.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (icon.label.isNotEmpty()) icon.label else displayTitleForAppId(icon.id),
                        color = style.primaryInk,
                        fontFamily = style.fontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    if (!icon.counterText.isNullOrEmpty()) {
                        Text(
                            text = icon.counterText,
                            color = style.secondaryInk,
                            fontFamily = style.fontFamily,
                            fontSize = 10.sp,
                        )
                    }
                }
            }
        }
    }
}
