/**
 * `MediumFoldFlat` (`width >= 600dp`) and `MediumTabletopHinge` (`75f..150f` Hinge Angle) Fake OS
 * Shell surfaces (`ENG-OS-M3`, `INV-02`, `INV-03`, `INV-07`):
 * - Adaptive `6`-column unfolded Home Grid (`6x4 = 24` canonical slots) preserving movable
 *   `Slots 01–04`, `HomeFolder` grouping, and bolted `Slots 18, 21, 22`;
 * - Persistent `HorizontalFloatingToolbar` (`androidx.compose.material3:material3:1.5.0`,
 *   `56dp`–`64dp` height) taskbar dock displaying unlocked apps (`Slots 01–04`), Notification Shade
 *   trigger, and `SplitLeft` / `SplitRight` pane launch controls;
 * - Dual-pane `WindowSlotMode.SplitLeft` + `WindowSlotMode.SplitRight` window host separated by an
 *   interactive `20dp` (`16dp`–`24dp`) touch-target vertical divider clamped within `0.30f..0.70f`
 *   width ratio with `>= 8dp` gutter clearance around vertical separating `hingeBoundsPx`, plus
 *   `36dp` (`32dp`–`40dp`) per-pane `Swap Panes`, `Promote to Fullscreen`, and `Close Pane` headers;
 * - `MediumTabletopHinge` horizontal `hingeBoundsPx` partition (or `50%` vertical split fallback)
 *   into Top Display Stage (`0` interactive hit targets intersecting `hingeBoundsPx`) and Bottom
 *   Control Deck (Quick Settings tiles, live `OsNotification` list, pane/window switcher, and
 *   `HorizontalFloatingToolbar` app launcher).
 *
 * Attribution:
 * - Jetpack Compose Material 3 Expressive (`HorizontalFloatingToolbar`, `FloatingToolbarDefaults`),
 *   Foundation (`detectHorizontalDragGestures`, `detectVerticalDragGestures`), and UI Layout:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - AndroidX Activity Compose (`BackHandler`) and WindowManager (`FoldingFeature` hinge bounds):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/androidx/releases/window`).
 */
@file:OptIn(
    androidx.compose.animation.ExperimentalSharedTransitionApi::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.chronicsynergy.withorwithoutit.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsSplitDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsWorldState
import com.chronicsynergy.withorwithoutit.os.GridCoordinate
import com.chronicsynergy.withorwithoutit.os.HingeBoundsPx
import com.chronicsynergy.withorwithoutit.os.HingeOrientation
import com.chronicsynergy.withorwithoutit.os.HomeGridIcon
import com.chronicsynergy.withorwithoutit.os.OsNotification
import com.chronicsynergy.withorwithoutit.os.OsOpenWindow
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.OsThemePolarity
import com.chronicsynergy.withorwithoutit.os.StackBinderIcons
import com.chronicsynergy.withorwithoutit.os.WindowSlotMode
import com.chronicsynergy.withorwithoutit.ui.PhoneRoute
import com.chronicsynergy.withorwithoutit.ui.PhoneShellUiState
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalExpressiveTuning
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalFakeOsHazeState
import com.chronicsynergy.withorwithoutit.ui.expressive.Win95FlagGlyph
import com.chronicsynergy.withorwithoutit.ui.expressive.Win95Palette
import com.chronicsynergy.withorwithoutit.ui.expressive.expressiveHazeGlass
import com.chronicsynergy.withorwithoutit.ui.expressive.win95BevelBorder
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.PhoneColors
import dev.chrisbanes.haze.hazeSource
import java.util.Locale
import kotlin.math.roundToInt

@Immutable
internal data class SplitPaneLayoutPx(
    val effectiveRatio: Float,
    val leftPaneWidthPx: Float,
    val gapWidthPx: Float,
    val dividerOffsetInGapPx: Float,
    val rightPaneWidthPx: Float,
)

@Immutable
internal data class TabletopPartitionPx(
    val topStageHeightPx: Float,
    val creaseBandHeightPx: Float,
    val bottomDeckHeightPx: Float,
)

/**
 * Computes pixel widths for `SplitLeft`, the central divider/hinge gutter, and `SplitRight`,
 * clamping `splitRatio` to `0.30f..0.70f` and enforcing `>= 8dp` (`minHingeGutterPx`) clearance
 * on both sides of vertical `hingeBoundsPx` when a separating `FoldingFeature` is present.
 */
internal fun computeSplitPaneLayoutPx(
    totalWidthPx: Float,
    splitRatio: Float,
    dividerTouchWidthPx: Float,
    minHingeGutterPx: Float,
    containerLeftInRootPx: Float,
    hingeBoundsPx: HingeBoundsPx,
    isVerticalSeparatingHinge: Boolean,
): SplitPaneLayoutPx {
    val clampedRatio = FakeOsSplitDefaults.clampSplitRatio(splitRatio)
    if (totalWidthPx <= 0f || totalWidthPx <= dividerTouchWidthPx) {
        return SplitPaneLayoutPx(
            effectiveRatio = clampedRatio,
            leftPaneWidthPx = 0f,
            gapWidthPx = dividerTouchWidthPx.coerceAtMost(totalWidthPx.coerceAtLeast(0f)),
            dividerOffsetInGapPx = 0f,
            rightPaneWidthPx = 0f,
        )
    }

    val baseAvailable = (totalWidthPx - dividerTouchWidthPx).coerceAtLeast(0f)
    var gapLeft = baseAvailable * clampedRatio
    var gapRight = gapLeft + dividerTouchWidthPx

    if (isVerticalSeparatingHinge && !hingeBoundsPx.isEmpty) {
        val localHingeLeft = (hingeBoundsPx.left - containerLeftInRootPx).coerceIn(0f, totalWidthPx)
        val localHingeRight = (hingeBoundsPx.right - containerLeftInRootPx).coerceIn(localHingeLeft, totalWidthPx)
        val safeLeftMax = (localHingeLeft - minHingeGutterPx).coerceAtLeast(0f)
        val safeRightMin = (localHingeRight + minHingeGutterPx).coerceAtMost(totalWidthPx)

        if (gapRight > safeLeftMax && gapLeft < safeRightMin) {
            val requiredSpan = safeRightMin - safeLeftMax
            if (requiredSpan >= dividerTouchWidthPx) {
                gapLeft = safeLeftMax
                gapRight = safeRightMin
            } else {
                val extraHalf = (dividerTouchWidthPx - requiredSpan) * 0.5f
                gapLeft = (safeLeftMax - extraHalf).coerceAtLeast(0f)
                gapRight = (safeRightMin + extraHalf).coerceAtMost(totalWidthPx)
            }
        }
    }

    val finalGapWidth = (gapRight - gapLeft).coerceAtLeast(dividerTouchWidthPx.coerceAtMost(totalWidthPx))
    val leftWidth = gapLeft.coerceAtLeast(0f)
    val rightWidth = (totalWidthPx - leftWidth - finalGapWidth).coerceAtLeast(0f)
    val dividerOffset = ((finalGapWidth - dividerTouchWidthPx) * 0.5f).coerceAtLeast(0f)
    val effectiveRatio = if (leftWidth + rightWidth > 0f) {
        (leftWidth / (leftWidth + rightWidth)).coerceIn(
            FakeOsSplitDefaults.MIN_SPLIT_RATIO,
            FakeOsSplitDefaults.MAX_SPLIT_RATIO,
        )
    } else {
        clampedRatio
    }

    return SplitPaneLayoutPx(
        effectiveRatio = effectiveRatio,
        leftPaneWidthPx = leftWidth,
        gapWidthPx = finalGapWidth,
        dividerOffsetInGapPx = dividerOffset,
        rightPaneWidthPx = rightWidth,
    )
}

/**
 * Computes vertical partition heights across horizontal `hingeBoundsPx` (with `minCreaseClearancePx`
 * exclusion margin above and below `hingeBoundsPx` so `0` interactive hit targets intersect the
 * crease), falling back to an exact `50%` vertical split when `hingeBoundsPx` is empty.
 */
internal fun computeTabletopVerticalPartitionPx(
    totalHeightPx: Float,
    containerTopInRootPx: Float,
    hingeBoundsPx: HingeBoundsPx,
    minCreaseClearancePx: Float,
    fallbackDividerHeightPx: Float,
): TabletopPartitionPx {
    if (totalHeightPx <= 0f) {
        return TabletopPartitionPx(0f, 0f, 0f)
    }

    if (hingeBoundsPx.isEmpty) {
        val safeDivider = fallbackDividerHeightPx.coerceAtMost(totalHeightPx)
        val usable = (totalHeightPx - safeDivider).coerceAtLeast(0f)
        val half = usable * 0.50f
        return TabletopPartitionPx(
            topStageHeightPx = half,
            creaseBandHeightPx = safeDivider,
            bottomDeckHeightPx = (usable - half).coerceAtLeast(0f),
        )
    }

    val localHingeTop = (hingeBoundsPx.top - containerTopInRootPx).coerceIn(0f, totalHeightPx)
    val localHingeBottom = (hingeBoundsPx.bottom - containerTopInRootPx).coerceIn(localHingeTop, totalHeightPx)
    val safeTopEnd = (localHingeTop - minCreaseClearancePx).coerceAtLeast(0f)
    val safeBottomStart = (localHingeBottom + minCreaseClearancePx).coerceAtMost(totalHeightPx)
    val creaseBandHeight = (safeBottomStart - safeTopEnd).coerceAtLeast(0f)
    val bottomHeight = (totalHeightPx - safeBottomStart).coerceAtLeast(0f)

    return TabletopPartitionPx(
        topStageHeightPx = safeTopEnd,
        creaseBandHeightPx = creaseBandHeight,
        bottomDeckHeightPx = bottomHeight,
    )
}

/**
 * Adaptive `6`-column unfolded Home Grid (`6 columns x 4 rows = 24` canonical slots) for
 * `DevicePosture.MediumFoldFlat`.
 */
@Composable
internal fun MediumUnfoldedHomeGridScreen(
    uiState: PhoneShellUiState,
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    onIconTapped: (HomeGridIcon) -> Unit,
    onExpandShade: () -> Unit,
    onPrepareShadeGesture: () -> Unit = {},
    onOpenAppDrawer: () -> Unit,
    onPrepareDrawerGesture: () -> Unit = {},
    onBoltedDragRejected: (String) -> Unit,
    onDropHomeGridItem: (String, GridCoordinate) -> Unit,
    onDissolveFolder: (String) -> Unit,
) {
    val columns = FakeOsSplitDefaults.MEDIUM_UNFOLDED_COLUMNS
    val rows = FakeOsSplitDefaults.MEDIUM_UNFOLDED_ROWS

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
    var swipeVerticalAccum by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootBoxOriginInRoot = coords.positionInRoot()
            }
            .pointerInput(activeDragIconId) {
                if (activeDragIconId == null) {
                    detectVerticalDragGestures(
                        onDragStart = { swipeVerticalAccum = 0f },
                        onVerticalDrag = { change, dragAmount ->
                            swipeVerticalAccum += dragAmount
                            if (swipeVerticalAccum > 16f) {
                                onPrepareShadeGesture()
                            } else if (swipeVerticalAccum < -16f) {
                                onPrepareDrawerGesture()
                            }
                            if (swipeVerticalAccum > 44f) {
                                change.consume()
                                swipeVerticalAccum = 0f
                                onExpandShade()
                            } else if (swipeVerticalAccum < -44f) {
                                change.consume()
                                swipeVerticalAccum = 0f
                                onOpenAppDrawer()
                            }
                        },
                    )
                }
            }
            .padding(horizontal = 20.dp, vertical = 10.dp)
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
                    .testTag("home_grid_cells_container"),
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                for (rowIndex in 0 until rows) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("medium_home_row_$rowIndex"),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                                        HomeFolderCellTile(
                                            folder = folderAtCell,
                                            allIcons = osWorldState.homeGridIcons,
                                            style = style,
                                            onTap = { expandedFolderId = folderAtCell.folderId },
                                        )
                                    }

                                    iconAtCell != null -> {
                                        DraggableHomeAppSlotTile(
                                            icon = iconAtCell,
                                            style = style,
                                            isDragging = activeDragIconId == iconAtCell.id,
                                            rejectedPulse = uiState.rejectedSlotPulse,
                                            ghostFlickerCount = uiState.ghostFlickerCount,
                                            sharedTransitionScope = sharedTransitionScope,
                                            animatedVisibilityScope = animatedVisibilityScope,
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
                                                    val unfoldedCell = resolveGridCoordinateFromRoot(
                                                        rootOffset = finalRootPos,
                                                        gridBounds = gridBoundsInRoot,
                                                        columns = columns,
                                                        rows = rows,
                                                    )
                                                    val targetSlot = unfoldedCell.row * columns + unfoldedCell.column + 1
                                                    val canonicalCoord = GridCoordinate.fromSlotNumber(targetSlot)
                                                    onDropHomeGridItem(draggedId, canonicalCoord)
                                                }
                                            },
                                            onMovableDragCancel = {
                                                activeDragIconId = null
                                            },
                                        )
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
 * Persistent bottom `HorizontalFloatingToolbar` (`56dp`–`64dp` height) taskbar dock for
 * `DevicePosture.MediumFoldFlat`, displaying Home, unlocked `Slots 01–04`, `SplitLeft` /
 * `SplitRight` pane launch controls, and Notification Shade trigger.
 */
@Composable
internal fun MediumFloatingToolbarDock(
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    pendingSplitLaunchMode: WindowSlotMode?,
    onHomeClick: () -> Unit,
    onAppIconClick: (String) -> Unit,
    onSplitLeftTriggerClick: () -> Unit,
    onSplitRightTriggerClick: () -> Unit,
    onToggleShadeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val unlockedIcons = remember(osWorldState.homeGridIcons) {
        listOf(
            FakeOsGridDefaults.ID_APP_01,
            FakeOsGridDefaults.ID_APP_02,
            FakeOsGridDefaults.ID_APP_03,
            FakeOsGridDefaults.ID_SIM_NETWORK,
        ).mapNotNull { osWorldState.homeGridIcons[it] }
    }

    val openAppIds = remember(osWorldState.openWindows) {
        osWorldState.openWindows.map { it.appId }.toSet()
    }
    val focusedAppIds = remember(osWorldState.openWindows) {
        osWorldState.openWindows.filter { it.isFocused }.map { it.appId }.toSet()
    }
    val hasActiveSplitLeft = remember(osWorldState.openWindows) {
        osWorldState.openWindows.any { it.slotMode == WindowSlotMode.SplitLeft }
    }
    val hasActiveSplitRight = remember(osWorldState.openWindows) {
        osWorldState.openWindows.any { it.slotMode == WindowSlotMode.SplitRight }
    }

    val hazeState = LocalFakeOsHazeState.current
    val tuning = LocalExpressiveTuning.current
    val dockShape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 28.dp)
    val toolbarColors = FloatingToolbarDefaults.standardFloatingToolbarColors(
        toolbarContainerColor = if (style.isRetroWin95) {
            Win95Palette.ChromeSilver
        } else {
            style.cardBg.copy(alpha = if (hazeState != null) 0.56f else 0.94f)
        },
        toolbarContentColor = style.primaryInk,
    )
    val dockChromeModifier = if (style.isRetroWin95) {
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
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        HorizontalFloatingToolbar(
            expanded = true,
            modifier = Modifier
                .height(60.dp)
                .then(dockChromeModifier)
                .testTag("medium_floating_toolbar_dock"),
            colors = toolbarColors,
            shape = dockShape,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            leadingContent = {
                DockActionPillButton(
                    label = if (style.isRetroWin95) "START" else "HOME",
                    active = focusedAppIds.isEmpty(),
                    style = style,
                    showWin95Flag = style.isRetroWin95,
                    testTag = "dock_home_button",
                    onClick = onHomeClick,
                )
                Spacer(modifier = Modifier.width(6.dp))
            },
            trailingContent = {
                Spacer(modifier = Modifier.width(6.dp))
                DockActionPillButton(
                    label = "SPLIT L",
                    active = pendingSplitLaunchMode == WindowSlotMode.SplitLeft || hasActiveSplitLeft,
                    style = style,
                    testTag = "dock_split_left_button",
                    onClick = onSplitLeftTriggerClick,
                )
                Spacer(modifier = Modifier.width(6.dp))
                DockActionPillButton(
                    label = "SPLIT R",
                    active = pendingSplitLaunchMode == WindowSlotMode.SplitRight || hasActiveSplitRight,
                    style = style,
                    testTag = "dock_split_right_button",
                    onClick = onSplitRightTriggerClick,
                )
                Spacer(modifier = Modifier.width(6.dp))
                DockActionPillButton(
                    label = if (osWorldState.notifications.isNotEmpty()) {
                        "SHADE (${osWorldState.notifications.size})"
                    } else {
                        "SHADE"
                    },
                    active = osWorldState.transientUi.isShadeExpanded,
                    style = style,
                    testTag = "dock_shade_button",
                    onClick = onToggleShadeClick,
                )
            },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (icon in unlockedIcons) {
                    DockUnlockedAppSlotButton(
                        icon = icon,
                        isOpen = icon.id in openAppIds,
                        isFocused = icon.id in focusedAppIds,
                        style = style,
                        testTag = "dock_app_${icon.id}",
                        onClick = { onAppIconClick(icon.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DockActionPillButton(
    label: String,
    active: Boolean,
    style: CompactOsUmbrellaStyle,
    testTag: String,
    showWin95Flag: Boolean = false,
    onClick: () -> Unit,
) {
    val pillShape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 14.dp)
    val surfaceMod = if (style.isRetroWin95) {
        Modifier
            .background(if (active) Win95Palette.LightFace else Win95Palette.ChromeSilver)
            .win95BevelBorder(sunken = active)
    } else {
        Modifier
            .clip(pillShape)
            .background(if (active) style.accent.copy(alpha = 0.24f) else style.surfaceBg.copy(alpha = 0.72f))
            .border(
                width = 1.dp,
                color = if (active) style.accent else style.borderColor,
                shape = pillShape,
            )
    }
    Row(
        modifier = Modifier
            .height(38.dp)
            .then(surfaceMod)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
    ) {
        if (showWin95Flag) {
            Win95FlagGlyph(sizeDp = 12.dp)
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
private fun DockUnlockedAppSlotButton(
    icon: HomeGridIcon,
    isOpen: Boolean,
    isFocused: Boolean,
    style: CompactOsUmbrellaStyle,
    testTag: String,
    onClick: () -> Unit,
) {
    val outerShape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 12.dp)
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(outerShape)
            .background(
                if (isFocused) {
                    style.accent.copy(alpha = 0.18f)
                } else {
                    Color.Transparent
                }
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        UnlockedAppMiniBadge(icon = icon, sizeDp = 36.dp)

        if (icon.hasUnopenedPackBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .testTag("${testTag}_badge"),
            )
        }

        if (isOpen) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 1.dp)
                    .width(if (isFocused) 14.dp else 6.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(if (isFocused) style.accent else style.secondaryInk),
            )
        }
    }
}

/**
 * Dual-pane `WindowSlotMode.SplitLeft` + `WindowSlotMode.SplitRight` window host separated by an
 * interactive `20dp` (`16dp`–`24dp`) touch-target vertical divider supporting horizontal drag
 * resize clamped within `0.30f..0.70f` width ratio and `>= 8dp` gutter clearance around vertical
 * separating `hingeBoundsPx`.
 */
@Composable
internal fun MediumDualPaneSplitHost(
    leftWindow: OsOpenWindow?,
    rightWindow: OsOpenWindow?,
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    onFocusPane: (String) -> Unit,
    onSwapPanes: () -> Unit,
    onPromotePaneToFullscreen: (String) -> Unit,
    onClosePane: (String) -> Unit,
    onLaunchInEmptyPane: (String, WindowSlotMode) -> Unit,
    onSplitRatioChange: (Float) -> Unit,
    renderViewportContent: @Composable (appId: String, onClose: () -> Unit) -> Unit,
) {
    val density = LocalDensity.current
    val dividerTouchWidthDp = 20.dp
    val minHingeGutterDp = 8.dp
    val dividerTouchWidthPx = with(density) { dividerTouchWidthDp.toPx() }
    val minHingeGutterPx = with(density) { minHingeGutterDp.toPx() }

    var containerLeftInRootPx by remember { mutableFloatStateOf(0f) }
    var dividerCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    val isVerticalSeparatingHinge = osWorldState.isHingeSeparating &&
        (osWorldState.hingeOrientation == HingeOrientation.Vertical ||
            (osWorldState.hingeOrientation == HingeOrientation.None &&
                osWorldState.hingeBoundsPx.inferredOrientation() == HingeOrientation.Vertical))

    BackHandler(enabled = leftWindow != null || rightWindow != null) {
        val targetClose = listOfNotNull(leftWindow, rightWindow).lastOrNull { it.isFocused }
            ?: rightWindow
            ?: leftWindow
        if (targetClose != null) {
            onClosePane(targetClose.appId)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                containerLeftInRootPx = coords.positionInRoot().x
            }
            .padding(vertical = 4.dp)
            .testTag("medium_dual_split_host"),
    ) {
        val totalWidthPx = with(density) { maxWidth.toPx() }
        val baseAvailableWidthPx = (totalWidthPx - dividerTouchWidthPx).coerceAtLeast(1f)
        val layoutPx = computeSplitPaneLayoutPx(
            totalWidthPx = totalWidthPx,
            splitRatio = osWorldState.splitRatio,
            dividerTouchWidthPx = dividerTouchWidthPx,
            minHingeGutterPx = minHingeGutterPx,
            containerLeftInRootPx = containerLeftInRootPx,
            hingeBoundsPx = osWorldState.hingeBoundsPx,
            isVerticalSeparatingHinge = isVerticalSeparatingHinge,
        )

        val leftWidthDp = with(density) { layoutPx.leftPaneWidthPx.toDp() }
        val gapWidthDp = with(density) { layoutPx.gapWidthPx.toDp() }
        val rightWidthDp = with(density) { layoutPx.rightPaneWidthPx.toDp() }

        val currentRatioState = rememberUpdatedState(osWorldState.splitRatio)
        val availableWidthState = rememberUpdatedState(baseAvailableWidthPx)
        val ratioCallbackState = rememberUpdatedState(onSplitRatioChange)

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(leftWidthDp)
                    .fillMaxHeight()
                    .clipToBounds()
                    .testTag("split_pane_left"),
            ) {
                if (leftWindow != null) {
                    SplitPaneWindowFrame(
                        paneSide = "left",
                        window = leftWindow,
                        style = style,
                        onFocusPane = { onFocusPane(leftWindow.appId) },
                        onSwapPanes = onSwapPanes,
                        onPromoteToFullscreen = { onPromotePaneToFullscreen(leftWindow.appId) },
                        onClosePane = { onClosePane(leftWindow.appId) },
                        renderViewportContent = renderViewportContent,
                    )
                } else {
                    SplitEmptyPaneLauncherPicker(
                        paneSide = "left",
                        excludedAppId = rightWindow?.appId,
                        osWorldState = osWorldState,
                        style = style,
                        onSelectApp = { appId ->
                            onLaunchInEmptyPane(appId, WindowSlotMode.SplitLeft)
                        },
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(gapWidthDp)
                    .fillMaxHeight()
                    .testTag("split_hinge_gutter"),
            ) {
                var dragStartRatio by remember { mutableFloatStateOf(FakeOsSplitDefaults.DEFAULT_SPLIT_RATIO) }
                var dragStartRootX by remember { mutableStateOf<Float?>(null) }
                var fallbackDragAccum by remember { mutableFloatStateOf(0f) }

                Box(
                    modifier = Modifier
                        .offset { IntOffset(layoutPx.dividerOffsetInGapPx.roundToInt(), 0) }
                        .width(dividerTouchWidthDp)
                        .fillMaxHeight()
                        .onGloballyPositioned { coords ->
                            dividerCoords = coords
                        }
                        .pointerHoverIcon(PointerIcon.Hand)
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { startOffset ->
                                    dragStartRatio = currentRatioState.value
                                    dragStartRootX = dividerCoords?.localToRoot(startOffset)?.x
                                    fallbackDragAccum = 0f
                                },
                                onDragEnd = {
                                    dragStartRootX = null
                                    fallbackDragAccum = 0f
                                },
                                onDragCancel = {
                                    dragStartRootX = null
                                    fallbackDragAccum = 0f
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    val currentRootX = dividerCoords?.localToRoot(change.position)?.x
                                    val startRoot = dragStartRootX
                                    val deltaPx = if (currentRootX != null && startRoot != null) {
                                        currentRootX - startRoot
                                    } else {
                                        fallbackDragAccum += dragAmount
                                        fallbackDragAccum
                                    }
                                    val nextRatio = FakeOsSplitDefaults.clampSplitRatio(
                                        dragStartRatio + (deltaPx / availableWidthState.value.coerceAtLeast(1f)),
                                    )
                                    ratioCallbackState.value(nextRatio)
                                },
                            )
                        }
                        .testTag("split_pane_divider"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(48.dp)
                            .clip(if (style.isRetroWin95) RoundedCornerShape(0.dp) else CircleShape)
                            .background(style.secondaryInk.copy(alpha = 0.72f)),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(rightWidthDp)
                    .fillMaxHeight()
                    .clipToBounds()
                    .testTag("split_pane_right"),
            ) {
                if (rightWindow != null) {
                    SplitPaneWindowFrame(
                        paneSide = "right",
                        window = rightWindow,
                        style = style,
                        onFocusPane = { onFocusPane(rightWindow.appId) },
                        onSwapPanes = onSwapPanes,
                        onPromoteToFullscreen = { onPromotePaneToFullscreen(rightWindow.appId) },
                        onClosePane = { onClosePane(rightWindow.appId) },
                        renderViewportContent = renderViewportContent,
                    )
                } else {
                    SplitEmptyPaneLauncherPicker(
                        paneSide = "right",
                        excludedAppId = leftWindow?.appId,
                        osWorldState = osWorldState,
                        style = style,
                        onSelectApp = { appId ->
                            onLaunchInEmptyPane(appId, WindowSlotMode.SplitRight)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SplitPaneWindowFrame(
    paneSide: String,
    window: OsOpenWindow,
    style: CompactOsUmbrellaStyle,
    onFocusPane: () -> Unit,
    onSwapPanes: () -> Unit,
    onPromoteToFullscreen: () -> Unit,
    onClosePane: () -> Unit,
    renderViewportContent: @Composable (appId: String, onClose: () -> Unit) -> Unit,
) {
    val frameShape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 16.dp)
    val frameBorderColor = if (window.isFocused) style.accent else style.borderColor
    val paneBg = when (window.appId) {
        FakeOsGridDefaults.ID_APP_01,
        FakeOsGridDefaults.ID_APP_02,
        -> Color.Black
        FakeOsGridDefaults.ID_APP_03 -> Color(0xFF0A0A0C)
        else -> style.surfaceBg
    }

    val frameModifier = if (style.isRetroWin95) {
        Modifier
            .background(paneBg)
            .win95BevelBorder(sunken = false)
    } else {
        Modifier
            .clip(frameShape)
            .background(paneBg)
            .border(width = if (window.isFocused) 1.5.dp else 1.dp, color = frameBorderColor, shape = frameShape)
    }
    val headerBg = when {
        style.isRetroWin95 && window.isFocused -> style.accent
        style.isRetroWin95 -> Win95Palette.InactiveTitleGrey
        else -> style.cardBg.copy(alpha = 0.96f)
    }
    val headerTextColor = when {
        style.isRetroWin95 -> Color.White
        window.isFocused -> style.primaryInk
        else -> style.secondaryInk
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(frameModifier),
    ) {
        // Per-pane `36dp` (`32dp`–`40dp`) header bar with `Swap Panes`, `Promote to Fullscreen`, and `Close Pane`
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .background(headerBg)
                .clickable(onClick = onFocusPane)
                .padding(horizontal = 10.dp)
                .testTag("split_pane_header_$paneSide"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = displayTitleForAppId(window.appId),
                color = headerTextColor,
                fontFamily = style.fontFamily,
                fontSize = 11.sp,
                fontWeight = if (window.isFocused) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .testTag("split_pane_title_$paneSide"),
            )

            SplitPaneHeaderActionChip(
                label = "SWAP",
                color = style.primaryInk,
                borderColor = style.borderColor,
                style = style,
                testTag = "split_swap_button_$paneSide",
                onClick = onSwapPanes,
            )
            SplitPaneHeaderActionChip(
                label = "FULL",
                color = style.accent,
                borderColor = style.accent.copy(alpha = 0.65f),
                style = style,
                testTag = "split_fullscreen_button_$paneSide",
                onClick = onPromoteToFullscreen,
            )
            SplitPaneHeaderActionChip(
                label = "CLOSE",
                color = PhoneColors.SignalLost,
                borderColor = PhoneColors.SignalLost.copy(alpha = 0.65f),
                style = style,
                testTag = "split_close_button_$paneSide",
                onClick = onClosePane,
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
                .testTag("split_window_${paneSide}_${window.appId}"),
        ) {
            renderViewportContent(window.appId, onClosePane)
        }
    }
}

@Composable
private fun SplitPaneHeaderActionChip(
    label: String,
    color: Color,
    borderColor: Color,
    style: CompactOsUmbrellaStyle,
    testTag: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 8.dp)
    Box(
        modifier = Modifier
            .height(26.dp)
            .clip(shape)
            .background(style.surfaceBg.copy(alpha = 0.72f))
            .border(1.dp, borderColor, shape)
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

@Composable
private fun SplitEmptyPaneLauncherPicker(
    paneSide: String,
    excludedAppId: String?,
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    onSelectApp: (String) -> Unit,
) {
    val shape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 16.dp)
    val candidates = remember(osWorldState.homeGridIcons, excludedAppId) {
        listOf(
            FakeOsGridDefaults.ID_APP_01,
            FakeOsGridDefaults.ID_APP_02,
            FakeOsGridDefaults.ID_APP_03,
            FakeOsGridDefaults.ID_SIM_NETWORK,
        )
            .filterNot { it == excludedAppId }
            .mapNotNull { osWorldState.homeGridIcons[it] }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .background(style.cardBg.copy(alpha = 0.65f))
            .border(1.dp, style.borderColor, shape)
            .padding(16.dp)
            .testTag("split_empty_picker_$paneSide"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "SELECT ${paneSide.uppercase(Locale.US)} PANE APP",
            color = style.secondaryInk,
            fontFamily = style.fontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (candidate in candidates) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(if (style.isRetroWin95) 0.dp else 12.dp))
                        .clickable { onSelectApp(candidate.id) }
                        .padding(8.dp)
                        .testTag("split_picker_${paneSide}_${candidate.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    UnlockedAppMiniBadge(icon = candidate, sizeDp = 42.dp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = displayTitleForAppId(candidate.id),
                        color = style.primaryInk,
                        fontFamily = style.fontFamily,
                        fontSize = 9.sp,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * `DevicePosture.MediumTabletopHinge` (`75f..150f` Hinge Angle) layout partitioning the screen
 * across horizontal `hingeBoundsPx` (or `50%` vertical split fallback when `hingeBoundsPx` is empty)
 * into:
 * - (a) Top Display Stage hosting the active cartridge/OS viewport with `0` interactive hit targets
 *   intersecting `hingeBoundsPx`;
 * - (b) Bottom Control Deck hosting Quick Settings tiles, live `OsNotification` list, pane/window
 *   switcher, and `HorizontalFloatingToolbar` app launcher.
 */
@Composable
internal fun MediumTabletopHingeScreen(
    uiState: PhoneShellUiState,
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    effectiveSimSignal: Boolean,
    effectiveMuted: Boolean,
    isDebugBuild: Boolean,
    onUnlock: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenSimSettings: () -> Unit,
    onOpenDebugSandbox: () -> Unit,
    onIconTapped: (HomeGridIcon) -> Unit,
    onBoltedDragRejected: (String) -> Unit,
    onDropHomeGridItem: (String, GridCoordinate) -> Unit,
    onDissolveFolder: (String) -> Unit,
    onFocusWindow: (String) -> Unit,
    onCloseWindow: (String) -> Unit,
    onNavigateHome: () -> Unit,
    onLaunchAppFromDeck: (String) -> Unit,
    onSelectSkinMode: (OsSkinMode) -> Unit,
    onSelectPolarity: (OsThemePolarity) -> Unit,
    onNotificationTapped: (String) -> Unit,
    onNotificationDismissed: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
    renderViewportContent: @Composable (appId: String, onClose: () -> Unit) -> Unit,
) {
    val density = LocalDensity.current
    val minCreaseClearancePx = with(density) { 8.dp.toPx() }
    val fallbackDividerHeightPx = with(density) { 12.dp.toPx() }
    var containerTopInRootPx by remember { mutableFloatStateOf(0f) }

    val activeStageWindow = remember(osWorldState.openWindows) {
        osWorldState.openWindows.lastOrNull { it.isFocused }
    }
    val isPureBlackTopStage = activeStageWindow?.appId == FakeOsGridDefaults.ID_APP_01 ||
        activeStageWindow?.appId == FakeOsGridDefaults.ID_APP_02 ||
        activeStageWindow?.appId == FakeOsGridDefaults.ID_APP_03

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                containerTopInRootPx = coords.positionInRoot().y
            }
            .testTag("medium_tabletop_screen"),
    ) {
        val totalHeightPx = with(density) { maxHeight.toPx() }
        val partition = computeTabletopVerticalPartitionPx(
            totalHeightPx = totalHeightPx,
            containerTopInRootPx = containerTopInRootPx,
            hingeBoundsPx = osWorldState.hingeBoundsPx,
            minCreaseClearancePx = minCreaseClearancePx,
            fallbackDividerHeightPx = fallbackDividerHeightPx,
        )

        val topStageHeightDp = with(density) { partition.topStageHeightPx.toDp() }
        val creaseBandHeightDp = with(density) { partition.creaseBandHeightPx.toDp() }
        val bottomDeckHeightDp = with(density) { partition.bottomDeckHeightPx.toDp() }

        Column(modifier = Modifier.fillMaxSize()) {
            // (a) Top Display Stage (`0` interactive hit targets intersecting `hingeBoundsPx`)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topStageHeightDp)
                    .clipToBounds()
                    .testTag("tabletop_top_display_stage"),
            ) {
                CompactPhoneStatusBar(
                    clockText = uiState.clockText,
                    badgeCount = uiState.badgeCount,
                    showSilentBadge = uiState.showSilentBadge,
                    unreadNotificationCount = osWorldState.notifications.size,
                    hasActiveSimSignal = effectiveSimSignal,
                    isMuted = effectiveMuted,
                    isPureBlackCanvas = isPureBlackTopStage,
                    isDebugBuild = isDebugBuild,
                    style = style,
                    onToggleShade = {},
                    onExpandShade = {},
                    onSimIndicatorClick = onOpenSimSettings,
                    onToggleMute = onToggleMute,
                    onDebugClockLongPress = {
                        if (isDebugBuild) {
                            onOpenDebugSandbox()
                        }
                    },
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                        .testTag("tabletop_active_viewport"),
                ) {
                    if (activeStageWindow != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("tabletop_stage_window_${activeStageWindow.appId}"),
                        ) {
                            renderViewportContent(activeStageWindow.appId) {
                                onCloseWindow(activeStageWindow.appId)
                            }
                        }
                    } else if (uiState.route == PhoneRoute.LockScreen) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(onClick = onUnlock)
                                .testTag("lock_screen"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = uiState.clockText,
                                    color = PhoneColors.PrimaryInk,
                                    fontFamily = AppFontFamilies.Mono,
                                    fontSize = 38.sp,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "TAP TO UNLOCK",
                                    color = PhoneColors.SecondaryInk,
                                    fontFamily = AppFontFamilies.Mono,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    } else {
                        MediumUnfoldedHomeGridScreen(
                            uiState = uiState,
                            osWorldState = osWorldState,
                            style = style,
                            onIconTapped = onIconTapped,
                            onExpandShade = {},
                            onOpenAppDrawer = {},
                            onBoltedDragRejected = onBoltedDragRejected,
                            onDropHomeGridItem = onDropHomeGridItem,
                            onDissolveFolder = onDissolveFolder,
                        )
                    }
                }
            }

            // Non-interactive Horizontal Crease Exclusion Band (`0` clickable/touch targets)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(creaseBandHeightDp)
                    .background(style.surfaceBg.copy(alpha = 0.94f))
                    .testTag("tabletop_crease_band"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .height(1.dp)
                        .background(style.borderColor.copy(alpha = 0.75f)),
                )
                if (isDebugBuild && creaseBandHeightDp >= 12.dp) {
                    Text(
                        text = String.format(Locale.US, "HINGE %.1f°", osWorldState.hingeAngleDegrees),
                        color = style.dimInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 9.sp,
                        modifier = Modifier
                            .background(style.surfaceBg.copy(alpha = 0.90f))
                            .padding(horizontal = 6.dp)
                            .testTag("debug_hinge_angle_readout"),
                    )
                }
            }

            // (b) Bottom Control Deck: Window Switcher + Quick Settings + Live Notifications + HorizontalFloatingToolbar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bottomDeckHeightDp)
                    .background(style.surfaceBg)
                    .clipToBounds()
                    .testTag("tabletop_bottom_control_deck")
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // 1. Pane / Window Switcher
                    TabletopWindowSwitcherSection(
                        openWindows = osWorldState.openWindows,
                        style = style,
                        onHomeClick = onNavigateHome,
                        onFocusWindow = onFocusWindow,
                        onCloseWindow = onCloseWindow,
                    )

                    // 2. Quick Settings Tiles
                    TabletopQuickSettingsSection(
                        osWorldState = osWorldState,
                        style = style,
                        onSelectSkinMode = onSelectSkinMode,
                        onSelectPolarity = onSelectPolarity,
                        onToggleMute = onToggleMute,
                        onOpenSimSettings = onOpenSimSettings,
                    )

                    // 3. Live OsNotification List
                    TabletopNotificationsSection(
                        notifications = osWorldState.notifications,
                        style = style,
                        onNotificationTapped = onNotificationTapped,
                        onNotificationDismissed = onNotificationDismissed,
                        onClearAllNotifications = onClearAllNotifications,
                    )
                }

                // 4. HorizontalFloatingToolbar App Launcher (`56dp`–`64dp` height)
                TabletopFloatingAppLauncher(
                    osWorldState = osWorldState,
                    style = style,
                    onHomeClick = onNavigateHome,
                    onLaunchApp = onLaunchAppFromDeck,
                )
            }
        }
    }
}

@Composable
private fun TabletopWindowSwitcherSection(
    openWindows: List<OsOpenWindow>,
    style: CompactOsUmbrellaStyle,
    onHomeClick: () -> Unit,
    onFocusWindow: (String) -> Unit,
    onCloseWindow: (String) -> Unit,
) {
    val cardShape = RoundedCornerShape(style.pillRadius.coerceAtMost(12.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(style.cardBg.copy(alpha = 0.85f))
            .border(1.dp, style.borderColor, cardShape)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("tabletop_window_switcher"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "ACTIVE STAGE & PANE SWITCHER (${openWindows.size})",
                color = style.secondaryInk,
                fontFamily = style.fontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
            TextButton(
                onClick = onHomeClick,
                modifier = Modifier.testTag("tabletop_switch_home"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "HOME STAGE",
                    color = style.accent,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                )
            }
        }

        if (openWindows.isEmpty()) {
            Text(
                text = "HOME GRID ACTIVE — 0 OPEN WINDOWS",
                color = style.dimInk,
                fontFamily = style.fontFamily,
                fontSize = 10.sp,
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (win in openWindows) {
                    val slotBadge = when (win.slotMode) {
                        WindowSlotMode.SplitLeft -> " [L]"
                        WindowSlotMode.SplitRight -> " [R]"
                        else -> ""
                    }
                    val chipShape = RoundedCornerShape(style.pillRadius.coerceAtMost(10.dp))
                    Row(
                        modifier = Modifier
                            .clip(chipShape)
                            .background(if (win.isFocused) style.accent.copy(alpha = 0.22f) else style.surfaceBg)
                            .border(
                                width = if (win.isFocused) 1.5.dp else 1.dp,
                                color = if (win.isFocused) style.accent else style.borderColor,
                                shape = chipShape,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .testTag("tabletop_switch_window_${win.appId}")
                                .clickable { onFocusWindow(win.appId) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${displayTitleForAppId(win.appId)}$slotBadge",
                                color = if (win.isFocused) style.primaryInk else style.secondaryInk,
                                fontFamily = style.fontFamily,
                                fontSize = 10.sp,
                                fontWeight = if (win.isFocused) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .testTag("tabletop_close_window_${win.appId}")
                                .clickable { onCloseWindow(win.appId) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "X",
                                color = PhoneColors.SignalLost,
                                fontFamily = style.fontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabletopQuickSettingsSection(
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    onSelectSkinMode: (OsSkinMode) -> Unit,
    onSelectPolarity: (OsThemePolarity) -> Unit,
    onToggleMute: () -> Unit,
    onOpenSimSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tabletop_quick_settings"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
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
                    .testTag("tabletop_qs_skin_expressive"),
                onClick = { onSelectSkinMode(OsSkinMode.WhiteLightExpressive) },
            )
            QuickSettingChip(
                label = "WIN95",
                selected = osWorldState.skinMode == OsSkinMode.RetroWin95,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tabletop_qs_skin_win95"),
                onClick = { onSelectSkinMode(OsSkinMode.RetroWin95) },
            )
            QuickSettingChip(
                label = if (osWorldState.isMuted) "AUDIO: MUTED" else "AUDIO: ACTIVE",
                selected = osWorldState.isMuted,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tabletop_qs_mute_toggle"),
                onClick = onToggleMute,
            )
            QuickSettingChip(
                label = "OS SETTINGS",
                selected = false,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tabletop_qs_open_settings"),
                onClick = onOpenSimSettings,
            )
        }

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
                    .testTag("tabletop_qs_polarity_system"),
                onClick = { onSelectPolarity(OsThemePolarity.SystemDynamic) },
            )
            QuickSettingChip(
                label = "LIGHT",
                selected = osWorldState.themePolarity is OsThemePolarity.ForceLight,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tabletop_qs_polarity_light"),
                onClick = { onSelectPolarity(OsThemePolarity.ForceLight) },
            )
            QuickSettingChip(
                label = "DARK",
                selected = osWorldState.themePolarity is OsThemePolarity.ForceDark,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tabletop_qs_polarity_dark"),
                onClick = { onSelectPolarity(OsThemePolarity.ForceDark) },
            )
            QuickSettingChip(
                label = "CUSTOM",
                selected = osWorldState.themePolarity is OsThemePolarity.CustomOverride,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tabletop_qs_polarity_custom"),
                onClick = {
                    onSelectPolarity(OsThemePolarity.CustomOverride(seedArgb = 0xFF5CE1E6.toInt()))
                },
            )
        }
    }
}

@Composable
private fun TabletopNotificationsSection(
    notifications: List<OsNotification>,
    style: CompactOsUmbrellaStyle,
    onNotificationTapped: (String) -> Unit,
    onNotificationDismissed: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
) {
    val cardShape = RoundedCornerShape(style.pillRadius.coerceAtMost(12.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tabletop_notification_list"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "NOTIFICATIONS (${notifications.size})",
                color = style.secondaryInk,
                fontFamily = style.fontFamily,
                fontSize = 10.sp,
            )
            if (notifications.isNotEmpty()) {
                TextButton(
                    onClick = onClearAllNotifications,
                    modifier = Modifier.testTag("tabletop_clear_notifications"),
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

        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(style.cardBg.copy(alpha = 0.75f))
                    .border(1.dp, style.borderColor, cardShape)
                    .padding(vertical = 8.dp, horizontal = 12.dp)
                    .testTag("tabletop_empty_notifications"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "0 UNREAD NOTIFICATIONS",
                    color = style.dimInk,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                )
            }
        } else {
            for (notification in notifications) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(style.cardBg)
                        .border(1.dp, style.borderColor, cardShape)
                        .clickable { onNotificationTapped(notification.id) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("tabletop_notification_${notification.id}"),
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
                                fontSize = 9.sp,
                            )
                        }
                    }
                    TextButton(
                        onClick = { onNotificationDismissed(notification.id) },
                        modifier = Modifier.testTag("tabletop_dismiss_${notification.id}"),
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
        }
    }
}

@Composable
private fun TabletopFloatingAppLauncher(
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    onHomeClick: () -> Unit,
    onLaunchApp: (String) -> Unit,
) {
    val unlockedIcons = remember(osWorldState.homeGridIcons) {
        listOf(
            FakeOsGridDefaults.ID_APP_01,
            FakeOsGridDefaults.ID_APP_02,
            FakeOsGridDefaults.ID_APP_03,
            FakeOsGridDefaults.ID_SIM_NETWORK,
        ).mapNotNull { osWorldState.homeGridIcons[it] }
    }
    val openAppIds = remember(osWorldState.openWindows) {
        osWorldState.openWindows.map { it.appId }.toSet()
    }
    val focusedAppIds = remember(osWorldState.openWindows) {
        osWorldState.openWindows.filter { it.isFocused }.map { it.appId }.toSet()
    }
    val hazeState = LocalFakeOsHazeState.current
    val tuning = LocalExpressiveTuning.current
    val dockShape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 26.dp)
    val toolbarColors = FloatingToolbarDefaults.standardFloatingToolbarColors(
        toolbarContainerColor = if (style.isRetroWin95) {
            Win95Palette.ChromeSilver
        } else {
            style.cardBg.copy(alpha = if (hazeState != null) 0.56f else 0.95f)
        },
        toolbarContentColor = style.primaryInk,
    )
    val toolbarChromeMod = if (style.isRetroWin95) {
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
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        HorizontalFloatingToolbar(
            expanded = true,
            modifier = Modifier
                .height(58.dp)
                .then(toolbarChromeMod)
                .testTag("tabletop_floating_toolbar"),
            colors = toolbarColors,
            shape = dockShape,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            leadingContent = {
                DockActionPillButton(
                    label = if (style.isRetroWin95) "START" else "HOME",
                    active = focusedAppIds.isEmpty(),
                    style = style,
                    showWin95Flag = style.isRetroWin95,
                    testTag = "tabletop_toolbar_home",
                    onClick = onHomeClick,
                )
                Spacer(modifier = Modifier.width(8.dp))
            },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (icon in unlockedIcons) {
                    DockUnlockedAppSlotButton(
                        icon = icon,
                        isOpen = icon.id in openAppIds,
                        isFocused = icon.id in focusedAppIds,
                        style = style,
                        testTag = "tabletop_launch_${icon.id}",
                        onClick = { onLaunchApp(icon.id) },
                    )
                }
            }
        }
    }
}

internal fun displayTitleForAppId(appId: String): String = when (FakeOsGridDefaults.normalizeIconId(appId)) {
    FakeOsGridDefaults.ID_APP_01 -> "SLOT 01"
    FakeOsGridDefaults.ID_APP_02 -> "SYS.MIRROR"
    FakeOsGridDefaults.ID_APP_03 -> "STACK"
    FakeOsGridDefaults.ID_SIM_NETWORK -> "SIM & Network"
    else -> appId
}
