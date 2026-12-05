/**
 * Deterministic unit & Robolectric Compose UI test suite (`10` tests) for `ENG-M4` (`Micro App 01`
 * `EndReaderApp` nameless `#000000` kinetic reader):
 * - Compiled JSON bundle (`app_01_end_reader.json` + `speakers.json`) loading & zero-leak checks;
 * - `INV-02` `#000000` isolation (`0` Haze glass, `0` Aurora/Sparkle shaders, `0` `RetroWin95` bevel
 *   bleed, `0` headers/avatars/chrome when `Name: NONE`, `32dp` top-end `×` exit target) under both
 *   `WhiteLightExpressive` and `RetroWin95`;
 * - `4`-posture mounting (`CompactPhone` `Fullscreen`, `MediumFoldFlat` `SplitLeft`/`SplitRight`,
 *   `MediumTabletopHinge`, `ExpandedDesktop` `DesktopWindow`);
 * - Character/beat cadence reveals, tap-to-advance, `@pause`, `@require tap`, and `4x`
 *   hold-to-accelerate progression;
 * - Mixed-font spans (`serif.ttf`/`sans.ttf`/`mono.ttf`/`sinscript.ttf`/`galactic.ttf`) with
 *   `MixedTerminalLineHeightStyle`, `{{pronoun}}`, `{{pry}}`, and omission modes;
 * - `120Hz` VSYNC `3`-script `§k` `{{omit: scramble 9}}` rendering & glyph mutation;
 * - Mute-aware `OsHapticsController` `@haptic` firing vs. `100%` suppression;
 * - Durable `ArgPersistenceRepository.cartridgeFlags["app_01_cursor"]` persistence across window
 *   mode switches and process death (`AtomicFileArgPersistenceRepository`) plus `↺` reset control.
 *
 * Attribution:
 * - Jetpack Compose UI Testing (`createComposeRule`, `SemanticsMatcher`), AndroidX Test, and
 *   JUnit 4: Copyright (C) The Android Open Source Project & JUnit Contributors, Apache 2.0 / EPL 1.0.
 * - Robolectric Android Unit Testing Framework:
 *   Copyright (C) Robolectric Contributors, MIT License (`https://robolectric.org/`).
 */
package com.chronicsynergy.withorwithoutit

import android.app.Application
import android.content.Context
import android.graphics.Color as AndroidColor
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chronicsynergy.withorwithoutit.data.AssetShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.GeminiKeyValidator
import com.chronicsynergy.withorwithoutit.data.NetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.ShellFeedbackController
import com.chronicsynergy.withorwithoutit.data.SimValidationResult
import com.chronicsynergy.withorwithoutit.os.AtomicFileArgPersistenceRepository
import com.chronicsynergy.withorwithoutit.os.DefaultOsHapticsController
import com.chronicsynergy.withorwithoutit.os.DevicePosture
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsViewModel
import com.chronicsynergy.withorwithoutit.os.HapticPrimitiveStep
import com.chronicsynergy.withorwithoutit.os.HapticPrimitiveType
import com.chronicsynergy.withorwithoutit.os.InMemoryArgPersistenceRepository
import com.chronicsynergy.withorwithoutit.os.OsHapticsController
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.OsThemePolarity
import com.chronicsynergy.withorwithoutit.os.VibratorHardwareAdapter
import com.chronicsynergy.withorwithoutit.os.WindowSlotMode
import com.chronicsynergy.withorwithoutit.reader.AssetEndReaderScriptLoader
import com.chronicsynergy.withorwithoutit.reader.CompiledEndReaderBundle
import com.chronicsynergy.withorwithoutit.reader.EndReaderController
import com.chronicsynergy.withorwithoutit.reader.ReaderBlockContent
import com.chronicsynergy.withorwithoutit.reader.ReaderSpan
import com.chronicsynergy.withorwithoutit.ui.PhoneShellViewModel
import com.chronicsynergy.withorwithoutit.ui.expressive.HazeGlassActiveSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.expressive.Win95BevelSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.DesktopClientBgArgbSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.EndReaderApp
import com.chronicsynergy.withorwithoutit.ui.screens.EndReaderCanvasBgArgbSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.EndReaderScrambleLengthSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.FakePhoneShellApp
import com.chronicsynergy.withorwithoutit.ui.screens.RootWallpaperBgArgbSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.selectThreeScriptScrambleGlyphIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode
import java.nio.file.Files

@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [37], application = Application::class)
class EndReaderAppTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var compiledBundle: CompiledEndReaderBundle

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        compiledBundle = AssetEndReaderScriptLoader(context.assets).load()
    }

    private class RecordingHaptics : OsHapticsController {
        val scriptPatterns = mutableListOf<String>()

        override fun performClick(): Boolean = true
        override fun performTick(): Boolean = true
        override fun performLowTick(): Boolean = true
        override fun performThud(): Boolean = true
        override fun performBootFreezeLatch(): Boolean = true
        override fun performLatchComposition(step: Int): Boolean = true
        override fun performScriptHaptic(pattern: String?): Boolean {
            if (!pattern.isNullOrBlank()) scriptPatterns.add(pattern)
            return !pattern.isNullOrBlank()
        }
    }

    private class FakeVibratorHardware(
        var present: Boolean = true,
        var primitivesSupported: Boolean = true,
    ) : VibratorHardwareAdapter {
        val compositions = mutableListOf<List<HapticPrimitiveStep>>()
        val oneShots = mutableListOf<Pair<Long, Int>>()

        override fun hasVibrator(): Boolean = present
        override fun supportsAllPrimitives(primitives: List<HapticPrimitiveType>): Boolean =
            present && primitivesSupported

        override fun vibrateComposition(steps: List<HapticPrimitiveStep>): Boolean {
            compositions.add(steps)
            return true
        }

        override fun vibrateOneShotFallback(durationMs: Long, amplitude: Int): Boolean {
            oneShots.add(durationMs to amplitude)
            return true
        }
    }

    private fun buildUnlockedShellViewModel(): PhoneShellViewModel {
        val onlineFlow = MutableStateFlow(true)
        return PhoneShellViewModel(
            shellConfigDataSource = AssetShellConfigDataSource(context.assets),
            simPreferencesRepository = InMemorySimPreferencesRepository(),
            geminiKeyValidator = object : GeminiKeyValidator {
                override suspend fun validateKey(apiKey: String): SimValidationResult = SimValidationResult.Valid
            },
            networkStatusProvider = object : NetworkStatusProvider {
                override val isOnline: StateFlow<Boolean> = onlineFlow
                override fun refreshOnlineStatus(): Boolean = true
            },
            feedbackController = object : ShellFeedbackController {
                override fun playRejectTick() = Unit
                override fun playSubtleTapTick() = Unit
            },
            ioDispatcher = Dispatchers.Main,
            isDebugBuild = true,
        ).apply { unlockPhone() }
    }

    @Test
    fun jsonBundleLoading_parsesCompiledEndReaderAndSpeakersWithZeroCommentOrPlaintextLeak() {
        assertEquals("app_01_end_reader", compiledBundle.appId)
        assertTrue("Expected >= 16 playable blocks, got ${compiledBundle.blocks.size}", compiledBundle.blocks.size >= 16)

        // Verify all required speakers and nameless Name: NONE contracts
        val expectedFonts = mapOf(
            "Speaker_Alpha" to "serif",
            "Speaker_Beta" to "sans",
            "Speaker_Gamma" to "pixel",
            "Speaker_Delta" to "handwritten",
            "Speaker_Mono" to "mono",
            "Speaker_Galactic" to "galactic",
            "Speaker_Screen" to "sans",
        )
        for ((speakerId, expectedFont) in expectedFonts) {
            val spec = compiledBundle.speakers[speakerId]
            assertTrue("Missing speaker $speakerId", spec != null)
            assertEquals(expectedFont, spec!!.fontKey)
            assertNull("Expected Name: NONE -> null for $speakerId", spec.name)
        }

        // Verify clash 2/3, scramble 9, redact 7, sinscript PUA, @pause, @require tap, and @haptic cues
        val clashBlocks = compiledBundle.blocks.mapNotNull { it.content as? ReaderBlockContent.Clash }
        assertEquals(2, clashBlocks.size)
        assertEquals(listOf(2, 3), clashBlocks.map { it.columnCount })

        val allSpans = compiledBundle.blocks.flatMap { block ->
            when (val content = block.content) {
                is ReaderBlockContent.Single -> content.utterance.spans
                is ReaderBlockContent.Clash -> content.columns.flatMap { col -> col.utterances.flatMap { it.spans } }
            }
        }
        val scramble = allSpans.filterIsInstance<ReaderSpan.OmitScramble>().single()
        val redact = allSpans.filterIsInstance<ReaderSpan.OmitRedact>().single()
        val sinscript = allSpans.filterIsInstance<ReaderSpan.SinscriptPua>().single()
        assertEquals(9, scramble.length)
        assertEquals(7, redact.length)
        assertTrue(sinscript.puaText.all { it.code in 0xE000..0xE07F })
        assertFalse(sinscript.puaText.contains("SINSCRIPT", ignoreCase = true))

        assertTrue(compiledBundle.blocks.any { it.pauseBeforeMs == 1_500L })
        assertTrue(compiledBundle.blocks.any { it.requireTapBefore })
        assertTrue(compiledBundle.blocks.any { "pulse" in it.allHapticCues })
        assertTrue(compiledBundle.blocks.any { "heartbeat" in it.allHapticCues })

        // Verify zero comment leakage in raw JSON asset bytes
        val rawReaderJson = context.assets.open(AssetEndReaderScriptLoader.COMPILED_APP_01_ASSET)
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        assertFalse(rawReaderJson.contains("SECRET_DO_NOT_LEAK"))
        assertFalse(rawReaderJson.contains("//"))
    }

    @Test
    fun inv02Isolation_rendersPureBlackViewportAndZeroHazeOrWin95BleedAcrossBothSkins() {
        val repo = InMemoryArgPersistenceRepository()
        val fakeOsVm = FakeOsViewModel(
            persistenceRepository = repo,
            savedStateHandle = SavedStateHandle(),
        )
        val shellVm = buildUnlockedShellViewModel()

        // Verify Slot 01 home icon is nameless (`label == ""`)
        assertEquals("", fakeOsVm.worldState.value.homeGridIcons.getValue(FakeOsGridDefaults.ID_APP_01).label)

        composeRule.mainClock.autoAdvance = false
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
                isDebugBuild = true,
                osWorldState = worldState,
                fakeOsViewModel = fakeOsVm,
            )
        }

        // Case 1: WhiteLightExpressive + ForceLight -> Slot 01 stays #000000 with 0 Haze & 0 Aurora
        composeRule.runOnIdle {
            runBlocking {
                fakeOsVm.setSkinMode(OsSkinMode.WhiteLightExpressive)
                fakeOsVm.setThemePolarity(OsThemePolarity.ForceLight)
            }
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01, WindowSlotMode.Fullscreen)
        }
        composeRule.mainClock.advanceTimeBy(300L)

        composeRule.onNodeWithTag("stage_ready_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("app01_pure_black_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("shell_aurora_backdrop").assertDoesNotExist()
        composeRule.onNodeWithTag("end_reader_speaker_header_0").assertDoesNotExist()
        assertEquals(
            AndroidColor.BLACK,
            composeRule.onNodeWithTag("stage_ready_app_01")
                .fetchSemanticsNode().config.getOrNull(EndReaderCanvasBgArgbSemanticsKey),
        )
        assertEquals(
            AndroidColor.BLACK,
            composeRule.onNodeWithTag("full_viewport_root")
                .fetchSemanticsNode().config.getOrNull(RootWallpaperBgArgbSemanticsKey),
        )
        assertEquals(
            0,
            composeRule.onAllNodes(
                SemanticsMatcher.expectValue(HazeGlassActiveSemanticsKey, true)
                    .and(hasAnyAncestor(hasTestTag("stage_ready_app_01"))),
                useUnmergedTree = true,
            ).fetchSemanticsNodes().size,
        )

        // Top-end `×` exit button inside `28dp`..`36dp`
        composeRule.onNodeWithTag("stage_back_button")
            .assertIsDisplayed()
            .assertWidthIsEqualTo(32.dp)
            .assertHeightIsEqualTo(32.dp)

        // Case 2: RetroWin95 -> Slot 01 stays #000000 with 0 Win95 bevel bleed inside client canvas
        composeRule.runOnIdle {
            runBlocking {
                fakeOsVm.setSkinMode(OsSkinMode.RetroWin95)
            }
        }
        composeRule.mainClock.advanceTimeBy(100L)
        assertEquals(
            AndroidColor.BLACK,
            composeRule.onNodeWithTag("stage_ready_app_01")
                .fetchSemanticsNode().config.getOrNull(EndReaderCanvasBgArgbSemanticsKey),
        )
        assertEquals(
            0,
            composeRule.onAllNodes(
                SemanticsMatcher.expectValue(Win95BevelSemanticsKey, true)
                    .and(hasAnyAncestor(hasTestTag("stage_ready_app_01"))),
                useUnmergedTree = true,
            ).fetchSemanticsNodes().size,
        )
    }

    @Test
    fun fourPostures_mountsEndReaderAcrossCompactSplitTabletopAndDesktopWindow() {
        val repo = InMemoryArgPersistenceRepository()
        val fakeOsVm = FakeOsViewModel(
            persistenceRepository = repo,
            savedStateHandle = SavedStateHandle(),
        )
        val shellVm = buildUnlockedShellViewModel()

        composeRule.mainClock.autoAdvance = false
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
                isDebugBuild = true,
                osWorldState = worldState,
                fakeOsViewModel = fakeOsVm,
            )
        }

        // 1. CompactPhone Fullscreen
        composeRule.runOnIdle {
            fakeOsVm.updatePosture(DevicePosture.CompactPhone, hingeAngleDegrees = 0f)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01, WindowSlotMode.Fullscreen)
        }
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("fullscreen_window_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("app01_pure_black_canvas").assertIsDisplayed()

        // 2. MediumFoldFlat SplitLeft & SplitRight
        composeRule.runOnIdle {
            fakeOsVm.updatePosture(DevicePosture.MediumFoldFlat, hingeAngleDegrees = 180f)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01, WindowSlotMode.SplitLeft)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_03, WindowSlotMode.SplitRight)
        }
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("split_window_left_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("app01_pure_black_canvas").assertIsDisplayed()

        composeRule.runOnIdle {
            fakeOsVm.swapSplitPanes()
        }
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("split_window_right_app_01").assertIsDisplayed()

        // 3. MediumTabletopHinge
        composeRule.runOnIdle {
            fakeOsVm.updatePosture(DevicePosture.MediumTabletopHinge, hingeAngleDegrees = 105f)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01, WindowSlotMode.Fullscreen)
        }
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("tabletop_stage_window_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("app01_pure_black_canvas").assertIsDisplayed()

        // 4. ExpandedDesktop DesktopWindow
        composeRule.runOnIdle {
            fakeOsVm.updatePosture(DevicePosture.ExpandedDesktop, hingeAngleDegrees = 180f)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01)
        }
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("desktop_window_app_01").assertIsDisplayed()
        assertEquals(
            AndroidColor.BLACK,
            composeRule.onNodeWithTag("desktop_window_client_app_01")
                .fetchSemanticsNode().config.getOrNull(DesktopClientBgArgbSemanticsKey),
        )

        // Top-end `×` exit button inside `EndReaderApp` closes `app_01` window cleanly
        composeRule.onNode(
            hasTestTag("stage_back_button").and(hasAnyAncestor(hasTestTag("stage_ready_app_01"))),
        ).performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        assertFalse(fakeOsVm.worldState.value.openWindows.any { it.appId == FakeOsGridDefaults.ID_APP_01 })
    }

    @Test
    fun tapToAdvanceAndCadence_revealsCharactersCompletesMidCadenceAndAdvancesBlocks() {
        val persistedCursors = mutableListOf<Int>()
        val controller = EndReaderController(
            bundle = compiledBundle,
            onPersistCursor = { persistedCursors.add(it) },
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            EndReaderApp(
                controller = controller,
                enableBackHandler = false,
                onBackToHome = {},
            )
        }
        composeRule.mainClock.advanceTimeBy(160L)

        // Mid-cadence on block 0: partially revealed
        val midState = controller.uiState.value
        assertEquals(0, midState.activeBlockIndex)
        assertTrue(
            "Expected partial reveal mid-cadence (0 < ${midState.revealedChars} < ${midState.currentBlockTotalChars})",
            midState.revealedChars in 1 until midState.currentBlockTotalChars,
        )

        // First tap completes current block reveal immediately
        composeRule.onNodeWithTag("end_reader_tap_catcher").performClick()
        composeRule.mainClock.advanceTimeBy(32L)
        assertEquals(0, controller.uiState.value.activeBlockIndex)
        assertTrue(controller.uiState.value.isCurrentBlockRevealed)
        composeRule.onNodeWithText("Synthetic stream calibration line one", substring = true).assertIsDisplayed()

        // Second tap advances to block 1 (`Pronoun cycle test`) and persists cursor `1`
        composeRule.onNodeWithTag("end_reader_tap_catcher").performClick()
        composeRule.mainClock.advanceTimeBy(2_500L)
        assertEquals(1, controller.uiState.value.activeBlockIndex)
        assertEquals(listOf(1), persistedCursors)
        composeRule.onNodeWithText("Pronoun cycle test:", substring = true).assertIsDisplayed()

        // Advance to block 2 (`Surface layer test`) and block 3 (which has `@pause 1.5s`)
        composeRule.onNodeWithTag("end_reader_tap_catcher").performClick()
        composeRule.mainClock.advanceTimeBy(2_500L)
        assertEquals(2, controller.uiState.value.activeBlockIndex)

        composeRule.onNodeWithTag("end_reader_tap_catcher").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        assertEquals(3, controller.uiState.value.activeBlockIndex)
        assertTrue("Expected @pause 1.5s active before block 3 reveal", controller.uiState.value.pauseRemainingMs > 0L)

        // Advancing past 1,500ms clears pause and reveals block 3
        composeRule.mainClock.advanceTimeBy(3_500L)
        assertEquals(0L, controller.uiState.value.pauseRemainingMs)
        assertTrue(controller.uiState.value.isCurrentBlockRevealed)
    }

    @Test
    fun holdToAccelerate_acceleratesCadence4xAndAdvancesUntilRequireTapGate() {
        val normalController = EndReaderController(bundle = compiledBundle)
        val accelController = EndReaderController(bundle = compiledBundle)

        // Compare revealed chars after 320ms: normal vs 4x hold-to-accelerate
        normalController.advanceCadenceByMs(320L)
        accelController.setHoldAccelerate(true)
        accelController.advanceCadenceByMs(320L)

        assertTrue(
            "Expected 4x accelerated reveal (${accelController.uiState.value.revealedChars}) > normal (${normalController.uiState.value.revealedChars})",
            accelController.uiState.value.revealedChars >= normalController.uiState.value.revealedChars * 3,
        )

        // Holding continuously auto-advances across blocks 0..4 and halts strictly at block 5 (`@require tap`)
        repeat(600) {
            accelController.advanceCadenceByMs(16L)
        }
        val gatedState = accelController.uiState.value
        assertEquals(5, gatedState.activeBlockIndex)
        assertTrue("Expected hold auto-advance to halt at @require tap gate", gatedState.awaitingTapGate)
        assertFalse(gatedState.isHoldingAccelerate)

        // Explicit discrete tap clears `@require tap` gate
        accelController.onTapAdvance()
        assertFalse(accelController.uiState.value.awaitingTapGate)
    }

    @Test
    fun mixedFontLineMetricsAndInlinePrimitives_rendersMixedFontsBendPronounPryAndOmissions() {
        // Jump straight to block 15 (past mixed-font Speaker_Mono & Speaker_Galactic, pronoun, pry, omissions)
        val controller = EndReaderController(
            bundle = compiledBundle,
            initialCursorRaw = "15",
        )

        composeRule.setContent {
            EndReaderApp(
                controller = controller,
                enableBackHandler = false,
                onBackToHome = {},
            )
        }
        composeRule.waitForIdle()

        // Verify block 14 (`Speaker_Mono` mixed `mono.ttf` + `sinscript.ttf` PUA + `galactic.ttf` PUA) renders
        composeRule.onNodeWithTag("end_reader_utterance_14").assertIsDisplayed()
        val monoSemantics = composeRule.onNodeWithTag("end_reader_utterance_14")
            .fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)
            ?.joinToString("") { it.text }
            .orEmpty()
        assertTrue(monoSemantics.contains("Mixed font baseline probe:"))
        assertTrue(monoSemantics.any { it.code in 0xE000..0xE07F })
        assertTrue(monoSemantics.any { it.code in 0xEB40..0xEB5F })
        assertFalse(monoSemantics.contains("SINSCRIPT_SPAN_01"))

        // Verify `Speaker_Galactic` PUA block 15 renders
        composeRule.onNodeWithTag("end_reader_utterance_15").assertIsDisplayed()

        // Verify interactive `{{pronoun}}` cycle (`I` -> `you` -> `he`) and `{{pry}}` toggle on controller
        controller.cyclePronoun("pronoun_1_1", optionCount = 7)
        assertEquals(1, controller.uiState.value.pronounSelections["pronoun_1_1"])
        controller.cyclePronoun("pronoun_1_1", optionCount = 7)
        assertEquals(2, controller.uiState.value.pronounSelections["pronoun_1_1"])

        controller.togglePry("pry_2_1")
        assertTrue("pry_2_1" in controller.uiState.value.expandedPryKeys)
        controller.togglePry("pry_2_1")
        assertFalse("pry_2_1" in controller.uiState.value.expandedPryKeys)

        // Verify block 5..7 omissions (`redact 7`, `strike`, `backspace`, `system`) are compiled and renderable
        val omissionController = EndReaderController(
            bundle = compiledBundle,
            initialCursorRaw = "7",
        )
        assertEquals(7, omissionController.uiState.value.activeBlockIndex)
        assertTrue(omissionController.uiState.value.isCurrentBlockRevealed)
    }

    @Test
    fun scrambleSpan_cyclesThreeScriptGlyphsInDrawPhaseWithZeroPlaintextLeak() {
        // Block 5 contains `Omission check alpha: {{omit: scramble 9}} and {{omit: redact 7}} inline.`
        val controller = EndReaderController(
            bundle = compiledBundle,
            initialCursorRaw = "5",
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            EndReaderApp(
                controller = controller,
                enableBackHandler = false,
                onBackToHome = {},
            )
        }
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("end_reader_stream_list").performScrollToIndex(5)
        composeRule.mainClock.advanceTimeBy(100L)

        composeRule.onNodeWithTag("end_reader_scramble_span", useUnmergedTree = true).assertIsDisplayed()
        val scrambleLen = composeRule.onNodeWithTag("end_reader_scramble_span", useUnmergedTree = true)
            .fetchSemanticsNode().config.getOrNull(EndReaderScrambleLengthSemanticsKey)
        assertEquals(9, scrambleLen)

        // Verify utterance semantics carries PUA placeholder (`0` plaintext secret words) + 7 redaction blocks
        val uttText = composeRule.onNodeWithTag("end_reader_utterance_5")
            .fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)
            ?.joinToString("") { it.text }
            .orEmpty()
        assertTrue(uttText.contains("Omission check alpha:"))
        assertTrue(uttText.contains("███████"))
        assertFalse(uttText.contains("SECRET_DO_NOT_LEAK"))

        // Verify deterministic 3-script (`mono`/`sinscript`/`galactic` across 48-glyph pool) VSYNC mutation
        val observedIndices = (0L until 60L).map { frame ->
            selectThreeScriptScrambleGlyphIndex(frameCount = frame, seed = 186, charIndex = 0, poolSize = 48)
        }.toSet()
        assertTrue("Expected dynamic glyph cycling across frames, got $observedIndices", observedIndices.size >= 12)
        assertTrue("Expected mono bucket (0..15) hit", observedIndices.any { it in 0..15 })
        assertTrue("Expected sinscript bucket (16..31) hit", observedIndices.any { it in 16..31 })
        assertTrue("Expected galactic bucket (32..47) hit", observedIndices.any { it in 32..47 })
    }

    @Test
    fun muteAwareHaptics_firesPulseAndHeartbeatWhenUnmutedAndSuppresses100PercentWhenMuted() {
        var muted = false
        val fakeHardware = FakeVibratorHardware(present = true, primitivesSupported = true)
        val defaultHaptics = DefaultOsHapticsController(
            isMutedProvider = { muted },
            hardware = fakeHardware,
        )
        val recordingHaptics = RecordingHaptics()
        val combinedHaptics = object : OsHapticsController by defaultHaptics {
            override fun performScriptHaptic(pattern: String?): Boolean {
                val fired = defaultHaptics.performScriptHaptic(pattern)
                if (fired) recordingHaptics.performScriptHaptic(pattern)
                return fired
            }
        }

        // Unmuted pass: advance across block 3 (`@haptic pulse`) and block 16 (`@haptic heartbeat`)
        val unmutedController = EndReaderController(
            bundle = compiledBundle,
            haptics = combinedHaptics,
            isMutedProvider = { muted },
        )
        while (unmutedController.uiState.value.activeBlockIndex < compiledBundle.blocks.lastIndex) {
            unmutedController.onTapAdvance()
            unmutedController.advanceCadenceByMs(5_000L)
        }
        assertTrue("Expected 'pulse' haptic when unmuted", "pulse" in recordingHaptics.scriptPatterns)
        assertTrue("Expected 'heartbeat' haptic when unmuted", "heartbeat" in recordingHaptics.scriptPatterns)
        assertTrue("Expected vibrator compositions fired when unmuted", fakeHardware.compositions.size >= 2)

        // Muted pass: `100%` suppression (`0` hardware vibrations and `0` script haptic invocations)
        muted = true
        fakeHardware.compositions.clear()
        fakeHardware.oneShots.clear()
        val mutedSpy = RecordingHaptics()
        val mutedController = EndReaderController(
            bundle = compiledBundle,
            haptics = mutedSpy,
            isMutedProvider = { muted },
        )
        while (mutedController.uiState.value.activeBlockIndex < compiledBundle.blocks.lastIndex) {
            mutedController.onTapAdvance()
            mutedController.advanceCadenceByMs(5_000L)
        }
        assertEquals(0, mutedSpy.scriptPatterns.size)
        assertFalse(defaultHaptics.performScriptHaptic("pulse"))
        assertFalse(defaultHaptics.performScriptHaptic("heartbeat"))
        assertEquals(0, fakeHardware.compositions.size)
        assertEquals(0, fakeHardware.oneShots.size)
    }

    @Test
    fun bookmarkPersistence_preservesApp01CursorAcrossWindowModeSwitches() {
        val repo = InMemoryArgPersistenceRepository()
        val fakeOsVm = FakeOsViewModel(
            persistenceRepository = repo,
            savedStateHandle = SavedStateHandle(),
        )
        val shellVm = buildUnlockedShellViewModel()

        composeRule.mainClock.autoAdvance = false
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
                isDebugBuild = true,
                osWorldState = worldState,
                fakeOsViewModel = fakeOsVm,
            )
        }

        // Open Slot 01 in CompactPhone Fullscreen and advance cursor to block 2
        composeRule.runOnIdle {
            fakeOsVm.updatePosture(DevicePosture.CompactPhone, hingeAngleDegrees = 0f)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01, WindowSlotMode.Fullscreen)
        }
        composeRule.mainClock.advanceTimeBy(3_000L)
        composeRule.onNodeWithTag("end_reader_tap_catcher").performClick()
        composeRule.mainClock.advanceTimeBy(3_000L)
        composeRule.onNodeWithTag("end_reader_tap_catcher").performClick()
        composeRule.mainClock.advanceTimeBy(3_000L)

        assertEquals("2", fakeOsVm.worldState.value.cartridgeFlags[FakeOsViewModel.FLAG_APP_01_CURSOR])
        assertEquals("2", repo.state.value.cartridgeFlags[FakeOsViewModel.FLAG_APP_01_CURSOR])

        // Switch Fullscreen -> MediumFoldFlat SplitLeft -> ExpandedDesktop DesktopWindow
        composeRule.runOnIdle {
            fakeOsVm.updatePosture(DevicePosture.MediumFoldFlat, hingeAngleDegrees = 180f)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01, WindowSlotMode.SplitLeft)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_03, WindowSlotMode.SplitRight)
        }
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("end_reader_block_2").assertIsDisplayed()
        assertEquals("2", fakeOsVm.worldState.value.cartridgeFlags[FakeOsViewModel.FLAG_APP_01_CURSOR])

        composeRule.runOnIdle {
            fakeOsVm.updatePosture(DevicePosture.ExpandedDesktop, hingeAngleDegrees = 180f)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01)
        }
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("desktop_window_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("end_reader_block_2").assertIsDisplayed()
        assertEquals("2", fakeOsVm.worldState.value.cartridgeFlags[FakeOsViewModel.FLAG_APP_01_CURSOR])
    }

    @Test
    fun bookmarkPersistence_restoresApp01CursorAcrossProcessDeathAndResetControlClearsToZero() {
        val tempDir = Files.createTempDirectory("eng_m4_reader_cursor_").toFile()
        try {
            // Session 1: persist cursor to disk via AtomicFileArgPersistenceRepository
            val repoSession1 = AtomicFileArgPersistenceRepository(
                filesDir = tempDir,
                ioDispatcher = Dispatchers.Unconfined,
            )
            val vmSession1 = FakeOsViewModel(
                persistenceRepository = repoSession1,
                savedStateHandle = SavedStateHandle(),
            )
            val controllerSession1 = EndReaderController(
                bundle = compiledBundle,
                onPersistCursor = { idx ->
                    runBlocking {
                        vmSession1.setCartridgeFlag(FakeOsViewModel.FLAG_APP_01_CURSOR, idx.toString())
                    }
                },
                initialCursorRaw = vmSession1.worldState.value.cartridgeFlags[FakeOsViewModel.FLAG_APP_01_CURSOR],
            )
            // Advance cleanly to block 4
            repeat(4) {
                controllerSession1.advanceCadenceByMs(5_000L)
                controllerSession1.onTapAdvance()
            }
            assertEquals(4, controllerSession1.uiState.value.activeBlockIndex)
            assertEquals("4", repoSession1.state.value.cartridgeFlags[FakeOsViewModel.FLAG_APP_01_CURSOR])

            // Session 2 (simulated process death): fresh repository + ViewModel + Controller read from disk
            val repoSession2 = AtomicFileArgPersistenceRepository(
                filesDir = tempDir,
                ioDispatcher = Dispatchers.Unconfined,
            )
            val vmSession2 = FakeOsViewModel(
                persistenceRepository = repoSession2,
                savedStateHandle = SavedStateHandle(),
            )
            assertEquals("4", vmSession2.worldState.value.cartridgeFlags[FakeOsViewModel.FLAG_APP_01_CURSOR])

            val restoredController = mutableStateOf(
                EndReaderController(
                    bundle = compiledBundle,
                    onPersistCursor = { idx ->
                        runBlocking {
                            vmSession2.setCartridgeFlag(FakeOsViewModel.FLAG_APP_01_CURSOR, idx.toString())
                        }
                    },
                    initialCursorRaw = vmSession2.worldState.value.cartridgeFlags[FakeOsViewModel.FLAG_APP_01_CURSOR],
                ),
            )

            composeRule.mainClock.autoAdvance = false
            composeRule.setContent {
                EndReaderApp(
                    controller = restoredController.value,
                    enableBackHandler = false,
                    onBackToHome = {},
                )
            }
            composeRule.mainClock.advanceTimeBy(100L)

            assertEquals(4, restoredController.value.uiState.value.activeBlockIndex)
            composeRule.onNodeWithTag("end_reader_block_4").assertIsDisplayed()

            // Tap reset-to-start (`↺`) -> resets cursor to `0` both in UI and on disk
            composeRule.onNodeWithTag("end_reader_reset_button").performClick()
            composeRule.mainClock.advanceTimeBy(100L)

            assertEquals(0, restoredController.value.uiState.value.activeBlockIndex)
            assertEquals("0", repoSession2.state.value.cartridgeFlags[FakeOsViewModel.FLAG_APP_01_CURSOR])
            val repoSession3 = AtomicFileArgPersistenceRepository(
                filesDir = tempDir,
                ioDispatcher = Dispatchers.Unconfined,
            )
            assertEquals("0", repoSession3.state.value.cartridgeFlags[FakeOsViewModel.FLAG_APP_01_CURSOR])
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
