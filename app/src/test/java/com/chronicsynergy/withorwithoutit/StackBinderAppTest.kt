/**
 * Unit & Robolectric Compose UI verification suite for `ENG-M5` (`STACK` — `Slot 03` `app_03`):
 * - `0%`-saturation achromatic greyscale isolation (`#0A0A0C` -> `#141416` -> `#1C1C1E` ->
 *   `#8E8E93` -> `#FFFFFF`, `Haze 2.1.0` dark greyscale refraction, Spatial `0.6f`/`0.8f` vs.
 *   Effects `1.0f` springs) immune to `SystemDynamic`, `CustomOverride`, `ForceLight`, and `RetroWin95`;
 * - `54`-card procedural registry completeness & non-empty vector `Path` geometry (`54` cards +
 *   `back.png` + `box.png` + `5` suit/extras covers; `0` raster assets);
 * - `unopenedPackQueue` auto-entry onto floating `3D` Booster Pack stage + `28dp`–`36dp` `×` bypass;
 * - `360°` horizontal drag flip (`cameraDistance >= 12f * density`) & `0.0f -> 1.0f` top-crimp tear
 *   slicing with Mute-aware `OsHapticsController` `PRIMITIVE_TICK` + `PRIMITIVE_THUD`/`PRIMITIVE_CLICK`
 *   completion -> `openNextPack()` -> `[ SLOT INTO BINDER ]` / swipe-up `slotCardIntoBinder("card_spades_02")`
 *   `01/54` transition;
 * - Dual-View Binder (`5` Suit Tabs vs. Continuous `01–54` `3x3` Pages), `#141416` locked-pocket
 *   spoiler suppression (`sinscript.ttf` PUA `01`–`54` only), `120Hz` touch + passive
 *   `Sensor.TYPE_GAME_ROTATION_VECTOR` `3D` inspection (`0f` fallback when hardware absent, `> 90°`
 *   `180°` flip onto `back.png`), and `<PUA: / 02 54> • <PUA: OF SPADES TWO>` bottom glass pill;
 * - Multi-posture continuity across `CompactPhone`, `MediumFoldFlat` (`SplitLeft`/`SplitRight`),
 *   `MediumTabletopHinge`, and `ExpandedDesktop` (`DesktopWindow`).
 *
 * Attribution:
 * - Jetpack Compose UI Testing (`createComposeRule`, `performTouchInput`, `SemanticsMatcher`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose/testing`).
 * - Robolectric Android Unit Testing Framework:
 *   Copyright (C) Robolectric Contributors, MIT License (`https://robolectric.org/`).
 */
package com.chronicsynergy.withorwithoutit

import android.app.Application
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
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
import com.chronicsynergy.withorwithoutit.os.OsThemePolarity
import com.chronicsynergy.withorwithoutit.os.STACK_TOTAL_CARD_COUNT
import com.chronicsynergy.withorwithoutit.os.VibratorHardwareAdapter
import com.chronicsynergy.withorwithoutit.os.WindowSlotMode
import com.chronicsynergy.withorwithoutit.stack.AndroidGameRotationTiltSensorSource
import com.chronicsynergy.withorwithoutit.stack.StackAchromaticTokens
import com.chronicsynergy.withorwithoutit.stack.StackCardRegistry
import com.chronicsynergy.withorwithoutit.stack.StackSuitCategory
import com.chronicsynergy.withorwithoutit.stack.StackTiltSensorSource
import com.chronicsynergy.withorwithoutit.stack.TiltAnglesDegrees
import com.chronicsynergy.withorwithoutit.stack.buildBoosterPackGeometryProbeCounts
import com.chronicsynergy.withorwithoutit.stack.buildCardVectorGeometrySummary
import com.chronicsynergy.withorwithoutit.stack.buildInspectionSinscriptPillAnnotatedString
import com.chronicsynergy.withorwithoutit.stack.transcodeAsciiToSinscriptPua
import com.chronicsynergy.withorwithoutit.ui.PhoneShellViewModel
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressiveMotionTokens
import com.chronicsynergy.withorwithoutit.ui.expressive.HazeGlassActiveSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.expressive.Win95BevelSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.FakePhoneShellApp
import com.chronicsynergy.withorwithoutit.ui.screens.StackBinderApp
import com.chronicsynergy.withorwithoutit.ui.screens.StackCameraDistanceFactorSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.StackInspectRotationXSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.StackInspectRotationYSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.StackInspectShowingBackFaceSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.StackMotionEffectsDampingSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.StackMotionSpatialFastDampingSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.StackPackRotationYSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.StackPackShowingBackFaceSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.StackPackTearProgressSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.StackPocketBgArgbSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.StackPrimaryColorArgbSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.screens.StackRootBgArgbSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.theme.SinscriptFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
import kotlin.math.abs

@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [37], application = Application::class)
class StackBinderAppTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    private class RecordingHardwareVibrator : VibratorHardwareAdapter {
        val compositions = mutableListOf<List<HapticPrimitiveStep>>()
        val oneShots = mutableListOf<Pair<Long, Int>>()

        override fun hasVibrator(): Boolean = true
        override fun supportsAllPrimitives(primitives: List<HapticPrimitiveType>): Boolean = true
        override fun vibrateComposition(steps: List<HapticPrimitiveStep>): Boolean {
            compositions.add(steps)
            return true
        }
        override fun vibrateOneShotFallback(durationMs: Long, amplitude: Int): Boolean {
            oneShots.add(durationMs to amplitude)
            return true
        }
    }

    private data class ShellHarness(
        val shellVm: PhoneShellViewModel,
        val fakeOsVm: FakeOsViewModel,
        val repo: InMemoryArgPersistenceRepository,
        val hardwareVibrator: RecordingHardwareVibrator,
        val haptics: OsHapticsController,
    )

    private fun mountShellWithStackOpen(
        posture: DevicePosture = DevicePosture.CompactPhone,
        skinMode: OsSkinMode = OsSkinMode.WhiteLightExpressive,
        polarity: OsThemePolarity = OsThemePolarity.SystemDynamic,
        initialMuted: Boolean = false,
        queuedPacks: List<String> = emptyList(),
        unlockedCards: Set<String> = emptySet(),
    ): ShellHarness {
        val repo = InMemoryArgPersistenceRepository()
        val fakeOsVm = FakeOsViewModel(
            persistenceRepository = repo,
            savedStateHandle = SavedStateHandle(),
            initialPosture = posture,
        )
        runBlocking {
            fakeOsVm.setSkinMode(skinMode)
            fakeOsVm.setThemePolarity(polarity)
            fakeOsVm.setMuted(initialMuted)
            for (cardId in unlockedCards) {
                fakeOsVm.slotCardIntoBinder(cardId)
            }
            for (packCardId in queuedPacks) {
                fakeOsVm.enqueuePackForCard(packCardId)
            }
        }
        fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_03)

        val hardware = RecordingHardwareVibrator()
        val haptics = DefaultOsHapticsController(
            isMutedProvider = { fakeOsVm.worldState.value.isMuted },
            hardware = hardware,
        )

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
            isDebugBuild = true,
        )
        shellVm.unlockPhone()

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
                osHapticsController = haptics,
            )
        }
        composeRule.waitForIdle()
        return ShellHarness(shellVm, fakeOsVm, repo, hardware, haptics)
    }

    @Test
    fun test01_achromaticGreyscaleIsolation_immuneToCustomOverrideForceLightSystemDynamicAndRetroWin95() {
        val harness = mountShellWithStackOpen(
            posture = DevicePosture.CompactPhone,
            skinMode = OsSkinMode.RetroWin95,
            polarity = OsThemePolarity.CustomOverride(0xFFFF2244.toInt()),
        )

        val rootNode = composeRule.onNodeWithTag("stage_ready_app_03").fetchSemanticsNode()
        val rootBg = rootNode.config.getOrNull(StackRootBgArgbSemanticsKey)
        val primaryArgb = rootNode.config.getOrNull(StackPrimaryColorArgbSemanticsKey)
        val spatialFast = rootNode.config.getOrNull(StackMotionSpatialFastDampingSemanticsKey)
        val effectsCrit = rootNode.config.getOrNull(StackMotionEffectsDampingSemanticsKey)

        assertEquals(0xFF0A0A0C.toInt(), rootBg)
        assertEquals(0xFFFFFFFF.toInt(), primaryArgb)
        assertTrue(StackAchromaticTokens.isAchromaticGreyscaleArgb(rootBg!!))
        assertTrue(StackAchromaticTokens.isAchromaticGreyscaleArgb(primaryArgb!!))
        assertFalse(StackAchromaticTokens.isAchromaticGreyscaleArgb(0xFFFF2244.toInt()))
        assertEquals(ExpressiveMotionTokens.SPATIAL_FAST_DAMPING, spatialFast)
        assertEquals(ExpressiveMotionTokens.EFFECTS_CRITICAL_DAMPING, effectsCrit)

        // Immune to RetroWin95: 0 Win95 bevel nodes inside STACK, active greyscale Haze 2.1.0 glass inside STACK
        val win95NodesInStack = composeRule.onAllNodes(
            SemanticsMatcher.expectValue(Win95BevelSemanticsKey, true)
                .and(hasAnyAncestor(hasTestTag("stage_ready_app_03"))),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        assertEquals(0, win95NodesInStack.size)

        val hazeNodesInStack = composeRule.onAllNodes(
            SemanticsMatcher.expectValue(HazeGlassActiveSemanticsKey, true)
                .and(hasAnyAncestor(hasTestTag("stage_ready_app_03"))),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        assertTrue("Expected active dark greyscale Haze 2.1.0 surfaces inside STACK", hazeNodesInStack.isNotEmpty())

        // Switch outer OS to ForceLight and SystemDynamic -> STACK remains hard-locked #0A0A0C / #FFFFFF
        runBlocking {
            harness.fakeOsVm.setSkinMode(OsSkinMode.WhiteLightExpressive)
            harness.fakeOsVm.setThemePolarity(OsThemePolarity.ForceLight)
        }
        composeRule.waitForIdle()
        assertEquals(
            0xFF0A0A0C.toInt(),
            composeRule.onNodeWithTag("stage_ready_app_03")
                .fetchSemanticsNode().config.getOrNull(StackRootBgArgbSemanticsKey),
        )
        runBlocking {
            harness.fakeOsVm.setThemePolarity(OsThemePolarity.SystemDynamic)
        }
        composeRule.waitForIdle()
        assertEquals(
            0xFFFFFFFF.toInt(),
            composeRule.onNodeWithTag("stage_ready_app_03")
                .fetchSemanticsNode().config.getOrNull(StackPrimaryColorArgbSemanticsKey),
        )
    }

    @Test
    fun test02_cardRegistryCompleteness_definesAll54CanonicalCardsAcrossFourSuitsAndTwoJokers() {
        assertEquals(STACK_TOTAL_CARD_COUNT, StackCardRegistry.ALL_CARDS.size)
        assertEquals((1..54).toList(), StackCardRegistry.ALL_CARDS.map { it.binderNumber })
        assertEquals(54, StackCardRegistry.ALL_CARDS.map { it.id }.toSet().size)

        assertEquals(13, StackCardRegistry.cardsForSuit(StackSuitCategory.SPADES).size)
        assertEquals(13, StackCardRegistry.cardsForSuit(StackSuitCategory.CLUBS).size)
        assertEquals(13, StackCardRegistry.cardsForSuit(StackSuitCategory.DIAMONDS).size)
        assertEquals(13, StackCardRegistry.cardsForSuit(StackSuitCategory.HEARTS).size)
        assertEquals(2, StackCardRegistry.cardsForSuit(StackSuitCategory.EXTRAS).size)

        for (suit in listOf("spades", "clubs", "diamonds", "hearts")) {
            for (rank in 1..13) {
                val id = String.format("card_%s_%02d", suit, rank)
                assertNotNull("Missing canonical card $id", StackCardRegistry.cardById(id))
            }
        }
        assertNotNull(StackCardRegistry.cardById("card_joker_01"))
        assertNotNull(StackCardRegistry.cardById("card_joker_02"))

        val spades02 = StackCardRegistry.cardById(StackCardRegistry.CARD_SPADES_02_ID)!!
        assertEquals(2, spades02.binderNumber)
        assertEquals("/ 02 54", spades02.sinscriptSlotSpanAscii)
        assertEquals("OF SPADES TWO", spades02.sinscriptTitleSpanAscii)
    }

    @Test
    fun test03_proceduralVectorGeometry_buildsNonEmptyPathsForAll54CardsBackBoxAndFiveSuitCovers() {
        for (card in StackCardRegistry.ALL_CARDS) {
            val summary = buildCardVectorGeometrySummary(card)
            assertTrue("Expected non-empty procedural Path for ${card.id}", summary.hasNonEmptyPrimaryPath)
            when {
                card.isJoker -> {
                    assertEquals("JKR", summary.centerWord)
                    assertEquals(4, summary.cornerEmblemCount)
                }
                card.isAceOfSpades -> {
                    assertEquals("SYNISTER/STACK", summary.centerWord)
                    assertEquals(6, summary.wingRayCount)
                    assertEquals(1, summary.pipCount)
                }
                card.rank in 1..10 -> {
                    assertEquals(card.rank, summary.pipCount)
                }
                card.rank == 11 -> assertEquals("JCK", summary.centerWord)
                card.rank == 12 -> assertEquals("QUN", summary.centerWord)
                card.rank == 13 -> assertEquals("KNG", summary.centerWord)
            }
        }
        val (frontOk, backOk, cardBackOk) = buildBoosterPackGeometryProbeCounts()
        assertTrue(frontOk)
        assertTrue(backOk)
        assertTrue(cardBackOk)
    }

    @Test
    fun test04_unopenedPackQueueAutoEntry_opens3dBoosterPackStageAndCloseButtonBypassesWithoutRipping() {
        val harness = mountShellWithStackOpen(
            queuedPacks = listOf(StackCardRegistry.CARD_SPADES_02_ID),
        )

        composeRule.onNodeWithTag("stack_pack_stage_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("stack_booster_pack_3d").assertIsDisplayed()

        // Verify top-end × button resides within 28dp..36dp
        val closeBounds = composeRule.onNodeWithTag("stack_pack_close_to_binder")
            .fetchSemanticsNode().boundsInRoot
        val closeWidthDp = with(composeRule.density) { closeBounds.width.toDp() }
        val closeHeightDp = with(composeRule.density) { closeBounds.height.toDp() }
        assertTrue("Expected × width in 28dp..36dp, got $closeWidthDp", closeWidthDp in 28.dp..36.dp)
        assertTrue("Expected × height in 28dp..36dp, got $closeHeightDp", closeHeightDp in 28.dp..36.dp)

        // Tap × -> dismisses pack overlay into Binder without consuming unopenedPackQueue
        composeRule.onNodeWithTag("stack_pack_close_to_binder").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("stack_pack_stage_overlay").assertDoesNotExist()
        composeRule.onNodeWithTag("stack_binder_workspace").assertIsDisplayed()
        assertEquals(listOf(StackCardRegistry.CARD_SPADES_02_ID), harness.fakeOsVm.worldState.value.unopenedPackQueue)
        assertEquals("00/54", harness.fakeOsVm.worldState.value.stackCounterText)
        composeRule.onNodeWithTag("stack_reopen_pack_stage_button").assertIsDisplayed()
    }

    @Test
    fun test05_boosterPack360HorizontalDragFlip_rotatesBetweenPackFrontAndPackBackWithCameraDistance() {
        mountShellWithStackOpen(
            queuedPacks = listOf(StackCardRegistry.CARD_SPADES_02_ID),
        )

        val initialNode = composeRule.onNodeWithTag("stack_booster_pack_3d").fetchSemanticsNode()
        val cameraFactor = initialNode.config.getOrNull(StackCameraDistanceFactorSemanticsKey) ?: 0f
        assertTrue("Expected cameraDistance factor >= 12f, got $cameraFactor", cameraFactor >= 12f)
        assertEquals(false, initialNode.config.getOrNull(StackPackShowingBackFaceSemanticsKey))

        // Drag across body to flip ~180° onto Pack Back
        composeRule.onNodeWithTag("stack_booster_pack_body").performTouchInput {
            down(Offset(width * 0.12f, height * 0.50f))
            moveBy(Offset(width * 0.72f, 0f))
            up()
        }
        composeRule.waitForIdle()

        val flippedNode = composeRule.onNodeWithTag("stack_booster_pack_3d").fetchSemanticsNode()
        val flippedYaw = flippedNode.config.getOrNull(StackPackRotationYSemanticsKey) ?: 0f
        assertTrue("Expected horizontal drag to rotate rotationY > 95°, got $flippedYaw", flippedYaw > 95f)
        assertEquals(true, flippedNode.config.getOrNull(StackPackShowingBackFaceSemanticsKey))

        // Continue dragging another ~180° to complete full 360° flip back to Pack Front
        composeRule.onNodeWithTag("stack_booster_pack_body").performTouchInput {
            down(Offset(width * 0.12f, height * 0.50f))
            moveBy(Offset(width * 0.72f, 0f))
            up()
        }
        composeRule.waitForIdle()

        val fullSpinNode = composeRule.onNodeWithTag("stack_booster_pack_3d").fetchSemanticsNode()
        val fullYaw = fullSpinNode.config.getOrNull(StackPackRotationYSemanticsKey) ?: 0f
        assertTrue("Expected 360° cumulative yaw > 280°, got $fullYaw", fullYaw > 280f)
        assertEquals(false, fullSpinNode.config.getOrNull(StackPackShowingBackFaceSemanticsKey))
    }

    @Test
    fun test06_topCrimpTearAndSlotIntoBinder_slices0To1FiresMuteAwareHapticsOpensNextPackAndSlotsCardSpades02() {
        val harness = mountShellWithStackOpen(
            queuedPacks = listOf(StackCardRegistry.CARD_SPADES_02_ID),
            initialMuted = false,
        )

        // Slice top crimp horizontally 0.0f -> 1.0f
        composeRule.onNodeWithTag("stack_pack_crimp_strip").performTouchInput {
            swipeRight(startX = 4f, endX = width - 2f, durationMillis = 240L)
        }
        composeRule.mainClock.advanceTimeBy(800L)
        composeRule.waitForIdle()

        // Verify Mute-aware PRIMITIVE_TICK drag ticks + PRIMITIVE_THUD/PRIMITIVE_CLICK completion fired
        val firedPrimitives = harness.hardwareVibrator.compositions.flatten().map { it.primitive }
        assertTrue("Expected PRIMITIVE_TICK during top-crimp tear", HapticPrimitiveType.TICK in firedPrimitives)
        assertTrue("Expected PRIMITIVE_THUD on rip completion", HapticPrimitiveType.THUD in firedPrimitives)
        assertTrue("Expected PRIMITIVE_CLICK on rip completion", HapticPrimitiveType.CLICK in firedPrimitives)

        // openNextPack() moved card_spades_02 out of unopenedPackQueue into revealed 3D stage
        assertTrue(harness.fakeOsVm.worldState.value.unopenedPackQueue.isEmpty())
        composeRule.onNodeWithTag("stack_revealed_card_stage").assertIsDisplayed()
        composeRule.onNodeWithTag("stack_slot_into_binder_button").assertIsDisplayed()

        // Tap [ SLOT INTO BINDER ] -> calls slotCardIntoBinder("card_spades_02") -> 01/54
        composeRule.onNodeWithTag("stack_slot_into_binder_button").performClick()
        composeRule.mainClock.advanceTimeBy(500L)
        composeRule.waitForIdle()

        assertEquals(setOf(StackCardRegistry.CARD_SPADES_02_ID), harness.fakeOsVm.worldState.value.unlockedCards)
        assertEquals("01/54", harness.fakeOsVm.worldState.value.stackCounterText)
        composeRule.onNodeWithTag("stack_pack_stage_overlay").assertDoesNotExist()
        composeRule.onNodeWithTag("stack_unlocked_card_card_spades_02").assertIsDisplayed()
        composeRule.onNodeWithText("01/54").assertIsDisplayed()
    }

    @Test
    fun test07_packRipHaptics_suppressedCompletelyWhenGlobalOsMuteIsEnabled_andSwipeUpSlotsCard() {
        val harness = mountShellWithStackOpen(
            queuedPacks = listOf("card_clubs_07"),
            initialMuted = true,
        )

        composeRule.onNodeWithTag("stack_pack_crimp_strip").performTouchInput {
            swipeRight(startX = 4f, endX = width - 2f, durationMillis = 220L)
        }
        composeRule.mainClock.advanceTimeBy(800L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("stack_revealed_card_3d").assertIsDisplayed()

        // Swipe up on revealed card to slot into binder
        composeRule.onNodeWithTag("stack_revealed_card_3d").performTouchInput {
            swipeUp(startY = bottom - 20f, endY = top + 10f, durationMillis = 150L)
        }
        composeRule.mainClock.advanceTimeBy(500L)
        composeRule.waitForIdle()

        assertEquals(setOf("card_clubs_07"), harness.fakeOsVm.worldState.value.unlockedCards)
        assertEquals("01/54", harness.fakeOsVm.worldState.value.stackCounterText)
        assertEquals("Muted OS must suppress 100% of haptic compositions", 0, harness.hardwareVibrator.compositions.size)
        assertEquals("Muted OS must suppress 100% of one-shot fallbacks", 0, harness.hardwareVibrator.oneShots.size)
    }

    @Test
    fun test08_shortAbortedTopCrimpDrag_springsBackToZeroWithoutConsumingUnopenedPack() {
        val harness = mountShellWithStackOpen(
            queuedPacks = listOf(StackCardRegistry.CARD_SPADES_02_ID),
        )

        composeRule.onNodeWithTag("stack_pack_crimp_strip").performTouchInput {
            down(Offset(6f, height * 0.5f))
            moveBy(Offset(width * 0.16f, 0f))
            up()
        }
        composeRule.mainClock.advanceTimeBy(700L)
        composeRule.waitForIdle()

        val tearVal = composeRule.onNodeWithTag("stack_booster_pack_3d")
            .fetchSemanticsNode().config.getOrNull(StackPackTearProgressSemanticsKey) ?: -1f
        assertTrue("Expected aborted tear to spring back near 0f, got $tearVal", tearVal < 0.05f)
        assertEquals(listOf(StackCardRegistry.CARD_SPADES_02_ID), harness.fakeOsVm.worldState.value.unopenedPackQueue)
        composeRule.onNodeWithTag("stack_pack_stage_overlay").assertIsDisplayed()
    }

    @Test
    fun test09_dualViewBinderToggle_switchesBetweenFiveSuitTabsAndContinuous01To54ThreeByThreePages() {
        mountShellWithStackOpen()

        // Default: 5 Suit Tabs mode
        composeRule.onNodeWithTag("stack_suit_tabs_view").assertIsDisplayed()
        composeRule.onNodeWithText("Spades [13]").assertIsDisplayed()
        composeRule.onNodeWithText("Clubs [13]").assertIsDisplayed()
        composeRule.onNodeWithTag("stack_suit_tab_diamonds").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("stack_suit_tab_hearts").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("stack_suit_tab_extras").performScrollTo().assertIsDisplayed()

        // Tap Extras [2] tab -> displays Jokers 53 & 54
        composeRule.onNodeWithTag("stack_suit_tab_extras").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stack_suit_cover_extras").assertIsDisplayed()
        composeRule.onNodeWithTag("stack_locked_pocket_card_joker_01").assertIsDisplayed()
        composeRule.onNodeWithTag("stack_locked_pocket_card_joker_02").assertIsDisplayed()

        // Toggle to Continuous 01-54 3x3 Binder Pages
        composeRule.onNodeWithTag("stack_mode_pages_3x3").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stack_pages_3x3_view").assertIsDisplayed()
        composeRule.onNodeWithTag("stack_binder_3x3_page_0").assertIsDisplayed()
        composeRule.onNodeWithTag("stack_locked_pocket_card_spades_01").assertIsDisplayed()
        composeRule.onNodeWithTag("stack_locked_pocket_card_spades_09").assertIsDisplayed()

        // Advance to Page 6 (slots 46-54) and verify slots 46 and 54
        repeat(5) {
            composeRule.onNodeWithTag("stack_page_next").performClick()
            composeRule.mainClock.advanceTimeBy(400L)
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag("stack_binder_3x3_page_5").assertIsDisplayed()
        composeRule.onNodeWithTag("stack_locked_pocket_card_joker_02").assertIsDisplayed()
    }

    @Test
    fun test10_lockedPocketSpoilerSuppression_rendersRecessed141416InnerShadowWithOnlySinscriptPua01To54() {
        mountShellWithStackOpen(unlockedCards = emptySet())

        val pocket02Node = composeRule.onNodeWithTag("stack_locked_pocket_card_spades_02").fetchSemanticsNode()
        assertEquals(0xFF141416.toInt(), pocket02Node.config.getOrNull(StackPocketBgArgbSemanticsKey))

        val exposedText = pocket02Node.config.getOrNull(SemanticsProperties.Text)
            ?.joinToString("") { it.text }
            ?: ""
        val expectedPua02 = transcodeAsciiToSinscriptPua("02")
        assertEquals(expectedPua02, exposedText)
        assertTrue(
            "Locked pocket must contain ONLY sinscript.ttf PUA U+E000..U+E07F",
            exposedText.all { it.code in 0xE000..0xE07F },
        )
        assertFalse(exposedText.any { it.code in 0x0021..0x007E })
        assertFalse(exposedText.contains("SPADE", ignoreCase = true))
        assertFalse(exposedText.contains("TWO", ignoreCase = true))

        // Tapping locked pocket must NOT open card inspection
        composeRule.onNodeWithTag("stack_locked_pocket_card_spades_02").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stack_card_inspection_overlay").assertDoesNotExist()
    }

    @Test
    fun test11_unlockedCardInspection_supportsTouchAndGyroscope3dTiltGracefulNoSensorZeroDeltaAnd180BackFlip() {
        // Verify hardware-absent Sensor.TYPE_GAME_ROTATION_VECTOR returns (0f, 0f) gracefully
        val androidTiltSource = AndroidGameRotationTiltSensorSource(context)
        val initialDelta = runBlocking { androidTiltSource.observeTiltDeltas().first() }
        assertEquals(TiltAnglesDegrees.Zero, initialDelta)

        // Mount StackBinderApp directly with injectable gyro tilt flow to verify live tilt + 180° flip
        val gyroFlow = MutableStateFlow(TiltAnglesDegrees(pitchX = 7.5f, rollY = -6.0f))
        val customTiltSource = StackTiltSensorSource { gyroFlow }

        composeRule.setContent {
            StackBinderApp(
                unlockedCards = setOf(StackCardRegistry.CARD_SPADES_02_ID),
                unopenedPackQueue = emptyList(),
                tiltSensorSource = customTiltSource,
                onOpenNextPack = { null },
                onSlotCardIntoBinder = { false },
                onBackToHome = {},
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("stack_unlocked_card_card_spades_02").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("stack_card_inspection_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("stack_inspected_card_front_face").assertIsDisplayed()

        val frontNode = composeRule.onNodeWithTag("stack_inspected_card_3d").fetchSemanticsNode()
        val pitchX = frontNode.config.getOrNull(StackInspectRotationXSemanticsKey) ?: 0f
        val yawY = frontNode.config.getOrNull(StackInspectRotationYSemanticsKey) ?: 0f
        assertTrue("Expected passive gyro pitch delta applied (~7.5f), got $pitchX", abs(pitchX - 7.5f) < 0.25f)
        assertTrue("Expected passive gyro roll delta applied (~-6.0f), got $yawY", abs(yawY - (-6.0f)) < 0.25f)
        assertEquals(false, frontNode.config.getOrNull(StackInspectShowingBackFaceSemanticsKey))

        // Drag horizontally > 90° across inspected card -> flips 180° onto back.png
        composeRule.onNodeWithTag("stack_inspected_card_3d").performTouchInput {
            down(Offset(width * 0.10f, height * 0.50f))
            moveBy(Offset(width * 0.72f, 0f))
            up()
        }
        composeRule.mainClock.advanceTimeBy(900L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("stack_inspected_card_back_face").assertIsDisplayed()
        val backNode = composeRule.onNodeWithTag("stack_inspected_card_3d").fetchSemanticsNode()
        assertEquals(true, backNode.config.getOrNull(StackInspectShowingBackFaceSemanticsKey))
        val settledBackYaw = backNode.config.getOrNull(StackInspectRotationYSemanticsKey) ?: 0f
        assertTrue("Expected genuine 180° 3D rotationY on back face, got $settledBackYaw", settledBackYaw in 160f..195f)
    }

    @Test
    fun test12_inspectionBottomSinscriptPill_rendersTwoPuaSpansSeparatedByBulletForCardSpades02AndJokers() {
        val spades02 = StackCardRegistry.cardById(StackCardRegistry.CARD_SPADES_02_ID)!!
        val annotated = buildInspectionSinscriptPillAnnotatedString(spades02)

        val sinscriptSpans = annotated.spanStyles.filter { it.item.fontFamily == SinscriptFontFamily }
        assertEquals("Expected exactly 2 sinscript.ttf PUA spans", 2, sinscriptSpans.size)

        val expectedSlotPua = transcodeAsciiToSinscriptPua("/ 02 54")
        val expectedTitlePua = transcodeAsciiToSinscriptPua("OF SPADES TWO")
        assertEquals("$expectedSlotPua \u2022 $expectedTitlePua", annotated.text)

        mountShellWithStackOpen(unlockedCards = setOf(StackCardRegistry.CARD_SPADES_02_ID))
        composeRule.onNodeWithTag("stack_unlocked_card_card_spades_02").performClick()
        composeRule.waitForIdle()

        val pillNode = composeRule.onNodeWithTag("stack_inspect_sinscript_pill").fetchSemanticsNode()
        val exposedPillText = pillNode.config.getOrNull(SemanticsProperties.Text)
            ?.joinToString("") { it.text }
            ?: ""
        assertEquals("$expectedSlotPua \u2022 $expectedTitlePua", exposedPillText)
        assertTrue(exposedPillText.contains('\u2022'))
        assertFalse(
            "Inspection pill must expose 0 printable ASCII U+0021..U+007E characters",
            exposedPillText.any { it.code in 0x0021..0x007E },
        )

        // Verify Joker PUA formatting too
        val joker01 = StackCardRegistry.cardById("card_joker_01")!!
        val jokerPill = buildInspectionSinscriptPillAnnotatedString(joker01)
        assertEquals(
            "${transcodeAsciiToSinscriptPua("/ 53 54")} \u2022 ${transcodeAsciiToSinscriptPua("JOKER ONE")}",
            jokerPill.text,
        )
    }

    @Test
    fun test13_multiPostureContinuity_rendersStackBinderAcrossCompactMediumSplitMediumTabletopAndExpandedDesktop() {
        val harness = mountShellWithStackOpen(
            posture = DevicePosture.CompactPhone,
            unlockedCards = setOf(StackCardRegistry.CARD_SPADES_02_ID),
        )

        // 1. CompactPhone Fullscreen
        composeRule.onNodeWithTag("fullscreen_window_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_ready_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("stack_unlocked_card_card_spades_02").assertIsDisplayed()

        // 2. MediumFoldFlat SplitRight & SplitLeft
        composeRule.runOnIdle {
            harness.fakeOsVm.updatePosture(DevicePosture.MediumFoldFlat, hingeAngleDegrees = 180f)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_01, WindowSlotMode.SplitLeft)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_03, WindowSlotMode.SplitRight)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("split_window_right_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_ready_app_03").assertIsDisplayed()

        composeRule.runOnIdle {
            harness.fakeOsVm.swapSplitPanes()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("split_window_left_app_03").assertIsDisplayed()

        // 3. MediumTabletopHinge
        composeRule.runOnIdle {
            harness.fakeOsVm.updatePosture(DevicePosture.MediumTabletopHinge, hingeAngleDegrees = 105f)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_03, WindowSlotMode.Fullscreen)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tabletop_stage_window_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_ready_app_03").assertIsDisplayed()

        // 4. ExpandedDesktop DesktopWindow
        composeRule.runOnIdle {
            harness.fakeOsVm.updatePosture(DevicePosture.ExpandedDesktop, hingeAngleDegrees = 180f)
            harness.fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_APP_03)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_window_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_ready_app_03").assertIsDisplayed()
    }

    @Test
    fun test14_unopenedPackNotificationToStackRipFlow_updatesOsGridCounterFrom00To01AndClearsBadge() {
        val repo = InMemoryArgPersistenceRepository()
        val fakeOsVm = FakeOsViewModel(
            persistenceRepository = repo,
            savedStateHandle = SavedStateHandle(),
            initialPosture = DevicePosture.CompactPhone,
        )
        runBlocking {
            fakeOsVm.enqueuePackForCard(StackCardRegistry.CARD_SPADES_02_ID)
        }
        assertTrue(fakeOsVm.worldState.value.homeGridIcons.getValue(FakeOsGridDefaults.ID_APP_03).hasUnopenedPackBadge)
        assertEquals("00/54", fakeOsVm.worldState.value.stackCounterText)

        // Tap "1 UNOPENED PACK" notification -> opens Slot 03 (STACK)
        val notificationId = fakeOsVm.worldState.value.notifications.single().id
        fakeOsVm.onNotificationTapped(notificationId)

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
            isDebugBuild = true,
        )
        shellVm.unlockPhone()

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
                osWorldState = worldState,
                fakeOsViewModel = fakeOsVm,
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("stack_pack_stage_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("stack_pack_crimp_strip").performTouchInput {
            swipeRight(startX = 4f, endX = width - 2f, durationMillis = 220L)
        }
        composeRule.mainClock.advanceTimeBy(800L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("stack_slot_into_binder_button").performClick()
        composeRule.mainClock.advanceTimeBy(500L)
        composeRule.waitForIdle()

        assertEquals("01/54", fakeOsVm.worldState.value.stackCounterText)
        assertFalse(fakeOsVm.worldState.value.homeGridIcons.getValue(FakeOsGridDefaults.ID_APP_03).hasUnopenedPackBadge)
        assertEquals("01/54", fakeOsVm.worldState.value.homeGridIcons.getValue(FakeOsGridDefaults.ID_APP_03).counterText)
    }
}
