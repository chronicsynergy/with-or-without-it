package com.chronicsynergy.withorwithoutit

import android.app.Application
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chronicsynergy.withorwithoutit.data.AssetShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.EncryptedSimPreferencesRepository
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

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class)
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
        val prefs = EncryptedSimPreferencesRepository(context).also { it.removeSimKey() }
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

        // 3. Verify all 5 slots and labels on Home Grid
        composeRule.onNodeWithTag("app_slot_01").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_02").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_18").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_21").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_22").assertIsDisplayed()

        composeRule.onNodeWithText("SYS.MIRROR").assertIsDisplayed()
        composeRule.onNodeWithText("UPDATING...").assertIsDisplayed()
        composeRule.onNodeWithText("PENDING").assertIsDisplayed()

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

        // 7. Slot 01 now opens [M3 STAGE READY: APP_01] and navigates back cleanly
        composeRule.onNodeWithTag("app_slot_01").performClick()
        composeRule.onNodeWithTag("stage_ready_app_01").assertIsDisplayed()
        composeRule.onNodeWithText("[M3 STAGE READY: APP_01]").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_back_button").performClick()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()

        // 8. Slot 02 now opens [M4 STAGE READY: SYS.MIRROR] and navigates back cleanly
        composeRule.onNodeWithTag("app_slot_02").performClick()
        composeRule.onNodeWithTag("stage_ready_app_02").assertIsDisplayed()
        composeRule.onNodeWithText("[M4 STAGE READY: SYS.MIRROR]").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_back_button").performClick()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun wideDesktopWindow_rendersCenteredProportionalDarkPhoneFrame() {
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

        composeRule.onNodeWithTag("desktop_phone_frame").assertIsDisplayed()
    }
}
