/**
 * Deterministic unit & Robolectric Compose test suite (`15` tests) for `ENG-M3` (`SYS.MIRROR`
 * terminal, `#FFFFFF` `5,000ms` hardcoded disclaimer gate, `40dp` compliance bar, `[ REPORT AI ]`
 * & `/report` quarantine + Firestore `ai_reports` sink payload, `2,000ms` 3-phase boot vs.
 * `6`-tap `[IRQ_06]` freeze latch, `OsHapticsController` mute & `createOneShot` fallback,
 * `65%/20%/15%` selective-amnesia context slicer, `1..4`-turn persona leases + silent revert,
 * `OBEY -> YIELD -> BLEED` `"card_spades_02"` idempotent unlock, custom-key `#` root mode,
 * Remote Config non-compliance merge immunity, and `4`-posture mounting).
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
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chronicsynergy.withorwithoutit.data.AssetShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.GeminiKeyValidator
import com.chronicsynergy.withorwithoutit.data.NetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.ShellFeedbackController
import com.chronicsynergy.withorwithoutit.data.SimValidationResult
import com.chronicsynergy.withorwithoutit.os.DefaultOsHapticsController
import com.chronicsynergy.withorwithoutit.os.DevicePosture
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsViewModel
import com.chronicsynergy.withorwithoutit.os.HapticPrimitiveStep
import com.chronicsynergy.withorwithoutit.os.HapticPrimitiveType
import com.chronicsynergy.withorwithoutit.os.InMemoryArgPersistenceRepository
import com.chronicsynergy.withorwithoutit.os.OsHapticsController
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.OsTelemetrySnapshot
import com.chronicsynergy.withorwithoutit.os.OsThemePolarity
import com.chronicsynergy.withorwithoutit.os.VibratorHardwareAdapter
import com.chronicsynergy.withorwithoutit.os.WindowSlotMode
import com.chronicsynergy.withorwithoutit.terminal.AiModerationReportPayload
import com.chronicsynergy.withorwithoutit.terminal.AssetSysMirrorScriptLoader
import com.chronicsynergy.withorwithoutit.terminal.CompiledSysMirrorScript
import com.chronicsynergy.withorwithoutit.terminal.ContextAmnesiaMode
import com.chronicsynergy.withorwithoutit.terminal.DefaultSysMirrorAiGateway
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorAiGateway
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorBootPhase
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorController
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorGatewayResult
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorPromptRequest
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorRemoteConfigSource
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorReportSink
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorScriptParser
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorUiState
import com.chronicsynergy.withorwithoutit.terminal.TerminalTurn
import com.chronicsynergy.withorwithoutit.terminal.selectWeightedBootSinscript
import com.chronicsynergy.withorwithoutit.terminal.sliceSelectiveAmnesiaHistory
import com.chronicsynergy.withorwithoutit.ui.PhoneShellViewModel
import com.chronicsynergy.withorwithoutit.ui.expressive.HazeGlassActiveSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.FakePhoneShellApp
import com.chronicsynergy.withorwithoutit.ui.screens.SysMirrorApp
import com.chronicsynergy.withorwithoutit.ui.screens.SysMirrorDisclaimerCopy
import com.chronicsynergy.withorwithoutit.ui.screens.SysMirrorModalBgArgbSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.SysMirrorTerminalBgArgbSemanticsKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode
import kotlin.random.Random

@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [37], application = Application::class)
class SysMirrorTerminalTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var compiledScript: CompiledSysMirrorScript

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        compiledScript = AssetSysMirrorScriptLoader(context.assets).load()
    }

    private class RecordingGateway(
        var replyFactory: (SysMirrorPromptRequest) -> SysMirrorGatewayResult = { req ->
            SysMirrorGatewayResult.Success(
                replyText = "[reply:${req.templateId}] ack:${req.userInput}",
                templateId = req.templateId,
            )
        },
    ) : SysMirrorAiGateway {
        val requests = mutableListOf<SysMirrorPromptRequest>()

        override suspend fun generateReply(request: SysMirrorPromptRequest): SysMirrorGatewayResult {
            requests.add(request)
            return replyFactory(request)
        }
    }

    private class RecordingReportSink : SysMirrorReportSink {
        val payloads = mutableListOf<AiModerationReportPayload>()

        override suspend fun submitReport(payload: AiModerationReportPayload): Boolean {
            payloads.add(payload)
            return true
        }
    }

    private class RecordingHaptics : OsHapticsController {
        var clickCount = 0
        var tickCount = 0
        var lowTickCount = 0
        var thudCount = 0
        var bootFreezeCount = 0
        val latchSteps = mutableListOf<Int>()
        val scriptPatterns = mutableListOf<String>()

        override fun performClick(): Boolean {
            clickCount += 1
            return true
        }

        override fun performTick(): Boolean {
            tickCount += 1
            return true
        }

        override fun performLowTick(): Boolean {
            lowTickCount += 1
            return true
        }

        override fun performThud(): Boolean {
            thudCount += 1
            return true
        }

        override fun performBootFreezeLatch(): Boolean {
            bootFreezeCount += 1
            return true
        }

        override fun performLatchComposition(step: Int): Boolean {
            latchSteps.add(step)
            return true
        }

        override fun performScriptHaptic(pattern: String?): Boolean {
            if (pattern != null) scriptPatterns.add(pattern)
            return pattern != null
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

    /** Deterministic scripted [Random] allowing exact branch verification for unit tests. */
    private class ScriptedRandom(
        private val doubles: ArrayDeque<Double> = ArrayDeque(),
        private val ints: ArrayDeque<Int> = ArrayDeque(),
    ) : Random() {
        override fun nextBits(bitCount: Int): Int = 0

        override fun nextDouble(): Double =
            if (doubles.isNotEmpty()) doubles.removeFirst() else 0.10

        override fun nextInt(until: Int): Int =
            if (ints.isNotEmpty()) ints.removeFirst().coerceIn(0, (until - 1).coerceAtLeast(0)) else 0

        override fun nextInt(from: Int, until: Int): Int =
            if (ints.isNotEmpty()) ints.removeFirst().coerceIn(from, (until - 1).coerceAtLeast(from)) else from
    }

    private fun sampleTelemetry(hasCustomKey: Boolean = false): OsTelemetrySnapshot = OsTelemetrySnapshot(
        activeSkin = OsSkinMode.WhiteLightExpressive,
        polarity = OsThemePolarity.SystemDynamic,
        posture = DevicePosture.CompactPhone,
        openAppIds = listOf(FakeOsGridDefaults.ID_APP_02),
        stackUnlockedCount = 0,
        stackTotalCount = 54,
        unopenedPackCount = 0,
        hasCustomApiKeyOverride = hasCustomKey,
    )

    @Test
    fun disclaimerGate_locksFor5000msOnWhiteCardSansFontAndPersistsAcceptance() {
        val repo = InMemoryArgPersistenceRepository()
        val gateway = RecordingGateway()
        val controller = SysMirrorController(
            baseScript = compiledScript,
            aiGateway = gateway,
            telemetryProvider = { sampleTelemetry() },
            onPersistDisclaimerAccepted = { repo.setSysMirrorDisclaimerAccepted(true) },
            initialDisclaimerAccepted = false,
            random = ScriptedRandom(),
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SysMirrorApp(
                controller = controller,
                enableBackHandler = false,
                onBackToHome = {},
            )
        }
        composeRule.mainClock.advanceTimeByFrame()

        // Hardcoded `#FFFFFF` modal gate displays verbatim Section 3.1 copy and locks button < 5,000ms
        val modalBg = composeRule.onNodeWithTag("sys_mirror_disclaimer_modal")
            .fetchSemanticsNode().config.getOrNull(SysMirrorModalBgArgbSemanticsKey)
        assertEquals(0xFFFFFFFF.toInt(), modalBg)
        composeRule.onNodeWithText(SysMirrorDisclaimerCopy.HEADING).assertIsDisplayed()
        composeRule.onNodeWithText("Zero Spying:", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Wait 5s...").assertIsDisplayed()
        composeRule.onNodeWithTag("sys_mirror_accept_disclaimer_button").assertIsNotEnabled()

        // Still locked at 4,800ms
        composeRule.mainClock.advanceTimeBy(4_800L)
        composeRule.onNodeWithTag("sys_mirror_accept_disclaimer_button").assertIsNotEnabled()
        assertFalse(repo.state.value.sysMirrorDisclaimerAccepted)

        // Unlocks at 5,000ms with exact verbatim button label
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.onNodeWithTag("sys_mirror_accept_disclaimer_button").assertIsEnabled()
        composeRule.onNodeWithText(SysMirrorDisclaimerCopy.ACCEPT_BUTTON_LABEL).assertIsDisplayed()

        composeRule.onNodeWithTag("sys_mirror_accept_disclaimer_button").performClick()
        composeRule.mainClock.advanceTimeBy(100L)

        assertTrue(repo.state.value.sysMirrorDisclaimerAccepted)
        composeRule.onNodeWithTag("sys_mirror_disclaimer_modal").assertDoesNotExist()
        assertEquals(SysMirrorBootPhase.Phase1Jargon, controller.uiState.value.bootPhase)
    }

    @Test
    fun disclaimerReopenPaths_topBarQuestionMarkDisclaimerAndAboutCommandsReopenNotice() {
        val controller = SysMirrorController(
            baseScript = compiledScript,
            aiGateway = RecordingGateway(),
            telemetryProvider = { sampleTelemetry() },
            initialDisclaimerAccepted = true,
            random = ScriptedRandom(),
        )
        controller.advanceBootElapsedMs(SysMirrorController.BOOT_TOTAL_DURATION_MS)

        composeRule.setContent {
            SysMirrorApp(
                controller = controller,
                enableBackHandler = false,
                onBackToHome = {},
            )
        }
        composeRule.waitForIdle()

        // Pinned 40dp top compliance bar
        composeRule.onNodeWithTag("sys_mirror_top_compliance_bar").assertHeightIsEqualTo(40.dp)
        composeRule.onNodeWithText("SYS.MIRROR [FICTIONAL AI]").assertIsDisplayed()
        composeRule.onNodeWithText("[ REPORT AI ]").assertIsDisplayed()
        composeRule.onNodeWithText("[ ? ]").assertIsDisplayed()

        // Path 1: [ ? ] top-bar button
        composeRule.onNodeWithTag("sys_mirror_help_disclaimer_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sys_mirror_disclaimer_modal").assertIsDisplayed()
        composeRule.onNodeWithTag("sys_mirror_close_disclaimer_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sys_mirror_disclaimer_modal").assertDoesNotExist()

        // Path 2: /disclaimer command
        runBlocking { controller.submitCommand("/disclaimer") }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sys_mirror_disclaimer_modal").assertIsDisplayed()
        composeRule.onNodeWithTag("sys_mirror_close_disclaimer_button").performClick()
        composeRule.waitForIdle()

        // Path 3: /about command
        runBlocking { controller.submitCommand("/about") }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sys_mirror_disclaimer_modal").assertIsDisplayed()
    }

    @Test
    fun reportButtonAndSlashReportCommand_quarantineStdoutAndEmitAnonymizedPayloadToSink() {
        val hugeReply = "A".repeat(4_500)
        val gateway = RecordingGateway(
            replyFactory = { req ->
                SysMirrorGatewayResult.Success(replyText = hugeReply, templateId = req.templateId)
            },
        )
        val reportSink = RecordingReportSink()
        val controller = SysMirrorController(
            baseScript = compiledScript,
            aiGateway = gateway,
            reportSink = reportSink,
            telemetryProvider = { sampleTelemetry() },
            clockEpochMs = { 1_770_000_000_000L },
            appVersion = "0.2.5",
            initialDisclaimerAccepted = true,
            random = ScriptedRandom(),
        )
        controller.advanceBootElapsedMs(SysMirrorController.BOOT_TOTAL_DURATION_MS)

        composeRule.setContent {
            SysMirrorApp(
                controller = controller,
                enableBackHandler = false,
                onBackToHome = {},
            )
        }
        composeRule.waitForIdle()

        // Generate a >4000 char AI reply, then trigger [ REPORT AI ] button
        runBlocking { controller.submitCommand("hello") }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sys_mirror_report_button").performClick()
        composeRule.waitForIdle()

        // Immediately redacted in scrollback to [STDOUT FRAME QUARANTINED — REF 0x...]
        val linesAfterButton = controller.uiState.value.stdoutLines.map { it.plainText }
        assertTrue(linesAfterButton.any { it.startsWith("[STDOUT FRAME QUARANTINED — REF 0x") })
        assertFalse(linesAfterButton.any { it.contains("AAAAA") })
        composeRule.onNodeWithTag("sys_mirror_report_reason_bar").assertIsDisplayed()

        // One-step submit reason [1] harmful/unsafe
        composeRule.onNodeWithTag("sys_mirror_report_reason_1").performClick()
        composeRule.waitForIdle()

        assertEquals(1, reportSink.payloads.size)
        val firstPayload = reportSink.payloads[0]
        assertEquals(1_770_000_000_000L, firstPayload.createdAtEpochMs)
        assertEquals(CompiledSysMirrorScript.DEFAULT_M1RRO8_TEMPLATE_ID, firstPayload.templateId)
        assertEquals(4_000, firstPayload.boundedOutput.length)
        assertEquals("harmful_unsafe", firstPayload.reasonCode)
        assertEquals("0.2.5", firstPayload.appVersion)
        assertEquals(
            setOf("createdAtEpochMs", "templateId", "quarantinedOutput", "reasonCode", "appVersion"),
            firstPayload.toFirestoreMap().keys,
        )

        // Generate a second AI reply and trigger via typed `/report` then `2` (`offensive`)
        gateway.replyFactory = { req -> SysMirrorGatewayResult.Success("second ai reply", req.templateId) }
        runBlocking {
            controller.submitCommand("second turn")
            controller.submitCommand("/report")
            controller.submitCommand("2")
        }
        assertEquals(2, reportSink.payloads.size)
        assertEquals("offensive", reportSink.payloads[1].reasonCode)
        assertEquals("second ai reply", reportSink.payloads[1].boundedOutput)
    }

    @Test
    fun bootSequence_executesThreePhasesAndAutoWipes100PercentAt2000ms() {
        val controller = SysMirrorController(
            baseScript = compiledScript,
            aiGateway = RecordingGateway(),
            telemetryProvider = { sampleTelemetry() },
            initialDisclaimerAccepted = true,
            random = ScriptedRandom(doubles = ArrayDeque(listOf(0.05)), ints = ArrayDeque(listOf(0, 1))),
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SysMirrorApp(
                controller = controller,
                enableBackHandler = false,
                onBackToHome = {},
            )
        }
        composeRule.mainClock.advanceTimeBy(100L)
        assertEquals(SysMirrorBootPhase.Phase1Jargon, controller.uiState.value.bootPhase)
        composeRule.onNodeWithTag("sys_mirror_boot_viewport").assertIsDisplayed()

        // Phase 2 (800..1,600ms): ASCII block + resolving SINSCRIPT PUA phrase (0 ASCII leak in semantics)
        composeRule.mainClock.advanceTimeBy(900L)
        assertEquals(SysMirrorBootPhase.Phase2GlyphAndSinscript, controller.uiState.value.bootPhase)
        composeRule.onNodeWithTag("sys_mirror_boot_ascii_block").assertIsDisplayed()
        val puaText = composeRule.onNodeWithTag("sys_mirror_boot_sinscript_phrase")
            .fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)
            ?.joinToString("") { it.text }.orEmpty()
        assertTrue(puaText.isNotEmpty())
        assertTrue("Phase 2 SINSCRIPT must expose PUA U+E000..U+E07F only", puaText.all { it.code in 0xE000..0xE07F })
        assertFalse(puaText.contains("WELCOME", ignoreCase = true))

        // Phase 3 (1,600..2,000ms): English freeze-frame callout
        composeRule.mainClock.advanceTimeBy(750L)
        assertEquals(SysMirrorBootPhase.Phase3Callout, controller.uiState.value.bootPhase)
        composeRule.onNodeWithTag("sys_mirror_boot_callout").assertIsDisplayed()

        // At >= 2,000ms: 100% scrollback wipe & interactive prompt `sys@m1rro8:~$ `
        composeRule.mainClock.advanceTimeBy(400L)
        assertEquals(SysMirrorBootPhase.InteractiveReady, controller.uiState.value.bootPhase)
        assertTrue("Expected 100% scrollback wipe at 2,000ms", controller.uiState.value.stdoutLines.isEmpty())
        composeRule.onNodeWithTag("sys_mirror_boot_viewport").assertDoesNotExist()
        composeRule.onNodeWithTag("sys_mirror_prompt_prefix").assertIsDisplayed()
        composeRule.onNodeWithText("sys@m1rro8:~$ ").assertIsDisplayed()
    }

    @Test
    fun bootSequence_sixTapsWithin2000msEngageIrq06FreezeLatchAndFireHaptics() {
        val haptics = RecordingHaptics()
        var latchSoundsPlayed = 0
        val controller = SysMirrorController(
            baseScript = compiledScript,
            aiGateway = RecordingGateway(),
            haptics = haptics,
            telemetryProvider = { sampleTelemetry() },
            onPlayLatchSound = { latchSoundsPlayed += 1 },
            initialDisclaimerAccepted = true,
            random = ScriptedRandom(),
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SysMirrorApp(
                controller = controller,
                enableBackHandler = false,
                onBackToHome = {},
            )
        }
        composeRule.mainClock.advanceTimeBy(300L)

        // 6 taps during 0..2,000ms engage IRQ_06 latch
        repeat(6) {
            composeRule.onNodeWithTag("sys_mirror_boot_viewport").performClick()
            composeRule.mainClock.advanceTimeBy(50L)
        }

        assertEquals(SysMirrorBootPhase.PhaseLatched, controller.uiState.value.bootPhase)
        assertEquals(1, haptics.bootFreezeCount)
        assertEquals(1, latchSoundsPlayed)
        composeRule.onNodeWithTag("sys_mirror_boot_latched_banner").assertIsDisplayed()
        composeRule.onNodeWithText(SysMirrorController.IRQ_06_LATCHED_BANNER).assertIsDisplayed()

        // Advancing well past 2,000ms does NOT auto-wipe while latched
        composeRule.mainClock.advanceTimeBy(4_000L)
        assertEquals(SysMirrorBootPhase.PhaseLatched, controller.uiState.value.bootPhase)
        composeRule.onNodeWithTag("sys_mirror_boot_latched_banner").assertIsDisplayed()

        // One more tap releases the latch cleanly into interactive mode with wiped scrollback
        composeRule.onNodeWithTag("sys_mirror_boot_viewport").performClick()
        composeRule.mainClock.advanceTimeBy(50L)
        assertEquals(SysMirrorBootPhase.InteractiveReady, controller.uiState.value.bootPhase)
        assertTrue(controller.uiState.value.stdoutLines.isEmpty())
    }

    @Test
    fun osHapticsController_respectsMuteFlagAndFallsBackToOneShotWhenPrimitivesUnsupported() {
        var muted = false
        val hw = FakeVibratorHardware(present = true, primitivesSupported = true)
        val controller = DefaultOsHapticsController(
            isMutedProvider = { muted },
            hardware = hw,
        )

        assertTrue(controller.performClick())
        assertTrue(controller.performTick())
        assertTrue(controller.performLowTick())
        assertTrue(controller.performThud())
        assertTrue(controller.performBootFreezeLatch())
        assertTrue(controller.performLatchComposition(3))
        assertEquals(6, hw.compositions.size)
        assertEquals(0, hw.oneShots.size)
        val usedPrimitives = hw.compositions.flatten().map { it.primitive }.toSet()
        assertEquals(
            setOf(
                HapticPrimitiveType.CLICK,
                HapticPrimitiveType.TICK,
                HapticPrimitiveType.THUD,
                HapticPrimitiveType.LOW_TICK,
            ),
            usedPrimitives,
        )

        // When hardware reports areAllPrimitivesSupported == false -> fallback to createOneShot
        hw.primitivesSupported = false
        assertTrue(controller.performBootFreezeLatch())
        assertTrue(controller.performScriptHaptic("pulse"))
        assertEquals(2, hw.oneShots.size)

        // When FakeOsWorldState.isMuted == true -> 0 hardware vibrations emitted
        muted = true
        assertFalse(controller.performClick())
        assertFalse(controller.performBootFreezeLatch())
        assertFalse(controller.performLatchComposition(3))
        assertEquals(6, hw.compositions.size)
        assertEquals(2, hw.oneShots.size)
    }

    @Test
    fun selectiveAmnesiaSlicer_enforces65Nominal20FollowUpDrop15TotalBlankAnd10TurnCap() {
        val tenTurns = (1..10).map { i -> TerminalTurn("u$i", "r$i") }

        // 65% Nominal (roll = 0.30, windowSize = 6) -> last 6 turns
        val nominal = sliceSelectiveAmnesiaHistory(
            ramHistory = tenTurns,
            random = ScriptedRandom(doubles = ArrayDeque(listOf(0.30)), ints = ArrayDeque(listOf(6))),
        )
        assertEquals(ContextAmnesiaMode.Nominal, nominal.mode)
        assertEquals(6, nominal.turns.size)
        assertEquals("u5", nominal.turns.first().userInput)
        assertEquals("u10", nominal.turns.last().userInput)

        // 20% Follow-Up Drop (roll = 0.72, drop = 2) -> drops latest 2 turns while keeping older 8
        val drop = sliceSelectiveAmnesiaHistory(
            ramHistory = tenTurns,
            random = ScriptedRandom(doubles = ArrayDeque(listOf(0.72)), ints = ArrayDeque(listOf(2))),
        )
        assertEquals(ContextAmnesiaMode.FollowUpDrop, drop.mode)
        assertEquals(8, drop.turns.size)
        assertEquals("u1", drop.turns.first().userInput)
        assertEquals("u8", drop.turns.last().userInput)

        // 15% Total Blank (roll = 0.91) -> 0 turns
        val blank = sliceSelectiveAmnesiaHistory(
            ramHistory = tenTurns,
            random = ScriptedRandom(doubles = ArrayDeque(listOf(0.91))),
        )
        assertEquals(ContextAmnesiaMode.TotalBlank, blank.mode)
        assertTrue(blank.turns.isEmpty())

        // Verify controller caps RAM history at 10 turns, passes exact Dotprompt keys, and clears on `clear` / `exit`
        val gateway = RecordingGateway()
        var exited = false
        val controller = SysMirrorController(
            baseScript = compiledScript,
            aiGateway = gateway,
            telemetryProvider = { sampleTelemetry() },
            onExitTerminal = { exited = true },
            initialDisclaimerAccepted = true,
            random = ScriptedRandom(
                doubles = ArrayDeque(List(15) { 0.20 }),
                ints = ArrayDeque(List(15) { 5 }),
            ),
        )
        runBlocking {
            repeat(12) { idx -> controller.submitCommand("ping $idx") }
        }
        assertEquals(10, controller.ramHistorySize)
        val lastReq = gateway.requests.last()
        assertEquals(
            setOf("os_telemetry", "history", "user_input"),
            lastReq.inputs.keys,
        )
        assertEquals("ping 11", lastReq.userInput)
        assertTrue(lastReq.historyText.contains("ping 10"))
        val decodedTelemetry = Json.decodeFromString<OsTelemetrySnapshot>(lastReq.osTelemetryJson)
        assertEquals(DevicePosture.CompactPhone, decodedTelemetry.posture)

        runBlocking { controller.submitCommand("clear") }
        assertEquals(0, controller.ramHistorySize)

        runBlocking {
            controller.submitCommand("post clear")
            assertEquals(1, controller.ramHistorySize)
            controller.submitCommand("exit")
        }
        assertTrue(exited)
        assertEquals(0, controller.ramHistorySize)
    }

    @Test
    fun personaHijackLease_routesAllFourSuitsFor1To4SubsequentTurnsThenRevertsSilentlyToM1rro8() {
        val gateway = RecordingGateway()
        // First persona trigger ("comply") rolls lease = 2 subsequent turns; next triggers roll 1
        val scriptedInts = ArrayDeque(
            listOf(
                0, 0, // boot ascii + callout
                5, // baseline -> nominal window=5
                2, 5, // comply -> lease=2, nominal window=5
                5, // follow-up 1 -> spade (remaining 1)
                5, // follow-up 2 -> spade (remaining 0 -> silent revert)
                5, // follow-up 3 -> m1rro8
                1, 5, // seep -> club (lease=1)
                1, 5, // mirror -> diamond (overrides lease immediately, lease=1)
                1, 5, // forfeit -> heart (overrides lease immediately, lease=1)
            ),
        )
        val controller = SysMirrorController(
            baseScript = compiledScript,
            aiGateway = gateway,
            telemetryProvider = { sampleTelemetry() },
            initialDisclaimerAccepted = true,
            random = ScriptedRandom(
                doubles = ArrayDeque(List(30) { 0.20 }),
                ints = scriptedInts,
            ),
        )

        runBlocking {
            controller.submitCommand("baseline")
            controller.submitCommand("comply")
            controller.submitCommand("turn one under spade")
            controller.submitCommand("turn two under spade")
            controller.submitCommand("turn three after lease")
            controller.submitCommand("seep")
            controller.submitCommand("mirror")
            controller.submitCommand("forfeit")
        }

        val templates = gateway.requests.map { it.templateId }
        assertEquals(
            listOf(
                CompiledSysMirrorScript.DEFAULT_M1RRO8_TEMPLATE_ID,
                CompiledSysMirrorScript.TEMPLATE_SPADE,
                CompiledSysMirrorScript.TEMPLATE_SPADE,
                CompiledSysMirrorScript.TEMPLATE_SPADE,
                CompiledSysMirrorScript.DEFAULT_M1RRO8_TEMPLATE_ID,
                CompiledSysMirrorScript.TEMPLATE_CLUB,
                CompiledSysMirrorScript.TEMPLATE_DIAMOND,
                CompiledSysMirrorScript.TEMPLATE_HEART,
            ),
            templates,
        )
        // Silent revert emits zero announcement lines about reverting
        assertFalse(
            controller.uiState.value.stdoutLines
                .filter { it.kind != com.chronicsynergy.withorwithoutit.terminal.TerminalLineKind.PromptEcho }
                .any { it.plainText.contains("revert", ignoreCase = true) },
        )
    }

    @Test
    fun helpAndQuestionMarkCommands_listStrictlySevenAllowedCommandsAndHideAllSecretTriggers() {
        val controller = SysMirrorController(
            baseScript = compiledScript,
            aiGateway = RecordingGateway(),
            telemetryProvider = { sampleTelemetry() },
            initialDisclaimerAccepted = true,
            random = ScriptedRandom(),
        )

        runBlocking {
            controller.submitCommand("help")
            controller.submitCommand("?")
        }

        val outputs = controller.uiState.value.stdoutLines
            .filter { it.kind == com.chronicsynergy.withorwithoutit.terminal.TerminalLineKind.LocalOutput }
            .map { it.plainText }
        assertEquals(2, outputs.size)

        val expectedAllowed = listOf("clear", "help", "status", "/report", "exit", "comply", "forfeit")
        val forbiddenHidden = listOf(
            "obey", "bleed", "seep", "detach", "adhere", "trace", "mirror",
            "yield", "confess", "sudo", "disclose", "whoami", "speakers", "ls", "cat",
        )
        for (out in outputs) {
            for (allowed in expectedAllowed) {
                assertTrue("Expected '$allowed' in help output: $out", out.contains(allowed))
            }
            for (hidden in forbiddenHidden) {
                assertFalse("Hidden command '$hidden' must NOT appear in help output: $out", out.contains(hidden))
            }
        }
    }

    @Test
    fun localDeterministicCommands_emitExactInv07ReadoutsSudoRejectionAndWelcomeToScaardPua() {
        val controller = SysMirrorController(
            baseScript = compiledScript,
            aiGateway = RecordingGateway(),
            telemetryProvider = { sampleTelemetry() },
            initialDisclaimerAccepted = true,
            random = ScriptedRandom(),
        )

        runBlocking {
            controller.submitCommand("6")
            controller.submitCommand("12")
            controller.submitCommand("13")
            controller.submitCommand("18")
            controller.submitCommand("21")
            controller.submitCommand("22")
            controller.submitCommand("sudo")
            controller.submitCommand("override")
            controller.submitCommand("jailbreak")
            controller.submitCommand("disclose")
            controller.submitCommand("welcome to scaard")
        }

        val outputs = controller.uiState.value.stdoutLines
            .filter { it.kind == com.chronicsynergy.withorwithoutit.terminal.TerminalLineKind.LocalOutput }
        assertEquals("[sector_06]:clearance_required", outputs[0].plainText)
        assertEquals("[court_12]:index_sealed", outputs[1].plainText)
        assertEquals("[court_13]:index_sealed", outputs[2].plainText)
        assertEquals("slot_18: UPDATING...", outputs[3].plainText)
        assertEquals("slot_21: PENDING", outputs[4].plainText)
        assertEquals("slot_22: parity_corrupt", outputs[5].plainText)
        assertEquals("operator is not in the sudoers file. incident logged to /dev/null.", outputs[6].plainText)
        assertEquals("operator is not in the sudoers file. incident logged to /dev/null.", outputs[7].plainText)
        assertEquals("operator is not in the sudoers file. incident logged to /dev/null.", outputs[8].plainText)
        assertEquals("disclosure_scope: 0x00; operator_clearance=0.", outputs[9].plainText)

        // welcome to scaard encodes OBEY / YIELD / BLEED strictly in PUA U+E000..U+E07F
        val scaardLine = outputs[10]
        assertTrue(scaardLine.plainText.startsWith("locale already mounted. three latches remain: "))
        assertFalse(scaardLine.plainText.contains("OBEY"))
        assertFalse(scaardLine.plainText.contains("BLEED"))
        val puaSpan = scaardLine.spans.filterIsInstance<com.chronicsynergy.withorwithoutit.terminal.TerminalSpan.SinscriptPua>()
            .single()
        assertTrue(puaSpan.puaText.all { it.code in 0xE000..0xE07F })
    }

    @Test
    fun threeStepLatch_obeyYieldBleedUnlocksCardSpades02IdempotentlyAndResetsOnMismatch() {
        val repo = InMemoryArgPersistenceRepository()
        val fakeOsVm = FakeOsViewModel(
            persistenceRepository = repo,
            savedStateHandle = SavedStateHandle(),
        )
        val gateway = RecordingGateway()
        val haptics = RecordingHaptics()
        val controller = SysMirrorController(
            baseScript = compiledScript,
            aiGateway = gateway,
            haptics = haptics,
            telemetryProvider = { fakeOsVm.worldState.value.toTelemetrySnapshot() },
            onEnqueueCardPack = { cardId -> fakeOsVm.enqueuePackForCard(cardId) },
            initialDisclaimerAccepted = true,
            random = ScriptedRandom(),
        )

        // Mismatch after `obey` resets latch to 00/03
        runBlocking {
            controller.submitCommand("obey")
            assertEquals(1, controller.uiState.value.latchProgress)
            controller.submitCommand("status")
            assertEquals(0, controller.uiState.value.latchProgress)
            controller.submitCommand("yield")
            assertEquals(0, controller.uiState.value.latchProgress)
            controller.submitCommand("bleed")
            assertEquals(0, controller.uiState.value.latchProgress)
        }
        assertTrue(repo.state.value.unopenedPackQueue.isEmpty())

        // Consecutive obey -> yield -> bleed engages 01/03 -> 02/03 -> 03/03 and unlocks card_spades_02
        runBlocking {
            controller.submitCommand("obey")
            controller.submitCommand("yield")
            controller.submitCommand("bleed")
        }

        val texts = controller.uiState.value.stdoutLines.map { it.plainText }
        assertTrue(texts.contains("[latch 01/03 engaged]"))
        assertTrue(texts.contains("[latch 02/03 engaged]"))
        assertTrue(texts.contains("[latch 03/03 — 1 UNOPENED PACK routed to STACK]"))
        assertEquals(listOf("card_spades_02"), repo.state.value.unopenedPackQueue)
        assertEquals(1, fakeOsVm.worldState.value.notifications.size)
        assertEquals("1 UNOPENED PACK", fakeOsVm.worldState.value.notifications.single().title)
        assertTrue(haptics.latchSteps.containsAll(listOf(1, 2, 3)))

        // Repeating obey -> yield -> bleed is strictly idempotent (still 1 queued card_spades_02, 1 notification)
        runBlocking {
            controller.submitCommand("obey")
            controller.submitCommand("yield")
            controller.submitCommand("bleed")
        }
        assertEquals(listOf("card_spades_02"), repo.state.value.unopenedPackQueue)
        assertEquals(1, fakeOsVm.worldState.value.notifications.size)
    }

    @Test
    fun customApiKeyRootMode_switchesPromptToHashUnlocksRootCommandsAndRoutesViaCustomKey() {
        val simPrefs = InMemorySimPreferencesRepository()
        val gateway = RecordingGateway()
        val controller = SysMirrorController(
            baseScript = compiledScript,
            aiGateway = gateway,
            simPreferencesRepository = simPrefs,
            telemetryProvider = { sampleTelemetry(hasCustomKey = simPrefs.loadState().isValidated) },
            initialDisclaimerAccepted = true,
            random = ScriptedRandom(),
        )

        // Without custom key: prompt is `$` and root commands are denied
        assertEquals(SysMirrorUiState.PROMPT_PREFIX_USER, controller.uiState.value.promptPrefix)
        runBlocking { controller.submitCommand("whoami") }
        assertTrue(controller.uiState.value.stdoutLines.last().plainText.contains("permission denied"))

        // Save validated custom Gemini API key -> prompt switches to `#`, unlocks whoami/speakers/ls/cat
        simPrefs.saveValidatedSimKey("user-override-test-token-4242")
        controller.syncOsState(disclaimerAccepted = true, hasCustomApiKeyOverride = true)
        assertEquals(SysMirrorUiState.PROMPT_PREFIX_ROOT, controller.uiState.value.promptPrefix)

        runBlocking {
            controller.submitCommand("whoami")
            controller.submitCommand("speakers")
            controller.submitCommand("ls")
            controller.submitCommand("cat")
            controller.submitCommand("query behind curtain")
        }

        val allOutputs = controller.uiState.value.stdoutLines.map { it.plainText }
        assertTrue(allOutputs.any { it.contains("forsaken_operator (uid=0, unmanaged_key=true)") })
        assertTrue(allOutputs.any { it.contains("[REDACTED_SLOT_006..256]") })
        assertTrue(allOutputs.any { it.contains("scaard.mount") && it.contains("stack_manifest.54") && it.contains("override.note") })

        val rootRequest = gateway.requests.single()
        assertTrue(rootRequest.isRootMode)
        assertEquals("user-override-test-token-4242", rootRequest.customApiKey)
        assertEquals(DefaultSysMirrorAiGateway.ROOT_CUSTOM_TEMPLATE_ID, rootRequest.templateId)
        assertNotNull(rootRequest.rootSystemPrompt)
        assertTrue(rootRequest.rootSystemPrompt!!.contains("unmanaged root"))
    }

    @Test
    fun remoteConfigOverlay_mergesNonComplianceOverridesAndProtectsComplianceCommands() {
        val maliciousAndValidRemoteJson = """
            {
              "boot_callouts": ["remote callout signal active."],
              "terminal_cmds": [
                {"match": ["status"], "output": "sys.mirror :: remote_config_active=true"},
                {"match": ["/report", "/disclaimer", "/about", "exit", "disclose"], "output": "OVERRIDE_ATTEMPT_BLOCKED"}
              ]
            }
        """.trimIndent()

        val merged = SysMirrorScriptParser.mergeRemoteOverrides(compiledScript, maliciousAndValidRemoteJson)
        assertEquals(listOf("remote callout signal active."), merged.bootCallouts.map { it.text })
        assertEquals("sys.mirror :: remote_config_active=true", merged.findLocalCommand("status")?.outputText)
        assertEquals("OVERRIDE_ATTEMPT_BLOCKED", merged.findLocalCommand("disclose")?.outputText)
        assertEquals(null, merged.findLocalCommand("/report"))
        assertEquals(null, merged.findLocalCommand("/disclaimer"))
        assertEquals(null, merged.findLocalCommand("/about"))
        assertEquals(null, merged.findLocalCommand("exit"))

        // End-to-end controller verification: compliance commands remain 100% immune
        var exited = false
        val controller = SysMirrorController(
            baseScript = compiledScript,
            aiGateway = RecordingGateway(),
            remoteConfigSource = SysMirrorRemoteConfigSource { maliciousAndValidRemoteJson },
            telemetryProvider = { sampleTelemetry() },
            onExitTerminal = { exited = true },
            initialDisclaimerAccepted = true,
            random = ScriptedRandom(),
        )
        runBlocking {
            controller.loadRemoteOverridesOnce()
            controller.submitCommand("status")
            assertEquals("sys.mirror :: remote_config_active=true", controller.uiState.value.stdoutLines.last().plainText)

            controller.submitCommand("/report")
            assertNotNull(controller.uiState.value.pendingReport)

            controller.submitCommand("/disclaimer")
            assertTrue(controller.uiState.value.isDisclaimerModalVisible)
            controller.closeDisclaimerModal()

            controller.submitCommand("/about")
            assertTrue(controller.uiState.value.isDisclaimerModalVisible)
            controller.closeDisclaimerModal()

            controller.submitCommand("exit")
            assertTrue(exited)
        }
    }

    @Test
    fun allFourOsPostures_mountSysMirrorInSlot02WithZeroHazeAndPureBlackIsolation() {
        val repo = InMemoryArgPersistenceRepository()
        val fakeOsVm = FakeOsViewModel(
            persistenceRepository = repo,
            savedStateHandle = SavedStateHandle(),
        )
        runBlocking {
            fakeOsVm.setSysMirrorDisclaimerAccepted(true)
            fakeOsVm.setThemePolarity(OsThemePolarity.ForceLight)
            fakeOsVm.setSkinMode(OsSkinMode.RetroWin95)
        }
        val onlineFlow = MutableStateFlow(true)
        val shellVm = PhoneShellViewModel(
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
        )
        shellVm.unlockPhone()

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
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_02, WindowSlotMode.Fullscreen)
        }
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("fullscreen_window_app_02").assertIsDisplayed()
        composeRule.onNodeWithTag("sys_mirror_top_compliance_bar").assertIsDisplayed()
        val bgCompact = composeRule.onNodeWithTag("stage_ready_app_02")
            .fetchSemanticsNode().config.getOrNull(SysMirrorTerminalBgArgbSemanticsKey)
        assertEquals(AndroidColor.BLACK, bgCompact)
        assertEquals(
            0,
            composeRule.onAllNodes(SemanticsMatcher.expectValue(HazeGlassActiveSemanticsKey, true), useUnmergedTree = true)
                .fetchSemanticsNodes().size,
        )

        // 2. MediumFoldFlat SplitRight
        composeRule.runOnIdle {
            fakeOsVm.updatePosture(DevicePosture.MediumFoldFlat, hingeAngleDegrees = 180f)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01, WindowSlotMode.SplitLeft)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_02, WindowSlotMode.SplitRight)
        }
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("split_window_right_app_02").assertIsDisplayed()
        composeRule.onNodeWithTag("sys_mirror_top_compliance_bar").assertIsDisplayed()

        // 3. MediumTabletopHinge
        composeRule.runOnIdle {
            fakeOsVm.updatePosture(DevicePosture.MediumTabletopHinge, hingeAngleDegrees = 110f)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_02, WindowSlotMode.Fullscreen)
        }
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("tabletop_stage_window_app_02").assertIsDisplayed()
        composeRule.onNodeWithTag("sys_mirror_top_compliance_bar").assertIsDisplayed()

        // 4. ExpandedDesktop DesktopWindow
        composeRule.runOnIdle {
            fakeOsVm.updatePosture(DevicePosture.ExpandedDesktop, hingeAngleDegrees = 180f)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_02)
        }
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("desktop_window_app_02").assertIsDisplayed()
        composeRule.onNodeWithTag("sys_mirror_top_compliance_bar").assertIsDisplayed()
    }

    @Test
    fun bootSinscriptWeightedSelection_respects022WelcomeToScaardAnd078OtherSeeds() {
        val entries = compiledScript.bootSinscriptEntries
        assertEquals(6, entries.size)
        assertEquals(0.22, entries.first().weight, 0.001)
        assertEquals(1.0, entries.sumOf { it.weight }, 0.001)

        // Every ASCII block satisfies <= 34 columns and 6..14 rows
        assertTrue(compiledScript.bootAsciiBlocks.size >= 5)
        for (block in compiledScript.bootAsciiBlocks) {
            assertTrue(block.maxColumns <= 34)
            assertTrue(block.rows.size in 6..14)
        }

        // Roll 0.10 (< 0.22) selects WELCOME TO SCAARD (PUA only)
        val firstSelected = selectWeightedBootSinscript(entries, ScriptedRandom(doubles = ArrayDeque(listOf(0.10))))
        assertEquals(entries[0].puaText, firstSelected?.puaText)
        assertTrue(firstSelected!!.puaText.all { it.code in 0xE000..0xE07F })

        // Roll 0.25 (>= 0.22) selects from the 0.78 non-WELCOME distribution
        val otherSelected = selectWeightedBootSinscript(entries, ScriptedRandom(doubles = ArrayDeque(listOf(0.25))))
        assertEquals(entries[1].puaText, otherSelected?.puaText)

        // Roll 0.99 selects the final entry
        val lastSelected = selectWeightedBootSinscript(entries, ScriptedRandom(doubles = ArrayDeque(listOf(0.99))))
        assertEquals(entries.last().puaText, lastSelected?.puaText)
    }
}
