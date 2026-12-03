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
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val _isOnline = MutableStateFlow(queryActiveInternet())
    override val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value = queryActiveInternet()
        }

        override fun onLost(network: Network) {
            _isOnline.value = queryActiveInternet()
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            _isOnline.value = hasUsableInternet(networkCapabilities)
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
        return hasUsableInternet(capabilities)
    }

    private fun hasUsableInternet(capabilities: NetworkCapabilities): Boolean {
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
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
            val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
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
