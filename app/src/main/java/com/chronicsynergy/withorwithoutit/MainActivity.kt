package com.chronicsynergy.withorwithoutit

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chronicsynergy.withorwithoutit.data.AndroidNetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.AndroidShellFeedbackController
import com.chronicsynergy.withorwithoutit.data.AssetShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.EncryptedSimPreferencesRepository
import com.chronicsynergy.withorwithoutit.data.HttpsGeminiKeyValidator
import com.chronicsynergy.withorwithoutit.ui.PhoneShellViewModel
import com.chronicsynergy.withorwithoutit.ui.screens.FakePhoneShellApp
import com.chronicsynergy.withorwithoutit.ui.theme.FakePhoneTheme

class MainActivity : ComponentActivity() {

    private lateinit var networkStatusProvider: AndroidNetworkStatusProvider

    private val viewModel: PhoneShellViewModel by viewModels {
        PhoneShellViewModel.Factory(
            shellConfigDataSource = AssetShellConfigDataSource(applicationContext.assets),
            simPreferencesRepository = EncryptedSimPreferencesRepository(applicationContext),
            geminiKeyValidator = HttpsGeminiKeyValidator(),
            networkStatusProvider = networkStatusProvider,
            feedbackController = AndroidShellFeedbackController(applicationContext),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        networkStatusProvider = AndroidNetworkStatusProvider(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        setContent {
            FakePhoneTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                FakePhoneShellApp(
                    uiState = uiState,
                    onUnlock = viewModel::unlockPhone,
                    onLock = viewModel::lockPhone,
                    onToggleMute = viewModel::toggleMute,
                    onSlotTapped = viewModel::onAppSlotTapped,
                    onOpenSimSettings = viewModel::openSimSettings,
                    onNavigateBackToHome = viewModel::navigateBackToHome,
                    onValidateSimKey = viewModel::validateAndSaveSimKey,
                    onRemoveSimKey = viewModel::removeSimKey,
                )
            }
        }
    }

    override fun onDestroy() {
        if (::networkStatusProvider.isInitialized) {
            networkStatusProvider.unregister()
        }
        super.onDestroy()
    }
}
