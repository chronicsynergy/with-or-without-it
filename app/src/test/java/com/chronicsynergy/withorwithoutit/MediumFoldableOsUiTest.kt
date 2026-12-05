/**
 * Robolectric Compose UI & posture continuity tests for `ENG-OS-M3` `MediumFoldFlat` and
 * `MediumTabletopHinge` Fake OS Shell (`>= 8` foldable UI tests):
 * - `MediumFoldFlat` (`width >= 600dp`) adaptive `6`-column unfolded Home Grid + persistent
 *   `56dp`–`64dp` `HorizontalFloatingToolbar` taskbar dock (`Slots 01–04`, Shade, `SplitLeft`/`SplitRight`);
 * - Simultaneous `WindowSlotMode.SplitLeft` + `WindowSlotMode.SplitRight` side-by-side rendering,
 *   `16dp`–`24dp` touch-target vertical divider drag resize clamped to `0.30f..0.70f`, `>= 8dp`
 *   vertical `FoldingFeature` (`hingeBoundsPx`) gutter clearance, and `32dp`–`40dp` per-pane
 *   `Swap Panes`, `Promote to Fullscreen`, and `Close Pane` header controls;
 * - `MediumTabletopHinge` (`75f..150f` Hinge Angle) horizontal `hingeBoundsPx` partition (and `50%`
 *   empty-bounds fallback) with `0` interactive hit targets intersecting `hingeBoundsPx`;
 * - Deterministic posture continuity across `CompactPhone <-> MediumFoldFlat <-> MediumTabletopHinge`.
 *
 * Attribution:
 * - AndroidX Compose UI Test (`createComposeRule`, `performTouchInput`, `SemanticsActions`),
 *   AndroidX WindowManager (`WindowLayoutInfo`, `FoldingFeature`), and Robolectric (`4.17`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0;
 *   Copyright (C) Robolectric Contributors, MIT License.
 */
package com.chronicsynergy.withorwithoutit

import android.app.Activity
import android.app.Application
import android.content.Context
import android.graphics.Rect as AndroidRect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowLayoutInfo
import com.chronicsynergy.withorwithoutit.data.AssetShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.GeminiKeyValidator
import com.chronicsynergy.withorwithoutit.data.NetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.ShellFeedbackController
import com.chronicsynergy.withorwithoutit.data.SimValidationResult
import com.chronicsynergy.withorwithoutit.os.DevicePosture
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsPostureResolver
import com.chronicsynergy.withorwithoutit.os.FakeOsSplitDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsViewModel
import com.chronicsynergy.withorwithoutit.os.HingeBoundsPx
import com.chronicsynergy.withorwithoutit.os.HingeOrientation
import com.chronicsynergy.withorwithoutit.os.InMemoryArgPersistenceRepository
import com.chronicsynergy.withorwithoutit.os.OsNotification
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.WindowSlotMode
import com.chronicsynergy.withorwithoutit.ui.PhoneShellViewModel
import com.chronicsynergy.withorwithoutit.ui.screens.FakePhoneShellApp
import com.chronicsynergy.withorwithoutit.ui.theme.FakePhoneTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode
import kotlin.math.abs

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [37], application = Application::class, qualifiers = "w800dp-h800dp")
class MediumFoldableOsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    private data class FoldableTestHarness(
        val simRepo: InMemorySimPreferencesRepository,
        val persistenceRepo: InMemoryArgPersistenceRepository,
        val shellVm: PhoneShellViewModel,
        val fakeOsVm: FakeOsViewModel,
    )

    private fun mountMediumOs(
        initialPosture: DevicePosture = DevicePosture.MediumFoldFlat,
        isDebugBuild: Boolean = true,
    ): FoldableTestHarness {
        val simRepo = InMemorySimPreferencesRepository()
        val persistenceRepo = InMemoryArgPersistenceRepository()
        val onlineFlow = MutableStateFlow(true)
        val shellVm = PhoneShellViewModel(
            shellConfigDataSource = AssetShellConfigDataSource(context.assets),
            simPreferencesRepository = simRepo,
            geminiKeyValidator = object : GeminiKeyValidator {
                override suspend fun validateKey(apiKey: String): SimValidationResult = SimValidationResult.Valid
            },
            networkStatusProvider = object : NetworkStatusProvider {
                override val isOnline: StateFlow<Boolean> = onlineFlow
                override fun refreshOnlineStatus(): Boolean = onlineFlow.value
            },
            feedbackController = object : ShellFeedbackController {
                override fun playRejectTick() = Unit
                override fun playSubtleTapTick() = Unit
            },
            ioDispatcher = Dispatchers.Main,
            isDebugBuild = isDebugBuild,
        )
        shellVm.unlockPhone()

        val fakeOsVm = FakeOsViewModel(
            persistenceRepository = persistenceRepo,
            simPreferencesRepository = simRepo,
            initialPosture = initialPosture,
        )

        composeRule.setContent {
            FakePhoneTheme {
                val uiState by shellVm.uiState.collectAsState()
                val osState by fakeOsVm.worldState.collectAsState()

                LaunchedEffect(uiState.isSimValidated, uiState.hasStoredSimKey) {
                    fakeOsVm.setCustomApiKeyOverride(uiState.isSimValidated && uiState.hasStoredSimKey)
                }

                FakePhoneShellApp(
                    uiState = uiState,
                    onUnlock = shellVm::unlockPhone,
                    onLock = shellVm::lockPhone,
                    onToggleMute = shellVm::toggleMute,
                    onSlotTapped = shellVm::onAppSlotTapped,
                    onOpenSimSettings = shellVm::openSimSettings,
                    onNavigateBackToHome = shellVm::navigateBackToHome,
                    onValidateSimKey = shellVm::validateAndSaveSimKey,
                    onRemoveSimKey = shellVm::removeSimKey,
                    onOpenDebugSandbox = shellVm::openDebugSandbox,
                    isDebugBuild = isDebugBuild,
                    osWorldState = osState,
                    fakeOsViewModel = fakeOsVm,
                )
            }
        }
        composeRule.waitForIdle()
        return FoldableTestHarness(
            simRepo = simRepo,
            persistenceRepo = persistenceRepo,
            shellVm = shellVm,
            fakeOsVm = fakeOsVm,
        )
    }

    private fun dragDividerHorizontallyBy(deltaPx: Float) {
        composeRule.onNodeWithTag("split_pane_divider").performTouchInput {
            down(center)
            advanceEventTime(24L)
            moveBy(Offset(deltaPx * 0.5f, 0f))
            advanceEventTime(24L)
            moveBy(Offset(deltaPx * 0.5f, 0f))
            advanceEventTime(24L)
            up()
        }
        composeRule.waitForIdle()
    }

    private fun performLongPressDragBetweenTags(sourceTag: String, targetTag: String) {
        val sourceCenter = composeRule.onNodeWithTag(sourceTag).fetchSemanticsNode().boundsInRoot.center
        val targetCenter = composeRule.onNodeWithTag(targetTag).fetchSemanticsNode().boundsInRoot.center
        val delta = targetCenter - sourceCenter
        composeRule.onNodeWithTag(sourceTag).performTouchInput {
            down(center)
            advanceEventTime(viewConfiguration.longPressTimeoutMillis + 120L)
            moveBy(delta * 0.5f)
            advanceEventTime(32L)
            moveBy(delta * 0.5f)
            advanceEventTime(32L)
            up()
        }
        composeRule.waitForIdle()
    }

    @Test
    fun mediumFoldFlat_rendersAdaptive6ColumnHomeGridAnd56To64DpHorizontalFloatingToolbarDock() {
        val harness = mountMediumOs(initialPosture = DevicePosture.MediumFoldFlat)

        composeRule.onNodeWithTag("compact_navigation_bar").assertDoesNotExist()
        for (row in 0 until 4) {
            composeRule.onNodeWithTag("medium_home_row_$row").assertIsDisplayed()
        }
        composeRule.onNodeWithTag("medium_home_row_4").assertDoesNotExist()

        // Row 0 hosts 6 side-by-side cells: Slots 01-04 + empty cells 5 and 6
        val row0Tags = listOf(
            "app_slot_01",
            "app_slot_02",
            "app_slot_03",
            "app_slot_04",
            "grid_empty_5",
            "grid_empty_6",
        )
        val row0Centers = row0Tags.map { tag ->
            composeRule.onNodeWithTag(tag).assertIsDisplayed().fetchSemanticsNode().boundsInRoot.center
        }
        for (i in 0 until row0Centers.lastIndex) {
            assertTrue(
                "Expected strictly increasing X across 6 columns at col $i -> ${i + 1}: ${row0Centers[i]} vs ${row0Centers[i + 1]}",
                row0Centers[i].x < row0Centers[i + 1].x,
            )
            assertTrue(
                "Expected Row 0 cells aligned on same horizontal row Y",
                abs(row0Centers[i].y - row0Centers[0].y) <= 24f,
            )
        }

        // Bolted Slots 18, 21, 22 remain displayed on page 0 and reject drag
        composeRule.onNodeWithTag("app_slot_18").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_21").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_22").assertIsDisplayed()
        performLongPressDragBetweenTags(sourceTag = "app_slot_22", targetTag = "grid_empty_6")
        assertEquals(22, harness.fakeOsVm.worldState.value.homeGridIcons.getValue("slot_22").coordinate.toSlotNumber())
        composeRule.onNodeWithTag("bolted_slot_status_feedback").assertTextEquals("parity_corrupt")

        // Relocate movable Slot 01 to column 6 (slot 6) on the 6-column grid
        performLongPressDragBetweenTags(sourceTag = "app_slot_01", targetTag = "grid_empty_6")
        assertEquals(6, harness.fakeOsVm.worldState.value.homeGridIcons.getValue("app_01").coordinate.toSlotNumber())

        // Verify persistent HorizontalFloatingToolbar height (56dp..64dp) and controls
        val dockBounds = composeRule.onNodeWithTag("medium_floating_toolbar_dock")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot
        val dockHeightDp = with(composeRule.density) { dockBounds.height.toDp() }
        assertTrue(
            "Expected HorizontalFloatingToolbar height in 56dp..64dp, got $dockHeightDp",
            dockHeightDp >= 56.dp && dockHeightDp <= 64.dp,
        )
        composeRule.onNodeWithTag("dock_app_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("dock_app_app_02").assertIsDisplayed()
        composeRule.onNodeWithTag("dock_app_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("dock_app_os_sim_network").assertIsDisplayed()
        composeRule.onNodeWithTag("dock_split_left_button").assertIsDisplayed()
        composeRule.onNodeWithTag("dock_split_right_button").assertIsDisplayed()
        composeRule.onNodeWithTag("dock_shade_button").assertIsDisplayed()
        composeRule.onNodeWithTag("dock_app_slot_18").assertDoesNotExist()
    }

    @Test
    fun horizontalFloatingToolbarDock_launchesFullscreenDefault_triggersShade_andNavigatesHome() {
        val harness = mountMediumOs(initialPosture = DevicePosture.MediumFoldFlat)

        composeRule.runOnIdle {
            harness.fakeOsVm.postNotification(OsNotification(id = "dock_ping", title = "DOCK ALERT"))
        }
        composeRule.waitForIdle()

        // Default dock app click launches Fullscreen while keeping dock persistent
        composeRule.onNodeWithTag("dock_app_app_03").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fullscreen_window_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("medium_floating_toolbar_dock").assertIsDisplayed()

        // Trigger Notification Shade from HorizontalFloatingToolbar
        composeRule.onNodeWithTag("dock_shade_button").performClick()
        composeRule.waitForIdle()
        assertTrue(harness.fakeOsVm.worldState.value.transientUi.isShadeExpanded)
        composeRule.onNodeWithTag("compact_notification_shade").assertIsDisplayed()
        composeRule.onNodeWithText("DOCK ALERT").assertIsDisplayed()

        composeRule.onNodeWithTag("shade_close_button").performClick()
        composeRule.waitForIdle()
        assertFalse(harness.fakeOsVm.worldState.value.transientUi.isShadeExpanded)

        // Return to 6-column Home Grid via dock Home control
        composeRule.onNodeWithTag("dock_home_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()
    }

    @Test
    fun dualPaneSplitHost_launchesSimultaneousSplitLeftAndSplitRightViaDockWith32To40DpHeaders() {
        val harness = mountMediumOs(initialPosture = DevicePosture.MediumFoldFlat)

        // Launch Slot 01 into SplitLeft via HorizontalFloatingToolbar
        composeRule.onNodeWithTag("dock_split_left_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dock_app_app_01").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("medium_dual_split_host").assertIsDisplayed()
        composeRule.onNodeWithTag("split_window_left_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("split_empty_picker_right").assertIsDisplayed()

        // Launch Slot 03 (STACK) into SplitRight via HorizontalFloatingToolbar
        composeRule.onNodeWithTag("dock_split_right_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dock_app_app_03").performClick()
        composeRule.waitForIdle()

        // Both active windows render simultaneously side-by-side
        composeRule.onNodeWithTag("split_window_left_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("app01_pure_black_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("split_window_right_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_ready_app_03").assertIsDisplayed()

        val openModes = harness.fakeOsVm.worldState.value.openWindows.associate { it.appId to it.slotMode }
        assertEquals(WindowSlotMode.SplitLeft, openModes[FakeOsGridDefaults.ID_APP_01])
        assertEquals(WindowSlotMode.SplitRight, openModes[FakeOsGridDefaults.ID_APP_03])

        // Verify 32dp..40dp per-pane headers and 16dp..24dp divider touch target
        val leftHeaderBounds = composeRule.onNodeWithTag("split_pane_header_left").fetchSemanticsNode().boundsInRoot
        val rightHeaderBounds = composeRule.onNodeWithTag("split_pane_header_right").fetchSemanticsNode().boundsInRoot
        val leftHeaderDp = with(composeRule.density) { leftHeaderBounds.height.toDp() }
        val rightHeaderDp = with(composeRule.density) { rightHeaderBounds.height.toDp() }
        assertTrue("Expected left header in 32dp..40dp, got $leftHeaderDp", leftHeaderDp >= 32.dp && leftHeaderDp <= 40.dp)
        assertTrue("Expected right header in 32dp..40dp, got $rightHeaderDp", rightHeaderDp >= 32.dp && rightHeaderDp <= 40.dp)

        val dividerBounds = composeRule.onNodeWithTag("split_pane_divider").fetchSemanticsNode().boundsInRoot
        val dividerWidthDp = with(composeRule.density) { dividerBounds.width.toDp() }
        assertTrue("Expected divider touch width in 16dp..24dp, got $dividerWidthDp", dividerWidthDp >= 16.dp && dividerWidthDp <= 24.dp)
    }

    @Test
    fun dualPaneDivider_horizontalDragResizesPanesAndClampsStrictlyWithin030To070WidthRatio() {
        val harness = mountMediumOs(initialPosture = DevicePosture.MediumFoldFlat)

        composeRule.runOnIdle {
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01, WindowSlotMode.SplitLeft)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_02, WindowSlotMode.SplitRight)
        }
        composeRule.waitForIdle()

        // Drag moderately right (+110px accounting for touchSlop -> midRatio in 0.54f..0.66f)
        dragDividerHorizontallyBy(110f)
        val midRatio = harness.fakeOsVm.worldState.value.splitRatio
        assertTrue("Expected midRatio resized into 0.54f..0.66f, got $midRatio", midRatio in 0.54f..0.66f)

        // Drag far left -> clamps strictly to 0.30f
        dragDividerHorizontallyBy(-650f)
        assertEquals(FakeOsSplitDefaults.MIN_SPLIT_RATIO, harness.fakeOsVm.worldState.value.splitRatio, 0.001f)
        val minLeftW = composeRule.onNodeWithTag("split_pane_left").fetchSemanticsNode().boundsInRoot.width
        val minRightW = composeRule.onNodeWithTag("split_pane_right").fetchSemanticsNode().boundsInRoot.width
        assertEquals(0.30f, minLeftW / (minLeftW + minRightW), 0.015f)

        // Drag far right -> clamps strictly to 0.70f
        dragDividerHorizontallyBy(900f)
        assertEquals(FakeOsSplitDefaults.MAX_SPLIT_RATIO, harness.fakeOsVm.worldState.value.splitRatio, 0.001f)
        val maxLeftW = composeRule.onNodeWithTag("split_pane_left").fetchSemanticsNode().boundsInRoot.width
        val maxRightW = composeRule.onNodeWithTag("split_pane_right").fetchSemanticsNode().boundsInRoot.width
        assertEquals(0.70f, maxLeftW / (maxLeftW + maxRightW), 0.015f)
    }

    @Test
    fun dualPaneDivider_enforcesAtLeast8DpGutterClearanceAroundVerticalSeparatingFoldingFeature() {
        val harness = mountMediumOs(initialPosture = DevicePosture.MediumFoldFlat)
        val hingeBounds = HingeBoundsPx(left = 390, top = 0, right = 410, bottom = 800)

        composeRule.runOnIdle {
            harness.fakeOsVm.updatePosture(
                posture = DevicePosture.MediumFoldFlat,
                hingeAngleDegrees = 180f,
                hingeBoundsPx = hingeBounds,
                isHingeSeparating = true,
                hingeOrientation = HingeOrientation.Vertical,
            )
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01, WindowSlotMode.SplitLeft)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_02, WindowSlotMode.SplitRight)
        }
        composeRule.waitForIdle()

        val minClearancePx = with(composeRule.density) { 8.dp.toPx() }
        val leftPaneBounds = composeRule.onNodeWithTag("split_pane_left").fetchSemanticsNode().boundsInRoot
        val rightPaneBounds = composeRule.onNodeWithTag("split_pane_right").fetchSemanticsNode().boundsInRoot

        val leftClearancePx = hingeBounds.left - leftPaneBounds.right
        val rightClearancePx = rightPaneBounds.left - hingeBounds.right
        assertTrue(
            "Expected >= 8dp ($minClearancePx px) left gutter clearance from hinge, got $leftClearancePx",
            leftClearancePx >= minClearancePx - 0.5f,
        )
        assertTrue(
            "Expected >= 8dp ($minClearancePx px) right gutter clearance from hinge, got $rightClearancePx",
            rightClearancePx >= minClearancePx - 0.5f,
        )
    }

    @Test
    fun perPaneHeaderControls_executeSwapPanesPromoteToFullscreenAndClosePaneDeterministically() {
        val harness = mountMediumOs(initialPosture = DevicePosture.MediumFoldFlat)

        composeRule.runOnIdle {
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01, WindowSlotMode.SplitLeft)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_02, WindowSlotMode.SplitRight)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("split_window_left_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("split_window_right_app_02").assertIsDisplayed()

        // 1. Swap Panes -> app_02 moves to SplitLeft and app_01 moves to SplitRight
        composeRule.onNodeWithTag("split_swap_button_left").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("split_window_left_app_02").assertIsDisplayed()
        composeRule.onNodeWithTag("split_window_right_app_01").assertIsDisplayed()
        val swappedModes = harness.fakeOsVm.worldState.value.openWindows.associate { it.appId to it.slotMode }
        assertEquals(WindowSlotMode.SplitLeft, swappedModes[FakeOsGridDefaults.ID_APP_02])
        assertEquals(WindowSlotMode.SplitRight, swappedModes[FakeOsGridDefaults.ID_APP_01])

        // 2. Promote right pane (app_01) to Fullscreen -> fills stage while preserving app_02 in openWindows
        composeRule.onNodeWithTag("split_fullscreen_button_right").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("fullscreen_window_app_01").assertIsDisplayed()
        assertEquals(2, harness.fakeOsVm.worldState.value.openWindows.size)

        // 3. Dock app_01 back to SplitLeft via dock, open app_03 in SplitRight, then Close right pane
        composeRule.onNodeWithTag("dock_split_left_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dock_app_app_03").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("split_window_left_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("split_window_right_app_03").assertIsDisplayed()

        composeRule.onNodeWithTag("split_close_button_right").performClick()
        composeRule.waitForIdle()

        assertFalse(harness.fakeOsVm.worldState.value.openWindows.any { it.appId == FakeOsGridDefaults.ID_APP_03 })
        composeRule.onNodeWithTag("fullscreen_window_app_01").assertIsDisplayed()
    }

    @Test
    fun mediumTabletopHinge_partitionsAcrossHorizontalHingeBoundsWithZeroInteractiveHitTargetsInCrease() {
        val harness = mountMediumOs(initialPosture = DevicePosture.MediumFoldFlat)
        val horizontalHinge = HingeBoundsPx(left = 0, top = 384, right = 800, bottom = 416)

        composeRule.runOnIdle {
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_03, WindowSlotMode.Fullscreen)
            harness.fakeOsVm.postNotification(OsNotification(id = "hinge_note", title = "HINGE EVENT"))
            harness.fakeOsVm.updatePosture(
                posture = DevicePosture.MediumTabletopHinge,
                hingeAngleDegrees = 108f,
                hingeBoundsPx = horizontalHinge,
                isHingeSeparating = true,
                hingeOrientation = HingeOrientation.Horizontal,
            )
        }
        composeRule.waitForIdle()

        val hingeRect = Rect(
            left = horizontalHinge.left.toFloat(),
            top = horizontalHinge.top.toFloat(),
            right = horizontalHinge.right.toFloat(),
            bottom = horizontalHinge.bottom.toFloat(),
        )

        val topStageBounds = composeRule.onNodeWithTag("tabletop_top_display_stage")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot
        val bottomDeckBounds = composeRule.onNodeWithTag("tabletop_bottom_control_deck")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot

        assertTrue(
            "Top Display Stage bottom (${topStageBounds.bottom}) must stay above hinge top (${hingeRect.top})",
            topStageBounds.bottom <= hingeRect.top,
        )
        assertTrue(
            "Bottom Control Deck top (${bottomDeckBounds.top}) must stay below hinge bottom (${hingeRect.bottom})",
            bottomDeckBounds.top >= hingeRect.bottom,
        )

        composeRule.onNodeWithTag("tabletop_stage_window_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("tabletop_quick_settings").assertIsDisplayed()
        composeRule.onNodeWithTag("tabletop_notification_list").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tabletop_window_switcher").performScrollTo().assertIsDisplayed()
        val toolbarBounds = composeRule.onNodeWithTag("tabletop_floating_toolbar")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot
        val toolbarHeightDp = with(composeRule.density) { toolbarBounds.height.toDp() }
        assertTrue(
            "Expected tabletop HorizontalFloatingToolbar height in 56dp..64dp, got $toolbarHeightDp",
            toolbarHeightDp >= 56.dp && toolbarHeightDp <= 64.dp,
        )

        // Sweep every clickable semantics node in both merged and unmerged trees: 0 overlap with hingeRect
        val clickableMatcher = SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick)
        val mergedClickables = composeRule.onAllNodes(clickableMatcher, useUnmergedTree = false).fetchSemanticsNodes()
        val unmergedClickables = composeRule.onAllNodes(clickableMatcher, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue(mergedClickables.isNotEmpty())
        for (node in mergedClickables + unmergedClickables) {
            assertFalse(
                "Interactive hit target ${node.config} at ${node.boundsInRoot} intersected hingeBoundsPx $hingeRect",
                node.boundsInRoot.overlaps(hingeRect),
            )
        }
    }

    @Test
    fun mediumTabletopHinge_emptyHingeBoundsFallsBackTo50PercentSplit_andControlDeckSwitchesWindows() {
        val harness = mountMediumOs(initialPosture = DevicePosture.MediumTabletopHinge)

        composeRule.runOnIdle {
            runBlocking {
                harness.fakeOsVm.enqueuePackForCard("card_diamonds_06")
            }
            harness.fakeOsVm.updatePosture(
                posture = DevicePosture.MediumTabletopHinge,
                hingeAngleDegrees = 96f,
                hingeBoundsPx = HingeBoundsPx.Empty,
            )
        }
        composeRule.waitForIdle()

        val topHeight = composeRule.onNodeWithTag("tabletop_top_display_stage").fetchSemanticsNode().boundsInRoot.height
        val bottomHeight = composeRule.onNodeWithTag("tabletop_bottom_control_deck").fetchSemanticsNode().boundsInRoot.height
        assertTrue(
            "Expected 50% vertical split fallback when hingeBoundsPx is empty, got top=$topHeight bottom=$bottomHeight",
            abs(topHeight - bottomHeight) <= 4f,
        )

        // Launch Slot 01 and Slot 02 from Bottom Control Deck HorizontalFloatingToolbar
        composeRule.onNodeWithTag("tabletop_launch_app_01").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tabletop_stage_window_app_01").assertIsDisplayed()

        composeRule.onNodeWithTag("tabletop_launch_app_02").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tabletop_stage_window_app_02").assertIsDisplayed()

        // Switch Top Display Stage back to app_01 via pane/window switcher
        composeRule.onNodeWithTag("tabletop_switch_window_app_01").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tabletop_stage_window_app_01").assertIsDisplayed()

        // Toggle Quick Settings in Bottom Control Deck
        composeRule.onNodeWithTag("tabletop_qs_skin_win95").performScrollTo().performClick()
        composeRule.onNodeWithTag("tabletop_qs_mute_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(OsSkinMode.RetroWin95, harness.fakeOsVm.worldState.value.skinMode)
        assertTrue(harness.fakeOsVm.worldState.value.isMuted)

        // Tap "1 UNOPENED PACK" in Bottom Control Deck live notification list -> opens STACK on Top Stage
        composeRule.onNodeWithText("1 UNOPENED PACK").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tabletop_stage_window_app_03").assertIsDisplayed()
    }

    @Test
    fun postureContinuity_foldToCompactCollapsesSplitToPrimaryFullscreen_andUnfoldRestoresSplitWithoutStateLoss() {
        val harness = mountMediumOs(initialPosture = DevicePosture.MediumFoldFlat)

        composeRule.runOnIdle {
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_03, WindowSlotMode.SplitLeft)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_SIM_NETWORK, WindowSlotMode.SplitRight)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("split_window_left_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("split_window_right_os_sim_network").assertIsDisplayed()

        // Enter uncommitted draft text inside SIM & Network TextFieldState while in SplitRight
        composeRule.onNodeWithTag("sim_key_input").performScrollTo().performTextInput("continuity-draft-key-99")
        composeRule.waitForIdle()

        // Fold closed to CompactPhone -> collapses deterministically to primary focused Fullscreen (os_sim_network)
        composeRule.runOnIdle {
            harness.fakeOsVm.updatePosture(DevicePosture.CompactPhone, hingeAngleDegrees = 0f)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("fullscreen_window_os_sim_network").assertIsDisplayed()
        composeRule.onNodeWithTag("compact_navigation_bar").assertIsDisplayed()
        assertEquals(2, harness.fakeOsVm.worldState.value.openWindows.size)
        val foldedPrimary = harness.fakeOsVm.worldState.value.openWindows.single { it.isFocused }
        assertEquals(FakeOsGridDefaults.ID_SIM_NETWORK, foldedPrimary.appId)
        assertEquals(WindowSlotMode.Fullscreen, foldedPrimary.slotMode)

        // Unfold back to MediumFoldFlat -> restores SplitLeft (app_03) + SplitRight (os_sim_network) and draft text!
        composeRule.runOnIdle {
            harness.fakeOsVm.updatePosture(DevicePosture.MediumFoldFlat, hingeAngleDegrees = 180f)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("split_window_left_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("split_window_right_os_sim_network").assertIsDisplayed()
        composeRule.onNodeWithTag("sim_validate_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("continuity-draft-key-99", harness.simRepo.loadState().apiKey)
    }

    @Test
    fun postureContinuity_acrossCompactMediumFoldFlatAndMediumTabletopHinge_andResolver75To150Degrees() {
        // Verify 75f..150f hinge angle boundaries and WindowLayoutInfo FoldingFeature extraction
        assertEquals(
            DevicePosture.MediumTabletopHinge,
            FakeOsPostureResolver.resolve(widthDp = 800f, heightDp = 800f, hingeAngleDegrees = 75f),
        )
        assertEquals(
            DevicePosture.MediumTabletopHinge,
            FakeOsPostureResolver.resolve(widthDp = 800f, heightDp = 800f, hingeAngleDegrees = 150f),
        )
        assertEquals(
            DevicePosture.MediumFoldFlat,
            FakeOsPostureResolver.resolve(widthDp = 800f, heightDp = 800f, hingeAngleDegrees = 175f),
        )

        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val fakeHorizontalFold = object : FoldingFeature {
            override val bounds: AndroidRect = AndroidRect(0, 390, 800, 410)
            override val isSeparating: Boolean = true
            override val occlusionType: FoldingFeature.OcclusionType = FoldingFeature.OcclusionType.FULL
            override val orientation: FoldingFeature.Orientation = FoldingFeature.Orientation.HORIZONTAL
            override val state: FoldingFeature.State = FoldingFeature.State.HALF_OPENED
        }
        val observed = FakeOsPostureResolver.computeCurrentPosture(
            activity = activity,
            layoutInfo = WindowLayoutInfo(listOf(fakeHorizontalFold)),
            hingeAngleDegrees = 112f,
        )
        assertEquals(DevicePosture.MediumTabletopHinge, observed.posture)
        assertEquals(HingeBoundsPx(0, 390, 800, 410), observed.hingeBoundsPx)
        assertTrue(observed.isHingeSeparating)
        assertEquals(HingeOrientation.Horizontal, observed.hingeOrientation)

        // Full multi-hop posture cycle preserving windows, notifications, and STACK progress
        val harness = mountMediumOs(initialPosture = DevicePosture.MediumFoldFlat)
        composeRule.runOnIdle {
            runBlocking {
                harness.fakeOsVm.slotCardIntoBinder("card_spades_01")
            }
            harness.fakeOsVm.postNotification(OsNotification(id = "persist_note", title = "PERSISTED"))
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01, WindowSlotMode.SplitLeft)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_02, WindowSlotMode.SplitRight)
        }
        composeRule.waitForIdle()

        // MediumFoldFlat -> MediumTabletopHinge -> CompactPhone -> MediumTabletopHinge -> MediumFoldFlat
        composeRule.runOnIdle {
            harness.fakeOsVm.updatePosture(
                posture = DevicePosture.MediumTabletopHinge,
                hingeAngleDegrees = 115f,
                hingeBoundsPx = HingeBoundsPx(0, 390, 800, 410),
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tabletop_stage_window_app_02").assertIsDisplayed()

        composeRule.runOnIdle {
            harness.fakeOsVm.updatePosture(DevicePosture.CompactPhone, hingeAngleDegrees = 0f)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fullscreen_window_app_02").assertIsDisplayed()

        composeRule.runOnIdle {
            harness.fakeOsVm.updatePosture(
                posture = DevicePosture.MediumTabletopHinge,
                hingeAngleDegrees = 100f,
                hingeBoundsPx = HingeBoundsPx(0, 390, 800, 410),
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tabletop_stage_window_app_02").assertIsDisplayed()

        composeRule.runOnIdle {
            harness.fakeOsVm.updatePosture(DevicePosture.MediumFoldFlat, hingeAngleDegrees = 180f)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("split_window_left_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("split_window_right_app_02").assertIsDisplayed()
        assertEquals("01/54", harness.fakeOsVm.worldState.value.stackCounterText)
        assertEquals(1, harness.fakeOsVm.worldState.value.notifications.size)
    }
}
