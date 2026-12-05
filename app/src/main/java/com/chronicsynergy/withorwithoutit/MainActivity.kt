/**
 * Full-viewport edge-to-edge Activity host (`INV-03`, `ENG-OS-M1`, `ENG-M3`) binding
 * `FakeOsViewModel`, `AtomicFileArgPersistenceRepository`, live `WindowSizeClass.BREAKPOINTS_V2` /
 * `FoldingFeature` / `Sensor.TYPE_HINGE_ANGLE` posture observation, `OsHapticsController`, and
 * Firebase BoM `35.2.0` (`AppCheck`, `AI Logic`, `Firestore`, `Remote Config`) gateways.
 *
 * Attribution:
 * - AndroidX Activity (`enableEdgeToEdge`, `SystemBarStyle`), Core (`WindowInsetsControllerCompat`,
 *   `WindowInsetsCompat`), Lifecycle (`repeatOnLifecycle`, `collectAsStateWithLifecycle`), and
 *   WindowManager (`WindowInfoTracker`, `WindowMetricsCalculator`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/androidx`).
 * - Google Firebase Android SDK (`com.google.firebase:firebase-bom:35.2.0`):
 *   Copyright (C) Google LLC, Apache License 2.0.
 */
package com.chronicsynergy.withorwithoutit

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chronicsynergy.withorwithoutit.data.AndroidNetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.AndroidShellFeedbackController
import com.chronicsynergy.withorwithoutit.data.AssetShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.HttpsGeminiKeyValidator
import com.chronicsynergy.withorwithoutit.data.KeyStoreSimPreferencesRepository
import com.chronicsynergy.withorwithoutit.os.AtomicFileArgPersistenceRepository
import com.chronicsynergy.withorwithoutit.os.DefaultOsHapticsController
import com.chronicsynergy.withorwithoutit.os.DevicePosture
import com.chronicsynergy.withorwithoutit.os.FakeOsPostureResolver
import com.chronicsynergy.withorwithoutit.os.FakeOsViewModel
import com.chronicsynergy.withorwithoutit.os.MuteAwareSoundPoolBridge
import com.chronicsynergy.withorwithoutit.os.OsHapticsController
import com.chronicsynergy.withorwithoutit.terminal.DefaultSysMirrorAiGateway
import com.chronicsynergy.withorwithoutit.terminal.FirebaseFirestoreReportSink
import com.chronicsynergy.withorwithoutit.terminal.FirebaseRuntimeBootstrap
import com.chronicsynergy.withorwithoutit.terminal.FirebaseSysMirrorRemoteConfigSource
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorAiGateway
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorRemoteConfigSource
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorReportSink
import com.chronicsynergy.withorwithoutit.ui.PhoneShellViewModel
import com.chronicsynergy.withorwithoutit.ui.expressive.requestHighRefreshWindowMode
import com.chronicsynergy.withorwithoutit.ui.screens.FakePhoneShellApp
import com.chronicsynergy.withorwithoutit.ui.theme.FakePhoneTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var networkStatusProvider: AndroidNetworkStatusProvider
    private lateinit var simPreferencesRepository: KeyStoreSimPreferencesRepository
    private lateinit var argPersistenceRepository: AtomicFileArgPersistenceRepository
    private lateinit var osHapticsController: OsHapticsController
    private lateinit var sysMirrorAiGateway: SysMirrorAiGateway
    private lateinit var sysMirrorRemoteConfigSource: SysMirrorRemoteConfigSource
    private lateinit var sysMirrorReportSink: SysMirrorReportSink

    private val viewModel: PhoneShellViewModel by viewModels {
        PhoneShellViewModel.Factory(
            shellConfigDataSource = AssetShellConfigDataSource(applicationContext.assets),
            simPreferencesRepository = simPreferencesRepository,
            geminiKeyValidator = HttpsGeminiKeyValidator(),
            networkStatusProvider = networkStatusProvider,
            feedbackController = AndroidShellFeedbackController(applicationContext),
            isDebugBuild = BuildConfig.DEBUG,
        )
    }

    private val fakeOsViewModel: FakeOsViewModel by viewModels {
        val initialObservation = FakeOsPostureResolver.computeCurrentPosture(this)
        FakeOsViewModel.Factory(
            persistenceRepository = argPersistenceRepository,
            simPreferencesRepository = simPreferencesRepository,
            soundBridge = MuteAwareSoundPoolBridge(
                isOsMutedProvider = { argPersistenceRepository.state.value.isMuted },
            ),
            initialPosture = initialObservation.posture,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        FirebaseRuntimeBootstrap.installAppCheckIfConfigured(
            context = applicationContext,
            isDebugBuild = BuildConfig.DEBUG,
        )
        networkStatusProvider = AndroidNetworkStatusProvider(applicationContext)
        simPreferencesRepository = KeyStoreSimPreferencesRepository(applicationContext)
        argPersistenceRepository = AtomicFileArgPersistenceRepository(applicationContext)
        osHapticsController = DefaultOsHapticsController(
            context = applicationContext,
            isMutedProvider = { argPersistenceRepository.state.value.isMuted },
        )
        sysMirrorAiGateway = DefaultSysMirrorAiGateway(
            context = applicationContext,
            networkStatusProvider = networkStatusProvider,
        )
        sysMirrorRemoteConfigSource = FirebaseSysMirrorRemoteConfigSource(
            context = applicationContext,
            isDebugBuild = BuildConfig.DEBUG,
        )
        sysMirrorReportSink = FirebaseFirestoreReportSink(
            context = applicationContext,
        )

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        window.attributes = window.attributes.apply {
            layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        super.onCreate(savedInstanceState)
        requestHighRefreshWindowMode(this)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                FakeOsPostureResolver.observeActivityPosture(this@MainActivity).collect { obs ->
                    fakeOsViewModel.updatePosture(
                        posture = obs.posture,
                        hingeAngleDegrees = obs.hingeAngleDegrees,
                        hingeBoundsPx = obs.hingeBoundsPx,
                        isHingeSeparating = obs.isHingeSeparating,
                        hingeOrientation = obs.hingeOrientation,
                    )
                }
            }
        }

        if (BuildConfig.DEBUG && savedInstanceState == null && intent?.getBooleanExtra(EXTRA_DEBUG_SANDBOX, false) == true) {
            viewModel.openDebugSandbox()
        }

        setContent {
            FakePhoneTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val osWorldState by fakeOsViewModel.worldState.collectAsStateWithLifecycle()

                LaunchedEffect(osWorldState.posture) {
                    applyCompactImmersiveBars(osWorldState.posture)
                }

                LaunchedEffect(uiState.isSimValidated, uiState.hasStoredSimKey) {
                    fakeOsViewModel.setCustomApiKeyOverride(
                        uiState.isSimValidated && uiState.hasStoredSimKey,
                    )
                }

                FakePhoneShellApp(
                    uiState = uiState,
                    onUnlock = viewModel::unlockPhone,
                    onLock = viewModel::lockPhone,
                    onToggleMute = viewModel::toggleMute,
                    onSlotTapped = viewModel::onAppSlotTapped,
                    onOpenSimSettings = viewModel::openSimSettings,
                    onNavigateBackToHome = viewModel::navigateBackToHome,
                    onValidateSimKey = { key ->
                        viewModel.validateAndSaveSimKey(key)
                    },
                    onRemoveSimKey = {
                        viewModel.removeSimKey()
                        fakeOsViewModel.setCustomApiKeyOverride(false)
                    },
                    onOpenDebugSandbox = viewModel::openDebugSandbox,
                    isDebugBuild = BuildConfig.DEBUG,
                    osWorldState = osWorldState,
                    fakeOsViewModel = fakeOsViewModel,
                    simPreferencesRepository = simPreferencesRepository,
                    osHapticsController = osHapticsController,
                    sysMirrorAiGateway = sysMirrorAiGateway,
                    sysMirrorRemoteConfigSource = sysMirrorRemoteConfigSource,
                    sysMirrorReportSink = sysMirrorReportSink,
                )
            }
        }
    }

    private fun applyCompactImmersiveBars(posture: DevicePosture) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (posture == DevicePosture.CompactPhone) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onDestroy() {
        if (::networkStatusProvider.isInitialized) {
            networkStatusProvider.unregister()
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_DEBUG_SANDBOX = "com.chronicsynergy.withorwithoutit.EXTRA_DEBUG_SANDBOX"
    }
}
