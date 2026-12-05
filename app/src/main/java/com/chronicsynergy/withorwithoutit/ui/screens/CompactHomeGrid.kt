/**
 * Draggable `4`-column `CompactPhone` Home Grid, `HomeFolder` grouping (`>= 2` unlocked icons),
 * and non-movable bolted `Slots 18, 21, 22` status feedback (`ENG-OS-M2`, `INV-02`, `INV-03`, `INV-07`).
 *
 * Attribution:
 * - Jetpack Compose Foundation (`detectDragGesturesAfterLongPress`, `detectVerticalDragGestures`),
 *   Animation (`SharedTransitionScope`), UI Graphics, and Material 3:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - AndroidX Activity Compose (`BackHandler`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/androidx/releases/activity`).
 */
@file:OptIn(androidx.compose.animation.ExperimentalSharedTransitionApi::class)

package com.chronicsynergy.withorwithoutit.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsWorldState
import com.chronicsynergy.withorwithoutit.os.GridCoordinate
import com.chronicsynergy.withorwithoutit.os.HomeFolder
import com.chronicsynergy.withorwithoutit.os.HomeGridIcon
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.StackBinderIcons
import com.chronicsynergy.withorwithoutit.ui.PhoneShellUiState
import com.chronicsynergy.withorwithoutit.ui.RejectedSlotPulse
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressiveMotionTokens
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressivePalette
import com.chronicsynergy.withorwithoutit.ui.expressive.FrostedGlassSurface
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalExpressiveTuning
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalFakeOsHazeState
import com.chronicsynergy.withorwithoutit.ui.expressive.Slot22GhostCorruptionBackdrop
import com.chronicsynergy.withorwithoutit.ui.expressive.Win95FlagGlyph
import com.chronicsynergy.withorwithoutit.ui.expressive.Win95Palette
import com.chronicsynergy.withorwithoutit.ui.expressive.expressiveHazeGlass
import com.chronicsynergy.withorwithoutit.ui.expressive.expressiveSharedBounds
import com.chronicsynergy.withorwithoutit.ui.expressive.luminousGradientBorder
import com.chronicsynergy.withorwithoutit.ui.expressive.rememberUncappedVsyncClock
import com.chronicsynergy.withorwithoutit.ui.expressive.win95BevelBorder
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.PhoneColors
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay

@Composable
fun CompactDraggableHomeGridScreen(
    uiState: PhoneShellUiState,
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onIconTapped: (HomeGridIcon) -> Unit,
    onOpenSimSettings: () -> Unit,
    onLock: () -> Unit,
    onExpandShade: () -> Unit,
    onPrepareShadeGesture: () -> Unit = {},
    onOpenAppDrawer: () -> Unit,
    onPrepareDrawerGesture: () -> Unit = {},
    onBoltedDragRejected: (String) -> Unit,
    onDropHomeGridItem: (String, GridCoordinate) -> Unit,
    onDissolveFolder: (String) -> Unit,
) {
    val columns = FakeOsGridDefaults.DEFAULT_COLUMNS
    val rows = FakeOsGridDefaults.DEFAULT_ROWS

    val folderedIds = remember(osWorldState.folders) {
        osWorldState.folders.flatMap { it.memberIconIds }.toSet()
    }
    val foldersByCoord = remember(osWorldState.folders) {
        osWorldState.folders.associateBy { it.coordinate }
    }
    val iconsByCoord = remember(osWorldState.homeGridIcons, folderedIds) {
        osWorldState.homeGridIcons.values
            .filter { it.id !in folderedIds }
            .associateBy { it.coordinate }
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
                        onDragStart = {
                            swipeVerticalAccum = 0f
                        },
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
            .padding(horizontal = 14.dp, vertical = 8.dp)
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
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (colIndex in 0 until columns) {
                            val coord = GridCoordinate(column = colIndex, row = rowIndex, page = 0)
                            val slotPosition = coord.toSlotNumber(columns = columns, rowsPerPage = rows)
                            val folderAtCell = foldersByCoord[coord]
                            val iconAtCell = iconsByCoord[coord]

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
                                                    val targetCoord = resolveGridCoordinateFromRoot(
                                                        rootOffset = finalRootPos,
                                                        gridBounds = gridBoundsInRoot,
                                                        columns = columns,
                                                        rows = rows,
                                                    )
                                                    onDropHomeGridItem(draggedId, targetCoord)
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

            Spacer(modifier = Modifier.height(6.dp))

            // Diegetic Fake Phone OS Quick Dock (`Haze 2.1.0` glass in Expressive / classic `Start` taskbar in RetroWin95)
            FrostedGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(if (style.isRetroWin95) "win95_compact_taskbar" else "compact_quick_dock"),
                shape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 20.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (style.isRetroWin95) {
                        Row(
                            modifier = Modifier
                                .background(Win95Palette.ChromeSilver)
                                .win95BevelBorder(sunken = false)
                                .clickable(onClick = onOpenAppDrawer)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("home_open_drawer_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Win95FlagGlyph(sizeDp = 12.dp)
                            Text(
                                text = "START",
                                color = Win95Palette.TextBlack,
                                fontFamily = AppFontFamilies.Pixel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(Win95Palette.ChromeSilver)
                                .win95BevelBorder(sunken = false)
                                .clickable(onClick = onOpenSimSettings)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("dock_sim_settings_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "SIM & NETWORK",
                                color = Win95Palette.TextBlack,
                                fontFamily = AppFontFamilies.Pixel,
                                fontSize = 10.sp,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(Win95Palette.ChromeSilver)
                                .win95BevelBorder(sunken = false)
                                .clickable(onClick = onLock)
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                                .testTag("dock_lock_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "LOCK",
                                color = Win95Palette.TextBlack,
                                fontFamily = AppFontFamilies.Pixel,
                                fontSize = 10.sp,
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = onOpenSimSettings,
                            modifier = Modifier
                                .expressiveSharedBounds(
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    key = "sim_settings_bounds",
                                    clipShape = RoundedCornerShape(style.pillRadius),
                                )
                                .testTag("dock_sim_settings_button"),
                            shape = RoundedCornerShape(style.pillRadius.coerceAtMost(12.dp)),
                            border = BorderStroke(1.dp, ExpressivePalette.GlassRimLight.copy(alpha = 0.65f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "SIM & NETWORK",
                                color = style.primaryInk,
                                fontFamily = style.fontFamily,
                                fontSize = 10.sp,
                            )
                        }

                        TextButton(
                            onClick = onOpenAppDrawer,
                            modifier = Modifier.testTag("home_open_drawer_button"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "APPS",
                                color = style.accent,
                                fontFamily = style.fontFamily,
                                fontSize = 10.sp,
                            )
                        }

                        TextButton(
                            onClick = onLock,
                            modifier = Modifier.testTag("dock_lock_button"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "LOCK",
                                color = style.secondaryInk,
                                fontFamily = style.fontFamily,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
            }
        }

        // Draw-phase floating preview while dragging a movable unlocked icon (`0` layout churn)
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

        // Expanded HomeFolder overlay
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

internal fun resolveGridCoordinateFromRoot(
    rootOffset: Offset,
    gridBounds: Rect,
    columns: Int = FakeOsGridDefaults.DEFAULT_COLUMNS,
    rows: Int = FakeOsGridDefaults.DEFAULT_ROWS,
): GridCoordinate {
    val relX = (rootOffset.x - gridBounds.left) / gridBounds.width.coerceAtLeast(1f)
    val relY = (rootOffset.y - gridBounds.top) / gridBounds.height.coerceAtLeast(1f)
    val col = (relX * columns).toInt().coerceIn(0, columns - 1)
    val row = (relY * rows).toInt().coerceIn(0, rows - 1)
    return GridCoordinate(column = col, row = row, page = 0)
}

internal fun slotTagForIcon(icon: HomeGridIcon): String = when (icon.id) {
    FakeOsGridDefaults.ID_APP_01 -> "app_slot_01"
    FakeOsGridDefaults.ID_APP_02 -> "app_slot_02"
    FakeOsGridDefaults.ID_APP_03 -> "app_slot_03"
    FakeOsGridDefaults.ID_SIM_NETWORK -> "app_slot_04"
    FakeOsGridDefaults.ID_SLOT_18 -> "app_slot_18"
    FakeOsGridDefaults.ID_SLOT_21 -> "app_slot_21"
    FakeOsGridDefaults.ID_SLOT_22 -> "app_slot_22"
    else -> "app_slot_${icon.defaultSlotNumber}"
}

@Composable
internal fun DraggableHomeAppSlotTile(
    icon: HomeGridIcon,
    style: CompactOsUmbrellaStyle,
    isDragging: Boolean,
    rejectedPulse: RejectedSlotPulse?,
    ghostFlickerCount: Int,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    onTap: () -> Unit,
    onBoltedDragRejected: () -> Unit,
    onMovableDragStart: (Offset) -> Unit,
    onMovableDragBy: (Offset) -> Unit,
    onMovableDragEnd: () -> Unit,
    onMovableDragCancel: () -> Unit,
) {
    var tileOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    val shakeOffset = remember { Animatable(0f) }
    val pulseSequence = if (rejectedPulse?.slotNumber == icon.defaultSlotNumber) rejectedPulse.sequence else 0
    var localRejectCount by remember { mutableStateOf(0) }

    LaunchedEffect(pulseSequence, localRejectCount) {
        if (pulseSequence > 0 || localRejectCount > 0) {
            shakeOffset.snapTo(-6f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = ExpressiveMotionTokens.spatialFastSpring(),
            )
        }
    }

    val isGhostSlot = icon.id == FakeOsGridDefaults.ID_SLOT_22
    var ghostLit by remember { mutableStateOf(false) }
    LaunchedEffect(ghostFlickerCount, localRejectCount) {
        if (isGhostSlot && (ghostFlickerCount > 0 || localRejectCount > 0)) {
            ghostLit = true
            delay(130L)
            ghostLit = false
        }
    }

    val sharedBoundsKey = when (icon.id) {
        FakeOsGridDefaults.ID_APP_01 -> "slot_01_bounds"
        FakeOsGridDefaults.ID_APP_02 -> "slot_02_bounds"
        FakeOsGridDefaults.ID_APP_03 -> "slot_03_bounds"
        else -> null
    }
    val vsyncState = rememberUncappedVsyncClock(
        active = icon.id == FakeOsGridDefaults.ID_APP_02 && !style.isRetroWin95,
    )
    val tileShape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 14.dp)

    Column(
        modifier = Modifier
            .onGloballyPositioned { coords ->
                tileOriginInRoot = coords.positionInRoot()
            }
            .offset { IntOffset(shakeOffset.value.dp.roundToPx(), 0) }
            .alpha(if (isDragging) 0.35f else 1f)
            .clip(RoundedCornerShape(if (style.isRetroWin95) 0.dp else 12.dp))
            .pointerInput(icon.id, icon.isMovable, icon.isLocked) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { startLocal ->
                        if (!icon.isMovable || icon.isLocked) {
                            localRejectCount += 1
                            onBoltedDragRejected()
                        } else {
                            onMovableDragStart(tileOriginInRoot + startLocal)
                        }
                    },
                    onDragEnd = {
                        if (icon.isMovable && !icon.isLocked) {
                            onMovableDragEnd()
                        }
                    },
                    onDragCancel = {
                        if (icon.isMovable && !icon.isLocked) {
                            onMovableDragCancel()
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (icon.isMovable && !icon.isLocked) {
                            onMovableDragBy(dragAmount)
                        }
                    },
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTap,
            )
            .padding(horizontal = 2.dp, vertical = 2.dp)
            .testTag(slotTagForIcon(icon)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val baseTileModifier = if (
            sharedBoundsKey != null &&
            sharedTransitionScope != null &&
            animatedVisibilityScope != null
        ) {
            Modifier
                .size(48.dp)
                .expressiveSharedBounds(
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    key = sharedBoundsKey,
                    clipShape = tileShape,
                )
        } else {
            Modifier.size(48.dp)
        }

        when {
            icon.id == FakeOsGridDefaults.ID_APP_01 -> {
                // Slot 01: #000000 unlabeled dark bubble (`INV-02`, `label = ""`)
                Box(
                    modifier = baseTileModifier
                        .clip(tileShape)
                        .background(Color.Black)
                        .border(1.dp, PhoneColors.HairlineBorder, tileShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Slot01DarkBubbleGlyph()
                }
            }

            icon.id == FakeOsGridDefaults.ID_APP_02 -> {
                Box(
                    modifier = baseTileModifier
                        .luminousGradientBorder(
                            shape = tileShape,
                            angleDegreesProvider = { (vsyncState.value.elapsedSeconds * 64f) % 360f },
                            borderWidth = 1.2.dp,
                            glowWidth = 4.dp,
                            enabled = !style.isRetroWin95,
                        )
                        .clip(tileShape)
                        .background(Color.Black)
                        .then(
                            if (style.isRetroWin95) Modifier.win95BevelBorder(sunken = false) else Modifier
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = ">_",
                        color = PhoneColors.SignalActive,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            icon.id == FakeOsGridDefaults.ID_APP_03 -> {
                // Slot 03 (`STACK`): 0%-saturation #0A0A0C + <= 24dp StackBinderIcons + 6dp-8dp badge dot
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
                    if (icon.hasUnopenedPackBadge) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .testTag("slot_03_unopened_pack_badge"),
                        )
                    }
                }
            }

            icon.id == FakeOsGridDefaults.ID_SIM_NETWORK -> {
                Box(
                    modifier = baseTileModifier
                        .clip(tileShape)
                        .background(style.cardBg)
                        .border(1.dp, style.accent.copy(alpha = 0.55f), tileShape),
                    contentAlignment = Alignment.Center,
                ) {
                    SimCardSlotGlyph(glyphSize = 22.dp)
                }
            }

            icon.id == FakeOsGridDefaults.ID_SLOT_22 -> {
                CompactGhostCorruptedOutline(isFlickering = ghostLit)
            }

            icon.isLocked -> {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .alpha(0.46f)
                        .clip(tileShape)
                        .background(style.cardBg)
                        .border(1.dp, style.borderColor, tileShape),
                    contentAlignment = Alignment.Center,
                ) {
                    CompactLockedGlyph(strokeColor = style.secondaryInk)
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        if (icon.label.isNotEmpty()) {
            Text(
                text = icon.label,
                color = if (icon.isLocked) style.dimInk else style.secondaryInk,
                fontFamily = style.fontFamily,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            if (icon.id == FakeOsGridDefaults.ID_APP_03 && !icon.counterText.isNullOrEmpty()) {
                Text(
                    text = icon.counterText,
                    color = Color(0xFFB8B8BE),
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 8.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("slot_03_counter_text"),
                )
            }
        } else {
            Spacer(modifier = Modifier.height(11.dp))
        }
    }
}

@Composable
internal fun HomeFolderCellTile(
    folder: HomeFolder,
    allIcons: Map<String, HomeGridIcon>,
    style: CompactOsUmbrellaStyle,
    onTap: () -> Unit,
) {
    val shape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 14.dp)
    val previewMembers = folder.memberIconIds.take(4).mapNotNull { allIcons[it] }

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(if (style.isRetroWin95) 0.dp else 12.dp))
            .clickable(onClick = onTap)
            .padding(2.dp)
            .testTag("home_folder_${folder.folderId}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(shape)
                .background(style.cardBg.copy(alpha = 0.90f))
                .border(1.dp, style.accent.copy(alpha = 0.65f), shape)
                .padding(5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                for (r in 0 until 2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (c in 0 until 2) {
                            val idx = r * 2 + c
                            val member = previewMembers.getOrNull(idx)
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        when (member?.id) {
                                            FakeOsGridDefaults.ID_APP_01 -> Color.Black
                                            FakeOsGridDefaults.ID_APP_02 -> Color.Black
                                            FakeOsGridDefaults.ID_APP_03 -> Color(0xFF0A0A0C)
                                            null -> Color.Transparent
                                            else -> style.surfaceBg
                                        }
                                    )
                                    .border(
                                        width = if (member != null) 0.8.dp else 0.dp,
                                        color = if (member != null) style.borderColor else Color.Transparent,
                                        shape = RoundedCornerShape(4.dp),
                                    ),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = "${folder.title} (${folder.memberIconIds.size})",
            color = style.primaryInk,
            fontFamily = style.fontFamily,
            fontSize = 9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun ExpandedHomeFolderModal(
    folder: HomeFolder,
    allIcons: Map<String, HomeGridIcon>,
    style: CompactOsUmbrellaStyle,
    onDismiss: () -> Unit,
    onLaunchMember: (HomeGridIcon) -> Unit,
    onUngroup: () -> Unit,
) {
    BackHandler(onBack = onDismiss)
    val hazeState = LocalFakeOsHazeState.current
    val tuning = LocalExpressiveTuning.current
    val modalShape = RoundedCornerShape(style.containerRadius)
    val members = folder.memberIconIds.mapNotNull { allIcons[it] }
    val folderSurfaceModifier = if (style.isRetroWin95) {
        Modifier
            .background(Win95Palette.ChromeSilver)
            .win95BevelBorder(sunken = false)
    } else {
        Modifier
            .expressiveHazeGlass(
                hazeState = hazeState,
                shape = modalShape,
                skinMode = OsSkinMode.WhiteLightExpressive,
                blurRadius = tuning.backdropBlurRadiusDp.dp,
                tintColor = style.surfaceBg,
                surfaceAlpha = 0.84f,
            )
            .clip(modalShape)
            .background(style.surfaceBg.copy(alpha = if (hazeState != null) 0.45f else 0.94f))
            .border(1.dp, style.borderColor, modalShape)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(20.dp)
            .testTag("expanded_home_folder_${folder.folderId}"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(folderSurfaceModifier)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = folder.title,
                    color = style.primaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(
                        onClick = onUngroup,
                        modifier = Modifier.testTag("folder_ungroup_${folder.folderId}"),
                    ) {
                        Text(
                            text = "UNGROUP",
                            color = PhoneColors.SignalLost,
                            fontFamily = style.fontFamily,
                            fontSize = 10.sp,
                        )
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("folder_close_${folder.folderId}"),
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
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (member in members) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(style.pillRadius))
                            .clickable { onLaunchMember(member) }
                            .padding(8.dp)
                            .testTag("folder_member_${member.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        UnlockedAppMiniBadge(icon = member, sizeDp = 42.dp)
                        Spacer(modifier = Modifier.height(4.dp))
                        if (member.label.isNotEmpty()) {
                            Text(
                                text = member.label,
                                color = style.primaryInk,
                                fontFamily = style.fontFamily,
                                fontSize = 9.sp,
                            )
                        } else {
                            Spacer(modifier = Modifier.height(11.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactLockedGlyph(strokeColor: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        if (size.minDimension <= 0f) return@Canvas
        val bodyWidth = size.width * 0.68f
        val bodyHeight = size.height * 0.50f
        val bodyLeft = (size.width - bodyWidth) / 2f
        val bodyTop = size.height * 0.42f

        drawArc(
            color = strokeColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(size.width * 0.28f, size.height * 0.12f),
            size = Size(size.width * 0.44f, size.height * 0.52f),
            style = Stroke(width = 1.8f),
        )
        drawRoundRect(
            color = strokeColor,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 1.8f),
        )
    }
}

@Composable
private fun CompactGhostCorruptedOutline(isFlickering: Boolean) {
    val strokeColor = if (isFlickering) PhoneColors.GhostFlickerStroke else PhoneColors.GhostStroke
    val jitter = if (isFlickering) 2.5f else 0.8f
    val slotShape = RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .size(48.dp)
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
                .alpha(if (isFlickering) 0.78f else 0.40f)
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
            // 2D parity quadrant nodes (0 1D horizontal stripes)
            val nodeSize = size.minDimension * 0.16f
            drawRoundRect(
                color = strokeColor,
                topLeft = Offset(size.width * 0.24f - jitter, size.height * 0.24f),
                size = Size(nodeSize, nodeSize),
                cornerRadius = CornerRadius(2f, 2f),
                style = Stroke(width = 1.1f),
            )
            drawRoundRect(
                color = strokeColor,
                topLeft = Offset(size.width * 0.58f + jitter, size.height * 0.58f),
                size = Size(nodeSize, nodeSize),
                cornerRadius = CornerRadius(2f, 2f),
                style = Stroke(width = 1.1f),
            )
        }
    }
}
