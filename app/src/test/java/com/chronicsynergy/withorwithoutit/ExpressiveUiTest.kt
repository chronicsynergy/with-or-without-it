/**
 * Unit & Compose Robolectric tests for `ENG-EXP-REBUILD`: `MaterialExpressiveTheme` (`1.5.0`),
 * Spatial vs. Effects springs, `35`-shape `MaterialShapes`, `Haze 2.1.0` backdrop refraction,
 * specular meniscus `LuminousGradientBorder`, `120Hz` continuous `"Sleeping Spark"` / 2D Slot `22`
 * shader math, `INV-02` isolation, and `< API 33` / `API 29` fallbacks.
 *
 * Attribution:
 * - Jetpack Compose UI Testing (`createComposeRule`), Material 3 (`MaterialExpressiveTheme`,
 *   `LocalUsingExpressiveTheme`, `MaterialShapes`), and Graphics Shapes (`Morph`, `toPath`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - Haze (`HazeState`, `Modifier.hazeSource`, `Modifier.hazeGlass`):
 *   Copyright (C) Chris Banes, Apache License 2.0 (`https://github.com/chrisbanes/haze`).
 * - Robolectric Android Unit Testing Framework:
 *   Copyright (C) Robolectric Contributors, MIT License (`https://robolectric.org/`).
 */
@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.chronicsynergy.withorwithoutit

import android.app.Application
import android.content.Context
import android.graphics.Path as AndroidPath
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FloatSpringSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.toPath
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chronicsynergy.withorwithoutit.data.AssetShellConfigDataSource
import com.chronicsynergy.withorwithoutit.data.GeminiKeyValidator
import com.chronicsynergy.withorwithoutit.data.NetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.ShellFeedbackController
import com.chronicsynergy.withorwithoutit.data.SimValidationResult
import com.chronicsynergy.withorwithoutit.os.DevicePosture
import com.chronicsynergy.withorwithoutit.os.ExpressiveTuningConfig
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsViewModel
import com.chronicsynergy.withorwithoutit.os.GridCoordinate
import com.chronicsynergy.withorwithoutit.os.InMemoryArgPersistenceRepository
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.OsThemePolarity
import com.chronicsynergy.withorwithoutit.ui.PhoneShellViewModel
import com.chronicsynergy.withorwithoutit.ui.expressive.ALL_35_MATERIAL_SHAPES
import com.chronicsynergy.withorwithoutit.ui.expressive.DisplayModeCandidate
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressiveMotionSandboxScreen
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressiveMotionTokens
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressivePolygonPreset
import com.chronicsynergy.withorwithoutit.ui.expressive.GlassRenderMode
import com.chronicsynergy.withorwithoutit.ui.expressive.HazeGlassActiveSemanticsKey
import com.chronicsynergy.withorwithoutit.ui.expressive.LuminousGradientPill
import com.chronicsynergy.withorwithoutit.ui.expressive.MaterialShapeStatusBadge
import com.chronicsynergy.withorwithoutit.ui.expressive.ShaderRenderMode
import com.chronicsynergy.withorwithoutit.ui.expressive.createExpressiveMorph
import com.chronicsynergy.withorwithoutit.ui.expressive.createFourPointSparklePolygon
import com.chronicsynergy.withorwithoutit.ui.expressive.evaluateFourPointStarSdf2D
import com.chronicsynergy.withorwithoutit.ui.expressive.evaluateSlot22ParityField2D
import com.chronicsynergy.withorwithoutit.ui.expressive.luminousGradientBorder
import com.chronicsynergy.withorwithoutit.ui.expressive.resolveGlassRenderMode
import com.chronicsynergy.withorwithoutit.ui.expressive.resolveShaderRenderMode
import com.chronicsynergy.withorwithoutit.ui.expressive.selectOptimalDisplayMode
import com.chronicsynergy.withorwithoutit.ui.screens.FakePhoneShellApp
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.ExpressiveOsShapes
import com.chronicsynergy.withorwithoutit.ui.theme.ExpressiveOsTypography
import com.chronicsynergy.withorwithoutit.ui.theme.FakePhoneTheme
import com.chronicsynergy.withorwithoutit.ui.theme.resolveOsColorScheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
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

    private fun buildFakeOsViewModel(): FakeOsViewModel =
        FakeOsViewModel(
            persistenceRepository = InMemoryArgPersistenceRepository(),
            savedStateHandle = SavedStateHandle(),
        )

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
    fun springTokens_enforceSpatialUnderdampedAndEffectsCriticallyDampedWithZeroOvershoot() {
        val spatialFast = ExpressiveMotionTokens.spatialFastSpring<Float>()
        val spatialDefault = ExpressiveMotionTokens.spatialDefaultSpring<Float>()
        val spatialSlow = ExpressiveMotionTokens.spatialSlowSpring<Float>()
        val effectsFast = ExpressiveMotionTokens.effectsFastSpring<Float>()
        val effectsDefault = ExpressiveMotionTokens.effectsDefaultSpring<Float>()
        val effectsSlow = ExpressiveMotionTokens.effectsSlowSpring<Float>()

        assertEquals(0.6f, spatialFast.dampingRatio, 0.001f)
        assertEquals(0.8f, spatialDefault.dampingRatio, 0.001f)
        assertEquals(0.8f, spatialSlow.dampingRatio, 0.001f)
        assertEquals(0.8f, ExpressiveMotionTokens.spatialBoundsSpring.dampingRatio, 0.001f)

        assertEquals(1.0f, effectsFast.dampingRatio, 0.001f)
        assertEquals(1.0f, effectsDefault.dampingRatio, 0.001f)
        assertEquals(1.0f, effectsSlow.dampingRatio, 0.001f)

        // Critically damped Effects spring must have 0.0f overshoot across the entire trajectory
        val effectsSim = FloatSpringSpec(
            dampingRatio = effectsFast.dampingRatio,
            stiffness = effectsFast.stiffness,
        )
        var maxEffectsValue = 0f
        for (ms in 0..400 step 4) {
            val v = effectsSim.getValueFromNanos(
                playTimeNanos = ms * 1_000_000L,
                initialValue = 0f,
                targetValue = 1f,
                initialVelocity = 0f,
            )
            if (v > maxEffectsValue) maxEffectsValue = v
        }
        assertTrue("Effects spring must not overshoot target 1.0f (max=$maxEffectsValue)", maxEffectsValue <= 1.0001f)

        // Spatial fast spring (dampingRatio=0.6f) exhibits controlled expressive overshoot (> 1.0f)
        val spatialSim = FloatSpringSpec(
            dampingRatio = spatialFast.dampingRatio,
            stiffness = spatialFast.stiffness,
        )
        var maxSpatialValue = 0f
        for (ms in 0..400 step 4) {
            val v = spatialSim.getValueFromNanos(
                playTimeNanos = ms * 1_000_000L,
                initialValue = 0f,
                targetValue = 1f,
                initialVelocity = 0f,
            )
            if (v > maxSpatialValue) maxSpatialValue = v
        }
        assertTrue("Spatial fast spring should exhibit expressive bounce (>1.02f), got $maxSpatialValue", maxSpatialValue > 1.02f)

        // Vectorized spec sanity check
        val vectorized = effectsDefault.vectorize(Float.VectorConverter)
        val endVal = vectorized.getValueFromNanos(
            playTimeNanos = 500_000_000L,
            initialValue = AnimationVector1D(0f),
            targetValue = AnimationVector1D(1f),
            initialVelocity = AnimationVector1D(0f),
        ).value
        assertEquals(1f, endVal, 0.01f)
    }

    @Test
    fun materialExpressiveTheme_appliesExpandedShapesEmphasizedTypographyAndAllFourPolarities() {
        var fastSpatialDamping = 0f
        var defaultEffectsDamping = 0f
        var largeIncreasedCorner = 0f
        var extraLargeIncreasedCorner = 0f
        var extraExtraLargeCorner = 0f
        var displayFontFamily: Any? = null
        var bodyEmphasizedFontFamily: Any? = null
        var labelEmphasizedFontFamily: Any? = null

        composeRule.setContent {
            FakePhoneTheme(
                skinMode = OsSkinMode.WhiteLightExpressive,
                themePolarity = OsThemePolarity.ForceLight,
            ) {
                fastSpatialDamping = (MaterialTheme.motionScheme.fastSpatialSpec<Float>() as? SpringSpec<Float>)
                    ?.dampingRatio ?: 0f
                defaultEffectsDamping = (MaterialTheme.motionScheme.defaultEffectsSpec<Float>() as? SpringSpec<Float>)
                    ?.dampingRatio ?: 0f
                val shapes = MaterialTheme.shapes
                largeIncreasedCorner = shapes.largeIncreased.topStart.toPx(
                    androidx.compose.ui.geometry.Size(200f, 200f),
                    androidx.compose.ui.platform.LocalDensity.current,
                )
                extraLargeIncreasedCorner = shapes.extraLargeIncreased.topStart.toPx(
                    androidx.compose.ui.geometry.Size(200f, 200f),
                    androidx.compose.ui.platform.LocalDensity.current,
                )
                extraExtraLargeCorner = shapes.extraExtraLarge.topStart.toPx(
                    androidx.compose.ui.geometry.Size(200f, 200f),
                    androidx.compose.ui.platform.LocalDensity.current,
                )
                displayFontFamily = MaterialTheme.typography.displayMediumEmphasized.fontFamily
                bodyEmphasizedFontFamily = MaterialTheme.typography.bodyMediumEmphasized.fontFamily
                labelEmphasizedFontFamily = MaterialTheme.typography.labelMediumEmphasized.fontFamily
                Text("M3E_PROBE")
            }
        }

        assertTrue(
            "MaterialExpressiveTheme must wire underdamped spatial motionScheme (got $fastSpatialDamping)",
            fastSpatialDamping in 0.5f..0.9f,
        )
        assertEquals(1.0f, defaultEffectsDamping, 0.05f)
        assertEquals(RoundedCornerShape(20.dp), ExpressiveOsShapes.largeIncreased)
        assertEquals(RoundedCornerShape(32.dp), ExpressiveOsShapes.extraLargeIncreased)
        assertEquals(RoundedCornerShape(48.dp), ExpressiveOsShapes.extraExtraLarge)
        assertTrue(largeIncreasedCorner > 0f && extraLargeIncreasedCorner > largeIncreasedCorner)
        assertTrue(extraExtraLargeCorner > extraLargeIncreasedCorner)
        assertEquals(AppFontFamilies.Serif, displayFontFamily)
        assertEquals(AppFontFamilies.Sans, bodyEmphasizedFontFamily)
        assertEquals(AppFontFamilies.Mono, labelEmphasizedFontFamily)
        assertEquals(AppFontFamilies.Serif, ExpressiveOsTypography.displayLargeEmphasized.fontFamily)
        assertEquals(AppFontFamilies.Sans, ExpressiveOsTypography.headlineLargeEmphasized.fontFamily)

        // All 4 OsThemePolarity schemes resolve cleanly and differ appropriately
        val lightScheme = resolveOsColorScheme(OsSkinMode.WhiteLightExpressive, OsThemePolarity.ForceLight, false, context)
        val darkScheme = resolveOsColorScheme(OsSkinMode.WhiteLightExpressive, OsThemePolarity.ForceDark, false, context)
        val dynamicScheme = resolveOsColorScheme(OsSkinMode.WhiteLightExpressive, OsThemePolarity.SystemDynamic, true, context)
        val customSeed = 0xFFFF5533.toInt()
        val customScheme = resolveOsColorScheme(
            OsSkinMode.WhiteLightExpressive,
            OsThemePolarity.CustomOverride(customSeed),
            true,
            context,
        )
        assertNotEquals(lightScheme.background, darkScheme.background)
        assertEquals(customSeed, customScheme.primary.toArgb())
        assertNotEquals(dynamicScheme.primary, customScheme.primary)
    }

    @Test
    fun graphicsShapesAnd35MaterialShapes_generateValidMorphPathsAndStatusBadges() {
        assertEquals(35, ALL_35_MATERIAL_SHAPES.size)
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
        for ((index, poly) in ALL_35_MATERIAL_SHAPES.withIndex()) {
            val path = poly.toPath()
            assertFalse("MaterialShapes[$index] path must be non-empty", path.isEmpty)
        }
        val sparklePath = createFourPointSparklePolygon().toPath()
        assertFalse(sparklePath.isEmpty)

        composeRule.setContent {
            FakePhoneTheme {
                MaterialShapeStatusBadge(
                    selected = true,
                    shapeIndex = 12,
                    color = Color.Cyan,
                    modifier = Modifier
                        .size(20.dp)
                        .testTag("test_material_shape_badge"),
                )
            }
        }
        composeRule.onNodeWithTag("test_material_shape_badge").assertIsDisplayed()
    }

    @Test
    fun haze210Glass_isActiveAcrossWhiteLightExpressiveShadeDrawerFolderDockAndDesktopWindows() {
        val shellVm = buildTestViewModel(isDebugBuild = true)
        val fakeOsVm = buildFakeOsViewModel()
        runBlocking {
            fakeOsVm.setSkinMode(OsSkinMode.WhiteLightExpressive)
            fakeOsVm.setThemePolarity(OsThemePolarity.ForceDark)
        }
        fakeOsVm.updatePosture(DevicePosture.CompactPhone, hingeAngleDegrees = 180f)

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
                onOpenDebugSandbox = shellVm::openDebugSandbox,
                isDebugBuild = true,
                osWorldState = worldState,
                fakeOsViewModel = fakeOsVm,
            )
        }

        val hazeActiveMatcher = SemanticsMatcher.expectValue(HazeGlassActiveSemanticsKey, true)

        // Unlock -> open Notification Shade -> verify Haze glass active + MaterialShape status badge
        composeRule.onNodeWithTag("lock_screen").performClick()
        composeRule.onNodeWithTag("status_sim_material_shape_badge", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("phone_status_bar").performClick()
        composeRule.waitForIdle()
        composeRule.onNode(
            hasAnyAncestor(hasTestTag("compact_notification_shade")) and hazeActiveMatcher,
            useUnmergedTree = true,
        ).assertExists()

        // Close shade, open App Drawer -> verify Haze glass active
        composeRule.runOnIdle {
            fakeOsVm.setShadeExpanded(false)
            fakeOsVm.setAppDrawerOpen(true)
        }
        composeRule.waitForIdle()
        composeRule.onNode(
            hasAnyAncestor(hasTestTag("compact_app_drawer")) and hazeActiveMatcher,
            useUnmergedTree = true,
        ).assertExists()

        // Create a folder and expand it -> verify Haze glass active on HomeFolder popover
        composeRule.runOnIdle {
            fakeOsVm.setAppDrawerOpen(false)
            runBlocking {
                fakeOsVm.createOrUpdateFolder(
                    folderId = "test_folder_1",
                    title = "APPS",
                    memberIconIds = listOf(FakeOsGridDefaults.ID_APP_01, FakeOsGridDefaults.ID_APP_03),
                    coordinate = GridCoordinate.fromSlotNumber(1),
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_folder_test_folder_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNode(
            hasAnyAncestor(hasTestTag("expanded_home_folder_test_folder_1")) and hazeActiveMatcher,
            useUnmergedTree = true,
        ).assertExists()
        composeRule.onNodeWithTag("folder_close_test_folder_1").performClick()
        composeRule.waitForIdle()

        // Switch to ExpandedDesktop with open window -> verify Haze glass on dock & DesktopWindow chrome
        composeRule.runOnIdle {
            fakeOsVm.updatePosture(DevicePosture.ExpandedDesktop, hingeAngleDegrees = 180f)
            fakeOsVm.openAppWindow(FakeOsGridDefaults.ID_SIM_NETWORK)
        }
        composeRule.waitForIdle()
        val dockGlass = composeRule.onNodeWithTag("desktop_floating_dock")
            .fetchSemanticsNode().config.getOrNull(HazeGlassActiveSemanticsKey)
        assertEquals(true, dockGlass)
        val winTitleBarGlass = composeRule
            .onNodeWithTag("desktop_window_title_bar_os_sim_network", useUnmergedTree = true)
            .fetchSemanticsNode().config.getOrNull(HazeGlassActiveSemanticsKey)
        assertEquals(true, winTitleBarGlass)
    }

    @Test
    fun luminousGradientBorder_rendersSpecularMeniscusPillAndContainerCleanly() {
        composeRule.setContent {
            FakePhoneTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    LuminousGradientPill(
                        modifier = Modifier
                            .luminousGradientBorder(
                                shape = RoundedCornerShape(24.dp),
                                angleDegreesProvider = { 45f },
                                borderWidth = 1.5.dp,
                                glowWidth = 6.dp,
                            )
                            .testTag("test_meniscus_pill"),
                    ) {
                        Text("MENISCUS", color = Color.White)
                    }
                }
            }
        }
        composeRule.onNodeWithTag("test_meniscus_pill").assertIsDisplayed()
    }

    @Test
    fun continuous120HzShaders_evaluateSmooth2DSleepingSparkAndSlot22ParityWithoutQuantization() {
        // 4-point star SDF: center is negative (inside star), far outside is positive, axis tips are closer than diagonals
        val center = evaluateFourPointStarSdf2D(0f, 0f, radius = 0.4f)
        val axisTip = evaluateFourPointStarSdf2D(0.35f, 0f, radius = 0.4f)
        val diagonal = evaluateFourPointStarSdf2D(0.25f, 0.25f, radius = 0.4f)
        assertTrue("Center of 4-point star must be inside (<0), got $center", center < 0f)
        assertTrue("Axis tip should be closer to/inside star than diagonal ($axisTip vs $diagonal)", axisTip < diagonal)

        // Slot 22 2D cellular parity must vary smoothly across 120Hz sub-frame steps (8.33ms) AND in 2D (both X and Y)
        val t0 = 1.0000f
        val t1 = 1.0083f // 1 frame at 120Hz
        val t2 = 1.0167f
        val v0 = evaluateSlot22ParityField2D(2.5f / 7f, 4.5f / 7f, t0)
        val v1 = evaluateSlot22ParityField2D(2.5f / 7f, 4.5f / 7f, t1)
        val v2 = evaluateSlot22ParityField2D(2.5f / 7f, 4.5f / 7f, t2)
        assertTrue("Cell center must produce positive parity energy ($v0)", v0 > 0f)
        assertNotEquals("120Hz sub-frame values must advance continuously, not step-quantize", v0, v1)
        assertNotEquals(v1, v2)

        // Genuine 2D variation across both X and Y axes (proving 0 1D horizontal stripe-only pattern)
        val rowA = evaluateSlot22ParityField2D(1.5f / 7f, 4.5f / 7f, 2.3f)
        val rowB = evaluateSlot22ParityField2D(5.5f / 7f, 4.5f / 7f, 2.3f)
        val colA = evaluateSlot22ParityField2D(3.5f / 7f, 1.5f / 7f, 2.3f)
        val colB = evaluateSlot22ParityField2D(3.5f / 7f, 5.5f / 7f, 2.3f)
        assertNotEquals("Field must vary along X (not 1D horizontal bands)", rowA, rowB)
        assertNotEquals("Field must vary along Y", colA, colB)

        // ExpressiveTuningConfig uniform bounds validation
        val customTuning = ExpressiveTuningConfig(
            spatialFastDamping = 0.65f,
            backdropBlurRadiusDp = 28f,
            pointerFieldIntensity = 1.6f,
            whiteLightIgnitionGain = 1.8f,
        )
        assertEquals(28f, customTuning.backdropBlurRadiusDp, 0.001f)
    }

    @Test
    fun debugSandbox_isReachableInDebug_absentOnPublicHomeGrid_andStrippedWhenDebugFalse() {
        val debugVm = buildTestViewModel(isDebugBuild = true)

        composeRule.setContent {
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

        // Verify all expressive primitives render and respond to interaction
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

        composeRule.onNodeWithTag("lock_screen").performClick()
        composeRule.onNodeWithTag("dock_sim_settings_button").performClick()
        composeRule.onNodeWithTag("sim_settings_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("debug_open_motion_sandbox_button").assertDoesNotExist()
        composeRule.onNodeWithTag("debug_motion_sandbox_screen").assertDoesNotExist()
    }

    @Test
    fun inv02StaticMicroApps_preserveIsolatedInteriorsAcrossApp01SysMirrorAndStack() {
        val vm = buildTestViewModel(isDebugBuild = true)

        composeRule.setContent {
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
        composeRule.onNodeWithTag("end_reader_tap_catcher").performClick()
        composeRule.onNodeWithText("Synthetic stream calibration", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("shell_aurora_backdrop").assertDoesNotExist()
        composeRule.onNodeWithTag("sys_mirror_expressive_chrome").assertDoesNotExist()
        composeRule.onNodeWithTag("stage_back_button").performClick()

        // INV-02: SYS.MIRROR also renders strictly isolated #000000 canvas with 0 aurora/expressive chrome
        composeRule.onNodeWithTag("app_slot_02").performClick()
        composeRule.onNodeWithTag("stage_ready_app_02").assertIsDisplayed()
        composeRule.onNodeWithTag("shell_aurora_backdrop").assertDoesNotExist()
        composeRule.onNodeWithTag("sys_mirror_expressive_chrome").assertDoesNotExist()
        composeRule.onNodeWithTag("sys_mirror_top_compliance_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_back_button").performClick()

        // INV-02: STACK renders isolated achromatic #0A0A0C interior with 0 aurora backdrop
        composeRule.onNodeWithTag("app_slot_03").performClick()
        composeRule.onNodeWithTag("stage_ready_app_03").assertIsDisplayed()
        composeRule.onNodeWithTag("shell_aurora_backdrop").assertDoesNotExist()
        assertEquals(0, composeRule.onAllNodesWithTag("sys_mirror_expressive_chrome").fetchSemanticsNodes().size)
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
