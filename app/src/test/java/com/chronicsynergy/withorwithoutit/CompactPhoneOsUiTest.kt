/**
 * Robolectric Compose UI tests for `ENG-OS-M2` `CompactPhone` Fake OS Shell:
 * - `28dp`–`36dp` status bar + `24dp`–`36dp` navigation/home gesture bar;
 * - `DeferredTransitionState` + `DeferredAnimatedContent` Notification Shade, Quick Settings,
 *   `"1 UNOPENED PACK"` -> `Slot 03` (`STACK`) `Fullscreen` routing, and App Drawer (`Slots 01–04`);
 * - Draggable `4`-column Home Grid relocation, `HomeFolder` creation/appending, and bolted
 *   `Slots 18, 21, 22` rejection (`"UPDATING..."`, `"PENDING"`, `"parity_corrupt"`);
 * - `WindowSlotMode.Fullscreen` cartridge host containers and `TextFieldState` SIM/Settings UI.
 *
 * Attribution:
 * - AndroidX Compose UI Test (`createComposeRule`, `performTouchInput`) and Robolectric (`4.17`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0;
 *   Copyright (C) Robolectric Contributors, MIT License.
 */
package com.chronicsynergy.withorwithoutit

import android.app.Application
import android.content.Context
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chronicsynergy.withorwithoutit.data.AssetShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.GeminiKeyValidator
import com.chronicsynergy.withorwithoutit.data.NetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.ShellFeedbackController
import com.chronicsynergy.withorwithoutit.data.SimValidationResult
import com.chronicsynergy.withorwithoutit.os.DevicePosture
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsViewModel
import com.chronicsynergy.withorwithoutit.os.InMemoryArgPersistenceRepository
import com.chronicsynergy.withorwithoutit.os.OsNotification
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.OsThemePolarity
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
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [37], application = Application::class, qualifiers = "w390dp-h844dp")
class CompactPhoneOsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    private data class CompactTestHarness(
        val simRepo: InMemorySimPreferencesRepository,
        val persistenceRepo: InMemoryArgPersistenceRepository,
        val shellVm: PhoneShellViewModel,
        val fakeOsVm: FakeOsViewModel,
    )

    private fun mountUnlockedCompactOs(
        isDebugBuild: Boolean = true,
        validationResult: SimValidationResult = SimValidationResult.Valid,
    ): CompactTestHarness {
        val simRepo = InMemorySimPreferencesRepository()
        val persistenceRepo = InMemoryArgPersistenceRepository()
        val onlineFlow = MutableStateFlow(true)
        val shellVm = PhoneShellViewModel(
            shellConfigDataSource = AssetShellConfigDataSource(context.assets),
            simPreferencesRepository = simRepo,
            geminiKeyValidator = object : GeminiKeyValidator {
                override suspend fun validateKey(apiKey: String): SimValidationResult = validationResult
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
            initialPosture = DevicePosture.CompactPhone,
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
        return CompactTestHarness(
            simRepo = simRepo,
            persistenceRepo = persistenceRepo,
            shellVm = shellVm,
            fakeOsVm = fakeOsVm,
        )
    }

    private fun performLongPressDragBetweenTags(sourceTag: String, targetTag: String) {
        val sourceCenter: Offset = composeRule.onNodeWithTag(sourceTag).fetchSemanticsNode().boundsInRoot.center
        val targetCenter: Offset = composeRule.onNodeWithTag(targetTag).fetchSemanticsNode().boundsInRoot.center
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
    fun statusBar_rendersWithin28To36DpHeightWithClockSimUnreadCountAndMuteIndicator() {
        val harness = mountUnlockedCompactOs()

        val barBounds = composeRule.onNodeWithTag("phone_status_bar").fetchSemanticsNode().boundsInRoot
        val barHeightDp = with(composeRule.density) { barBounds.height.toDp() }
        assertTrue(
            "Expected status bar height in 28dp..36dp, got $barHeightDp",
            barHeightDp >= 28.dp && barHeightDp <= 36.dp,
        )

        composeRule.onNodeWithTag("status_clock", useUnmergedTree = true).assertTextEquals("18:18")
        composeRule.onNodeWithTag("status_notification_count").assertTextEquals("0")
        composeRule.onNodeWithText("NO SIM").assertIsDisplayed()
        composeRule.onNodeWithText("SOUND ON").assertIsDisplayed()

        // Post 2 notifications, bind a validated SIM key in SimPreferencesRepository, and toggle mute
        composeRule.runOnIdle {
            harness.fakeOsVm.postNotification(OsNotification(id = "n1", title = "SYSPING"))
            harness.fakeOsVm.postNotification(OsNotification(id = "n2", title = "SYSPONG"))
            harness.simRepo.saveValidatedSimKey("validated-key-status-bar")
            harness.fakeOsVm.refreshCustomApiKeyOverride()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("status_notification_count").assertTextEquals("2")
        composeRule.onNodeWithText("SIM").assertIsDisplayed()

        composeRule.onNodeWithTag("status_mute_toggle").performClick()
        composeRule.waitForIdle()
        assertTrue(harness.fakeOsVm.worldState.value.isMuted)
        composeRule.onNodeWithText("MUTED").assertIsDisplayed()
    }

    @Test
    fun notificationShade_togglesViaStatusBarTapAndSwipeDown_andAppliesQuickSettings() {
        val harness = mountUnlockedCompactOs()

        // Tap status bar to expand Notification Shade
        composeRule.onNodeWithTag("phone_status_bar").performClick()
        composeRule.waitForIdle()
        assertTrue(harness.fakeOsVm.worldState.value.transientUi.isShadeExpanded)
        composeRule.onNodeWithTag("compact_notification_shade").assertIsDisplayed()

        // Quick Settings: OsSkinMode
        composeRule.onNodeWithTag("qs_skin_win95").performClick()
        composeRule.waitForIdle()
        assertEquals(OsSkinMode.RetroWin95, harness.fakeOsVm.worldState.value.skinMode)

        composeRule.onNodeWithTag("qs_skin_expressive").performClick()
        composeRule.waitForIdle()
        assertEquals(OsSkinMode.WhiteLightExpressive, harness.fakeOsVm.worldState.value.skinMode)

        // Quick Settings: OsThemePolarity
        composeRule.onNodeWithTag("qs_polarity_light").performClick()
        composeRule.waitForIdle()
        assertEquals(OsThemePolarity.ForceLight, harness.fakeOsVm.worldState.value.themePolarity)

        composeRule.onNodeWithTag("qs_polarity_dark").performClick()
        composeRule.waitForIdle()
        assertEquals(OsThemePolarity.ForceDark, harness.fakeOsVm.worldState.value.themePolarity)

        composeRule.onNodeWithTag("qs_polarity_custom").performClick()
        composeRule.waitForIdle()
        assertTrue(harness.fakeOsVm.worldState.value.themePolarity is OsThemePolarity.CustomOverride)

        composeRule.onNodeWithTag("qs_polarity_system").performClick()
        composeRule.waitForIdle()
        assertEquals(OsThemePolarity.SystemDynamic, harness.fakeOsVm.worldState.value.themePolarity)

        // Quick Settings: Mute
        composeRule.onNodeWithTag("qs_mute_toggle").performClick()
        composeRule.waitForIdle()
        assertTrue(harness.fakeOsVm.worldState.value.isMuted)

        // Close Shade, then re-open via vertical swipe-down on Home Grid
        composeRule.onNodeWithTag("shade_close_button").performClick()
        composeRule.waitForIdle()
        assertFalse(harness.fakeOsVm.worldState.value.transientUi.isShadeExpanded)
        composeRule.onNodeWithTag("compact_notification_shade").assertDoesNotExist()

        composeRule.onNodeWithTag("home_grid_screen").performTouchInput {
            swipeDown(startY = top + 40f, endY = bottom - 40f, durationMillis = 120L)
        }
        composeRule.waitForIdle()
        assertTrue(harness.fakeOsVm.worldState.value.transientUi.isShadeExpanded)
        composeRule.onNodeWithTag("compact_notification_shade").assertIsDisplayed()

        // Trigger Fake OS Settings from Quick Settings
        composeRule.onNodeWithTag("qs_open_settings_button").performClick()
        composeRule.waitForIdle()
        assertFalse(harness.fakeOsVm.worldState.value.transientUi.isShadeExpanded)
        composeRule.onNodeWithTag("fullscreen_window_os_sim_network").assertIsDisplayed()
    }

    @Test
    fun notificationShade_tappingUnopenedPackLaunchesSlot03StackFullscreen_andSupportsDismissal() {
        val harness = mountUnlockedCompactOs()

        composeRule.runOnIdle {
            runBlocking {
                harness.fakeOsVm.enqueuePackForCard("card_spades_02")
            }
            harness.fakeOsVm.postNotification(OsNotification(id = "aux_1", title = "AUX ALERT 1"))
            harness.fakeOsVm.postNotification(OsNotification(id = "aux_2", title = "AUX ALERT 2"))
        }
        composeRule.waitForIdle()
        assertEquals(3, harness.fakeOsVm.worldState.value.notifications.size)

        // Open Shade and dismiss aux_1 individually
        composeRule.onNodeWithTag("phone_status_bar").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shade_dismiss_aux_1").performClick()
        composeRule.waitForIdle()
        assertEquals(2, harness.fakeOsVm.worldState.value.notifications.size)
        composeRule.onNodeWithTag("shade_notification_aux_1").assertDoesNotExist()

        // Tap "1 UNOPENED PACK" card -> dismisses it, closes Shade, and launches Slot 03 (STACK) Fullscreen
        composeRule.onNodeWithText("1 UNOPENED PACK").performClick()
        composeRule.waitForIdle()

        assertFalse(harness.fakeOsVm.worldState.value.transientUi.isShadeExpanded)
        assertEquals(1, harness.fakeOsVm.worldState.value.notifications.size)
        val openWin = harness.fakeOsVm.worldState.value.openWindows.single()
        assertEquals(FakeOsGridDefaults.ID_APP_03, openWin.appId)
        assertEquals(WindowSlotMode.Fullscreen, openWin.slotMode)
        composeRule.onNodeWithTag("fullscreen_window_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_ready_app_03").assertIsDisplayed()

        // Re-open Shade and Clear All remaining notifications
        composeRule.onNodeWithTag("phone_status_bar").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shade_clear_all_button").performClick()
        composeRule.waitForIdle()
        assertTrue(harness.fakeOsVm.worldState.value.notifications.isEmpty())
        composeRule.onNodeWithTag("shade_empty_notifications").assertIsDisplayed()
    }

    @Test
    fun appDrawer_opensOnVerticalSwipeUp_listsOnlyUnlockedSlots01To04_andClosesCleanly() {
        val harness = mountUnlockedCompactOs()

        composeRule.onNodeWithTag("home_grid_screen").performTouchInput {
            swipeUp(startY = bottom - 60f, endY = top + 60f, durationMillis = 120L)
        }
        composeRule.waitForIdle()

        assertTrue(harness.fakeOsVm.worldState.value.transientUi.isAppDrawerOpen)
        composeRule.onNodeWithTag("compact_app_drawer").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_app_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_app_app_02").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_app_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_app_os_sim_network").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_app_slot_18").assertDoesNotExist()
        composeRule.onNodeWithTag("drawer_app_slot_21").assertDoesNotExist()
        composeRule.onNodeWithTag("drawer_app_slot_22").assertDoesNotExist()

        // Close Drawer via Close button
        composeRule.onNodeWithTag("drawer_close_button").performClick()
        composeRule.waitForIdle()
        assertFalse(harness.fakeOsVm.worldState.value.transientUi.isAppDrawerOpen)
        composeRule.onNodeWithTag("compact_app_drawer").assertDoesNotExist()

        // Re-open Drawer and launch SYS.MIRROR (app_02) Fullscreen
        composeRule.onNodeWithTag("home_open_drawer_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("drawer_app_app_02").performClick()
        composeRule.waitForIdle()

        assertFalse(harness.fakeOsVm.worldState.value.transientUi.isAppDrawerOpen)
        composeRule.onNodeWithTag("fullscreen_window_app_02").assertIsDisplayed()
    }

    @Test
    fun homeGrid_rendersSlots01To04UnlabeledBubbleStackCounterAndUnopenedPackBadgeDot() {
        val harness = mountUnlockedCompactOs()

        composeRule.onNodeWithTag("app_slot_01").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_02").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_03").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_04").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_18").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_21").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_22").assertIsDisplayed()

        assertEquals("", harness.fakeOsVm.worldState.value.homeGridIcons.getValue("app_01").label)
        composeRule.onNodeWithText("SYS.MIRROR").assertIsDisplayed()
        composeRule.onNodeWithText("STACK").assertIsDisplayed()
        composeRule.onNodeWithText("SIM & Network").assertIsDisplayed()
        composeRule.onNodeWithTag("slot_03_counter_text", useUnmergedTree = true).assertTextEquals("00/54")
        composeRule.onNodeWithTag("slot_03_unopened_pack_badge", useUnmergedTree = true).assertDoesNotExist()

        // Enqueue 1 unopened pack -> 6dp-8dp badge dot appears on Slot 03
        composeRule.runOnIdle {
            runBlocking {
                harness.fakeOsVm.enqueuePackForCard("card_hearts_01")
            }
        }
        composeRule.waitForIdle()

        val badgeNode = composeRule.onNodeWithTag("slot_03_unopened_pack_badge", useUnmergedTree = true)
            .assertIsDisplayed()
            .fetchSemanticsNode()
        val badgeDiameterDp = with(composeRule.density) { badgeNode.boundsInRoot.width.toDp() }
        assertTrue(
            "Expected Slot 03 badge dot in 6dp..8dp, got $badgeDiameterDp",
            badgeDiameterDp >= 6.dp && badgeDiameterDp <= 8.dp,
        )

        // Open and slot card -> counter advances to 01/54 and badge dot clears
        composeRule.runOnIdle {
            runBlocking {
                val opened = harness.fakeOsVm.openNextPack()!!
                harness.fakeOsVm.slotCardIntoBinder(opened)
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("slot_03_counter_text", useUnmergedTree = true).assertTextEquals("01/54")
        composeRule.onNodeWithTag("slot_03_unopened_pack_badge", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun homeGrid_longPressDragRelocatesMovableIconAcrossEmptyGridCellsAndPersists() {
        val harness = mountUnlockedCompactOs()

        assertEquals(
            1,
            harness.fakeOsVm.worldState.value.homeGridIcons.getValue("app_01").coordinate.toSlotNumber(),
        )
        performLongPressDragBetweenTags(sourceTag = "app_slot_01", targetTag = "grid_empty_10")

        assertEquals(
            10,
            harness.fakeOsVm.worldState.value.homeGridIcons.getValue("app_01").coordinate.toSlotNumber(),
        )
        assertEquals(
            10,
            harness.persistenceRepo.state.value.gridPositions.getValue("app_01").toSlotNumber(),
        )
        composeRule.onNodeWithTag("grid_empty_1").assertIsDisplayed()
    }

    @Test
    fun homeGrid_droppingMovableIconOntoMovableIconCreatesAndAppendsHomeFolderPersisted() {
        val harness = mountUnlockedCompactOs()

        // Drop Slot 01 onto Slot 02 -> creates HomeFolder at cell 2
        performLongPressDragBetweenTags(sourceTag = "app_slot_01", targetTag = "app_slot_02")

        assertEquals(1, harness.fakeOsVm.worldState.value.folders.size)
        val createdFolder = harness.fakeOsVm.worldState.value.folders.single()
        assertEquals(2, createdFolder.coordinate.toSlotNumber())
        assertEquals(listOf("app_02", "app_01"), createdFolder.memberIconIds)
        assertEquals(1, harness.persistenceRepo.state.value.folders.size)
        composeRule.onNodeWithTag("home_folder_${createdFolder.folderId}").assertIsDisplayed()

        // Drop Slot 04 onto the existing HomeFolder -> appends 3rd unlocked icon
        performLongPressDragBetweenTags(
            sourceTag = "app_slot_04",
            targetTag = "home_folder_${createdFolder.folderId}",
        )

        val updatedFolder = harness.fakeOsVm.worldState.value.folders.single()
        assertEquals(listOf("app_02", "app_01", "os_sim_network"), updatedFolder.memberIconIds)
        assertEquals(
            listOf("app_02", "app_01", "os_sim_network"),
            harness.persistenceRepo.state.value.folders.single().memberIconIds,
        )

        // Open HomeFolder modal and launch member app_01
        composeRule.onNodeWithTag("home_folder_${updatedFolder.folderId}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("expanded_home_folder_${updatedFolder.folderId}").assertIsDisplayed()
        composeRule.onNodeWithTag("folder_member_app_01").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fullscreen_window_app_01").assertIsDisplayed()
    }

    @Test
    fun boltedSlots18_21_22_rejectDragAndFolderDropWithZeroCoordinateMutationAndStatusFeedback() {
        val harness = mountUnlockedCompactOs()

        // Attempt dragging bolted Slot 18 -> 0 coordinate change + "UPDATING..." feedback
        performLongPressDragBetweenTags(sourceTag = "app_slot_18", targetTag = "grid_empty_10")
        assertEquals(18, harness.fakeOsVm.worldState.value.homeGridIcons.getValue("slot_18").coordinate.toSlotNumber())
        composeRule.onNodeWithTag("bolted_slot_status_feedback").assertTextEquals("UPDATING...")

        // Attempt dragging bolted Slot 21 -> 0 coordinate change + "PENDING" feedback
        performLongPressDragBetweenTags(sourceTag = "app_slot_21", targetTag = "grid_empty_10")
        assertEquals(21, harness.fakeOsVm.worldState.value.homeGridIcons.getValue("slot_21").coordinate.toSlotNumber())
        composeRule.onNodeWithTag("bolted_slot_status_feedback").assertTextEquals("PENDING")

        // Attempt dragging bolted Slot 22 -> 0 coordinate change + "parity_corrupt" feedback
        performLongPressDragBetweenTags(sourceTag = "app_slot_22", targetTag = "grid_empty_10")
        assertEquals(22, harness.fakeOsVm.worldState.value.homeGridIcons.getValue("slot_22").coordinate.toSlotNumber())
        composeRule.onNodeWithTag("bolted_slot_status_feedback").assertTextEquals("parity_corrupt")

        // Attempt dropping movable Slot 01 onto bolted Slot 22 -> 0 folders, 0 coordinate change, "parity_corrupt"
        performLongPressDragBetweenTags(sourceTag = "app_slot_01", targetTag = "app_slot_22")
        assertTrue(harness.fakeOsVm.worldState.value.folders.isEmpty())
        assertEquals(1, harness.fakeOsVm.worldState.value.homeGridIcons.getValue("app_01").coordinate.toSlotNumber())
        assertEquals(22, harness.fakeOsVm.worldState.value.homeGridIcons.getValue("slot_22").coordinate.toSlotNumber())
        composeRule.onNodeWithTag("bolted_slot_status_feedback").assertTextEquals("parity_corrupt")
    }

    @Test
    fun fullscreenCartridgeHost_mountsAllFourUnlockedSlotsAndTextFieldStateSavesSimKey() {
        val harness = mountUnlockedCompactOs()

        // Slot 01 (app_01)
        composeRule.onNodeWithTag("app_slot_01").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fullscreen_window_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("app01_pure_black_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_back_button").performClick()
        composeRule.waitForIdle()

        // Slot 02 (app_02 SYS.MIRROR)
        composeRule.onNodeWithTag("app_slot_02").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fullscreen_window_app_02").assertIsDisplayed()
        composeRule.onNodeWithTag("sys_mirror_top_compliance_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("sys_mirror_disclaimer_modal").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_back_button").performClick()
        composeRule.waitForIdle()

        // Slot 03 (app_03 STACK)
        composeRule.onNodeWithTag("app_slot_03").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fullscreen_window_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_back_button").performClick()
        composeRule.waitForIdle()

        // Slot 04 (os_sim_network SIM & Network + Fake OS Settings via TextFieldState)
        composeRule.onNodeWithTag("app_slot_04").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fullscreen_window_os_sim_network").assertIsDisplayed()
        composeRule.onNodeWithTag("sim_settings_screen").assertIsDisplayed()

        // Switch settings tabs and validate SIM key via TextFieldState
        composeRule.onNodeWithTag("settings_tab_os_display").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("os_display_settings_section").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_tab_sim").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("sim_key_input").performScrollTo().performTextInput("power-override-key-7777")
        composeRule.onNodeWithTag("sim_validate_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals("power-override-key-7777", harness.simRepo.loadState().apiKey)
        assertTrue(harness.fakeOsVm.worldState.value.hasCustomApiKeyOverride)
        composeRule.onNodeWithText("SIM").assertIsDisplayed()
    }

    @Test
    fun gestureNavigationBar_rendersWithin24To36DpHeightAndDispatchesMinimizeHomeRecentsAndClose() {
        val harness = mountUnlockedCompactOs()

        val navBounds = composeRule.onNodeWithTag("compact_navigation_bar").fetchSemanticsNode().boundsInRoot
        val navHeightDp = with(composeRule.density) { navBounds.height.toDp() }
        assertTrue(
            "Expected bottom gesture bar height in 24dp..36dp, got $navHeightDp",
            navHeightDp >= 24.dp && navHeightDp <= 36.dp,
        )

        // Open Slot 03 (STACK) Fullscreen
        composeRule.onNodeWithTag("app_slot_03").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fullscreen_window_app_03").assertIsDisplayed()
        assertTrue(harness.fakeOsVm.worldState.value.openWindows.single().isFocused)

        // Minimize via bottom bar -> returns to Home Grid while keeping app_03 in Recents
        composeRule.onNodeWithTag("nav_minimize_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()
        assertEquals(1, harness.fakeOsVm.worldState.value.openWindows.size)
        assertFalse(harness.fakeOsVm.worldState.value.openWindows.single().isFocused)

        // Open Recents static cards and resume app_03
        composeRule.onNodeWithTag("nav_recents_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("compact_recents_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("recent_card_app_03").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fullscreen_window_app_03").assertIsDisplayed()

        // Home gesture pill returns to Home Grid
        composeRule.onNodeWithTag("nav_home_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()

        // Re-focus app_03 and Close via nav_close_button -> removes window completely
        composeRule.onNodeWithTag("app_slot_03").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_close_button").performClick()
        composeRule.waitForIdle()
        assertTrue(harness.fakeOsVm.worldState.value.openWindows.isEmpty())
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()
    }
}
