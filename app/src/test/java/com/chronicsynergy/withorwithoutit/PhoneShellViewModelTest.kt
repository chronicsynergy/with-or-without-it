package com.chronicsynergy.withorwithoutit

import com.chronicsynergy.withorwithoutit.data.GeminiKeyValidator
import com.chronicsynergy.withorwithoutit.data.NetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.PhoneShellJsonParser
import com.chronicsynergy.withorwithoutit.data.ShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.ShellFeedbackController
import com.chronicsynergy.withorwithoutit.data.SimValidationResult
import com.chronicsynergy.withorwithoutit.model.PhoneShellConfig
import com.chronicsynergy.withorwithoutit.ui.PhoneRoute
import com.chronicsynergy.withorwithoutit.ui.PhoneShellViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class PhoneShellViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var shellConfig: PhoneShellConfig
    private lateinit var fakePrefs: InMemorySimPreferencesRepository
    private lateinit var fakeValidator: FakeGeminiKeyValidator
    private lateinit var fakeNetwork: FakeNetworkStatusProvider
    private lateinit var fakeFeedback: FakeFeedbackController

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val file = listOf(
            File("src/main/assets/compiled/phone_shell.json"),
            File("app/src/main/assets/compiled/phone_shell.json"),
        ).first { it.isFile }
        shellConfig = PhoneShellJsonParser.parse(file.readText(Charsets.UTF_8))

        fakePrefs = InMemorySimPreferencesRepository()
        fakeValidator = FakeGeminiKeyValidator()
        fakeNetwork = FakeNetworkStatusProvider(initialOnline = true)
        fakeFeedback = FakeFeedbackController()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(isDebugBuild: Boolean = true): PhoneShellViewModel = PhoneShellViewModel(
        shellConfigDataSource = object : ShellConfigDataSource {
            override fun loadPhoneShell(): PhoneShellConfig = shellConfig
        },
        simPreferencesRepository = fakePrefs,
        geminiKeyValidator = fakeValidator,
        networkStatusProvider = fakeNetwork,
        feedbackController = fakeFeedback,
        ioDispatcher = testDispatcher,
        isDebugBuild = isDebugBuild,
    )

    @Test
    fun `initial state starts on lock screen with 18_18 clock and 21 badge and unlocks to home grid`() {
        val vm = createViewModel()
        val initial = vm.uiState.value

        assertEquals(PhoneRoute.LockScreen, initial.route)
        assertEquals("18:18", initial.clockText)
        assertEquals(21, initial.badgeCount)
        assertTrue(initial.showSilentBadge)
        assertFalse(initial.isMuted)

        vm.unlockPhone()
        assertEquals(PhoneRoute.HomeGrid, vm.uiState.value.route)
    }

    @Test
    fun `mute toggle persists locally across ViewModel restarts and silences reject ticks`() {
        val vm = createViewModel()
        vm.unlockPhone()
        assertFalse(vm.uiState.value.isMuted)

        // Unmuted tap on locked slot 18 triggers haptic/audio reject tick
        vm.onAppSlotTapped(18)
        assertEquals(PhoneRoute.HomeGrid, vm.uiState.value.route)
        assertEquals(1, fakeFeedback.rejectTicks)
        assertEquals(18, vm.uiState.value.rejectedSlotPulse?.slotNumber)

        // Toggle mute ON -> persisted locally, suppresses reject tick on slot 21
        vm.toggleMute()
        assertTrue(vm.uiState.value.isMuted)
        vm.onAppSlotTapped(21)
        assertEquals(PhoneRoute.HomeGrid, vm.uiState.value.route)
        assertEquals(1, fakeFeedback.rejectTicks)
        assertEquals(21, vm.uiState.value.rejectedSlotPulse?.slotNumber)

        // Recreate ViewModel to verify persisted mute state
        val restartedVm = createViewModel()
        assertTrue(restartedVm.uiState.value.isMuted)
    }

    @Test
    fun `ghost slot 22 flickers silently without opening or playing sound`() {
        val vm = createViewModel()
        vm.unlockPhone()

        vm.onAppSlotTapped(22)

        assertEquals(PhoneRoute.HomeGrid, vm.uiState.value.route)
        assertEquals(1, vm.uiState.value.ghostFlickerCount)
        assertEquals(0, fakeFeedback.rejectTicks)
    }

    @Test
    fun `mandatory cloud AI gate blocks slots 01 and 02 when SIM key is absent`() {
        val vm = createViewModel()
        vm.unlockPhone()

        vm.onAppSlotTapped(1)
        val gateRoute01 = vm.uiState.value.route
        assertTrue(gateRoute01 is PhoneRoute.NoNetworkGate)
        assertEquals("01", (gateRoute01 as PhoneRoute.NoNetworkGate).attemptedSlot.slot)

        // Route from gate screen into SIM & Network settings, then back to Home
        vm.openSimSettings()
        assertEquals(PhoneRoute.SettingsSimNetwork, vm.uiState.value.route)

        vm.navigateBackToHome()
        assertEquals(PhoneRoute.HomeGrid, vm.uiState.value.route)

        // Slot 02 is also gated when SIM key is absent
        vm.onAppSlotTapped(2)
        val gateRoute02 = vm.uiState.value.route
        assertTrue(gateRoute02 is PhoneRoute.NoNetworkGate)
        assertEquals("02", (gateRoute02 as PhoneRoute.NoNetworkGate).attemptedSlot.slot)
    }

    @Test
    fun `validating SIM key unlocks M3 App 01 and M4 SYS MIRROR stages while offline or removal re-locks`() = runTest {
        fakeValidator.nextResult = SimValidationResult.InvalidKey("SIM KEY REJECTED")
        val vm = createViewModel()
        vm.unlockPhone()
        vm.openSimSettings()

        // Invalid key stays locked
        vm.validateAndSaveSimKey("invalid-test-token")
        assertFalse(vm.uiState.value.hasActiveCloudSignal)
        vm.navigateBackToHome()
        vm.onAppSlotTapped(1)
        assertTrue(vm.uiState.value.route is PhoneRoute.NoNetworkGate)

        // Valid key unlocks Cloud AI signal
        fakeValidator.nextResult = SimValidationResult.Valid
        vm.openSimSettings()
        vm.validateAndSaveSimKey("valid-test-token-9876")
        assertTrue(vm.uiState.value.hasActiveCloudSignal)
        assertNotNull(vm.uiState.value.maskedSimKey)

        // Slot 01 opens [M3 STAGE READY: APP_01]
        vm.navigateBackToHome()
        vm.onAppSlotTapped(1)
        assertEquals(PhoneRoute.StageReadyApp01, vm.uiState.value.route)
        vm.navigateBackToHome()
        assertEquals(PhoneRoute.HomeGrid, vm.uiState.value.route)

        // Slot 02 opens [M4 STAGE READY: SYS.MIRROR]
        vm.onAppSlotTapped(2)
        assertEquals(PhoneRoute.StageReadyApp02, vm.uiState.value.route)
        vm.navigateBackToHome()

        // Going offline immediately enforces NO NETWORK SIGNAL gate
        fakeNetwork.setOnline(false)
        assertFalse(vm.uiState.value.hasActiveCloudSignal)
        vm.onAppSlotTapped(1)
        assertTrue(vm.uiState.value.route is PhoneRoute.NoNetworkGate)

        // Restoring online restores signal, then removing SIM key re-locks
        fakeNetwork.setOnline(true)
        assertTrue(vm.uiState.value.hasActiveCloudSignal)
        vm.removeSimKey()
        assertFalse(vm.uiState.value.hasActiveCloudSignal)
        vm.navigateBackToHome()
        vm.onAppSlotTapped(2)
        assertTrue(vm.uiState.value.route is PhoneRoute.NoNetworkGate)
    }

    @Test
    fun `openDebugSandbox navigates only when isDebugBuild is true and is blocked in release builds`() {
        val debugVm = createViewModel(isDebugBuild = true)
        debugVm.unlockPhone()
        debugVm.openDebugSandbox()
        assertEquals(PhoneRoute.DebugMotionSandbox, debugVm.uiState.value.route)

        debugVm.navigateBackToHome()
        assertEquals(PhoneRoute.HomeGrid, debugVm.uiState.value.route)

        val releaseVm = createViewModel(isDebugBuild = false)
        releaseVm.unlockPhone()
        releaseVm.openDebugSandbox()
        assertEquals(PhoneRoute.HomeGrid, releaseVm.uiState.value.route)
    }

    @Test
    fun `keystore write failure during SIM key save fails closed without unlocking cloud gate`() = runTest {
        fakeValidator.nextResult = SimValidationResult.Valid
        fakePrefs.failOnSave = true

        val vm = createViewModel()
        vm.unlockPhone()
        vm.openSimSettings()
        vm.validateAndSaveSimKey("valid-test-token-fail-closed")

        assertFalse(vm.uiState.value.hasStoredSimKey)
        assertFalse(vm.uiState.value.isSimValidated)
        assertFalse(vm.uiState.value.hasActiveCloudSignal)
        assertNull(vm.uiState.value.maskedSimKey)
        assertNull(fakePrefs.loadState().apiKey)

        vm.navigateBackToHome()
        vm.onAppSlotTapped(1)
        assertTrue(vm.uiState.value.route is PhoneRoute.NoNetworkGate)
    }

    private class FakeGeminiKeyValidator : GeminiKeyValidator {
        var nextResult: SimValidationResult = SimValidationResult.Valid

        override suspend fun validateKey(apiKey: String): SimValidationResult = nextResult
    }

    private class FakeNetworkStatusProvider(initialOnline: Boolean) : NetworkStatusProvider {
        private val flow = MutableStateFlow(initialOnline)
        override val isOnline: StateFlow<Boolean> = flow

        fun setOnline(online: Boolean) {
            flow.value = online
        }

        override fun refreshOnlineStatus(): Boolean = flow.value
    }

    private class FakeFeedbackController : ShellFeedbackController {
        var rejectTicks: Int = 0
        var subtleTapTicks: Int = 0

        override fun playRejectTick() {
            rejectTicks += 1
        }

        override fun playSubtleTapTick() {
            subtleTapTicks += 1
        }
    }
}
