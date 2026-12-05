/**
 * Unit & Robolectric tests for `FakeOsWorldState`, `FakeOsViewModel`, `StackBinderIcons`,
 * `FakeOsPostureResolver`, `SavedStateHandle <= 16,384` bytes, and the `5` agnostic cartridge hooks
 * (`ENG-OS-M1`).
 */
package com.chronicsynergy.withorwithoutit.os

import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import com.chronicsynergy.withorwithoutit.InMemorySimPreferencesRepository
import com.chronicsynergy.withorwithoutit.data.StoredSimState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FakeOsWorldStateTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun defaultHomeGrid_seedsFourUnlockedMovableIconsAndThreeBoltedSlotsWithProceduralStackVector() {
        val repo = InMemoryArgPersistenceRepository()
        val vm = FakeOsViewModel(persistenceRepository = repo)
        val icons = vm.worldState.value.homeGridIcons

        assertEquals(7, icons.size)

        val slot01 = icons.getValue(FakeOsGridDefaults.ID_APP_01)
        assertEquals(1, slot01.coordinate.toSlotNumber())
        assertEquals("", slot01.label)
        assertTrue(slot01.isMovable)
        assertFalse(slot01.isLocked)

        val slot02 = icons.getValue(FakeOsGridDefaults.ID_APP_02)
        assertEquals(2, slot02.coordinate.toSlotNumber())
        assertEquals("SYS.MIRROR", slot02.label)
        assertTrue(slot02.isMovable)
        assertFalse(slot02.isLocked)

        val slot03 = icons.getValue(FakeOsGridDefaults.ID_APP_03)
        assertEquals(3, slot03.coordinate.toSlotNumber())
        assertEquals("STACK", slot03.label)
        assertEquals("00/54", slot03.counterText)
        assertFalse(slot03.hasUnopenedPackBadge)
        assertTrue(slot03.isMovable)
        assertFalse(slot03.isLocked)

        // Verify Slot 03 procedural <= 24dp single-layer 2x2 binder-grid ImageVector with 1.75dp stroke
        val stackVector = StackBinderIcons.BinderGrid2x2
        assertTrue(stackVector.defaultWidth <= 24.dp)
        assertTrue(stackVector.defaultHeight <= 24.dp)
        assertEquals("Expected single-layer VectorGroup with 1 path node", 1, stackVector.root.size)
        val vectorPath = stackVector.root[0] as VectorPath
        assertEquals(1.75f, vectorPath.strokeLineWidth, 0.001f)

        val slot04 = icons.getValue(FakeOsGridDefaults.ID_SIM_NETWORK)
        assertEquals(4, slot04.coordinate.toSlotNumber())
        assertEquals("SIM & Network", slot04.label)
        assertTrue(slot04.isMovable)
        assertFalse(slot04.isLocked)

        val slot18 = icons.getValue(FakeOsGridDefaults.ID_SLOT_18)
        assertEquals(18, slot18.coordinate.toSlotNumber())
        assertEquals("UPDATING...", slot18.label)
        assertFalse(slot18.isMovable)
        assertTrue(slot18.isLocked)

        val slot21 = icons.getValue(FakeOsGridDefaults.ID_SLOT_21)
        assertEquals(21, slot21.coordinate.toSlotNumber())
        assertEquals("PENDING", slot21.label)
        assertFalse(slot21.isMovable)
        assertTrue(slot21.isLocked)

        val slot22 = icons.getValue(FakeOsGridDefaults.ID_SLOT_22)
        assertEquals(22, slot22.coordinate.toSlotNumber())
        assertEquals("parity_corrupt", slot22.slotDescriptor)
        assertEquals("", slot22.label)
        assertFalse(slot22.isMovable)
        assertTrue(slot22.isLocked)
    }

    @Test
    fun boltedSlots18_21_22_rejectMoveRequestsAndBlockMovableIconsTargetingBoltedCells() = runTest(testDispatcher) {
        val repo = InMemoryArgPersistenceRepository()
        val vm = FakeOsViewModel(persistenceRepository = repo)
        val freeCell = GridCoordinate.fromSlotNumber(10)

        // Direct move attempts on bolted slots 18, 21, 22 fail
        assertFalse(vm.moveHomeIcon("slot_18", freeCell))
        assertFalse(vm.moveHomeIcon("slot_21", freeCell))
        assertFalse(vm.moveHomeIcon("slot_22", freeCell))
        assertFalse(vm.moveHomeIcon("18", freeCell))
        assertFalse(vm.moveHomeIcon("21", freeCell))
        assertFalse(vm.moveHomeIcon("22", freeCell))

        // Moving unlocked Slot 01 onto bolted coordinates 18, 21, or 22 fails
        assertFalse(vm.moveHomeIcon("app_01", GridCoordinate.fromSlotNumber(18)))
        assertFalse(vm.moveHomeIcon("app_01", GridCoordinate.fromSlotNumber(21)))
        assertFalse(vm.moveHomeIcon("app_01", GridCoordinate.fromSlotNumber(22)))

        // Confirm bolted coordinates remain untouched
        val icons = vm.worldState.value.homeGridIcons
        assertEquals(18, icons.getValue("slot_18").coordinate.toSlotNumber())
        assertEquals(21, icons.getValue("slot_21").coordinate.toSlotNumber())
        assertEquals(22, icons.getValue("slot_22").coordinate.toSlotNumber())
        assertEquals(1, icons.getValue("app_01").coordinate.toSlotNumber())
    }

    @Test
    fun boltedSlots18_21_22_andSingleIconFoldersAreRejectedFromHomeFolderCreation() = runTest(testDispatcher) {
        val repo = InMemoryArgPersistenceRepository()
        val vm = FakeOsViewModel(persistenceRepository = repo)
        val freeCoord = GridCoordinate.fromSlotNumber(8)

        // Reject bolted slots in folder membership
        assertFalse(vm.createOrUpdateFolder("f1", "BAD18", listOf("app_01", "slot_18"), freeCoord))
        assertFalse(vm.createOrUpdateFolder("f2", "BAD21", listOf("app_02", "slot_21"), freeCoord))
        assertFalse(vm.createOrUpdateFolder("f3", "BAD22", listOf("app_03", "slot_22"), freeCoord))

        // Reject < 2 unlocked movable icons
        assertFalse(vm.createOrUpdateFolder("f4", "SINGLE", listOf("app_01"), freeCoord))
        assertFalse(vm.createOrUpdateFolder("f5", "DUP", listOf("app_01", "app_01"), freeCoord))

        // Reject placing a valid folder onto a bolted coordinate
        assertFalse(
            vm.createOrUpdateFolder(
                "f6",
                "BOLTED_CELL",
                listOf("app_01", "app_02"),
                GridCoordinate.fromSlotNumber(21),
            )
        )
        assertTrue(vm.worldState.value.folders.isEmpty())
    }

    @Test
    fun movableSlots01Through04_relocateSwapAndGroupIntoHomeFolderCleanly() = runTest(testDispatcher) {
        val repo = InMemoryArgPersistenceRepository()
        val vm = FakeOsViewModel(persistenceRepository = repo)

        // Move Slot 01 to empty cell 9 and Slot 04 to empty cell 12
        assertTrue(vm.moveHomeIcon("app_01", GridCoordinate.fromSlotNumber(9)))
        assertTrue(vm.moveHomeIcon("os_sim_network", GridCoordinate.fromSlotNumber(12)))
        assertEquals(9, vm.worldState.value.homeGridIcons.getValue("app_01").coordinate.toSlotNumber())
        assertEquals(12, vm.worldState.value.homeGridIcons.getValue("os_sim_network").coordinate.toSlotNumber())

        // Swap Slot 02 (at 2) onto Slot 03 (at 3)
        assertTrue(vm.moveHomeIcon("app_02", GridCoordinate.fromSlotNumber(3)))
        assertEquals(3, vm.worldState.value.homeGridIcons.getValue("app_02").coordinate.toSlotNumber())
        assertEquals(2, vm.worldState.value.homeGridIcons.getValue("app_03").coordinate.toSlotNumber())

        // Group >= 2 unlocked movable icons into a HomeFolder and persist
        assertTrue(
            vm.createOrUpdateFolder(
                folderId = "folder_system",
                title = "SYSTEM",
                memberIconIds = listOf("app_02", "app_03", "os_sim_network"),
                coordinate = GridCoordinate.fromSlotNumber(6),
            )
        )
        assertEquals(1, vm.worldState.value.folders.size)
        val folder = vm.worldState.value.folders.single()
        assertEquals(listOf("app_02", "app_03", "os_sim_network"), folder.memberIconIds)
        assertEquals(6, folder.coordinate.toSlotNumber())

        // Dissolve folder
        assertTrue(vm.dissolveFolder("folder_system"))
        assertTrue(vm.worldState.value.folders.isEmpty())
    }

    @Test
    fun stackCardSpades02Flow_enforcesZeroDuplicatesPostsNotificationAndAdvancesTo01Of54() = runTest(testDispatcher) {
        val repo = InMemoryArgPersistenceRepository()
        val vm = FakeOsViewModel(persistenceRepository = repo)

        assertEquals("00/54", vm.worldState.value.stackCounterText)
        assertFalse(vm.worldState.value.homeGridIcons.getValue("app_03").hasUnopenedPackBadge)

        // 1. Enqueue card_spades_02 -> returns true, lights badge, posts "1 UNOPENED PACK" notification
        assertTrue(vm.enqueuePackForCard("card_spades_02"))
        assertTrue(vm.worldState.value.homeGridIcons.getValue("app_03").hasUnopenedPackBadge)
        assertEquals(1, vm.worldState.value.unopenedPackQueue.size)
        assertEquals(1, vm.worldState.value.notifications.size)
        assertEquals("1 UNOPENED PACK", vm.worldState.value.notifications.single().title)

        // 2. Duplicate enqueue of card_spades_02 -> returns false, 0 duplicate queue entries, 0 extra notifications
        assertFalse(vm.enqueuePackForCard("card_spades_02"))
        assertEquals(1, vm.worldState.value.unopenedPackQueue.size)
        assertEquals(1, vm.worldState.value.notifications.size)

        // 3. Open pack -> pops card_spades_02 and clears unopened pack badge
        val opened = vm.openNextPack()
        assertEquals("card_spades_02", opened)
        assertNull(vm.openNextPack())
        assertFalse(vm.worldState.value.homeGridIcons.getValue("app_03").hasUnopenedPackBadge)

        // 4. Slot card into binder -> advances Slot 03 counter to 01/54 and blocks re-queueing
        assertTrue(vm.slotCardIntoBinder("card_spades_02"))
        assertEquals("01/54", vm.worldState.value.stackCounterText)
        assertEquals("01/54", vm.worldState.value.homeGridIcons.getValue("app_03").counterText)
        assertEquals(1, vm.telemetrySnapshot.value.stackUnlockedCount)
        assertEquals(54, vm.telemetrySnapshot.value.stackTotalCount)
        assertEquals(0, vm.telemetrySnapshot.value.unopenedPackCount)
        assertFalse(vm.enqueuePackForCard("card_spades_02"))
    }

    @Test
    fun osTelemetrySnapshot_exposesLiveSkinPolarityPostureWindowsStackAndCustomKeyState() = runTest(testDispatcher) {
        val repo = InMemoryArgPersistenceRepository()
        val simRepo = InMemorySimPreferencesRepository(
            initialState = StoredSimState(apiKey = "custom-root-key", isValidated = true),
        )
        val vm = FakeOsViewModel(
            persistenceRepository = repo,
            simPreferencesRepository = simRepo,
            initialPosture = DevicePosture.CompactPhone,
        )

        vm.updatePosture(DevicePosture.ExpandedDesktop, hingeAngleDegrees = 180f)
        vm.setSkinMode(OsSkinMode.RetroWin95)
        vm.setThemePolarity(OsThemePolarity.ForceDark)
        vm.openAppWindow(
            appId = "app_02",
            slotMode = WindowSlotMode.DesktopWindow(
                bounds = NormalizedWindowBounds(0.1f, 0.1f, 0.5f, 0.6f),
                zIndex = 2,
                isMinimized = false,
            ),
        )
        vm.openAppWindow(
            appId = "app_03",
            slotMode = WindowSlotMode.DesktopWindow(
                bounds = NormalizedWindowBounds(0.2f, 0.2f, 0.5f, 0.6f),
                zIndex = 3,
                isMinimized = true,
            ),
        )
        vm.enqueuePackForCard("card_clubs_01")

        val snapshot = vm.telemetrySnapshot.value
        assertEquals(OsSkinMode.RetroWin95, snapshot.activeSkin)
        assertEquals(OsThemePolarity.ForceDark, snapshot.polarity)
        assertEquals(DevicePosture.ExpandedDesktop, snapshot.posture)
        assertEquals(listOf("app_02"), snapshot.openAppIds)
        assertEquals(0, snapshot.stackUnlockedCount)
        assertEquals(54, snapshot.stackTotalCount)
        assertEquals(1, snapshot.unopenedPackCount)
        assertTrue(snapshot.hasCustomApiKeyOverride)
    }

    @Test
    fun postureResolverAndWindowModes_coverAllFourPosturesAndSplitAndDesktopWindowBounds() {
        assertEquals(
            DevicePosture.CompactPhone,
            FakeOsPostureResolver.resolve(widthDp = 390f, heightDp = 844f),
        )
        assertEquals(
            DevicePosture.MediumFoldFlat,
            FakeOsPostureResolver.resolve(widthDp = 700f, heightDp = 840f, isFoldingHalfOpened = false, hingeAngleDegrees = 180f),
        )
        assertEquals(
            DevicePosture.MediumTabletopHinge,
            FakeOsPostureResolver.resolve(widthDp = 700f, heightDp = 840f, isFoldingHalfOpened = false, hingeAngleDegrees = 105f),
        )
        assertEquals(
            DevicePosture.MediumTabletopHinge,
            FakeOsPostureResolver.resolve(widthDp = 900f, heightDp = 840f, isFoldingHalfOpened = true, hingeAngleDegrees = 92f),
        )
        assertEquals(
            DevicePosture.ExpandedDesktop,
            FakeOsPostureResolver.resolve(widthDp = 1280f, heightDp = 800f, isFoldingHalfOpened = false, hingeAngleDegrees = 180f),
        )

        val repo = InMemoryArgPersistenceRepository()
        val vm = FakeOsViewModel(persistenceRepository = repo, initialPosture = DevicePosture.MediumFoldFlat)
        vm.openAppWindow("app_01", WindowSlotMode.SplitLeft)
        vm.openAppWindow("app_02", WindowSlotMode.SplitRight)
        assertEquals(WindowSlotMode.SplitLeft, vm.worldState.value.openWindows[0].slotMode)
        assertEquals(WindowSlotMode.SplitRight, vm.worldState.value.openWindows[1].slotMode)

        val clamped = NormalizedWindowBounds(x = 0.95f, y = -0.3f, width = 0.5f, height = 0.05f).clamped()
        assertEquals(0.5f, clamped.x, 0.001f)
        assertEquals(0f, clamped.y, 0.001f)
        assertEquals(0.20f, clamped.height, 0.001f)
    }

    @Test
    fun savedStateHandle_capsTransientUiFlagsStrictlyUnder16384BytesWithZeroDurableLeakage() = runTest(testDispatcher) {
        val handle = SavedStateHandle()
        val repo = InMemoryArgPersistenceRepository()
        val vm = FakeOsViewModel(persistenceRepository = repo, savedStateHandle = handle)

        vm.setShadeExpanded(true)
        vm.setAppDrawerOpen(true)
        vm.setActiveSettingsTab("t".repeat(25_000))
        vm.enqueuePackForCard("card_spades_02")

        assertTrue(vm.estimateSavedStateBytes() <= MAX_SAVED_STATE_HANDLE_BYTES)
        assertEquals(
            setOf(
                FakeOsViewModel.KEY_IS_SHADE_EXPANDED,
                FakeOsViewModel.KEY_IS_APP_DRAWER_OPEN,
                FakeOsViewModel.KEY_ACTIVE_SETTINGS_TAB,
            ),
            handle.keys(),
        )

        // Re-create ViewModel with same SavedStateHandle -> transient UI survives process recreation
        val recreatedVm = FakeOsViewModel(persistenceRepository = repo, savedStateHandle = handle)
        assertTrue(recreatedVm.worldState.value.transientUi.isShadeExpanded)
        assertTrue(recreatedVm.worldState.value.transientUi.isAppDrawerOpen)
        assertTrue(recreatedVm.estimateSavedStateBytes() <= MAX_SAVED_STATE_HANDLE_BYTES)
    }

    @Test
    fun fiveAgnosticCartridgeHooks_lifecycleFixedDtMuteSoundFocusLockAndFlagsOperateDeterministically() = runTest(testDispatcher) {
        var playedCount = 0
        val fakeSoundBridge = object : CartridgeSoundBridge {
            override fun playSample(sampleId: Int, volume: Float, rate: Float): Boolean {
                playedCount += 1
                return true
            }

            override fun release() = Unit
        }

        val lifecycleLog = mutableListOf<String>()
        val callbacks = object : OsCartridgeHostCallbacks {
            override val cartridgeId: String = "cartridge_orbit_04"
            override fun onMount(slotMode: WindowSlotMode) {
                lifecycleLog.add("mount")
            }

            override fun onFocusChanged(isFocused: Boolean) {
                lifecycleLog.add("focus:$isFocused")
            }

            override fun onPause() {
                lifecycleLog.add("pause")
            }

            override fun onResume() {
                lifecycleLog.add("resume")
            }

            override fun onDispose(): String {
                lifecycleLog.add("dispose")
                return """{"wave":6}"""
            }
        }

        val repo = InMemoryArgPersistenceRepository()
        val vm = FakeOsViewModel(
            persistenceRepository = repo,
            soundBridge = fakeSoundBridge,
        )

        // (a) Uniform lifecycle across WindowSlotMode
        vm.mountCartridge("cartridge_orbit_04", WindowSlotMode.Fullscreen, callbacks)
        vm.focusCartridge("cartridge_orbit_04", isFocused = true)
        vm.pauseCartridge("cartridge_orbit_04")
        vm.resumeCartridge("cartridge_orbit_04")
        assertEquals(
            CartridgeLifecyclePhase.Resumed,
            vm.worldState.value.cartridgeSlots.getValue("cartridge_orbit_04").phase,
        )

        // (b) Deterministic fixed-dt accumulator (25ms frame -> 3 ticks at 1/120s = 8.333ms)
        val ticks = vm.stepFixedClock(0.0251f)
        assertEquals(3, ticks)
        assertEquals(3L, vm.worldState.value.fixedTimestep.completedTicks)

        // (c) Mute-aware audio gate
        assertTrue(vm.playCartridgeSound(sampleId = 1))
        assertEquals(1, playedCount)
        vm.setMuted(true)
        assertFalse(vm.playCartridgeSound(sampleId = 1))
        assertEquals(1, playedCount)

        // (d) Per-window input-capture focus lock cleared automatically on dispose
        vm.acquireInputFocusLock(
            WindowInputFocusLock(
                ownerAppId = "cartridge_orbit_04",
                captureTouch = true,
                captureKeyboard = true,
                capturePointer = true,
                captureHingeAngle = true,
            )
        )
        assertTrue(vm.worldState.value.inputFocusLock.isLocked)

        // (e) Per-cartridge durable flags + dispose snapshot
        vm.setCartridgeFlag("orbit_stage", "12")
        assertEquals("12", vm.worldState.value.cartridgeFlags["orbit_stage"])

        val snapshot = vm.disposeCartridge("cartridge_orbit_04")
        assertEquals("""{"wave":6}""", snapshot)
        assertFalse(vm.worldState.value.inputFocusLock.isLocked)
        assertEquals(listOf("mount", "focus:true", "pause", "resume", "dispose"), lifecycleLog)
    }
}
