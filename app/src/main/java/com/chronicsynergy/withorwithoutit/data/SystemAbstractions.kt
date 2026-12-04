/**
 * Validated network reachability monitor (`INV-04`) and diegetic audio/haptic controller (`INV-05`).
 *
 * Attribution:
 * - Android Platform `ConnectivityManager`, `NetworkCapabilities` (`NET_CAPABILITY_INTERNET` +
 *   `NET_CAPABILITY_VALIDATED`), `VibratorManager`, and `Vibrator` contracts:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/training/monitoring-device-state/connectivity-status-type`).
 */
package com.chronicsynergy.withorwithoutit.data

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface NetworkStatusProvider {
    val isOnline: StateFlow<Boolean>
    fun refreshOnlineStatus(): Boolean
}

class AndroidNetworkStatusProvider(
    context: Context,
) : NetworkStatusProvider {

    private val connectivityManager =
        context.applicationContext.getSystemService(ConnectivityManager::class.java)

    private val _isOnline = MutableStateFlow(queryActiveInternet())
    override val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value = queryActiveInternet()
        }

        override fun onLost(network: Network) {
            val active = connectivityManager?.activeNetwork
            _isOnline.value = if (active == null || active == network) {
                false
            } else {
                hasValidatedInternet(connectivityManager.getNetworkCapabilities(active))
            }
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities,
        ) {
            _isOnline.value = hasValidatedInternet(networkCapabilities)
        }

        override fun onUnavailable() {
            _isOnline.value = false
        }
    }

    private var registered = false

    init {
        try {
            connectivityManager?.registerDefaultNetworkCallback(networkCallback)
            registered = true
        } catch (_: Exception) {
            registered = false
        }
    }

    override fun refreshOnlineStatus(): Boolean {
        val current = queryActiveInternet()
        _isOnline.value = current
        return current
    }

    fun unregister() {
        if (registered) {
            try {
                connectivityManager?.unregisterNetworkCallback(networkCallback)
            } catch (_: Exception) {
                // Ignore if already unregistered
            }
            registered = false
        }
    }

    private fun queryActiveInternet(): Boolean {
        val cm = connectivityManager ?: return false
        val active = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(active) ?: return false
        return hasValidatedInternet(capabilities)
    }

    companion object {
        internal fun hasValidatedInternet(capabilities: NetworkCapabilities?): Boolean {
            if (capabilities == null) return false
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
    }
}

interface ShellFeedbackController {
    fun playRejectTick()
    fun playSubtleTapTick()
}

class AndroidShellFeedbackController(
    context: Context,
) : ShellFeedbackController {

    private val appContext = context.applicationContext

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            appContext.getSystemService(Vibrator::class.java)
        }
    }

    override fun playRejectTick() {
        try {
            val vib = vibrator
            if (vib != null && vib.hasVibrator()) {
                vib.vibrate(VibrationEffect.createOneShot(18L, 80))
            }
        } catch (_: Exception) {
            // Safe no-op on hardware without vibrator permission/support
        }

        try {
            val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 22)
            tone.startTone(ToneGenerator.TONE_PROP_NACK, 28)
            tone.release()
        } catch (_: Exception) {
            // Safe no-op in headless environments
        }
    }

    override fun playSubtleTapTick() {
        try {
            val vib = vibrator
            if (vib != null && vib.hasVibrator()) {
                vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            }
        } catch (_: Exception) {
            // Safe no-op
        }
    }
}
