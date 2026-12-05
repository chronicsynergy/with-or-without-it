/**
 * Unit & Compose Robolectric tests for `OsSkinMode.RetroWin95` across all `4` postures
 * (`CompactPhone`, `MediumFoldFlat`, `MediumTabletopHinge`, `ExpandedDesktop`), `INV-02` micro-app
 * interior isolation under `RetroWin95`, and completed Fake OS Settings (`TextFieldState` custom
 * hex/preset `CustomOverride` picker, `OsSkinMode` & `OsThemePolarity` selectors, `DEF-11` release
 * unlock gate, `ExpressiveTuningConfig` persistence, global Mute, and permanent `INV-04` plain-English
 * AI/ARG Disclaimer + `/report` modal).
 *
 * Attribution:
 * - Jetpack Compose UI Testing (`createComposeRule`, `SemanticsMatcher`), Material 3, and
 *   Foundation `TextFieldState`:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - Robolectric Android Unit Testing Framework:
 *   Copyright (C) Robolectric Contributors, MIT License (`https://robolectric.org/`).
 */
package com.chronicsynergy.withorwithoutit

import android.app.Application
import android.content.Context
import android.graphics.Color as AndroidColor
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chronicsynergy.withorwithoutit.data.AssetShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.GeminiKeyValidator
import com.chronicsynergy.withorwithoutit.data.NetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.ShellFeedbackController
import com.chronicsynergy.withorwithoutit.data.SimValidationResult
import com.chronicsynergy.withorwithoutit.os.DevicePosture
import com.chronicsynergy.withorwithoutit.os.ExpressiveTuningConfig
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsViewModel
import com.chronicsynergy.withorwithoutit.os.InMemoryArgPersistenceRepository
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.OsThemePolarity
import com.chronicsynergy.withorwithoutit.ui.PhoneShellViewModel
import com.chronicsynergy.withorwithoutit.ui.expressive.HazeGlassActiveSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.expressive.Win95BevelSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.DesktopClientBgArgbSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.FakePhoneShellApp
import com.chronicsynergy.withorwithoutit.ui.screens.RootWallpaperBgArgbSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.RetroWin95Typography
import com.chronicsynergy.withorwithoutit.ui.theme.formatArgbAsHex
import com.chronicsynergy.withorwithoutit.ui.theme.parseCustomHexArgbOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
class RetroWin95AndSettingsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    private data class ShellHarness(
        val shellVm: PhoneShellViewModel,
        val fakeOsVm: FakeOsViewModel,
        val repo: InMemoryArgPersistenceRepository,
    )

    private fun mountShell(
        posture: DevicePosture = DevicePosture.CompactPhone,
        skinMode: OsSkinMode = OsSkinMode.WhiteLightExpressive,
        isDebugBuild: Boolean = true,
        unlockHome: Boolean = true,
    ): ShellHarness {
        val repo = InMemoryArgPersistenceRepository()
        val fakeOsVm = FakeOsViewModel(
            persistenceRepository = repo,
            savedStateHandle = SavedStateHandle(),
        )
        runBlocking {
            fakeOsVm.setSkinMode(skinMode)
        }
        fakeOsVm.updatePosture(posture, hingeAngleDegrees = if (posture == DevicePosture.MediumTabletopHinge) 110f else 180f)

        val onlineFlow = MutableStateFlow(true)
        val shellVm = PhoneShellViewModel(
            shellConfigDataSource = AssetShellConfigDataSource(context.assets),
            simPreferencesRepository = InMemorySimPreferencesRepository(),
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
        if (unlockHome) {
            shellVm.unlockPhone()
        }

        composeRule.setContent {
            val uiState by shellVm.uiState.collectAsState()
            val worldState by fakeOsVm.worldState.collectAsState()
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
                osWorldState = worldState,
                fakeOsViewModel = fakeOsVm,
            )
        }
        composeRule.waitForIdle()
        return ShellHarness(shellVm, fakeOsVm, repo)
    }

    private fun assertZeroHazeBlurActive(excludeIsolatedStackMicroApp: Boolean = false) {
        val baseMatcher = SemanticsMatcher.expectValue(HazeGlassActiveSemanticsKey, true)
        val matcher = if (excludeIsolatedStackMicroApp) {
            baseMatcher.and(!hasAnyAncestor(hasTestTag("stage_ready_app_03")))
        } else {
            baseMatcher
        }
        val activeHazeNodes = composeRule.onAllNodes(
            matcher,
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        assertEquals("RetroWin95 must disable 100% of Fake OS Umbrella Haze blur surfaces", 0, activeHazeNodes.size)
    }

    private fun assertWin95BevelsPresent() {
        val beveledNodes = composeRule.onAllNodes(
            SemanticsMatcher.expectValue(Win95BevelSemanticsKey, true),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        assertTrue("RetroWin95 must render beveled #FFFFFF/#808080/#000000 Canvas chrome", beveledNodes.isNotEmpty())
    }

    @Test
    fun retroWin95_rendersTealDesktopSilverBevelsStartBarPixelFontAndZeroHazeOnCompactPhone() {
        mountShell(posture = DevicePosture.CompactPhone, skinMode = OsSkinMode.RetroWin95)

        val rootBg = composeRule.onNodeWithTag("full_viewport_root")
            .fetchSemanticsNode().config.getOrNull(RootWallpaperBgArgbSemanticsKey)
        assertEquals(0xFF008080.toInt(), rootBg)
        assertEquals(AppFontFamilies.Pixel, RetroWin95Typography.bodyMedium.fontFamily)

        composeRule.onNodeWithTag("shell_aurora_backdrop").assertDoesNotExist()
        composeRule.onNodeWithTag("win95_compact_taskbar").assertIsDisplayed()
        composeRule.onNodeWithText("START").assertIsDisplayed()
        assertWin95BevelsPresent()
        assertZeroHazeBlurActive()
    }

    @Test
    fun retroWin95_rendersFullSkinAcrossMediumFoldFlatAndMediumTabletopHingeWithZeroHaze() {
        val harness = mountShell(posture = DevicePosture.MediumFoldFlat, skinMode = OsSkinMode.RetroWin95)

        val rootBg = composeRule.onNodeWithTag("full_viewport_root")
            .fetchSemanticsNode().config.getOrNull(RootWallpaperBgArgbSemanticsKey)
        assertEquals(0xFF008080.toInt(), rootBg)
        composeRule.onNodeWithTag("medium_floating_toolbar_dock").assertIsDisplayed()
        composeRule.onNodeWithTag("dock_home_button").assertIsDisplayed()
        composeRule.onNodeWithText("START").assertIsDisplayed()
        assertWin95BevelsPresent()
        assertZeroHazeBlurActive()

        // Fold into MediumTabletopHinge posture and verify Win95 skin + zero Haze continuity
        composeRule.runOnIdle {
            harness.fakeOsVm.updatePosture(DevicePosture.MediumTabletopHinge, hingeAngleDegrees = 110f)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("medium_tabletop_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("tabletop_floating_toolbar").assertIsDisplayed()
        assertWin95BevelsPresent()
        assertZeroHazeBlurActive()
    }

    @Test
    fun retroWin95_rendersFullSkinOnExpandedDesktopAndPreservesInv02MicroAppIsolation() {
        val harness = mountShell(posture = DevicePosture.ExpandedDesktop, skinMode = OsSkinMode.RetroWin95)

        composeRule.runOnIdle {
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_02)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_03)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_SIM_NETWORK)
        }
        composeRule.waitForIdle()

        val rootBg = composeRule.onNodeWithTag("full_viewport_root")
            .fetchSemanticsNode().config.getOrNull(RootWallpaperBgArgbSemanticsKey)
        assertEquals(0xFF008080.toInt(), rootBg)
        composeRule.onNodeWithTag("desktop_floating_dock").assertIsDisplayed()
        composeRule.onNodeWithText("START").assertIsDisplayed()
        assertWin95BevelsPresent()
        assertZeroHazeBlurActive(excludeIsolatedStackMicroApp = true)

        // INV-02: STACK (`app_03`) retains its isolated 0%-saturation greyscale Haze 2.1.0 glass
        val stackIsolatedHazeNodes = composeRule.onAllNodes(
            SemanticsMatcher.expectValue(HazeGlassActiveSemanticsKey, true)
                .and(hasAnyAncestor(hasTestTag("stage_ready_app_03"))),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        assertTrue("STACK must retain isolated greyscale Haze glass under RetroWin95", stackIsolatedHazeNodes.isNotEmpty())

        // INV-02: Micro-apps ignore RetroWin95 skin bleed inside their client interiors
        val app01Argb = composeRule.onNodeWithTag("desktop_window_client_app_01")
            .fetchSemanticsNode().config.getOrNull(DesktopClientBgArgbSemanticsKey)
        val app02Argb = composeRule.onNodeWithTag("desktop_window_client_app_02")
            .fetchSemanticsNode().config.getOrNull(DesktopClientBgArgbSemanticsKey)
        val app03Argb = composeRule.onNodeWithTag("desktop_window_client_app_03")
            .fetchSemanticsNode().config.getOrNull(DesktopClientBgArgbSemanticsKey)
        val settingsArgb = composeRule.onNodeWithTag("desktop_window_client_os_sim_network")
            .fetchSemanticsNode().config.getOrNull(DesktopClientBgArgbSemanticsKey)

        assertEquals(AndroidColor.BLACK, app01Argb)
        assertEquals(AndroidColor.BLACK, app02Argb)
        assertEquals(0xFF0A0A0C.toInt(), app03Argb)
        assertEquals(0xFFC0C0C0.toInt(), settingsArgb)
    }

    @Test
    fun fakeOsSettings_customHexTextFieldStateAndPresetSwatchesUpdateCustomOverridePolarity() {
        assertEquals(0xFFFF5533.toInt(), parseCustomHexArgbOrNull("#FF5533"))
        assertEquals(0xFFFF5533.toInt(), parseCustomHexArgbOrNull("ff5533"))
        assertNull(parseCustomHexArgbOrNull("not-a-hex"))
        assertEquals("#FF5533", formatArgbAsHex(0xFFFF5533.toInt()))

        val harness = mountShell(posture = DevicePosture.CompactPhone, skinMode = OsSkinMode.WhiteLightExpressive)

        composeRule.onNodeWithTag("dock_sim_settings_button").performClick()
        composeRule.onNodeWithTag("settings_tab_os_display").performClick()
        composeRule.waitForIdle()

        // Apply invalid hex -> validation message shown, polarity not changed to invalid
        composeRule.onNodeWithTag("settings_custom_hex_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("settings_custom_hex_input").performTextInput("ZZZZZZ")
        composeRule.onNodeWithTag("settings_apply_custom_hex_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_custom_hex_status").performScrollTo().assertIsDisplayed()

        // Apply valid custom hex -> OsThemePolarity.CustomOverride updates cleanly
        composeRule.onNodeWithTag("settings_custom_hex_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("settings_custom_hex_input").performTextInput("#FF5533")
        composeRule.onNodeWithTag("settings_apply_custom_hex_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(
            OsThemePolarity.CustomOverride(0xFFFF5533.toInt()),
            harness.fakeOsVm.worldState.value.themePolarity,
        )

        // Tap preset swatch -> updates CustomOverride to preset ARGB
        composeRule.onNodeWithTag("settings_custom_preset_violet").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(
            OsThemePolarity.CustomOverride(0xFFA882FF.toInt()),
            harness.fakeOsVm.worldState.value.themePolarity,
        )
    }

    @Test
    fun fakeOsSettings_skinModeSelectorEnforcesDef11ReleaseLockUntilUnlockFlagIsSet() {
        val harness = mountShell(
            posture = DevicePosture.CompactPhone,
            skinMode = OsSkinMode.WhiteLightExpressive,
            isDebugBuild = false,
        )

        composeRule.onNodeWithTag("dock_sim_settings_button").performClick()
        composeRule.onNodeWithTag("settings_tab_os_display").performClick()
        composeRule.waitForIdle()

        // DEF-11: Release build without unlock flag disables RetroWin95 button
        composeRule.onNodeWithTag("settings_skin_win95").assertIsNotEnabled()
        assertEquals(OsSkinMode.WhiteLightExpressive, harness.fakeOsVm.worldState.value.skinMode)

        // Setting the cartridge unlock flag enables RetroWin95 selection in release mode
        composeRule.runOnIdle {
            runBlocking {
                harness.fakeOsVm.setCartridgeFlag(FakeOsViewModel.FLAG_UNLOCK_RETRO_WIN95, "true")
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_skin_win95").assertIsEnabled().performClick()
        composeRule.waitForIdle()
        assertEquals(OsSkinMode.RetroWin95, harness.fakeOsVm.worldState.value.skinMode)
    }

    @Test
    fun fakeOsSettings_expressiveTuningControlsAndResetPersistToRepository() {
        val harness = mountShell(posture = DevicePosture.CompactPhone, skinMode = OsSkinMode.WhiteLightExpressive)

        composeRule.onNodeWithTag("dock_sim_settings_button").performClick()
        composeRule.onNodeWithTag("settings_tab_os_display").performClick()
        composeRule.waitForIdle()

        val initialBlur = harness.fakeOsVm.worldState.value.expressiveTuning.backdropBlurRadiusDp
        composeRule.onNodeWithTag("settings_tuning_blur_inc").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_tuning_pointer_inc").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_tuning_ignition_inc").performScrollTo().performClick()
        composeRule.waitForIdle()

        val updated = harness.fakeOsVm.worldState.value.expressiveTuning
        assertEquals(initialBlur + 4f, updated.backdropBlurRadiusDp, 0.01f)
        assertTrue(updated.pointerFieldIntensity > ExpressiveTuningConfig().pointerFieldIntensity)
        assertTrue(updated.whiteLightIgnitionGain > ExpressiveTuningConfig().whiteLightIgnitionGain)

        // Verify persisted to ArgPersistenceRepository
        val persisted = runBlocking { harness.repo.reload() }
        assertEquals(updated.backdropBlurRadiusDp, persisted.expressiveTuning.backdropBlurRadiusDp, 0.01f)

        // Reset tuning restores defaults
        composeRule.onNodeWithTag("settings_tuning_reset_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(ExpressiveTuningConfig(), harness.fakeOsVm.worldState.value.expressiveTuning)
    }

    @Test
    fun fakeOsSettings_globalMuteToggleSynchronizesShellAndOsWorldState() {
        val harness = mountShell(posture = DevicePosture.CompactPhone, skinMode = OsSkinMode.WhiteLightExpressive)

        composeRule.onNodeWithTag("dock_sim_settings_button").performClick()
        composeRule.waitForIdle()
        assertFalse(harness.shellVm.uiState.value.isMuted)
        assertFalse(harness.fakeOsVm.worldState.value.isMuted)

        composeRule.onNodeWithTag("settings_mute_switch").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(harness.shellVm.uiState.value.isMuted)
        assertTrue(harness.fakeOsVm.worldState.value.isMuted)
    }

    @Test
    fun fakeOsSettings_permanentInv04AiDisclaimerAndReportModalWorkAcrossTabs() {
        val harness = mountShell(posture = DevicePosture.CompactPhone, skinMode = OsSkinMode.WhiteLightExpressive)

        composeRule.onNodeWithTag("dock_sim_settings_button").performClick()
        composeRule.waitForIdle()

        // Accessible from SIM OVERRIDE tab
        composeRule.onNodeWithTag("settings_open_ai_disclaimer_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_ai_disclaimer_modal").assertIsDisplayed()

        // Acknowledge disclaimer -> persists to FakeOsWorldState
        assertFalse(harness.fakeOsVm.worldState.value.sysMirrorDisclaimerAccepted)
        composeRule.onNodeWithTag("settings_acknowledge_disclaimer_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(harness.fakeOsVm.worldState.value.sysMirrorDisclaimerAccepted)

        // Submit /report note via TextFieldState -> confirmation displayed & counter incremented
        composeRule.onNodeWithTag("settings_report_input").performScrollTo().performTextInput("unexpected terminal loop")
        composeRule.onNodeWithTag("settings_submit_report_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_report_confirmation", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        assertEquals(
            "1",
            harness.fakeOsVm.worldState.value.cartridgeFlags[FakeOsViewModel.FLAG_LOCAL_AI_REPORTS_COUNT],
        )

        // Close modal, switch to OS DISPLAY tab, and confirm disclaimer button remains accessible
        composeRule.onNodeWithTag("settings_close_ai_disclaimer_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_ai_disclaimer_modal").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_tab_os_display").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_open_ai_disclaimer_button").performScrollTo().assertIsDisplayed()
    }
}
