package com.chronicsynergy.withorwithoutit.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.chronicsynergy.withorwithoutit.BuildConfig
import com.chronicsynergy.withorwithoutit.data.GeminiKeyValidator
import com.chronicsynergy.withorwithoutit.data.NetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.ShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.ShellFeedbackController
import com.chronicsynergy.withorwithoutit.data.SimKeyStorageException
import com.chronicsynergy.withorwithoutit.data.SimPreferencesRepository
import com.chronicsynergy.withorwithoutit.data.SimValidationResult
import com.chronicsynergy.withorwithoutit.model.AppSlotConfig
import com.chronicsynergy.withorwithoutit.model.NetworkMode
import com.chronicsynergy.withorwithoutit.model.SlotState
import com.chronicsynergy.withorwithoutit.model.SoundDefault
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

class PhoneShellViewModel(
    shellConfigDataSource: ShellConfigDataSource,
    private val simPreferencesRepository: SimPreferencesRepository,
    private val geminiKeyValidator: GeminiKeyValidator,
    private val networkStatusProvider: NetworkStatusProvider,
    private val feedbackController: ShellFeedbackController,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val isDebugBuild: Boolean = BuildConfig.DEBUG,
) : ViewModel() {

    private val shellConfig = shellConfigDataSource.loadPhoneShell()
    private val slotsByNumber: Map<Int, AppSlotConfig> = shellConfig.slotsByPosition()
    private var rejectPulseSequence: Int = 0

    private val _uiState: MutableStateFlow<PhoneShellUiState>

    init {
        val storedSim = simPreferencesRepository.loadState()
        val defaultMuted = shellConfig.soundDefault == SoundDefault.MUTED
        val initialMuted = storedSim.mutedOverride ?: defaultMuted
        val initialOnline = networkStatusProvider.refreshOnlineStatus()

        _uiState = MutableStateFlow(
            PhoneShellUiState(
                shellConfig = shellConfig,
                route = PhoneRoute.LockScreen,
                isMuted = initialMuted,
                hasStoredSimKey = !storedSim.apiKey.isNullOrBlank(),
                maskedSimKey = storedSim.apiKey?.let(::maskSimKey),
                isSimValidated = storedSim.isValidated && !storedSim.apiKey.isNullOrBlank(),
                isNetworkOnline = initialOnline,
            )
        )

        viewModelScope.launch {
            networkStatusProvider.isOnline.collect { online ->
                _uiState.update { current ->
                    current.copy(isNetworkOnline = online)
                }
            }
        }
    }

    val uiState: StateFlow<PhoneShellUiState> = _uiState.asStateFlow()

    fun unlockPhone() {
        val current = _uiState.value
        if (current.route == PhoneRoute.LockScreen) {
            if (!current.isMuted) {
                feedbackController.playSubtleTapTick()
            }
            _uiState.update { it.copy(route = PhoneRoute.HomeGrid) }
        }
    }

    fun lockPhone() {
        _uiState.update { it.copy(route = PhoneRoute.LockScreen) }
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.isMuted
        simPreferencesRepository.saveMutedPreference(nextMuted)
        _uiState.update { it.copy(isMuted = nextMuted) }
        if (!nextMuted) {
            feedbackController.playSubtleTapTick()
        }
    }

    fun onAppSlotTapped(slotNumber: Int) {
        val slot = slotsByNumber[slotNumber] ?: return
        val current = _uiState.value

        when (slot.state) {
            SlotState.LOCKED -> {
                rejectPulseSequence += 1
                if (!current.isMuted) {
                    feedbackController.playRejectTick()
                }
                _uiState.update {
                    it.copy(
                        rejectedSlotPulse = RejectedSlotPulse(
                            slotNumber = slot.slotNumber,
                            sequence = rejectPulseSequence,
                        )
                    )
                }
            }

            SlotState.GHOST -> {
                _uiState.update {
                    it.copy(ghostFlickerCount = it.ghostFlickerCount + 1)
                }
            }

            SlotState.ACTIVE -> {
                val online = networkStatusProvider.refreshOnlineStatus()
                val updated = _uiState.updateAndGet {
                    it.copy(isNetworkOnline = online)
                }

                if (!updated.isMuted) {
                    feedbackController.playSubtleTapTick()
                }

                val isStackBinderSlot = slot.appId == "app_03_stack" || slot.slotNumber == 3
                val gateRequired = !isStackBinderSlot && shellConfig.network == NetworkMode.MANDATORY_CLOUD_AI
                if (gateRequired && !updated.hasActiveCloudSignal) {
                    _uiState.update {
                        it.copy(route = PhoneRoute.NoNetworkGate(attemptedSlot = slot))
                    }
                    return
                }

                val destination = resolveActiveStageRoute(slot)
                _uiState.update { it.copy(route = destination) }
            }
        }
    }

    fun openSimSettings() {
        if (!_uiState.value.isMuted) {
            feedbackController.playSubtleTapTick()
        }
        _uiState.update {
            it.copy(
                route = PhoneRoute.SettingsSimNetwork,
                simStatusMessage = null,
            )
        }
    }

    fun navigateBackToHome() {
        _uiState.update {
            it.copy(
                route = PhoneRoute.HomeGrid,
                simStatusMessage = null,
            )
        }
    }

    fun openDebugSandbox() {
        if (!isDebugBuild) return
        _uiState.update {
            it.copy(
                route = PhoneRoute.DebugMotionSandbox,
                simStatusMessage = null,
            )
        }
    }

    fun validateAndSaveSimKey(rawKeyInput: String) {
        val trimmed = rawKeyInput.trim()
        if (trimmed.isEmpty()) {
            _uiState.update {
                it.copy(simStatusMessage = "ENTER GEMINI SIM KEY BEFORE VALIDATING")
            }
            return
        }

        _uiState.update {
            it.copy(
                isValidatingKey = true,
                simStatusMessage = "CONTACTING CLOUD AI NETWORK...",
            )
        }

        viewModelScope.launch(ioDispatcher) {
            val online = networkStatusProvider.refreshOnlineStatus()
            val result = geminiKeyValidator.validateKey(trimmed)

            when (result) {
                SimValidationResult.Valid -> {
                    val saved = try {
                        simPreferencesRepository.saveValidatedSimKey(trimmed)
                        true
                    } catch (_: SimKeyStorageException) {
                        false
                    }
                    if (saved) {
                        val refreshedOnline = networkStatusProvider.refreshOnlineStatus()
                        _uiState.update {
                            it.copy(
                                isValidatingKey = false,
                                hasStoredSimKey = true,
                                maskedSimKey = maskSimKey(trimmed),
                                isSimValidated = true,
                                isNetworkOnline = refreshedOnline,
                                simStatusMessage = "SIM SIGNAL VERIFIED — CLOUD AI ACTIVE",
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isValidatingKey = false,
                                hasStoredSimKey = false,
                                maskedSimKey = null,
                                isSimValidated = false,
                                isNetworkOnline = online,
                                simStatusMessage = "HARDWARE KEYSTORE ERROR — SIM KEY NOT SAVED",
                            )
                        }
                    }
                }

                is SimValidationResult.InvalidKey -> {
                    _uiState.update {
                        it.copy(
                            isValidatingKey = false,
                            isNetworkOnline = online,
                            simStatusMessage = result.message,
                        )
                    }
                }

                is SimValidationResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            isValidatingKey = false,
                            isNetworkOnline = online,
                            simStatusMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    fun removeSimKey() {
        simPreferencesRepository.removeSimKey()
        _uiState.update {
            it.copy(
                hasStoredSimKey = false,
                maskedSimKey = null,
                isSimValidated = false,
                simStatusMessage = "SIM KEY REMOVED — NO NETWORK SIGNAL",
            )
        }
    }

    private fun resolveActiveStageRoute(slot: AppSlotConfig): PhoneRoute {
        return when {
            slot.appId == "app_01_end_reader" || slot.slotNumber == 1 -> PhoneRoute.StageReadyApp01
            slot.appId == "app_02_live_terminal" || slot.slotNumber == 2 -> PhoneRoute.StageReadyApp02
            slot.appId == "app_03_stack" || slot.slotNumber == 3 -> PhoneRoute.StageReadyApp03
            else -> PhoneRoute.StageReadyApp01
        }
    }

    private fun maskSimKey(rawKey: String): String {
        val clean = rawKey.trim()
        return if (clean.length <= 4) {
            "••••••••"
        } else {
            "••••••••${clean.takeLast(4)}"
        }
    }

    class Factory(
        private val shellConfigDataSource: ShellConfigDataSource,
        private val simPreferencesRepository: SimPreferencesRepository,
        private val geminiKeyValidator: GeminiKeyValidator,
        private val networkStatusProvider: NetworkStatusProvider,
        private val feedbackController: ShellFeedbackController,
        private val isDebugBuild: Boolean = BuildConfig.DEBUG,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PhoneShellViewModel(
                shellConfigDataSource = shellConfigDataSource,
                simPreferencesRepository = simPreferencesRepository,
                geminiKeyValidator = geminiKeyValidator,
                networkStatusProvider = networkStatusProvider,
                feedbackController = feedbackController,
                isDebugBuild = isDebugBuild,
            ) as T
        }
    }
}
