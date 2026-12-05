package com.chronicsynergy.withorwithoutit

import android.app.Application
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chronicsynergy.withorwithoutit.data.AssetShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.GeminiKeyValidator
import com.chronicsynergy.withorwithoutit.data.NetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.ShellFeedbackController
import com.chronicsynergy.withorwithoutit.data.SimValidationResult
import com.chronicsynergy.withorwithoutit.ui.PhoneShellViewModel
import com.chronicsynergy.withorwithoutit.ui.screens.FakePhoneShellApp
import com.chronicsynergy.withorwithoutit.ui.theme.FakePhoneTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [37], application = Application::class)
class FakePhoneShellUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    private fun buildTestViewModel(
        onlineFlow: MutableStateFlow<Boolean> = MutableStateFlow(true),
        validationResult: SimValidationResult = SimValidationResult.Valid,
    ): PhoneShellViewModel {
        val prefs = InMemorySimPreferencesRepository()
        return PhoneShellViewModel(
            shellConfigDataSource = AssetShellConfigDataSource(context.assets),
            simPreferencesRepository = prefs,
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
        )
    }

    @Test
    fun lockScreen_unlocksToHomeGrid_andEnforcesCloudGateAndStagePlaceholders() {
        val vm = buildTestViewModel()

        composeRule.setContent {
            FakePhoneTheme {
                val state by vm.uiState.collectAsState()
                FakePhoneShellApp(
                    uiState = state,
                    onUnlock = vm::unlockPhone,
                    onLock = vm::lockPhone,
                    onToggleMute = vm::toggleMute,
                    onSlotTapped = vm::onAppSlotTapped,
                    onOpenSimSettings = vm::openSimSettings,
                    onNavigateBackToHome = vm::navigateBackToHome,
                    onValidateSimKey = vm::validateAndSaveSimKey,
                    onRemoveSimKey = vm::removeSimKey,
                )
            }
        }

        // 1. Lock screen displays 18:18 and silent 21 badge
        composeRule.onNodeWithTag("lock_screen").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("18:18").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("21").fetchSemanticsNodes().isNotEmpty())

        // 2. Tap lock screen to enter Home Grid
        composeRule.onNodeWithTag("lock_screen").performClick()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()

        // 3. Verify all 6 slots (including Slot 03 STACK) and labels on Home Grid
        composeRule.onNodeWithTag("app_slot_01").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_02").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_03").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_18").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_21").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_22").assertIsDisplayed()

        composeRule.onNodeWithText("SYS.MIRROR").assertIsDisplayed()
        composeRule.onNodeWithText("STACK").assertIsDisplayed()
        composeRule.onNodeWithText("UPDATING...").assertIsDisplayed()
        composeRule.onNodeWithText("PENDING").assertIsDisplayed()

        // Slot 03 (STACK) opens offline on zero-key free path and returns to Home Grid
        composeRule.onNodeWithTag("app_slot_03").performClick()
        composeRule.onNodeWithTag("stage_ready_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("shell_aurora_backdrop").assertDoesNotExist()
        composeRule.onNodeWithTag("stage_back_button").performClick()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()

        // 4. Tapping locked slots 18, 21 and ghost slot 22 does NOT open any screen or spoiler dialog
        composeRule.onNodeWithTag("app_slot_18").performClick()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("app_slot_21").performClick()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("app_slot_22").performClick()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()

        // 5. Tapping Slot 01 without SIM key displays NO NETWORK SIGNAL screen
        composeRule.onNodeWithTag("app_slot_01").performClick()
        composeRule.onNodeWithTag("no_network_gate_screen").assertIsDisplayed()
        composeRule.onNodeWithText("NO NETWORK SIGNAL — INSERT SIM KEY IN SETTINGS").assertIsDisplayed()

        // 6. Navigate to SIM & Network settings, validate key, return to Home Grid
        composeRule.onNodeWithTag("gate_open_sim_settings_button").performClick()
        composeRule.onNodeWithTag("sim_settings_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("sim_key_input").performTextInput("synthetic-valid-key-0001")
        composeRule.onNodeWithTag("sim_validate_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_back_button").performClick()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()

        // 7. Slot 01 now opens EndReaderApp (ENG-M4) and navigates back cleanly
        composeRule.onNodeWithTag("app_slot_01").performClick()
        composeRule.onNodeWithTag("stage_ready_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("app01_pure_black_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("end_reader_tap_catcher").performClick()
        composeRule.onNodeWithText("Synthetic stream calibration", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("stage_back_button").performClick()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()

        // 8. Slot 02 now opens SYS.MIRROR (ENG-M3) and navigates back cleanly
        composeRule.onNodeWithTag("app_slot_02").performClick()
        composeRule.onNodeWithTag("stage_ready_app_02").assertIsDisplayed()
        composeRule.onNodeWithTag("sys_mirror_top_compliance_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("sys_mirror_disclaimer_modal").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_back_button").performClick()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun expandedDesktopWindow_fillsFullNativeViewportWithZeroPhoneBezel() {
        val vm = buildTestViewModel()

        composeRule.setContent {
            FakePhoneTheme {
                val state by vm.uiState.collectAsState()
                FakePhoneShellApp(
                    uiState = state,
                    onUnlock = vm::unlockPhone,
                    onLock = vm::lockPhone,
                    onToggleMute = vm::toggleMute,
                    onSlotTapped = vm::onAppSlotTapped,
                    onOpenSimSettings = vm::openSimSettings,
                    onNavigateBackToHome = vm::navigateBackToHome,
                    onValidateSimKey = vm::validateAndSaveSimKey,
                    onRemoveSimKey = vm::removeSimKey,
                )
            }
        }

        composeRule.onNodeWithTag("full_viewport_root").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_phone_frame").assertDoesNotExist()
        val rootBounds = composeRule.onNodeWithTag("full_viewport_root").fetchSemanticsNode().boundsInRoot
        assertTrue("Expected full 1280px width on Expanded viewport, got ${rootBounds.width}", rootBounds.width >= 1200f)
        assertTrue("Expected full 800px height on Expanded viewport, got ${rootBounds.height}", rootBounds.height >= 750f)
    }

    @Test
    @Config(qualifiers = "w700dp-h800dp")
    fun mediumFoldableWindow_fillsFullNativeViewportWithZeroPhoneBezel() {
        val vm = buildTestViewModel()

        composeRule.setContent {
            FakePhoneTheme {
                val state by vm.uiState.collectAsState()
                FakePhoneShellApp(
                    uiState = state,
                    onUnlock = vm::unlockPhone,
                    onLock = vm::lockPhone,
                    onToggleMute = vm::toggleMute,
                    onSlotTapped = vm::onAppSlotTapped,
                    onOpenSimSettings = vm::openSimSettings,
                    onNavigateBackToHome = vm::navigateBackToHome,
                    onValidateSimKey = vm::validateAndSaveSimKey,
                    onRemoveSimKey = vm::removeSimKey,
                )
            }
        }

        composeRule.onNodeWithTag("full_viewport_root").assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_phone_frame").assertDoesNotExist()
        val rootBounds = composeRule.onNodeWithTag("full_viewport_root").fetchSemanticsNode().boundsInRoot
        assertTrue("Expected full 700px width on Medium viewport, got ${rootBounds.width}", rootBounds.width >= 680f)
    }
}
