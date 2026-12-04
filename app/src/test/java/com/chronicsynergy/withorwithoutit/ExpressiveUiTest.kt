package com.chronicsynergy.withorwithoutit

import android.app.Application
import android.content.Context
import android.graphics.Path as AndroidPath
import androidx.compose.animation.core.Spring
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.graphics.shapes.toPath
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chronicsynergy.withorwithoutit.data.AssetShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.GeminiKeyValidator
import com.chronicsynergy.withorwithoutit.data.NetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.ShellFeedbackController
import com.chronicsynergy.withorwithoutit.data.SimValidationResult
import com.chronicsynergy.withorwithoutit.ui.PhoneShellViewModel
import com.chronicsynergy.withorwithoutit.ui.expressive.DisplayModeCandidate
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressiveMotionSandboxScreen
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressiveMotionTokens
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressivePolygonPreset
import com.chronicsynergy.withorwithoutit.ui.expressive.GlassRenderMode
import com.chronicsynergy.withorwithoutit.ui.expressive.ShaderRenderMode
import com.chronicsynergy.withorwithoutit.ui.expressive.createExpressiveMorph
import com.chronicsynergy.withorwithoutit.ui.expressive.createFourPointSparklePolygon
import com.chronicsynergy.withorwithoutit.ui.expressive.resolveGlassRenderMode
import com.chronicsynergy.withorwithoutit.ui.expressive.resolveShaderRenderMode
import com.chronicsynergy.withorwithoutit.ui.expressive.selectOptimalDisplayMode
import com.chronicsynergy.withorwithoutit.ui.screens.FakePhoneShellApp
import com.chronicsynergy.withorwithoutit.ui.theme.FakePhoneTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [37], application = Application::class)
class ExpressiveUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    private fun buildTestViewModel(
        isDebugBuild: Boolean = true,
        onlineFlow: MutableStateFlow<Boolean> = MutableStateFlow(true),
    ): PhoneShellViewModel {
        val prefs = InMemorySimPreferencesRepository()
        return PhoneShellViewModel(
            shellConfigDataSource = AssetShellConfigDataSource(context.assets),
            simPreferencesRepository = prefs,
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
            isDebugBuild = isDebugBuild,
        )
    }

    @Test
    fun apiLevelFallbacks_routeBlurAtApi31AndShadersAtApi33() {
        assertEquals(GlassRenderMode.API29_TRANSLUCENT_TONAL_FALLBACK, resolveGlassRenderMode(29))
        assertEquals(GlassRenderMode.API29_TRANSLUCENT_TONAL_FALLBACK, resolveGlassRenderMode(30))
        assertEquals(GlassRenderMode.API31_HARDWARE_RENDER_EFFECT, resolveGlassRenderMode(31))
        assertEquals(GlassRenderMode.API31_HARDWARE_RENDER_EFFECT, resolveGlassRenderMode(35))
        assertEquals(GlassRenderMode.API31_HARDWARE_RENDER_EFFECT, resolveGlassRenderMode(37))

        assertEquals(ShaderRenderMode.API29_CANVAS_GRADIENT_FALLBACK, resolveShaderRenderMode(29))
        assertEquals(ShaderRenderMode.API29_CANVAS_GRADIENT_FALLBACK, resolveShaderRenderMode(32))
        assertEquals(ShaderRenderMode.API33_AGSL_RUNTIME_SHADER, resolveShaderRenderMode(33))
        assertEquals(ShaderRenderMode.API33_AGSL_RUNTIME_SHADER, resolveShaderRenderMode(37))
    }

    @Test
    fun displayRefreshSelection_prefers120HzAtActiveResolution_andFallsBackTo60Or90Hz() {
        val active60 = DisplayModeCandidate(modeId = 1, width = 2400, height = 1600, refreshRate = 60f)
        val high120 = DisplayModeCandidate(modeId = 2, width = 2400, height = 1600, refreshRate = 120f)
        val wrongRes144 = DisplayModeCandidate(modeId = 3, width = 1920, height = 1080, refreshRate = 144f)

        val profile120 = selectOptimalDisplayMode(active60, listOf(active60, high120, wrongRes144))
        assertEquals(120f, profile120.maxSupportedHz, 0.01f)
        assertEquals(2, profile120.preferredModeId)
        assertTrue(profile120.highRefreshCapable)

        val panel90 = DisplayModeCandidate(modeId = 4, width = 2400, height = 1600, refreshRate = 90f)
        val profile90 = selectOptimalDisplayMode(active60, listOf(active60, panel90))
        assertEquals(90f, profile90.maxSupportedHz, 0.01f)
        assertEquals(4, profile90.preferredModeId)
        assertFalse(profile90.highRefreshCapable)

        val profile60 = selectOptimalDisplayMode(active60, listOf(active60))
        assertEquals(60f, profile60.maxSupportedHz, 0.01f)
        assertFalse(profile60.highRefreshCapable)
    }

    @Test
    fun springTokens_useExpressiveDampingRatios() {
        assertEquals(Spring.DampingRatioLowBouncy, ExpressiveMotionTokens.spatialFastSpring<Float>().dampingRatio, 0.001f)
        assertEquals(Spring.DampingRatioLowBouncy, ExpressiveMotionTokens.spatialDefaultSpring<Float>().dampingRatio, 0.001f)
        assertEquals(Spring.DampingRatioLowBouncy, ExpressiveMotionTokens.spatialBoundsSpring.dampingRatio, 0.001f)
        assertEquals(Spring.DampingRatioNoBouncy, ExpressiveMotionTokens.effectsFastSpring<Float>().dampingRatio, 0.001f)
    }

    @Test
    fun graphicsShapesMorphs_generateValidScallopedAndStarburstPaths() {
        for (preset in ExpressivePolygonPreset.entries) {
            val morph = createExpressiveMorph(preset)
            for (progress in listOf(0f, 0.5f, 1f)) {
                val path = AndroidPath()
                morph.toPath(progress = progress, path = path)
                val bounds = path.asComposePath().getBounds()
                assertFalse("Expected non-empty path for $preset at progress=$progress", path.isEmpty)
                assertTrue(bounds.width > 0f)
                assertTrue(bounds.height > 0f)
            }
        }

        val sparklePath = createFourPointSparklePolygon().toPath()
        assertFalse(sparklePath.isEmpty)
    }

    @Test
    fun debugSandbox_isReachableInDebug_absentOnPublicHomeGrid_andStrippedWhenDebugFalse() {
        val debugVm = buildTestViewModel(isDebugBuild = true)

        composeRule.setContent {
            FakePhoneTheme {
                val state by debugVm.uiState.collectAsState()
                FakePhoneShellApp(
                    uiState = state,
                    onUnlock = debugVm::unlockPhone,
                    onLock = debugVm::lockPhone,
                    onToggleMute = debugVm::toggleMute,
                    onSlotTapped = debugVm::onAppSlotTapped,
                    onOpenSimSettings = debugVm::openSimSettings,
                    onNavigateBackToHome = debugVm::navigateBackToHome,
                    onValidateSimKey = debugVm::validateAndSaveSimKey,
                    onRemoveSimKey = debugVm::removeSimKey,
                    onOpenDebugSandbox = debugVm::openDebugSandbox,
                    isDebugBuild = true,
                )
            }
        }

        // Unlock to Home Grid and confirm 0 sandbox buttons exist on the public 18/21/22 home grid
        composeRule.onNodeWithTag("lock_screen").performClick()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("debug_open_motion_sandbox_button").assertDoesNotExist()
        composeRule.onNodeWithTag("app_slot_01").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_02").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_18").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_21").assertIsDisplayed()
        composeRule.onNodeWithTag("app_slot_22").assertIsDisplayed()

        // Navigate to SIM & Network settings and open the debug-only Motion Sandbox
        composeRule.onNodeWithTag("dock_sim_settings_button").performClick()
        composeRule.onNodeWithTag("sim_settings_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("debug_open_motion_sandbox_button").performScrollTo().performClick()

        // Verify all 6 expressive primitives render and respond to interaction
        composeRule.onNodeWithTag("debug_motion_sandbox_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("sandbox_vsync_readout").assertIsDisplayed()
        composeRule.onNodeWithTag("sandbox_luminous_pill").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("sandbox_polygon_morph_row").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("sandbox_spring_capsule").performScrollTo().performClick()
        composeRule.onNodeWithTag("sandbox_sparkle_bounce").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("sandbox_trigger_sparkle_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("sandbox_frosted_glass_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("sandbox_shader_preview_row").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("sandbox_toggle_flicker_button").performScrollTo().performClick()

        // Navigate back to Home Grid
        composeRule.onNodeWithTag("sandbox_back_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_grid_screen").assertIsDisplayed()
    }

    @Test
    fun releaseBuildMode_stripsDebugSandboxTriggersFromSettingsAndNavigation() {
        val releaseVm = buildTestViewModel(isDebugBuild = false)

        composeRule.setContent {
            FakePhoneTheme {
                val state by releaseVm.uiState.collectAsState()
                FakePhoneShellApp(
                    uiState = state,
                    onUnlock = releaseVm::unlockPhone,
                    onLock = releaseVm::lockPhone,
                    onToggleMute = releaseVm::toggleMute,
                    onSlotTapped = releaseVm::onAppSlotTapped,
                    onOpenSimSettings = releaseVm::openSimSettings,
                    onNavigateBackToHome = releaseVm::navigateBackToHome,
                    onValidateSimKey = releaseVm::validateAndSaveSimKey,
                    onRemoveSimKey = releaseVm::removeSimKey,
                    onOpenDebugSandbox = releaseVm::openDebugSandbox,
                    isDebugBuild = false,
                )
            }
        }

        composeRule.onNodeWithTag("lock_screen").performClick()
        composeRule.onNodeWithTag("dock_sim_settings_button").performClick()
        composeRule.onNodeWithTag("sim_settings_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("debug_open_motion_sandbox_button").assertDoesNotExist()
        composeRule.onNodeWithTag("debug_motion_sandbox_screen").assertDoesNotExist()
    }

    @Test
    fun microApp01_preservesPureBlackCanvasWithZeroExpressiveChrome_whileSysMirrorAppliesChrome() {
        val vm = buildTestViewModel(isDebugBuild = true)

        composeRule.setContent {
            FakePhoneTheme {
                val state by vm.uiState.collectAsState()
                FakePhoneShellApp(
                    uiState = state,
                    onUnlock = vm::unlockPhone,
                    onLock = vm::lockPhone,
                    onToggleMute = vm::toggleMute,
                    onSlotTapped = vm::onAppSlotTapped,
                    onOpenSimSettings = vm::openSimSettings,
                    onNavigateBackToHome = vm::navigateBackToHome,
                    onValidateSimKey = vm::validateAndSaveSimKey,
                    onRemoveSimKey = vm::removeSimKey,
                    onOpenDebugSandbox = vm::openDebugSandbox,
                    isDebugBuild = true,
                )
            }
        }

        // Unlock, validate SIM key, and return to Home Grid
        composeRule.onNodeWithTag("lock_screen").performClick()
        composeRule.onNodeWithTag("shell_aurora_backdrop").assertIsDisplayed()
        composeRule.onNodeWithTag("dock_sim_settings_button").performClick()
        composeRule.onNodeWithTag("sim_key_input").performTextInput("synthetic-valid-key-0002")
        composeRule.onNodeWithTag("sim_validate_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_back_button").performClick()

        // INV-02: Micro App 01 renders pure #000000 canvas with ZERO aurora/glass chrome
        composeRule.onNodeWithTag("app_slot_01").performClick()
        composeRule.onNodeWithTag("stage_ready_app_01").assertIsDisplayed()
        composeRule.onNodeWithTag("app01_pure_black_canvas").assertIsDisplayed()
        composeRule.onNodeWithText("[M3 STAGE READY: APP_01]").assertIsDisplayed()
        composeRule.onNodeWithTag("shell_aurora_backdrop").assertDoesNotExist()
        composeRule.onNodeWithTag("sys_mirror_expressive_chrome").assertDoesNotExist()
        composeRule.onNodeWithTag("stage_back_button").performClick()

        // Micro App 02 (SYS.MIRROR) renders with Liquid Expressive aurora + glass/luminous chrome
        composeRule.onNodeWithTag("app_slot_02").performClick()
        composeRule.onNodeWithTag("stage_ready_app_02").assertIsDisplayed()
        composeRule.onNodeWithTag("shell_aurora_backdrop").assertIsDisplayed()
        composeRule.onNodeWithTag("sys_mirror_expressive_chrome").assertIsDisplayed()
        composeRule.onNodeWithText("[M4 STAGE READY: SYS.MIRROR]").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [29], application = Application::class)
    fun api29FallbackRendering_composesShellAndSandboxWithoutCrash() {
        composeRule.setContent {
            FakePhoneTheme {
                ExpressiveMotionSandboxScreen(
                    onBack = {},
                    sdkInt = 29,
                )
            }
        }

        composeRule.onNodeWithTag("debug_motion_sandbox_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("sandbox_vsync_readout").assertIsDisplayed()
        composeRule.onNodeWithTag("sandbox_frosted_glass_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("sandbox_shader_preview_row").performScrollTo().assertIsDisplayed()
    }
}
