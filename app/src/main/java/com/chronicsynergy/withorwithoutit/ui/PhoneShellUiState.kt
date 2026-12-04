package com.chronicsynergy.withorwithoutit.ui

import com.chronicsynergy.withorwithoutit.model.AppSlotConfig
import com.chronicsynergy.withorwithoutit.model.NetworkMode
import com.chronicsynergy.withorwithoutit.model.NotificationMode
import com.chronicsynergy.withorwithoutit.model.PhoneShellConfig

sealed interface PhoneRoute {
    data object LockScreen : PhoneRoute
    data object HomeGrid : PhoneRoute
    data class NoNetworkGate(val attemptedSlot: AppSlotConfig) : PhoneRoute
    data object SettingsSimNetwork : PhoneRoute
    data object StageReadyApp01 : PhoneRoute
    data object StageReadyApp02 : PhoneRoute
    data object DebugMotionSandbox : PhoneRoute
}

data class RejectedSlotPulse(
    val slotNumber: Int,
    val sequence: Int,
)

data class PhoneShellUiState(
    val shellConfig: PhoneShellConfig,
    val route: PhoneRoute = PhoneRoute.LockScreen,
    val isMuted: Boolean = false,
    val hasStoredSimKey: Boolean = false,
    val maskedSimKey: String? = null,
    val isSimValidated: Boolean = false,
    val isNetworkOnline: Boolean = false,
    val isValidatingKey: Boolean = false,
    val simStatusMessage: String? = null,
    val rejectedSlotPulse: RejectedSlotPulse? = null,
    val ghostFlickerCount: Int = 0,
) {
    val clockText: String
        get() = shellConfig.clockDefault

    val badgeCount: Int
        get() = shellConfig.notifications.badgeCount

    val showSilentBadge: Boolean
        get() = shellConfig.notifications.mode != NotificationMode.OFF && badgeCount > 0

    val hasActiveCloudSignal: Boolean
        get() = hasStoredSimKey && isSimValidated && isNetworkOnline

    val isCloudGateEnforced: Boolean
        get() = shellConfig.network == NetworkMode.MANDATORY_CLOUD_AI
}
