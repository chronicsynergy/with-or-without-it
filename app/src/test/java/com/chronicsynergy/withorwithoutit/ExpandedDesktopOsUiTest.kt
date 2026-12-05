/**
 * Robolectric Compose UI & multi-window continuity tests for `ENG-OS-M4` `ExpandedDesktop`
 * (`width >= 840dp`) Fake OS Shell (`9` tests, `>= 8` required):
 * - Full-viewport workspace (`0` phone bezel wrappers), `32dp`–`40dp` top desktop status rail
 *   (`clock`, `SIM` badge, Notification Center toggle, `isMuted` toggle, `OsSkinMode` quick-switch),
 *   `6`-column desktop home icon canvas (`Slots 01–04` movable + `HomeFolder` + bolted `Slots 18, 21, 22`),
 *   and centered `56dp`–`68dp` `HorizontalFloatingToolbar` dock with `4dp`–`6dp` active/minimized dots;
 * - Freeform `WindowSlotMode.DesktopWindow` (`1..4` concurrent instances), `zIndex` focus promotion
 *   on pointer-down/tap, title-bar drag updating normalized `(x, y)` coordinates, `16dp`–`24dp`
 *   edge/corner resize handles clamped to `>= 320dp` x `>= 260dp` within usable desktop viewport
 *   bounds, `Minimize` to dock + restore, and `Maximize / Restore`;
 * - `PointerIcon` cursor states, click-outside dismissal for Notification Center & App Launcher
 *   popovers, `INV-02` client-area isolation (`#000000` / `#0A0A0C` `0%`-saturation), and
 *   bidirectional `ExpandedDesktop <-> CompactPhone` posture transitions.
 *
 * Attribution:
 * - AndroidX Compose UI Test (`createComposeRule`, `performTouchInput`, `SemanticsProperties`)
 *   and Robolectric (`4.17`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0;
 *   Copyright (C) Robolectric Contributors, MIT License.
 */
package com.chronicsynergy.withorwithoutit

import android.app.Application
import android.content.Context
import android.graphics.Color as AndroidColor
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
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
import com.chronicsynergy.withorwithoutit.data.AssetShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.GeminiKeyValidator
import com.chronicsynergy.withorwithoutit.data.NetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.ShellFeedbackController
import com.chronicsynergy.withorwithoutit.data.SimValidationResult
import com.chronicsynergy.withorwithoutit.os.DevicePosture
import com.chronicsynergy.withorwithoutit.os.FakeOsDesktopDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsViewModel
import com.chronicsynergy.withorwithoutit.os.InMemoryArgPersistenceRepository
import com.chronicsynergy.withorwithoutit.os.NormalizedWindowBounds
import com.chronicsynergy.withorwithoutit.os.OsNotification
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.OsThemePolarity
import com.chronicsynergy.withorwithoutit.os.WindowSlotMode
import com.chronicsynergy.withorwithoutit.ui.PhoneShellViewModel
import com.chronicsynergy.withorwithoutit.ui.screens.DesktopClientBgArgbSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.DesktopPointerIconSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.DesktopPointerIcons
import com.chronicsynergy.withorwithoutit.ui.screens.FakePhoneShellApp
import com.chronicsynergy.withorwithoutit.ui.theme.FakePhoneTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode
import kotlin.math.abs

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [37], application = Application::class, qualifiers = "w1280dp-h800dp")
class ExpandedDesktopOsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    private data class DesktopTestHarness(
        val simRepo: InMemorySimPreferencesRepository,
        val persistenceRepo: InMemoryArgPersistenceRepository,
        val shellVm: PhoneShellViewModel,
        val fakeOsVm: FakeOsViewModel,
    )

    private fun mountDesktopOs(
        initialPosture: DevicePosture = DevicePosture.ExpandedDesktop,
        isDebugBuild: Boolean = true,
    ): DesktopTestHarness {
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
        return DesktopTestHarness(
            simRepo = simRepo,
            persistenceRepo = persistenceRepo,
            shellVm = shellVm,
            fakeOsVm = fakeOsVm,
        )
    }

    private fun dragNodeBy(tag: String, deltaX: Float, deltaY: Float) {
        composeRule.onNodeWithTag(tag).performTouchInput {
            down(center)
            advanceEventTime(24L)
            moveBy(Offset(deltaX * 0.5f, deltaY * 0.5f))
            advanceEventTime(24L)
            moveBy(Offset(deltaX * 0.5f, deltaY * 0.5f))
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
    fun expandedDesktop_rendersFullViewport32To40DpStatusRailMultiColumnGridAnd56To68DpCenteredDock() {
        val harness = mountDesktopOs()

        composeRule.onNodeWithTag("desktop_phone_frame").assertDoesNotExist()
        composeRule.onNodeWithTag("compact_navigation_bar").assertDoesNotExist()
        val rootBounds = composeRule.onNodeWithTag("full_viewport_root")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot
        assertTrue("Expected full 1280px desktop width, got ${rootBounds.width}", rootBounds.width >= 1260f)
        assertTrue("Expected full 800px desktop height, got ${rootBounds.height}", rootBounds.height >= 780f)

        // (a) Top desktop status rail: 32dp..40dp height + clock, SIM, Notification toggle, Mute, Skin switch
        val railBounds = composeRule.onNodeWithTag("desktop_status_rail")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot
        val railHeightDp = with(composeRule.density) { railBounds.height.toDp() }
        assertTrue("Expected top status rail in 32dp..40dp, got $railHeightDp", railHeightDp >= 32.dp && railHeightDp <= 40.dp)

        composeRule.onNodeWithTag("desktop_status_clock", useUnmergedTree = true).assertTextEquals("18:18")
        composeRule.onNodeWithTag("desktop_sim_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_notification_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_mute_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_skin_switch").assertIsDisplayed()

        // Exercise mute toggle and OsSkinMode quick-switch directly on top desktop rail
        composeRule.onNodeWithTag("desktop_mute_toggle").performClick()
        composeRule.waitForIdle()
        assertTrue(harness.fakeOsVm.worldState.value.isMuted)

        composeRule.onNodeWithTag("desktop_skin_switch").performClick()
        composeRule.waitForIdle()
        assertEquals(OsSkinMode.RetroWin95, harness.fakeOsVm.worldState.value.skinMode)
        composeRule.onNodeWithTag("desktop_skin_switch").performClick()
        composeRule.waitForIdle()
        assertEquals(OsSkinMode.WhiteLightExpressive, harness.fakeOsVm.worldState.value.skinMode)

        // (b) Multi-column desktop home icon canvas: movable Slots 01-04 + HomeFolder + bolted Slots 18, 21, 22
        for (row in 0 until 4) {
            composeRule.onNodeWithTag("desktop_home_row_$row").assertIsDisplayed()
        }
        composeRule.onNodeWithTag("app_slot_01").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_02").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_03").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_04").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_18").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_21").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_22").assertIsDisplayed()

        performLongPressDragBetweenTags(sourceTag = "app_slot_22", targetTag = "grid_empty_6")
        assertEquals(22, harness.fakeOsVm.worldState.value.homeGridIcons.getValue("slot_22").coordinate.toSlotNumber())
        composeRule.onNodeWithTag("bolted_slot_status_feedback").assertTextEquals("parity_corrupt")

        performLongPressDragBetweenTags(sourceTag = "app_slot_01", targetTag = "app_slot_02")
        assertEquals(1, harness.fakeOsVm.worldState.value.folders.size)
        val folderId = harness.fakeOsVm.worldState.value.folders.single().folderId
        composeRule.onNodeWithTag("home_folder_$folderId").assertIsDisplayed()

        // (c) Bottom centered HorizontalFloatingToolbar dock: 56dp..68dp height
        val dockBounds = composeRule.onNodeWithTag("desktop_floating_dock")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot
        val dockHeightDp = with(composeRule.density) { dockBounds.height.toDp() }
        assertTrue(
            "Expected desktop HorizontalFloatingToolbar height in 56dp..68dp, got $dockHeightDp",
            dockHeightDp >= 56.dp && dockHeightDp <= 68.dp,
        )
        assertTrue(
            "Expected desktop floating dock horizontally centered in viewport",
            abs(dockBounds.center.x - rootBounds.center.x) <= 6f,
        )
    }

    @Test
    fun concurrentDesktopWindows_supportsOneToFourSimultaneousWindowsWith32To40DpTitleBarsAndCapsAtFour() {
        val harness = mountDesktopOs()

        // Launch all 4 unlocked apps concurrently as DesktopWindow instances
        composeRule.onNodeWithTag("desktop_dock_app_app_01").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_dock_app_app_02").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_dock_app_app_03").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_dock_app_os_sim_network").performClick()
        composeRule.waitForIdle()

        assertEquals(4, harness.fakeOsVm.worldState.value.openWindows.size)
        for (appId in listOf("app_01", "app_02", "app_03", "os_sim_network")) {
            composeRule.onNodeWithTag("desktop_window_$appId").assertIsDisplayed()
            composeRule.onNodeWithTag("desktop_window_minimize_$appId").assertIsDisplayed()
            composeRule.onNodeWithTag("desktop_window_maximize_$appId").assertIsDisplayed()
            composeRule.onNodeWithTag("desktop_window_close_$appId").assertIsDisplayed()

            val titleBarBounds = composeRule.onNodeWithTag("desktop_window_title_bar_$appId")
                .fetchSemanticsNode()
                .boundsInRoot
            val titleBarHeightDp = with(composeRule.density) { titleBarBounds.height.toDp() }
            assertTrue(
                "Expected desktop title bar height in 32dp..40dp for $appId, got $titleBarHeightDp",
                titleBarHeightDp >= 32.dp && titleBarHeightDp <= 40.dp,
            )
        }

        // Opening a 5th cartridge window caps concurrent DesktopWindow instances strictly at 4
        composeRule.runOnIdle {
            harness.fakeOsVm.openAppWindow("cartridge_05")
        }
        composeRule.waitForIdle()

        val openDesktopWindows = harness.fakeOsVm.worldState.value.openWindows
        assertEquals(FakeOsDesktopDefaults.MAX_CONCURRENT_DESKTOP_WINDOWS, openDesktopWindows.size)
        assertFalse(openDesktopWindows.any { it.appId == "app_01" })
        assertTrue(openDesktopWindows.any { it.appId == "cartridge_05" && it.isFocused })
        composeRule.onNodeWithTag("desktop_window_cartridge_05").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_dock_app_cartridge_05").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_dock_dot_cartridge_05", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun zIndexFocusPromotion_pointerDownOrTapOnBackgroundWindowPromotesZIndexToTop() {
        val harness = mountDesktopOs()

        composeRule.runOnIdle {
            harness.fakeOsVm.openAppWindow(
                appId = FakeOsGridDefaults.ID_APP_01,
                slotMode = WindowSlotMode.DesktopWindow(
                    bounds = NormalizedWindowBounds(x = 0.04f, y = 0.05f, width = 0.50f, height = 0.62f),
                    zIndex = 1,
                ),
            )
            harness.fakeOsVm.openAppWindow(
                appId = FakeOsGridDefaults.ID_APP_02,
                slotMode = WindowSlotMode.DesktopWindow(
                    bounds = NormalizedWindowBounds(x = 0.24f, y = 0.20f, width = 0.50f, height = 0.62f),
                    zIndex = 2,
                ),
            )
        }
        composeRule.waitForIdle()

        val initialZ01 = (harness.fakeOsVm.worldState.value.openWindows
            .single { it.appId == "app_01" }.slotMode as WindowSlotMode.DesktopWindow).zIndex
        val initialZ02 = (harness.fakeOsVm.worldState.value.openWindows
            .single { it.appId == "app_02" }.slotMode as WindowSlotMode.DesktopWindow).zIndex
        assertTrue("Expected app_02 initially above app_01", initialZ02 > initialZ01)
        assertTrue(harness.fakeOsVm.worldState.value.openWindows.single { it.appId == "app_02" }.isFocused)

        // Tap inside the exposed client area of background window app_01 -> promotes app_01 zIndex > app_02 zIndex
        composeRule.onNodeWithTag("desktop_window_app_01").performTouchInput {
            down(Offset(left + 48f, top + 80f))
            advanceEventTime(20L)
            up()
        }
        composeRule.waitForIdle()

        val promotedZ01 = (harness.fakeOsVm.worldState.value.openWindows
            .single { it.appId == "app_01" }.slotMode as WindowSlotMode.DesktopWindow).zIndex
        val afterZ02 = (harness.fakeOsVm.worldState.value.openWindows
            .single { it.appId == "app_02" }.slotMode as WindowSlotMode.DesktopWindow).zIndex
        assertTrue(
            "Expected app_01 zIndex ($promotedZ01) promoted strictly above app_02 zIndex ($afterZ02)",
            promotedZ01 > afterZ02,
        )
        assertTrue(harness.fakeOsVm.worldState.value.openWindows.single { it.appId == "app_01" }.isFocused)
        assertFalse(harness.fakeOsVm.worldState.value.openWindows.single { it.appId == "app_02" }.isFocused)

        // Tap inside exposed bottom-right client region of app_02 -> promotes app_02 back above app_01
        composeRule.onNodeWithTag("desktop_window_app_02").performTouchInput {
            down(Offset(width - 48f, height - 48f))
            advanceEventTime(20L)
            up()
        }
        composeRule.waitForIdle()

        val rePromotedZ02 = (harness.fakeOsVm.worldState.value.openWindows
            .single { it.appId == "app_02" }.slotMode as WindowSlotMode.DesktopWindow).zIndex
        assertTrue(
            "Expected app_02 zIndex ($rePromotedZ02) promoted back above app_01 zIndex ($promotedZ01)",
            rePromotedZ02 > promotedZ01,
        )
        assertTrue(harness.fakeOsVm.worldState.value.openWindows.single { it.appId == "app_02" }.isFocused)
    }

    @Test
    fun titleBarDrag_updatesNormalizedWindowCoordinatesAndClampsWithinUsableDesktopViewport() {
        val harness = mountDesktopOs()

        composeRule.runOnIdle {
            harness.fakeOsVm.openAppWindow(
                appId = FakeOsGridDefaults.ID_APP_01,
                slotMode = WindowSlotMode.DesktopWindow(
                    bounds = NormalizedWindowBounds(x = 0.10f, y = 0.10f, width = 0.45f, height = 0.55f),
                    zIndex = 1,
                ),
            )
        }
        composeRule.waitForIdle()

        val stageBounds = composeRule.onNodeWithTag("desktop_workspace_stage").fetchSemanticsNode().boundsInRoot
        val startWinBounds = composeRule.onNodeWithTag("desktop_window_app_01").fetchSemanticsNode().boundsInRoot

        // 1. Drag title bar right (+200px) and down (+100px)
        dragNodeBy(tag = "desktop_window_title_bar_app_01", deltaX = 200f, deltaY = 100f)

        val movedMode = harness.fakeOsVm.worldState.value.openWindows
            .single { it.appId == "app_01" }.slotMode as WindowSlotMode.DesktopWindow
        assertTrue("Expected normalized x > 0.20f after right drag, got ${movedMode.bounds.x}", movedMode.bounds.x > 0.20f)
        assertTrue("Expected normalized y > 0.18f after down drag, got ${movedMode.bounds.y}", movedMode.bounds.y > 0.18f)
        val midWinBounds = composeRule.onNodeWithTag("desktop_window_app_01").fetchSemanticsNode().boundsInRoot
        assertTrue(midWinBounds.left > startWinBounds.left + 150f)
        assertTrue(midWinBounds.top > startWinBounds.top + 60f)

        // 2. Drag far top-left (-2000px, -2000px) -> clamps strictly to (0f, 0f) inside workspace stage
        dragNodeBy(tag = "desktop_window_title_bar_app_01", deltaX = -2000f, deltaY = -2000f)
        val topLeftClamped = (harness.fakeOsVm.worldState.value.openWindows
            .single { it.appId == "app_01" }.slotMode as WindowSlotMode.DesktopWindow).bounds
        assertEquals(0f, topLeftClamped.x, 0.001f)
        assertEquals(0f, topLeftClamped.y, 0.001f)
        val clampedTopLeftRect = composeRule.onNodeWithTag("desktop_window_app_01").fetchSemanticsNode().boundsInRoot
        assertTrue(clampedTopLeftRect.top >= stageBounds.top - 0.5f)
        assertTrue(clampedTopLeftRect.left >= stageBounds.left - 0.5f)

        // 3. Drag far bottom-right (+2400px, +2400px) -> clamps strictly within (1f - width, 1f - height)
        dragNodeBy(tag = "desktop_window_title_bar_app_01", deltaX = 2400f, deltaY = 2400f)
        val bottomRightClamped = (harness.fakeOsVm.worldState.value.openWindows
            .single { it.appId == "app_01" }.slotMode as WindowSlotMode.DesktopWindow).bounds
        assertEquals(1f - bottomRightClamped.width, bottomRightClamped.x, 0.002f)
        assertEquals(1f - bottomRightClamped.height, bottomRightClamped.y, 0.002f)
        val clampedBottomRightRect = composeRule.onNodeWithTag("desktop_window_app_01").fetchSemanticsNode().boundsInRoot
        assertTrue(clampedBottomRightRect.right <= stageBounds.right + 0.5f)
        assertTrue(clampedBottomRightRect.bottom <= stageBounds.bottom + 0.5f)
    }

    @Test
    fun edgeAndCornerResizeHandles_have16To24DpHitZonesAndEnforceMin320By260DpAndViewportClamping() {
        val harness = mountDesktopOs()

        composeRule.runOnIdle {
            harness.fakeOsVm.openAppWindow(
                appId = FakeOsGridDefaults.ID_APP_02,
                slotMode = WindowSlotMode.DesktopWindow(
                    bounds = NormalizedWindowBounds(x = 0.15f, y = 0.12f, width = 0.50f, height = 0.60f),
                    zIndex = 1,
                ),
            )
        }
        composeRule.waitForIdle()

        // Verify all 8 edge/corner resize handles measure strictly inside 16dp..24dp hit-zone bounds
        for (edgeTag in listOf("desktop_resize_l_app_02", "desktop_resize_r_app_02")) {
            val wDp = with(composeRule.density) {
                composeRule.onNodeWithTag(edgeTag).fetchSemanticsNode().boundsInRoot.width.toDp()
            }
            assertTrue("Expected horizontal edge handle $edgeTag width in 16dp..24dp, got $wDp", wDp >= 16.dp && wDp <= 24.dp)
        }
        for (edgeTag in listOf("desktop_resize_t_app_02", "desktop_resize_b_app_02")) {
            val hDp = with(composeRule.density) {
                composeRule.onNodeWithTag(edgeTag).fetchSemanticsNode().boundsInRoot.height.toDp()
            }
            assertTrue("Expected vertical edge handle $edgeTag height in 16dp..24dp, got $hDp", hDp >= 16.dp && hDp <= 24.dp)
        }
        for (cornerTag in listOf(
            "desktop_resize_tl_app_02",
            "desktop_resize_tr_app_02",
            "desktop_resize_bl_app_02",
            "desktop_resize_br_app_02",
        )) {
            val rect = composeRule.onNodeWithTag(cornerTag).fetchSemanticsNode().boundsInRoot
            val wDp = with(composeRule.density) { rect.width.toDp() }
            val hDp = with(composeRule.density) { rect.height.toDp() }
            assertTrue("Expected corner $cornerTag width in 16dp..24dp, got $wDp", wDp >= 16.dp && wDp <= 24.dp)
            assertTrue("Expected corner $cornerTag height in 16dp..24dp, got $hDp", hDp >= 16.dp && hDp <= 24.dp)
        }

        // 1. Shrink from Bottom-Right corner far inward (-900px, -900px) -> clamps strictly to 320dp x 260dp
        dragNodeBy(tag = "desktop_resize_br_app_02", deltaX = -900f, deltaY = -900f)
        val minRectBr = composeRule.onNodeWithTag("desktop_window_app_02").fetchSemanticsNode().boundsInRoot
        val minWidthDpBr = with(composeRule.density) { minRectBr.width.toDp() }
        val minHeightDpBr = with(composeRule.density) { minRectBr.height.toDp() }
        assertEquals(320f, minWidthDpBr.value, 1.5f)
        assertEquals(260f, minHeightDpBr.value, 1.5f)

        // 2. Expand from Bottom-Right corner far outward (+2000px, +2000px) -> clamps within usable stage
        val stageBounds = composeRule.onNodeWithTag("desktop_workspace_stage").fetchSemanticsNode().boundsInRoot
        dragNodeBy(tag = "desktop_resize_br_app_02", deltaX = 2000f, deltaY = 2000f)
        val maxRectBr = composeRule.onNodeWithTag("desktop_window_app_02").fetchSemanticsNode().boundsInRoot
        assertTrue(maxRectBr.right <= stageBounds.right + 0.5f)
        assertTrue(maxRectBr.bottom <= stageBounds.bottom + 0.5f)

        // 3. Shrink from Top-Left corner far inward (+1500px, +1500px) -> clamps to >= 320dp x >= 260dp
        dragNodeBy(tag = "desktop_resize_tl_app_02", deltaX = 1500f, deltaY = 1500f)
        val minRectTl = composeRule.onNodeWithTag("desktop_window_app_02").fetchSemanticsNode().boundsInRoot
        val minWidthDpTl = with(composeRule.density) { minRectTl.width.toDp() }
        val minHeightDpTl = with(composeRule.density) { minRectTl.height.toDp() }
        assertEquals(320f, minWidthDpTl.value, 1.5f)
        assertEquals(260f, minHeightDpTl.value, 1.5f)
    }

    @Test
    fun minimizeMaximizeRestoreAndClose_driveDock4To6DpIndicatorDotsAndRestoreWindowGeometry() {
        val harness = mountDesktopOs()

        composeRule.onNodeWithTag("desktop_dock_dot_app_01", useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithTag("desktop_dock_dot_app_03", useUnmergedTree = true).assertDoesNotExist()

        // Launch app_01 and app_03 (STACK)
        composeRule.onNodeWithTag("desktop_dock_app_app_01").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_dock_app_app_03").performClick()
        composeRule.waitForIdle()

        // Verify 4dp..6dp active/focused indicator dots on floating dock
        for (appId in listOf("app_01", "app_03")) {
            val dotNode = composeRule.onNodeWithTag("desktop_dock_dot_$appId", useUnmergedTree = true)
                .assertIsDisplayed()
                .fetchSemanticsNode()
            val dotW = with(composeRule.density) { dotNode.boundsInRoot.width.toDp() }
            val dotH = with(composeRule.density) { dotNode.boundsInRoot.height.toDp() }
            assertTrue("Expected dock dot width in 4dp..6dp for $appId, got $dotW", dotW >= 4.dp && dotW <= 6.dp)
            assertTrue("Expected dock dot height in 4dp..6dp for $appId, got $dotH", dotH >= 4.dp && dotH <= 6.dp)
        }
        assertEquals(
            "active",
            composeRule.onNodeWithTag("desktop_dock_dot_app_01", useUnmergedTree = true)
                .fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription),
        )
        assertEquals(
            "focused",
            composeRule.onNodeWithTag("desktop_dock_dot_app_03", useUnmergedTree = true)
                .fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription),
        )

        // Maximize app_03 -> fills 100% of usable desktop stage, then Restore -> returns to pre-maximize bounds
        val preMaxBounds = (harness.fakeOsVm.worldState.value.openWindows
            .single { it.appId == "app_03" }.slotMode as WindowSlotMode.DesktopWindow).bounds
        val stageRect = composeRule.onNodeWithTag("desktop_workspace_stage").fetchSemanticsNode().boundsInRoot

        composeRule.onNodeWithTag("desktop_window_maximize_app_03").performClick()
        composeRule.waitForIdle()
        val maximizedMode = harness.fakeOsVm.worldState.value.openWindows
            .single { it.appId == "app_03" }.slotMode as WindowSlotMode.DesktopWindow
        assertTrue(maximizedMode.isMaximized)
        val maximizedRect = composeRule.onNodeWithTag("desktop_window_app_03").fetchSemanticsNode().boundsInRoot
        assertEquals(stageRect.width, maximizedRect.width, 1.5f)
        assertEquals(stageRect.height, maximizedRect.height, 1.5f)

        composeRule.onNodeWithTag("desktop_window_maximize_app_03").performClick()
        composeRule.waitForIdle()
        val restoredMode = harness.fakeOsVm.worldState.value.openWindows
            .single { it.appId == "app_03" }.slotMode as WindowSlotMode.DesktopWindow
        assertFalse(restoredMode.isMaximized)
        assertEquals(preMaxBounds.x, restoredMode.bounds.x, 0.001f)
        assertEquals(preMaxBounds.y, restoredMode.bounds.y, 0.001f)
        assertEquals(preMaxBounds.width, restoredMode.bounds.width, 0.001f)
        assertEquals(preMaxBounds.height, restoredMode.bounds.height, 0.001f)

        // Minimize app_03 via title bar -> hides frame, keeps 4dp..6dp "minimized" dot on dock, focuses app_01
        composeRule.onNodeWithTag("desktop_window_minimize_app_03").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_window_app_03").assertDoesNotExist()
        assertTrue(harness.fakeOsVm.worldState.value.openWindows.single { it.appId == "app_01" }.isFocused)
        assertEquals(
            "minimized",
            composeRule.onNodeWithTag("desktop_dock_dot_app_03", useUnmergedTree = true)
                .assertIsDisplayed()
                .fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription),
        )

        // Restore app_03 by clicking its icon on the floating dock -> unminimizes & promotes to top zIndex
        val z01BeforeRestore = (harness.fakeOsVm.worldState.value.openWindows
            .single { it.appId == "app_01" }.slotMode as WindowSlotMode.DesktopWindow).zIndex
        composeRule.onNodeWithTag("desktop_dock_app_app_03").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_window_app_03").assertIsDisplayed()
        val restoredWin03 = harness.fakeOsVm.worldState.value.openWindows.single { it.appId == "app_03" }
        val restoredSlot03 = restoredWin03.slotMode as WindowSlotMode.DesktopWindow
        assertFalse(restoredSlot03.isMinimized)
        assertTrue(restoredWin03.isFocused)
        assertTrue(restoredSlot03.zIndex > z01BeforeRestore)

        // Close app_03 -> removes window and clears dock dot
        composeRule.onNodeWithTag("desktop_window_close_app_03").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_window_app_03").assertDoesNotExist()
        composeRule.onNodeWithTag("desktop_dock_dot_app_03", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun pointerHoverIconsAndDesktopPopovers_exposeCursorStatesAndSupportClickOutsideDismissal() {
        val harness = mountDesktopOs()

        composeRule.runOnIdle {
            runBlocking {
                harness.fakeOsVm.enqueuePackForCard("card_spades_03")
            }
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01)
        }
        composeRule.waitForIdle()

        // Verify PointerIcon assignments on title bar, resize handles, and window/dock controls
        assertEquals(
            DesktopPointerIcons.TitleBarMove,
            composeRule.onNodeWithTag("desktop_window_title_bar_app_01")
                .fetchSemanticsNode().config.getOrNull(DesktopPointerIconSemanticsKey),
        )
        assertEquals(
            DesktopPointerIcons.ResizeHorizontal,
            composeRule.onNodeWithTag("desktop_resize_l_app_01")
                .fetchSemanticsNode().config.getOrNull(DesktopPointerIconSemanticsKey),
        )
        assertEquals(
            DesktopPointerIcons.ResizeHorizontal,
            composeRule.onNodeWithTag("desktop_resize_r_app_01")
                .fetchSemanticsNode().config.getOrNull(DesktopPointerIconSemanticsKey),
        )
        assertEquals(
            DesktopPointerIcons.ResizeVertical,
            composeRule.onNodeWithTag("desktop_resize_t_app_01")
                .fetchSemanticsNode().config.getOrNull(DesktopPointerIconSemanticsKey),
        )
        assertEquals(
            DesktopPointerIcons.ResizeVertical,
            composeRule.onNodeWithTag("desktop_resize_b_app_01")
                .fetchSemanticsNode().config.getOrNull(DesktopPointerIconSemanticsKey),
        )
        assertEquals(
            DesktopPointerIcons.ResizeDiagonalNwSe,
            composeRule.onNodeWithTag("desktop_resize_tl_app_01")
                .fetchSemanticsNode().config.getOrNull(DesktopPointerIconSemanticsKey),
        )
        assertEquals(
            DesktopPointerIcons.ResizeDiagonalNwSe,
            composeRule.onNodeWithTag("desktop_resize_br_app_01")
                .fetchSemanticsNode().config.getOrNull(DesktopPointerIconSemanticsKey),
        )
        assertEquals(
            DesktopPointerIcons.ResizeDiagonalNeSw,
            composeRule.onNodeWithTag("desktop_resize_tr_app_01")
                .fetchSemanticsNode().config.getOrNull(DesktopPointerIconSemanticsKey),
        )
        assertEquals(
            DesktopPointerIcons.ResizeDiagonalNeSw,
            composeRule.onNodeWithTag("desktop_resize_bl_app_01")
                .fetchSemanticsNode().config.getOrNull(DesktopPointerIconSemanticsKey),
        )
        assertEquals(
            DesktopPointerIcons.InteractiveControl,
            composeRule.onNodeWithTag("desktop_window_close_app_01")
                .fetchSemanticsNode().config.getOrNull(DesktopPointerIconSemanticsKey),
        )

        // 1. Notification Center popover: open, click-outside dismissal, and "1 UNOPENED PACK" -> STACK DesktopWindow
        composeRule.onNodeWithTag("desktop_notification_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_notification_popover").assertIsDisplayed()

        // Click far top-left outside the top-right Notification Center popover -> dismisses popover
        composeRule.onNodeWithTag("desktop_popover_scrim").performTouchInput {
            click(Offset(40f, 120f))
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_notification_popover").assertDoesNotExist()
        assertFalse(harness.fakeOsVm.worldState.value.transientUi.isShadeExpanded)

        // Re-open Notification Center and tap "1 UNOPENED PACK" -> opens STACK (app_03) as a DesktopWindow
        composeRule.onNodeWithTag("desktop_notification_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("1 UNOPENED PACK").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_notification_popover").assertDoesNotExist()
        composeRule.onNodeWithTag("desktop_window_app_03").assertIsDisplayed()

        // 2. App Launcher popover: open, click-outside dismissal, and launch SYS.MIRROR (app_02)
        composeRule.onNodeWithTag("desktop_dock_launcher_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_app_launcher_popover").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_launcher_app_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_launcher_app_app_02").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_launcher_app_slot_18").assertDoesNotExist()

        composeRule.onNodeWithTag("desktop_popover_scrim").performTouchInput {
            click(Offset(40f, 80f))
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_app_launcher_popover").assertDoesNotExist()
        assertFalse(harness.fakeOsVm.worldState.value.transientUi.isAppDrawerOpen)

        composeRule.onNodeWithTag("desktop_dock_launcher_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_launcher_app_app_02").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_app_launcher_popover").assertDoesNotExist()
        composeRule.onNodeWithTag("desktop_window_app_02").assertIsDisplayed()
    }

    @Test
    fun inv02ClientAreaIsolation_isolatesMicroAppInteriorsFromOsPolarityAndSkinBleed() {
        val harness = mountDesktopOs()

        composeRule.runOnIdle {
            runBlocking {
                harness.fakeOsVm.setSkinMode(OsSkinMode.RetroWin95)
                harness.fakeOsVm.setThemePolarity(OsThemePolarity.ForceLight)
            }
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_02)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_03)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_SIM_NETWORK)
        }
        composeRule.waitForIdle()

        val app01ClientArgb = composeRule.onNodeWithTag("desktop_window_client_app_01")
            .fetchSemanticsNode().config.getOrNull(DesktopClientBgArgbSemanticsKey)
        val app02ClientArgb = composeRule.onNodeWithTag("desktop_window_client_app_02")
            .fetchSemanticsNode().config.getOrNull(DesktopClientBgArgbSemanticsKey)
        val app03ClientArgb = composeRule.onNodeWithTag("desktop_window_client_app_03")
            .fetchSemanticsNode().config.getOrNull(DesktopClientBgArgbSemanticsKey)
        val simSettingsClientArgb = composeRule.onNodeWithTag("desktop_window_client_os_sim_network")
            .fetchSemanticsNode().config.getOrNull(DesktopClientBgArgbSemanticsKey)

        // INV-02: #000000 for Micro App 01 & SYS.MIRROR; #0A0A0C 0%-saturation greyscale for STACK
        assertEquals(AndroidColor.BLACK, app01ClientArgb)
        assertEquals(AndroidColor.BLACK, app02ClientArgb)
        assertEquals(0xFF0A0A0C.toInt(), app03ClientArgb)

        // OS Settings window uses ForceLight Win95 surface (#C0C0C0), confirming 0 bleed into isolated apps
        assertEquals(0xFFC0C0C0.toInt(), simSettingsClientArgb)
        assertNotEquals(simSettingsClientArgb, app01ClientArgb)
        assertNotEquals(simSettingsClientArgb, app02ClientArgb)
        assertNotEquals(simSettingsClientArgb, app03ClientArgb)
    }

    @Test
    fun postureContinuity_expandedDesktopAndCompactPhoneTransitionsPreserveWindowsBoundsAndDraftText() {
        val harness = mountDesktopOs(initialPosture = DevicePosture.ExpandedDesktop)

        composeRule.runOnIdle {
            harness.fakeOsVm.openAppWindow(
                appId = FakeOsGridDefaults.ID_APP_01,
                slotMode = WindowSlotMode.DesktopWindow(
                    bounds = NormalizedWindowBounds(x = 0.22f, y = 0.16f, width = 0.44f, height = 0.56f),
                    zIndex = 1,
                ),
            )
            harness.fakeOsVm.openAppWindow(
                appId = FakeOsGridDefaults.ID_SIM_NETWORK,
                slotMode = WindowSlotMode.DesktopWindow(
                    bounds = NormalizedWindowBounds(x = 0.34f, y = 0.12f, width = 0.52f, height = 0.72f),
                    zIndex = 2,
                ),
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("desktop_window_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_window_os_sim_network").assertIsDisplayed()

        // Type uncommitted draft SIM key inside DesktopWindow TextFieldState
        composeRule.onNodeWithTag("sim_key_input").performScrollTo().performTextInput("desktop-posture-draft-44")
        composeRule.waitForIdle()

        // 1. Transition ExpandedDesktop -> CompactPhone
        composeRule.runOnIdle {
            harness.fakeOsVm.updatePosture(DevicePosture.CompactPhone, hingeAngleDegrees = 180f)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("desktop_status_rail").assertDoesNotExist()
        composeRule.onNodeWithTag("desktop_floating_dock").assertDoesNotExist()
        composeRule.onNodeWithTag("phone_status_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("compact_navigation_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("fullscreen_window_os_sim_network").assertIsDisplayed()
        assertEquals(2, harness.fakeOsVm.worldState.value.openWindows.size)
        val compactPrimary = harness.fakeOsVm.worldState.value.openWindows.single { it.isFocused }
        assertEquals(FakeOsGridDefaults.ID_SIM_NETWORK, compactPrimary.appId)
        assertEquals(WindowSlotMode.Fullscreen, compactPrimary.slotMode)

        // 2. Transition CompactPhone -> ExpandedDesktop: restores both DesktopWindows + exact geometry + draft text
        composeRule.runOnIdle {
            harness.fakeOsVm.updatePosture(DevicePosture.ExpandedDesktop, hingeAngleDegrees = 180f)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("desktop_status_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_floating_dock").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_window_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_window_os_sim_network").assertIsDisplayed()

        val restoredApp01 = harness.fakeOsVm.worldState.value.openWindows
            .single { it.appId == "app_01" }.slotMode as WindowSlotMode.DesktopWindow
        assertEquals(0.22f, restoredApp01.bounds.x, 0.001f)
        assertEquals(0.16f, restoredApp01.bounds.y, 0.001f)
        assertEquals(0.44f, restoredApp01.bounds.width, 0.001f)
        assertEquals(0.56f, restoredApp01.bounds.height, 0.001f)

        val restoredSimWin = harness.fakeOsVm.worldState.value.openWindows.single { it.appId == "os_sim_network" }
        assertTrue(restoredSimWin.isFocused)
        assertTrue((restoredSimWin.slotMode as WindowSlotMode.DesktopWindow).zIndex > restoredApp01.zIndex)

        // Submit the draft text entered prior to the CompactPhone round-trip
        composeRule.onNodeWithTag("sim_validate_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("desktop-posture-draft-44", harness.simRepo.loadState().apiKey)
    }
}
