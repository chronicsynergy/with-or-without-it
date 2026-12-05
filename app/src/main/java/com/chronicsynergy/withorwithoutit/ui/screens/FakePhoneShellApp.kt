/**
 * Full-viewport edge-to-edge Fake OS Compose host (`ENG-OS-M2`, `INV-02`, `INV-03`, `0` `420dp`
 * phone bezels), `WindowSlotMode.Fullscreen` cartridge host containers (`Slots 01–04`), and
 * `TextFieldState`-backed `"SIM & Network"` + Fake OS Settings (`0` deprecated `value`/`onValueChange`
 * `TextField` overloads).
 *
 * Attribution:
 * - Jetpack Compose Foundation (`TextFieldState`, `rememberTextFieldState`, `WindowInsets.safeDrawing`,
 *   `imePadding`), Animation (`SharedTransitionLayout`, `DeferredTransitionState`), and Material 3
 *   (`OutlinedSecureTextField`, `Switch`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - AndroidX Activity Compose (`BackHandler`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/androidx/releases/activity`).
 */
@file:OptIn(
    androidx.compose.animation.ExperimentalSharedTransitionApi::class,
    androidx.compose.animation.core.ExperimentalTransitionApi::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.chronicsynergy.withorwithoutit.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.DeferredTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicsynergy.withorwithoutit.BuildConfig
import com.chronicsynergy.withorwithoutit.data.SimPreferencesRepository
import com.chronicsynergy.withorwithoutit.os.DevicePosture
import com.chronicsynergy.withorwithoutit.os.ExpressiveTuningConfig
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.FakeOsViewModel
import com.chronicsynergy.withorwithoutit.os.FakeOsWorldState
import com.chronicsynergy.withorwithoutit.os.NoOpOsHapticsController
import com.chronicsynergy.withorwithoutit.os.OsHapticsController
import com.chronicsynergy.withorwithoutit.os.OsOpenWindow
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.OsThemePolarity
import com.chronicsynergy.withorwithoutit.os.StackBinderIcons
import com.chronicsynergy.withorwithoutit.os.TransientOsUiFlags
import com.chronicsynergy.withorwithoutit.os.WindowSlotMode
import com.chronicsynergy.withorwithoutit.terminal.AiModerationReportPayload
import com.chronicsynergy.withorwithoutit.terminal.AssetSysMirrorScriptLoader
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorAiGateway
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorController
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorGatewayResult
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorRemoteConfigSource
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorReportSink
import com.chronicsynergy.withorwithoutit.ui.PhoneRoute
import com.chronicsynergy.withorwithoutit.ui.PhoneShellUiState
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressiveMotionSandboxScreen
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressiveMotionTokens
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressivePalette
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressivePolygonPreset
import com.chronicsynergy.withorwithoutit.ui.expressive.FrostedGlassSurface
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalExpressiveTuning
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalFakeOsHazeState
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalOsSkinMode
import com.chronicsynergy.withorwithoutit.ui.expressive.LuminousGradientPill
import com.chronicsynergy.withorwithoutit.ui.expressive.MorphingPolygonIndicator
import com.chronicsynergy.withorwithoutit.ui.expressive.RequestHighRefreshRateEffect
import com.chronicsynergy.withorwithoutit.ui.expressive.SleepingSparkBackdrop
import com.chronicsynergy.withorwithoutit.ui.expressive.Win95Palette
import com.chronicsynergy.withorwithoutit.ui.expressive.expressiveSharedBounds
import com.chronicsynergy.withorwithoutit.ui.expressive.luminousGradientBorder
import com.chronicsynergy.withorwithoutit.ui.expressive.preferredHighFrameRate
import com.chronicsynergy.withorwithoutit.ui.expressive.rememberUncappedVsyncClock
import com.chronicsynergy.withorwithoutit.ui.expressive.win95BevelBorder
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.FakePhoneTheme
import com.chronicsynergy.withorwithoutit.ui.theme.PhoneColors
import com.chronicsynergy.withorwithoutit.ui.theme.formatArgbAsHex
import com.chronicsynergy.withorwithoutit.ui.theme.parseCustomHexArgbOrNull
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

internal val RootWallpaperBgArgbSemanticsKey =
    SemanticsPropertyKey<Int>("RootWallpaperBgArgb")

@Composable
fun FakePhoneShellApp(
    uiState: PhoneShellUiState,
    onUnlock: () -> Unit,
    onLock: () -> Unit,
    onToggleMute: () -> Unit,
    onSlotTapped: (Int) -> Unit,
    onOpenSimSettings: () -> Unit,
    onNavigateBackToHome: () -> Unit,
    onValidateSimKey: (String) -> Unit,
    onRemoveSimKey: () -> Unit,
    onOpenDebugSandbox: () -> Unit = {},
    isDebugBuild: Boolean = BuildConfig.DEBUG,
    osWorldState: FakeOsWorldState = FakeOsWorldState(),
    fakeOsViewModel: FakeOsViewModel? = null,
    simPreferencesRepository: SimPreferencesRepository? = null,
    osHapticsController: OsHapticsController? = null,
    sysMirrorAiGateway: SysMirrorAiGateway? = null,
    sysMirrorRemoteConfigSource: SysMirrorRemoteConfigSource? = null,
    sysMirrorReportSink: SysMirrorReportSink? = null,
) {
    RequestHighRefreshRateEffect(active = true)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val osHazeState = rememberHazeState()
    val pointerNormState = remember { mutableStateOf(Offset(0.5f, 0.42f)) }
    val whiteLightIgnition = remember { Animatable(0f) }

    val latestOsWorldState = rememberUpdatedState(osWorldState)
    val latestOnNavigateBackToHome = rememberUpdatedState(onNavigateBackToHome)
    val compiledSysMirrorScript = remember(context) {
        AssetSysMirrorScriptLoader(context.assets).load()
    }
    val effectiveHaptics = osHapticsController ?: NoOpOsHapticsController
    val effectiveSysMirrorGateway = sysMirrorAiGateway ?: remember {
        object : SysMirrorAiGateway {
            override suspend fun generateReply(
                request: com.chronicsynergy.withorwithoutit.terminal.SysMirrorPromptRequest,
            ): SysMirrorGatewayResult = SysMirrorGatewayResult.Unavailable(
                fallbackText = "[stdout] relay standing by (${request.templateId}).",
                templateId = request.templateId,
            )
        }
    }
    val effectiveRemoteConfigSource = sysMirrorRemoteConfigSource ?: remember {
        SysMirrorRemoteConfigSource { null }
    }
    val effectiveReportSink = sysMirrorReportSink ?: remember {
        SysMirrorReportSink { true }
    }

    val isSysMirrorOpenInOs = osWorldState.openWindows.any { it.appId == FakeOsGridDefaults.ID_APP_02 } ||
        uiState.route == PhoneRoute.StageReadyApp02
    var sysMirrorSessionGeneration by remember { mutableIntStateOf(0) }
    var wasSysMirrorOpen by remember { mutableStateOf(isSysMirrorOpenInOs) }
    LaunchedEffect(isSysMirrorOpenInOs) {
        if (wasSysMirrorOpen && !isSysMirrorOpenInOs) {
            sysMirrorSessionGeneration += 1
        }
        wasSysMirrorOpen = isSysMirrorOpenInOs
    }

    val sysMirrorController = remember(
        sysMirrorSessionGeneration,
        compiledSysMirrorScript,
        effectiveSysMirrorGateway,
        effectiveRemoteConfigSource,
        effectiveReportSink,
        effectiveHaptics,
        simPreferencesRepository,
    ) {
        SysMirrorController(
            baseScript = compiledSysMirrorScript,
            aiGateway = effectiveSysMirrorGateway,
            remoteConfigSource = effectiveRemoteConfigSource,
            reportSink = effectiveReportSink,
            haptics = effectiveHaptics,
            simPreferencesRepository = simPreferencesRepository,
            telemetryProvider = { latestOsWorldState.value.toTelemetrySnapshot() },
            onPersistDisclaimerAccepted = {
                fakeOsViewModel?.setSysMirrorDisclaimerAccepted(true)
            },
            onEnqueueCardPack = { cardId ->
                fakeOsViewModel?.enqueuePackForCard(cardId) ?: false
            },
            onLocalReportLogged = { refSummary ->
                fakeOsViewModel?.submitLocalAiReport(refSummary)
            },
            onExitTerminal = {
                fakeOsViewModel?.closeAppWindow(FakeOsGridDefaults.ID_APP_02)
                latestOnNavigateBackToHome.value.invoke()
            },
            onPlayLatchSound = {
                fakeOsViewModel?.playCartridgeSound(sampleId = 1, volume = 0.8f)
            },
            initialDisclaimerAccepted = latestOsWorldState.value.sysMirrorDisclaimerAccepted,
            initialRootOverride = latestOsWorldState.value.hasCustomApiKeyOverride,
        )
    }

    LaunchedEffect(
        sysMirrorController,
        osWorldState.sysMirrorDisclaimerAccepted,
        osWorldState.hasCustomApiKeyOverride,
    ) {
        sysMirrorController.syncOsState(
            disclaimerAccepted = osWorldState.sysMirrorDisclaimerAccepted,
            hasCustomApiKeyOverride = osWorldState.hasCustomApiKeyOverride,
        )
    }

    val umbrellaStyle = rememberCompactOsUmbrellaStyle(
        skinMode = osWorldState.skinMode,
        themePolarity = osWorldState.themePolarity,
    )

    val focusedFullscreenWindow: OsOpenWindow? = remember(osWorldState.openWindows) {
        osWorldState.openWindows.lastOrNull {
            it.isFocused && it.slotMode == WindowSlotMode.Fullscreen
        }
    }
    val splitLeftWindow: OsOpenWindow? = remember(osWorldState.openWindows) {
        osWorldState.openWindows.lastOrNull { it.slotMode == WindowSlotMode.SplitLeft }
    }
    val splitRightWindow: OsOpenWindow? = remember(osWorldState.openWindows) {
        osWorldState.openWindows.lastOrNull { it.slotMode == WindowSlotMode.SplitRight }
    }
    val isSplitWorkspaceForeground: Boolean = osWorldState.posture == DevicePosture.MediumFoldFlat &&
        focusedFullscreenWindow == null &&
        (splitLeftWindow?.isFocused == true || splitRightWindow?.isFocused == true)

    val isDesktopWorkspace: Boolean = osWorldState.posture == DevicePosture.ExpandedDesktop
    val isMicroApp01Active = (!isSplitWorkspaceForeground &&
        osWorldState.posture != DevicePosture.MediumTabletopHinge &&
        !isDesktopWorkspace) && (
        focusedFullscreenWindow?.appId == FakeOsGridDefaults.ID_APP_01 ||
            (focusedFullscreenWindow == null && uiState.route == PhoneRoute.StageReadyApp01)
        )
    val isSysMirrorWindowActive = (!isSplitWorkspaceForeground &&
        osWorldState.posture != DevicePosture.MediumTabletopHinge &&
        !isDesktopWorkspace) && (
        focusedFullscreenWindow?.appId == FakeOsGridDefaults.ID_APP_02 ||
            (focusedFullscreenWindow == null && uiState.route == PhoneRoute.StageReadyApp02)
        )
    val isStackBinderActive = (!isSplitWorkspaceForeground &&
        osWorldState.posture != DevicePosture.MediumTabletopHinge &&
        !isDesktopWorkspace) && (
        focusedFullscreenWindow?.appId == FakeOsGridDefaults.ID_APP_03 ||
            (focusedFullscreenWindow == null && uiState.route == PhoneRoute.StageReadyApp03)
        )
    val isIsolatedMicroApp = isMicroApp01Active || isSysMirrorWindowActive || isStackBinderActive

    val rootBgColor = when {
        isMicroApp01Active || isSysMirrorWindowActive -> Color.Black
        isStackBinderActive -> Color(0xFF0A0A0C)
        else -> umbrellaStyle.wallpaperBg
    }

    // DEF-10: Fire incandescent 4-point SDF star structural ignition on OS transitions (`0f -> 1f -> 0f`)
    LaunchedEffect(
        uiState.route,
        focusedFullscreenWindow?.appId,
        osWorldState.transientUi.isShadeExpanded,
        osWorldState.transientUi.isAppDrawerOpen,
        osWorldState.skinMode,
    ) {
        if (!umbrellaStyle.isRetroWin95 && !isIsolatedMicroApp) {
            whiteLightIgnition.snapTo(1f)
            whiteLightIgnition.animateTo(
                targetValue = 0f,
                animationSpec = ExpressiveMotionTokens.effectsSlowSpring(),
            )
        } else {
            whiteLightIgnition.snapTo(0f)
        }
    }

    val effectiveMuted = if (fakeOsViewModel != null) osWorldState.isMuted else uiState.isMuted
    val effectiveSimSignal = uiState.hasActiveCloudSignal || osWorldState.hasCustomApiKeyOverride
    val sharedSimKeyTextFieldState = rememberTextFieldState()

    val shadeDeferredState = remember {
        DeferredTransitionState(osWorldState.transientUi.isShadeExpanded)
    }
    val drawerDeferredState = remember {
        DeferredTransitionState(osWorldState.transientUi.isAppDrawerOpen)
    }
    var isRecentsOpen by rememberSaveable { mutableStateOf(false) }
    var pendingSplitLaunchMode by remember { mutableStateOf<WindowSlotMode?>(null) }

    LaunchedEffect(osWorldState.posture) {
        if (osWorldState.posture != DevicePosture.MediumFoldFlat) {
            pendingSplitLaunchMode = null
        }
    }

    val dispatchMuteToggle: () -> Unit = {
        val nextMuted = !effectiveMuted
        if (uiState.isMuted != nextMuted) {
            onToggleMute()
        }
        if (fakeOsViewModel != null && osWorldState.isMuted != nextMuted) {
            coroutineScope.launch {
                fakeOsViewModel.setMuted(nextMuted)
            }
        }
    }

    val dispatchOpenSimSettings: () -> Unit = {
        isRecentsOpen = false
        pendingSplitLaunchMode = null
        if (fakeOsViewModel != null) {
            fakeOsViewModel.setShadeExpanded(false)
            fakeOsViewModel.setAppDrawerOpen(false)
            fakeOsViewModel.openAppWindow(appId = FakeOsGridDefaults.ID_SIM_NETWORK)
        } else {
            onOpenSimSettings()
        }
    }

    val renderSlotViewportContent: @Composable (String, () -> Unit) -> Unit = { activeAppId, onClose ->
        when (activeAppId) {
            FakeOsGridDefaults.ID_APP_01 -> {
                MicroApp01StagePlaceholder(
                    enableBackHandler = false,
                    onBackToHome = onClose,
                )
            }

            FakeOsGridDefaults.ID_APP_02 -> {
                SysMirrorApp(
                    controller = sysMirrorController,
                    enableBackHandler = false,
                    onBackToHome = onClose,
                )
            }

            FakeOsGridDefaults.ID_APP_03 -> {
                StackStagePlaceholder(
                    stackCounterText = osWorldState.stackCounterText,
                    unopenedPackCount = osWorldState.unopenedPackQueue.size,
                    enableBackHandler = false,
                    onBackToHome = onClose,
                )
            }

            FakeOsGridDefaults.ID_SIM_NETWORK -> {
                SimAndFakeOsSettingsScreen(
                    uiState = uiState,
                    osWorldState = osWorldState,
                    style = umbrellaStyle,
                    isDebugBuild = isDebugBuild,
                    simKeyTextFieldState = sharedSimKeyTextFieldState,
                    enableBackHandler = false,
                    onValidateSimKey = onValidateSimKey,
                    onRemoveSimKey = {
                        onRemoveSimKey()
                        fakeOsViewModel?.setCustomApiKeyOverride(false)
                    },
                    onToggleMute = dispatchMuteToggle,
                    onSelectSkinMode = { skin ->
                        if (fakeOsViewModel != null) {
                            coroutineScope.launch { fakeOsViewModel.setSkinMode(skin) }
                        }
                    },
                    onSelectPolarity = { polarity ->
                        if (fakeOsViewModel != null) {
                            coroutineScope.launch { fakeOsViewModel.setThemePolarity(polarity) }
                        }
                    },
                    onSelectSettingsTab = { tab ->
                        fakeOsViewModel?.setActiveSettingsTab(tab)
                    },
                    onUpdateExpressiveTuning = { tuning ->
                        fakeOsViewModel?.updateExpressiveTuning(tuning)
                    },
                    onAcknowledgeDisclaimer = { accepted ->
                        if (fakeOsViewModel != null) {
                            coroutineScope.launch { fakeOsViewModel.setSysMirrorDisclaimerAccepted(accepted) }
                        }
                    },
                    onSubmitAiReport = { reportText ->
                        coroutineScope.launch {
                            fakeOsViewModel?.submitLocalAiReport(reportText)
                            val clean = reportText.trim()
                            if (clean.isNotEmpty()) {
                                effectiveReportSink.submitReport(
                                    AiModerationReportPayload(
                                        createdAtEpochMs = System.currentTimeMillis(),
                                        templateId = "settings-manual-report",
                                        quarantinedOutput = clean.take(AiModerationReportPayload.MAX_QUARANTINED_OUTPUT_CHARS),
                                        reasonCode = "other",
                                    ),
                                )
                            }
                        }
                    },
                    onOpenDebugSandbox = {
                        fakeOsViewModel?.closeAppWindow(activeAppId)
                        onOpenDebugSandbox()
                    },
                    onBackToHome = onClose,
                )
            }

            else -> {
                GenericCartridgeFullscreenHost(
                    cartridgeId = activeAppId,
                    enableBackHandler = false,
                    onCloseWindow = onClose,
                )
            }
        }
    }

    FakePhoneTheme(
        skinMode = osWorldState.skinMode,
        themePolarity = osWorldState.themePolarity,
        expressiveTuning = osWorldState.expressiveTuning,
    ) {
        CompositionLocalProvider(
            LocalFakeOsHazeState provides if (umbrellaStyle.isRetroWin95) null else osHazeState,
            LocalOsSkinMode provides osWorldState.skinMode,
            LocalExpressiveTuning provides osWorldState.expressiveTuning,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .preferredHighFrameRate(active = !umbrellaStyle.isRetroWin95)
                    .background(rootBgColor)
                    .semantics {
                        set(RootWallpaperBgArgbSemanticsKey, rootBgColor.toArgb())
                    }
                    .pointerInput(umbrellaStyle.isRetroWin95) {
                        if (!umbrellaStyle.isRetroWin95) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val pos = event.changes.firstOrNull()?.position
                                    if (pos != null && size.width > 0 && size.height > 0) {
                                        pointerNormState.value = Offset(
                                            x = (pos.x / size.width.toFloat()).coerceIn(0f, 1f),
                                            y = (pos.y / size.height.toFloat()).coerceIn(0f, 1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    .testTag("full_viewport_root"),
            ) {
                if (!isIsolatedMicroApp && !umbrellaStyle.isRetroWin95) {
                    SleepingSparkBackdrop(
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeSource(state = osHazeState, zIndex = 0f)
                            .testTag("shell_aurora_backdrop"),
                        intensity = if (umbrellaStyle.isLightPolarity) 0.48f else 0.90f,
                        isLightPolarity = umbrellaStyle.isLightPolarity,
                        pointerOffsetNormalizedProvider = { pointerNormState.value },
                        ignitionProgressProvider = { whiteLightIgnition.value },
                        tuning = osWorldState.expressiveTuning,
                    )
                }

        if (osWorldState.posture == DevicePosture.ExpandedDesktop) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .consumeWindowInsets(WindowInsets.safeDrawing)
                    .imePadding(),
            ) {
                ExpandedDesktopScreen(
                    uiState = uiState,
                    osWorldState = osWorldState,
                    style = umbrellaStyle,
                    effectiveSimSignal = effectiveSimSignal,
                    effectiveMuted = effectiveMuted,
                    isDebugBuild = isDebugBuild,
                    onUnlock = onUnlock,
                    onToggleMute = dispatchMuteToggle,
                    onSelectSkinMode = { skin ->
                        if (fakeOsViewModel != null) {
                            coroutineScope.launch { fakeOsViewModel.setSkinMode(skin) }
                        }
                    },
                    onSelectPolarity = { polarity ->
                        if (fakeOsViewModel != null) {
                            coroutineScope.launch { fakeOsViewModel.setThemePolarity(polarity) }
                        }
                    },
                    onOpenSimSettingsWindow = dispatchOpenSimSettings,
                    onOpenDebugSandbox = {
                        fakeOsViewModel?.navigateHome()
                        onOpenDebugSandbox()
                    },
                    onNavigateBackToHome = onNavigateBackToHome,
                    onIconTapped = { icon ->
                        if (fakeOsViewModel != null) {
                            if (icon.isLocked) {
                                fakeOsViewModel.onBoltedSlotInteractionRejected(icon.id)
                                onSlotTapped(icon.defaultSlotNumber)
                            } else {
                                fakeOsViewModel.clearBoltedSlotFeedback()
                                fakeOsViewModel.setShadeExpanded(false)
                                fakeOsViewModel.setAppDrawerOpen(false)
                                fakeOsViewModel.openAppWindow(appId = icon.id)
                            }
                        } else if (icon.id == FakeOsGridDefaults.ID_SIM_NETWORK) {
                            onOpenSimSettings()
                        } else {
                            onSlotTapped(icon.defaultSlotNumber)
                        }
                    },
                    onBoltedDragRejected = { slotId ->
                        fakeOsViewModel?.onBoltedSlotInteractionRejected(slotId)
                    },
                    onDropHomeGridItem = { draggedId, targetCoord ->
                        if (fakeOsViewModel != null) {
                            coroutineScope.launch {
                                fakeOsViewModel.dropHomeGridItem(draggedId, targetCoord)
                            }
                        }
                    },
                    onDissolveFolder = { folderId ->
                        if (fakeOsViewModel != null) {
                            coroutineScope.launch {
                                fakeOsViewModel.dissolveFolder(folderId)
                            }
                        }
                    },
                    onToggleNotificationPopover = {
                        val next = !osWorldState.transientUi.isShadeExpanded
                        fakeOsViewModel?.setAppDrawerOpen(false)
                        fakeOsViewModel?.setShadeExpanded(next)
                    },
                    onToggleAppLauncherPopover = {
                        val next = !osWorldState.transientUi.isAppDrawerOpen
                        fakeOsViewModel?.setShadeExpanded(false)
                        fakeOsViewModel?.setAppDrawerOpen(next)
                    },
                    onDismissPopovers = {
                        fakeOsViewModel?.setShadeExpanded(false)
                        fakeOsViewModel?.setAppDrawerOpen(false)
                    },
                    onLaunchAppFromLauncher = { appId ->
                        fakeOsViewModel?.openAppWindow(appId = appId)
                    },
                    onDockAppClicked = { appId ->
                        if (fakeOsViewModel != null) {
                            fakeOsViewModel.onDesktopDockAppClicked(appId)
                        } else if (appId == FakeOsGridDefaults.ID_SIM_NETWORK) {
                            onOpenSimSettings()
                        }
                    },
                    onShowDesktopClicked = {
                        fakeOsViewModel?.setShadeExpanded(false)
                        fakeOsViewModel?.setAppDrawerOpen(false)
                        fakeOsViewModel?.minimizeAllDesktopWindows()
                    },
                    onFocusWindow = { appId ->
                        fakeOsViewModel?.focusWindow(appId)
                    },
                    onMinimizeWindow = { appId ->
                        fakeOsViewModel?.minimizeDesktopWindow(appId = appId, isMinimized = true)
                    },
                    onToggleMaximizeWindow = { appId ->
                        fakeOsViewModel?.toggleMaximizeDesktopWindow(appId)
                    },
                    onCloseWindow = { appId ->
                        fakeOsViewModel?.closeAppWindow(appId)
                    },
                    onMoveWindow = { appId, targetX, targetY, usableW, usableH ->
                        fakeOsViewModel?.moveDesktopWindow(
                            appId = appId,
                            targetX = targetX,
                            targetY = targetY,
                            usableWidthDp = usableW,
                            usableHeightDp = usableH,
                        )
                    },
                    onResizeWindow = { appId, startBounds, edge, deltaNormX, deltaNormY, usableW, usableH ->
                        fakeOsViewModel?.resizeDesktopWindow(
                            appId = appId,
                            startBounds = startBounds,
                            edge = edge,
                            deltaNormalizedX = deltaNormX,
                            deltaNormalizedY = deltaNormY,
                            usableWidthDp = usableW,
                            usableHeightDp = usableH,
                        )
                    },
                    onNotificationTapped = { notificationId ->
                        fakeOsViewModel?.onNotificationTapped(notificationId)
                    },
                    onNotificationDismissed = { notificationId ->
                        fakeOsViewModel?.dismissNotification(notificationId)
                    },
                    onClearAllNotifications = {
                        fakeOsViewModel?.clearNotifications()
                    },
                    renderViewportContent = renderSlotViewportContent,
                )
            }
        } else if (osWorldState.posture == DevicePosture.MediumTabletopHinge) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .consumeWindowInsets(WindowInsets.safeDrawing)
                    .imePadding(),
            ) {
                MediumTabletopHingeScreen(
                    uiState = uiState,
                    osWorldState = osWorldState,
                    style = umbrellaStyle,
                    effectiveSimSignal = effectiveSimSignal,
                    effectiveMuted = effectiveMuted,
                    isDebugBuild = isDebugBuild,
                    onUnlock = onUnlock,
                    onToggleMute = dispatchMuteToggle,
                    onOpenSimSettings = dispatchOpenSimSettings,
                    onOpenDebugSandbox = {
                        fakeOsViewModel?.navigateHome()
                        onOpenDebugSandbox()
                    },
                    onIconTapped = { icon ->
                        if (fakeOsViewModel != null) {
                            if (icon.isLocked) {
                                fakeOsViewModel.onBoltedSlotInteractionRejected(icon.id)
                                onSlotTapped(icon.defaultSlotNumber)
                            } else {
                                fakeOsViewModel.clearBoltedSlotFeedback()
                                fakeOsViewModel.openAppWindow(
                                    appId = icon.id,
                                    slotMode = WindowSlotMode.Fullscreen,
                                )
                            }
                        } else if (icon.id == FakeOsGridDefaults.ID_SIM_NETWORK) {
                            onOpenSimSettings()
                        } else {
                            onSlotTapped(icon.defaultSlotNumber)
                        }
                    },
                    onBoltedDragRejected = { slotId ->
                        fakeOsViewModel?.onBoltedSlotInteractionRejected(slotId)
                    },
                    onDropHomeGridItem = { draggedId, targetCoord ->
                        if (fakeOsViewModel != null) {
                            coroutineScope.launch {
                                fakeOsViewModel.dropHomeGridItem(draggedId, targetCoord)
                            }
                        }
                    },
                    onDissolveFolder = { folderId ->
                        if (fakeOsViewModel != null) {
                            coroutineScope.launch {
                                fakeOsViewModel.dissolveFolder(folderId)
                            }
                        }
                    },
                    onFocusWindow = { appId ->
                        fakeOsViewModel?.focusWindow(appId)
                    },
                    onCloseWindow = { appId ->
                        fakeOsViewModel?.closeAppWindow(appId)
                    },
                    onNavigateHome = {
                        fakeOsViewModel?.navigateHome()
                        if (uiState.route != PhoneRoute.HomeGrid && uiState.route != PhoneRoute.LockScreen) {
                            onNavigateBackToHome()
                        }
                    },
                    onLaunchAppFromDeck = { appId ->
                        fakeOsViewModel?.openAppWindow(
                            appId = appId,
                            slotMode = WindowSlotMode.Fullscreen,
                        )
                    },
                    onSelectSkinMode = { skin ->
                        if (fakeOsViewModel != null) {
                            coroutineScope.launch { fakeOsViewModel.setSkinMode(skin) }
                        }
                    },
                    onSelectPolarity = { polarity ->
                        if (fakeOsViewModel != null) {
                            coroutineScope.launch { fakeOsViewModel.setThemePolarity(polarity) }
                        }
                    },
                    onNotificationTapped = { notificationId ->
                        fakeOsViewModel?.onNotificationTapped(notificationId)
                    },
                    onNotificationDismissed = { notificationId ->
                        fakeOsViewModel?.dismissNotification(notificationId)
                    },
                    onClearAllNotifications = {
                        fakeOsViewModel?.clearNotifications()
                    },
                    renderViewportContent = renderSlotViewportContent,
                )
            }
        } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .consumeWindowInsets(WindowInsets.safeDrawing)
                .imePadding(),
        ) {
            CompactPhoneStatusBar(
                clockText = uiState.clockText,
                badgeCount = uiState.badgeCount,
                showSilentBadge = uiState.showSilentBadge,
                unreadNotificationCount = osWorldState.notifications.size,
                hasActiveSimSignal = effectiveSimSignal,
                isMuted = effectiveMuted,
                isPureBlackCanvas = isIsolatedMicroApp,
                isDebugBuild = isDebugBuild,
                style = umbrellaStyle,
                onToggleShade = {
                    isRecentsOpen = false
                    fakeOsViewModel?.setShadeExpanded(!osWorldState.transientUi.isShadeExpanded)
                },
                onExpandShade = {
                    isRecentsOpen = false
                    fakeOsViewModel?.setShadeExpanded(true)
                },
                onPrepareShadeGesture = {
                    if (!osWorldState.transientUi.isShadeExpanded) {
                        shadeDeferredState.defer(true)
                    }
                },
                onSimIndicatorClick = dispatchOpenSimSettings,
                onToggleMute = dispatchMuteToggle,
                onDebugClockLongPress = {
                    if (isDebugBuild) {
                        fakeOsViewModel?.navigateHome()
                        onOpenDebugSandbox()
                    }
                },
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                SharedTransitionLayout(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (focusedFullscreenWindow != null) {
                        FullscreenCartridgeWindowHost(
                            window = focusedFullscreenWindow,
                            uiState = uiState,
                            osWorldState = osWorldState,
                            style = umbrellaStyle,
                            isDebugBuild = isDebugBuild,
                            simKeyTextFieldState = sharedSimKeyTextFieldState,
                            sysMirrorController = sysMirrorController,
                            sharedTransitionScope = this@SharedTransitionLayout,
                            onCloseWindow = {
                                fakeOsViewModel?.closeAppWindow(focusedFullscreenWindow.appId)
                                onNavigateBackToHome()
                            },
                            onValidateSimKey = onValidateSimKey,
                            onRemoveSimKey = {
                                onRemoveSimKey()
                                fakeOsViewModel?.setCustomApiKeyOverride(false)
                            },
                            onToggleMute = dispatchMuteToggle,
                            onSelectSkinMode = { skin ->
                                if (fakeOsViewModel != null) {
                                    coroutineScope.launch { fakeOsViewModel.setSkinMode(skin) }
                                }
                            },
                            onSelectPolarity = { polarity ->
                                if (fakeOsViewModel != null) {
                                    coroutineScope.launch { fakeOsViewModel.setThemePolarity(polarity) }
                                }
                            },
                            onSelectSettingsTab = { tab ->
                                fakeOsViewModel?.setActiveSettingsTab(tab)
                            },
                            onUpdateExpressiveTuning = { tuning ->
                                fakeOsViewModel?.updateExpressiveTuning(tuning)
                            },
                            onAcknowledgeDisclaimer = { accepted ->
                                if (fakeOsViewModel != null) {
                                    coroutineScope.launch { fakeOsViewModel.setSysMirrorDisclaimerAccepted(accepted) }
                                }
                            },
                            onSubmitAiReport = { reportText ->
                                if (fakeOsViewModel != null) {
                                    coroutineScope.launch { fakeOsViewModel.submitLocalAiReport(reportText) }
                                }
                            },
                            onOpenDebugSandbox = {
                                fakeOsViewModel?.closeAppWindow(focusedFullscreenWindow.appId)
                                onOpenDebugSandbox()
                            },
                        )
                    } else if (isSplitWorkspaceForeground) {
                        MediumDualPaneSplitHost(
                            leftWindow = splitLeftWindow,
                            rightWindow = splitRightWindow,
                            osWorldState = osWorldState,
                            style = umbrellaStyle,
                            onFocusPane = { appId ->
                                fakeOsViewModel?.focusWindow(appId)
                            },
                            onSwapPanes = {
                                fakeOsViewModel?.swapSplitPanes()
                            },
                            onPromotePaneToFullscreen = { appId ->
                                pendingSplitLaunchMode = null
                                fakeOsViewModel?.promoteSplitPaneToFullscreen(appId)
                            },
                            onClosePane = { appId ->
                                pendingSplitLaunchMode = null
                                fakeOsViewModel?.closeSplitPane(appId)
                            },
                            onLaunchInEmptyPane = { appId, slotMode ->
                                pendingSplitLaunchMode = null
                                fakeOsViewModel?.openAppWindow(appId = appId, slotMode = slotMode)
                            },
                            onSplitRatioChange = { ratio ->
                                fakeOsViewModel?.setSplitRatio(ratio)
                            },
                            renderViewportContent = renderSlotViewportContent,
                        )
                    } else {
                        AnimatedContent(
                            targetState = uiState.route,
                            transitionSpec = {
                                fadeIn(animationSpec = ExpressiveMotionTokens.effectsFastSpring()) togetherWith
                                    fadeOut(animationSpec = ExpressiveMotionTokens.effectsFastSpring())
                            },
                            label = "phone_route_transition",
                        ) { route ->
                            when (route) {
                                PhoneRoute.LockScreen -> {
                                    LockScreenView(
                                        clockText = uiState.clockText,
                                        badgeCount = uiState.badgeCount,
                                        showSilentBadge = uiState.showSilentBadge,
                                        onUnlock = onUnlock,
                                    )
                                }

                                PhoneRoute.HomeGrid -> {
                                    if (osWorldState.posture == DevicePosture.MediumFoldFlat) {
                                        MediumUnfoldedHomeGridScreen(
                                            uiState = uiState,
                                            osWorldState = osWorldState,
                                            style = umbrellaStyle,
                                            sharedTransitionScope = this@SharedTransitionLayout,
                                            animatedVisibilityScope = this@AnimatedContent,
                                            onIconTapped = { icon ->
                                                isRecentsOpen = false
                                                if (fakeOsViewModel != null) {
                                                    if (icon.isLocked) {
                                                        fakeOsViewModel.onBoltedSlotInteractionRejected(icon.id)
                                                        onSlotTapped(icon.defaultSlotNumber)
                                                    } else {
                                                        fakeOsViewModel.clearBoltedSlotFeedback()
                                                        val targetMode = pendingSplitLaunchMode ?: WindowSlotMode.Fullscreen
                                                        pendingSplitLaunchMode = null
                                                        fakeOsViewModel.openAppWindow(
                                                            appId = icon.id,
                                                            slotMode = targetMode,
                                                        )
                                                    }
                                                } else if (icon.id == FakeOsGridDefaults.ID_SIM_NETWORK) {
                                                    onOpenSimSettings()
                                                } else {
                                                    onSlotTapped(icon.defaultSlotNumber)
                                                }
                                            },
                                            onExpandShade = {
                                                isRecentsOpen = false
                                                fakeOsViewModel?.setShadeExpanded(true)
                                            },
                                            onPrepareShadeGesture = {
                                                if (!osWorldState.transientUi.isShadeExpanded) {
                                                    shadeDeferredState.defer(true)
                                                }
                                            },
                                            onOpenAppDrawer = {
                                                isRecentsOpen = false
                                                fakeOsViewModel?.setAppDrawerOpen(true)
                                            },
                                            onPrepareDrawerGesture = {
                                                if (!osWorldState.transientUi.isAppDrawerOpen) {
                                                    drawerDeferredState.defer(true)
                                                }
                                            },
                                            onBoltedDragRejected = { slotId ->
                                                fakeOsViewModel?.onBoltedSlotInteractionRejected(slotId)
                                            },
                                            onDropHomeGridItem = { draggedId, targetCoord ->
                                                if (fakeOsViewModel != null) {
                                                    coroutineScope.launch {
                                                        fakeOsViewModel.dropHomeGridItem(draggedId, targetCoord)
                                                    }
                                                }
                                            },
                                            onDissolveFolder = { folderId ->
                                                if (fakeOsViewModel != null) {
                                                    coroutineScope.launch {
                                                        fakeOsViewModel.dissolveFolder(folderId)
                                                    }
                                                }
                                            },
                                        )
                                    } else {
                                        CompactDraggableHomeGridScreen(
                                            uiState = uiState,
                                            osWorldState = osWorldState,
                                            style = umbrellaStyle,
                                            sharedTransitionScope = this@SharedTransitionLayout,
                                            animatedVisibilityScope = this@AnimatedContent,
                                            onIconTapped = { icon ->
                                                isRecentsOpen = false
                                                if (fakeOsViewModel != null) {
                                                    if (icon.isLocked) {
                                                        fakeOsViewModel.onBoltedSlotInteractionRejected(icon.id)
                                                        onSlotTapped(icon.defaultSlotNumber)
                                                    } else {
                                                        fakeOsViewModel.clearBoltedSlotFeedback()
                                                        fakeOsViewModel.openAppWindow(
                                                            appId = icon.id,
                                                            slotMode = WindowSlotMode.Fullscreen,
                                                        )
                                                    }
                                                } else if (icon.id == FakeOsGridDefaults.ID_SIM_NETWORK) {
                                                    onOpenSimSettings()
                                                } else {
                                                    onSlotTapped(icon.defaultSlotNumber)
                                                }
                                            },
                                            onOpenSimSettings = {
                                                if (fakeOsViewModel != null) {
                                                    dispatchOpenSimSettings()
                                                } else {
                                                    onOpenSimSettings()
                                                }
                                            },
                                            onLock = onLock,
                                            onExpandShade = {
                                                isRecentsOpen = false
                                                fakeOsViewModel?.setShadeExpanded(true)
                                            },
                                            onPrepareShadeGesture = {
                                                if (!osWorldState.transientUi.isShadeExpanded) {
                                                    shadeDeferredState.defer(true)
                                                }
                                            },
                                            onOpenAppDrawer = {
                                                isRecentsOpen = false
                                                fakeOsViewModel?.setAppDrawerOpen(true)
                                            },
                                            onPrepareDrawerGesture = {
                                                if (!osWorldState.transientUi.isAppDrawerOpen) {
                                                    drawerDeferredState.defer(true)
                                                }
                                            },
                                            onBoltedDragRejected = { slotId ->
                                                fakeOsViewModel?.onBoltedSlotInteractionRejected(slotId)
                                            },
                                            onDropHomeGridItem = { draggedId, targetCoord ->
                                                if (fakeOsViewModel != null) {
                                                    coroutineScope.launch {
                                                        fakeOsViewModel.dropHomeGridItem(draggedId, targetCoord)
                                                    }
                                                }
                                            },
                                            onDissolveFolder = { folderId ->
                                                if (fakeOsViewModel != null) {
                                                    coroutineScope.launch {
                                                        fakeOsViewModel.dissolveFolder(folderId)
                                                    }
                                                }
                                            },
                                        )
                                    }
                                }

                                is PhoneRoute.NoNetworkGate -> {
                                    NoNetworkGateScreen(
                                        isNetworkOnline = uiState.isNetworkOnline,
                                        isSimValidated = uiState.isSimValidated,
                                        onOpenSimSettings = onOpenSimSettings,
                                        onBackToHome = onNavigateBackToHome,
                                    )
                                }

                                PhoneRoute.SettingsSimNetwork -> {
                                    SimAndFakeOsSettingsScreen(
                                        uiState = uiState,
                                        osWorldState = osWorldState,
                                        style = umbrellaStyle,
                                        isDebugBuild = isDebugBuild,
                                        simKeyTextFieldState = sharedSimKeyTextFieldState,
                                        sharedTransitionScope = this@SharedTransitionLayout,
                                        animatedVisibilityScope = this@AnimatedContent,
                                        onValidateSimKey = onValidateSimKey,
                                        onRemoveSimKey = onRemoveSimKey,
                                        onToggleMute = dispatchMuteToggle,
                                        onSelectSkinMode = { skin ->
                                            if (fakeOsViewModel != null) {
                                                coroutineScope.launch { fakeOsViewModel.setSkinMode(skin) }
                                            }
                                        },
                                        onSelectPolarity = { polarity ->
                                            if (fakeOsViewModel != null) {
                                                coroutineScope.launch { fakeOsViewModel.setThemePolarity(polarity) }
                                            }
                                        },
                                        onSelectSettingsTab = { tab ->
                                            fakeOsViewModel?.setActiveSettingsTab(tab)
                                        },
                                        onUpdateExpressiveTuning = { tuning ->
                                            fakeOsViewModel?.updateExpressiveTuning(tuning)
                                        },
                                        onAcknowledgeDisclaimer = { accepted ->
                                            if (fakeOsViewModel != null) {
                                                coroutineScope.launch { fakeOsViewModel.setSysMirrorDisclaimerAccepted(accepted) }
                                            }
                                        },
                                        onSubmitAiReport = { reportText ->
                                            if (fakeOsViewModel != null) {
                                                coroutineScope.launch { fakeOsViewModel.submitLocalAiReport(reportText) }
                                            }
                                        },
                                        onOpenDebugSandbox = onOpenDebugSandbox,
                                        onBackToHome = onNavigateBackToHome,
                                    )
                                }

                                PhoneRoute.StageReadyApp01 -> {
                                    MicroApp01StagePlaceholder(
                                        sharedTransitionScope = this@SharedTransitionLayout,
                                        animatedVisibilityScope = this@AnimatedContent,
                                        onBackToHome = onNavigateBackToHome,
                                    )
                                }

                                PhoneRoute.StageReadyApp02 -> {
                                    SysMirrorApp(
                                        controller = sysMirrorController,
                                        sharedTransitionScope = this@SharedTransitionLayout,
                                        animatedVisibilityScope = this@AnimatedContent,
                                        onBackToHome = onNavigateBackToHome,
                                    )
                                }

                                PhoneRoute.StageReadyApp03 -> {
                                    StackStagePlaceholder(
                                        stackCounterText = osWorldState.stackCounterText,
                                        unopenedPackCount = osWorldState.unopenedPackQueue.size,
                                        sharedTransitionScope = this@SharedTransitionLayout,
                                        animatedVisibilityScope = this@AnimatedContent,
                                        onBackToHome = onNavigateBackToHome,
                                    )
                                }

                                PhoneRoute.DebugMotionSandbox -> {
                                    if (isDebugBuild) {
                                        ExpressiveMotionSandboxScreen(
                                            onBack = onNavigateBackToHome,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (osWorldState.posture == DevicePosture.CompactPhone ||
                    osWorldState.posture == DevicePosture.MediumFoldFlat
                ) {
                    CompactAppDrawerHost(
                        isOpen = osWorldState.transientUi.isAppDrawerOpen,
                        deferredState = drawerDeferredState,
                        osWorldState = osWorldState,
                        style = umbrellaStyle,
                        onDismissDrawer = { fakeOsViewModel?.setAppDrawerOpen(false) },
                        onLaunchUnlockedApp = { appId ->
                            isRecentsOpen = false
                            fakeOsViewModel?.setAppDrawerOpen(false)
                            val targetMode = pendingSplitLaunchMode ?: WindowSlotMode.Fullscreen
                            pendingSplitLaunchMode = null
                            fakeOsViewModel?.openAppWindow(
                                appId = appId,
                                slotMode = targetMode,
                            )
                        },
                    )

                    CompactNotificationShadeHost(
                        isExpanded = osWorldState.transientUi.isShadeExpanded,
                        deferredState = shadeDeferredState,
                        osWorldState = osWorldState,
                        style = umbrellaStyle,
                        onDismissShade = { fakeOsViewModel?.setShadeExpanded(false) },
                        onSelectSkinMode = { skin ->
                            if (fakeOsViewModel != null) {
                                coroutineScope.launch { fakeOsViewModel.setSkinMode(skin) }
                            }
                        },
                        onSelectPolarity = { polarity ->
                            if (fakeOsViewModel != null) {
                                coroutineScope.launch { fakeOsViewModel.setThemePolarity(polarity) }
                            }
                        },
                        onToggleMute = dispatchMuteToggle,
                        onOpenSettings = dispatchOpenSimSettings,
                        onNotificationTapped = { notificationId ->
                            fakeOsViewModel?.onNotificationTapped(notificationId)
                        },
                        onNotificationDismissed = { notificationId ->
                            fakeOsViewModel?.dismissNotification(notificationId)
                        },
                        onClearAllNotifications = {
                            fakeOsViewModel?.clearNotifications()
                        },
                    )

                    if (isRecentsOpen && osWorldState.posture == DevicePosture.CompactPhone) {
                        CompactRecentsStaticOverlay(
                            openWindows = osWorldState.openWindows,
                            style = umbrellaStyle,
                            onDismiss = { isRecentsOpen = false },
                            onResumeApp = { appId ->
                                isRecentsOpen = false
                                fakeOsViewModel?.openAppWindow(
                                    appId = appId,
                                    slotMode = WindowSlotMode.Fullscreen,
                                )
                            },
                            onCloseApp = { appId ->
                                fakeOsViewModel?.closeAppWindow(appId)
                                if (osWorldState.openWindows.size <= 1) {
                                    isRecentsOpen = false
                                }
                            },
                        )
                    }
                }
            }

            if (osWorldState.posture == DevicePosture.MediumFoldFlat &&
                (uiState.route != PhoneRoute.LockScreen || focusedFullscreenWindow != null || isSplitWorkspaceForeground)
            ) {
                MediumFloatingToolbarDock(
                    osWorldState = osWorldState,
                    style = umbrellaStyle,
                    pendingSplitLaunchMode = pendingSplitLaunchMode,
                    onHomeClick = {
                        isRecentsOpen = false
                        pendingSplitLaunchMode = null
                        fakeOsViewModel?.navigateHome()
                        if (uiState.route != PhoneRoute.HomeGrid && uiState.route != PhoneRoute.LockScreen) {
                            onNavigateBackToHome()
                        }
                    },
                    onAppIconClick = { appId ->
                        isRecentsOpen = false
                        fakeOsViewModel?.setShadeExpanded(false)
                        fakeOsViewModel?.setAppDrawerOpen(false)
                        val targetMode = when {
                            pendingSplitLaunchMode != null -> pendingSplitLaunchMode!!
                            isSplitWorkspaceForeground &&
                                splitLeftWindow != null &&
                                splitRightWindow == null &&
                                appId != splitLeftWindow.appId -> WindowSlotMode.SplitRight
                            isSplitWorkspaceForeground &&
                                splitRightWindow != null &&
                                splitLeftWindow == null &&
                                appId != splitRightWindow.appId -> WindowSlotMode.SplitLeft
                            else -> WindowSlotMode.Fullscreen
                        }
                        pendingSplitLaunchMode = null
                        if (fakeOsViewModel != null) {
                            fakeOsViewModel.openAppWindow(appId = appId, slotMode = targetMode)
                        } else if (appId == FakeOsGridDefaults.ID_SIM_NETWORK) {
                            onOpenSimSettings()
                        }
                    },
                    onSplitLeftTriggerClick = {
                        isRecentsOpen = false
                        fakeOsViewModel?.setShadeExpanded(false)
                        fakeOsViewModel?.setAppDrawerOpen(false)
                        if (focusedFullscreenWindow != null) {
                            fakeOsViewModel?.updateWindowSlotMode(
                                appId = focusedFullscreenWindow.appId,
                                slotMode = WindowSlotMode.SplitLeft,
                            )
                            pendingSplitLaunchMode = WindowSlotMode.SplitRight
                        } else {
                            pendingSplitLaunchMode = if (pendingSplitLaunchMode == WindowSlotMode.SplitLeft) {
                                null
                            } else {
                                WindowSlotMode.SplitLeft
                            }
                        }
                    },
                    onSplitRightTriggerClick = {
                        isRecentsOpen = false
                        fakeOsViewModel?.setShadeExpanded(false)
                        fakeOsViewModel?.setAppDrawerOpen(false)
                        if (focusedFullscreenWindow != null) {
                            fakeOsViewModel?.updateWindowSlotMode(
                                appId = focusedFullscreenWindow.appId,
                                slotMode = WindowSlotMode.SplitRight,
                            )
                            pendingSplitLaunchMode = WindowSlotMode.SplitLeft
                        } else {
                            pendingSplitLaunchMode = if (pendingSplitLaunchMode == WindowSlotMode.SplitRight) {
                                null
                            } else {
                                WindowSlotMode.SplitRight
                            }
                        }
                    },
                    onToggleShadeClick = {
                        isRecentsOpen = false
                        fakeOsViewModel?.setAppDrawerOpen(false)
                        fakeOsViewModel?.setShadeExpanded(!osWorldState.transientUi.isShadeExpanded)
                    },
                )
            } else if (osWorldState.posture == DevicePosture.CompactPhone) {
                CompactNavigationGestureBar(
                    hasFocusedWindow = focusedFullscreenWindow != null,
                    openWindowCount = osWorldState.openWindows.size,
                    style = umbrellaStyle,
                    isPureBlackCanvas = isIsolatedMicroApp,
                    onBackClick = {
                        when {
                            osWorldState.transientUi.isShadeExpanded -> {
                                fakeOsViewModel?.setShadeExpanded(false)
                            }

                            osWorldState.transientUi.isAppDrawerOpen -> {
                                fakeOsViewModel?.setAppDrawerOpen(false)
                            }

                            isRecentsOpen -> {
                                isRecentsOpen = false
                            }

                            focusedFullscreenWindow != null -> {
                                fakeOsViewModel?.closeAppWindow(focusedFullscreenWindow.appId)
                                onNavigateBackToHome()
                            }

                            uiState.route != PhoneRoute.HomeGrid && uiState.route != PhoneRoute.LockScreen -> {
                                onNavigateBackToHome()
                            }
                        }
                    },
                    onHomeClick = {
                        isRecentsOpen = false
                        fakeOsViewModel?.navigateHome()
                        if (uiState.route != PhoneRoute.HomeGrid && uiState.route != PhoneRoute.LockScreen) {
                            onNavigateBackToHome()
                        }
                    },
                    onMinimizeClick = {
                        isRecentsOpen = false
                        if (focusedFullscreenWindow != null) {
                            fakeOsViewModel?.minimizeAppWindow(focusedFullscreenWindow.appId)
                        }
                    },
                    onCloseClick = {
                        isRecentsOpen = false
                        if (focusedFullscreenWindow != null) {
                            fakeOsViewModel?.closeAppWindow(focusedFullscreenWindow.appId)
                            onNavigateBackToHome()
                        }
                    },
                    onRecentsClick = {
                        fakeOsViewModel?.setShadeExpanded(false)
                        fakeOsViewModel?.setAppDrawerOpen(false)
                        isRecentsOpen = !isRecentsOpen
                    },
                    onHomeSwipeUp = {
                        isRecentsOpen = false
                        when {
                            focusedFullscreenWindow != null -> {
                                fakeOsViewModel?.navigateHome()
                                onNavigateBackToHome()
                            }

                            uiState.route == PhoneRoute.LockScreen -> {
                                onUnlock()
                            }

                            else -> {
                                fakeOsViewModel?.setAppDrawerOpen(true)
                            }
                        }
                    },
                )
            }
        }
        }
            }
        }
    }
}

/**
 * Mounts `WindowSlotMode.Fullscreen` host containers for `Slot 01` (`app_01`), `Slot 02` (`app_02`),
 * `Slot 03` (`app_03`), and `Slot 04` (`os_sim_network` `"SIM & Network"` + Fake OS Settings).
 */
@Composable
private fun FullscreenCartridgeWindowHost(
    window: OsOpenWindow,
    uiState: PhoneShellUiState,
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    isDebugBuild: Boolean,
    simKeyTextFieldState: TextFieldState,
    sysMirrorController: SysMirrorController,
    sharedTransitionScope: SharedTransitionScope,
    onCloseWindow: () -> Unit,
    onValidateSimKey: (String) -> Unit,
    onRemoveSimKey: () -> Unit,
    onToggleMute: () -> Unit,
    onSelectSkinMode: (OsSkinMode) -> Unit,
    onSelectPolarity: (OsThemePolarity) -> Unit,
    onSelectSettingsTab: (String) -> Unit,
    onUpdateExpressiveTuning: (ExpressiveTuningConfig) -> Unit,
    onAcknowledgeDisclaimer: (Boolean) -> Unit,
    onSubmitAiReport: (String) -> Unit,
    onOpenDebugSandbox: () -> Unit,
) {
    AnimatedContent(
        targetState = window.appId,
        transitionSpec = {
            fadeIn(animationSpec = ExpressiveMotionTokens.effectsFastSpring()) togetherWith
                fadeOut(animationSpec = ExpressiveMotionTokens.effectsFastSpring())
        },
        label = "fullscreen_window_host_transition",
    ) { activeAppId ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("fullscreen_window_$activeAppId"),
        ) {
            when (activeAppId) {
                FakeOsGridDefaults.ID_APP_01 -> {
                    MicroApp01StagePlaceholder(
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = this@AnimatedContent,
                        onBackToHome = onCloseWindow,
                    )
                }

                FakeOsGridDefaults.ID_APP_02 -> {
                    SysMirrorApp(
                        controller = sysMirrorController,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = this@AnimatedContent,
                        onBackToHome = onCloseWindow,
                    )
                }

                FakeOsGridDefaults.ID_APP_03 -> {
                    StackStagePlaceholder(
                        stackCounterText = osWorldState.stackCounterText,
                        unopenedPackCount = osWorldState.unopenedPackQueue.size,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = this@AnimatedContent,
                        onBackToHome = onCloseWindow,
                    )
                }

                FakeOsGridDefaults.ID_SIM_NETWORK -> {
                    SimAndFakeOsSettingsScreen(
                        uiState = uiState,
                        osWorldState = osWorldState,
                        style = style,
                        isDebugBuild = isDebugBuild,
                        simKeyTextFieldState = simKeyTextFieldState,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = this@AnimatedContent,
                        onValidateSimKey = onValidateSimKey,
                        onRemoveSimKey = onRemoveSimKey,
                        onToggleMute = onToggleMute,
                        onSelectSkinMode = onSelectSkinMode,
                        onSelectPolarity = onSelectPolarity,
                        onSelectSettingsTab = onSelectSettingsTab,
                        onUpdateExpressiveTuning = onUpdateExpressiveTuning,
                        onAcknowledgeDisclaimer = onAcknowledgeDisclaimer,
                        onSubmitAiReport = onSubmitAiReport,
                        onOpenDebugSandbox = onOpenDebugSandbox,
                        onBackToHome = onCloseWindow,
                    )
                }

                else -> {
                    GenericCartridgeFullscreenHost(
                        cartridgeId = activeAppId,
                        onCloseWindow = onCloseWindow,
                    )
                }
            }
        }
    }
}

@Composable
private fun GenericCartridgeFullscreenHost(
    cartridgeId: String,
    enableBackHandler: Boolean = true,
    onCloseWindow: () -> Unit,
) {
    BackHandler(enabled = enableBackHandler, onBack = onCloseWindow)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "[CARTRIDGE HOST: $cartridgeId]",
            color = PhoneColors.PrimaryInk,
            fontFamily = AppFontFamilies.Mono,
            fontSize = 13.sp,
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onCloseWindow,
            modifier = Modifier.testTag("stage_back_button"),
        ) {
            Text(
                text = "BACK TO HOME",
                color = PhoneColors.PrimaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun LockScreenView(
    clockText: String,
    badgeCount: Int,
    showSilentBadge: Boolean,
    onUnlock: () -> Unit,
) {
    var accumulatedDrag by remember { mutableStateOf(0f) }
    val dragOffsetY = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { accumulatedDrag = 0f },
                    onDragEnd = {
                        coroutineScope.launch {
                            dragOffsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = ExpressiveMotionTokens.spatialFastSpring(),
                            )
                        }
                    },
                    onDragCancel = {
                        coroutineScope.launch {
                            dragOffsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = ExpressiveMotionTokens.spatialFastSpring(),
                            )
                        }
                    },
                    onVerticalDrag = { _, dragAmount ->
                        accumulatedDrag += dragAmount
                        coroutineScope.launch {
                            dragOffsetY.snapTo((accumulatedDrag * 0.35f).coerceIn(-64f, 18f))
                        }
                        if (accumulatedDrag < -48f) {
                            onUnlock()
                        }
                    },
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onUnlock,
            )
            .padding(horizontal = 24.dp, vertical = 36.dp)
            .testTag("lock_screen"),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp)
                .offset { IntOffset(0, dragOffsetY.value.roundToInt()) },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = clockText,
                color = PhoneColors.PrimaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 54.sp,
                letterSpacing = 3.sp,
            )

            if (showSilentBadge) {
                Spacer(modifier = Modifier.height(14.dp))
                FrostedGlassSurface(
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = PhoneColors.SecondaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset { IntOffset(0, (dragOffsetY.value * 0.5f).roundToInt()) },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(ExpressivePalette.CyanGlow.copy(alpha = 0.62f))
            )
            Spacer(modifier = Modifier.height(12.dp))
            LuminousGradientPill(
                shape = CircleShape,
                borderWidth = 1.2.dp,
                glowWidth = 5.dp,
                contentPadding = PaddingValues(0.dp),
            ) {
                FrostedGlassSurface(
                    shape = CircleShape,
                    borderColor = Color.Transparent,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = "SWIPE OR TAP TO UNLOCK",
                        color = PhoneColors.PrimaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun NoNetworkGateScreen(
    isNetworkOnline: Boolean,
    isSimValidated: Boolean,
    onOpenSimSettings: () -> Unit,
    onBackToHome: () -> Unit,
) {
    BackHandler(onBack = onBackToHome)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("no_network_gate_screen"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FrostedGlassSurface(
            shape = RoundedCornerShape(16.dp),
            borderColor = PhoneColors.SignalLost.copy(alpha = 0.55f),
            contentPadding = PaddingValues(22.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "NO NETWORK SIGNAL — INSERT SIM KEY IN SETTINGS",
                    color = PhoneColors.PrimaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isSimValidated && !isNetworkOnline) {
                        "STATUS: NETWORK CONNECTION OFFLINE"
                    } else {
                        "STATUS: VALIDATED CLOUD AI SIM KEY REQUIRED"
                    },
                    color = PhoneColors.SecondaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onOpenSimSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gate_open_sim_settings_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PhoneColors.SignalActive,
                        contentColor = Color(0xFF041014),
                    ),
                ) {
                    Text(
                        text = "SIM & NETWORK",
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onBackToHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gate_back_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PhoneColors.HairlineBorder),
                ) {
                    Text(
                        text = "BACK",
                        color = PhoneColors.SecondaryInk,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 12.sp,
                    )
                }
            }
        }
    }
}

/**
 * `Slot 04` (`os_sim_network`) `"SIM & Network"` + Fake OS Settings UI built strictly with
 * `rememberTextFieldState()` / `TextFieldState` (`0` deprecated `value`/`onValueChange` `TextField` overloads).
 * Includes `OsSkinMode` & `OsThemePolarity` selectors, `TextFieldState` custom hex/preset
 * `CustomOverride` picker, `ExpressiveTuningConfig` controls, global Mute, and permanent `INV-04`
 * plain-English AI/ARG Disclaimer + `/report` modal access.
 */
@Composable
private fun SimAndFakeOsSettingsScreen(
    uiState: PhoneShellUiState,
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    isDebugBuild: Boolean,
    simKeyTextFieldState: TextFieldState = rememberTextFieldState(),
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    enableBackHandler: Boolean = true,
    onValidateSimKey: (String) -> Unit,
    onRemoveSimKey: () -> Unit,
    onToggleMute: () -> Unit,
    onSelectSkinMode: (OsSkinMode) -> Unit,
    onSelectPolarity: (OsThemePolarity) -> Unit,
    onUpdateExpressiveTuning: (ExpressiveTuningConfig) -> Unit = {},
    onAcknowledgeDisclaimer: (Boolean) -> Unit = {},
    onSubmitAiReport: (String) -> Unit = {},
    onSelectSettingsTab: (String) -> Unit,
    onOpenDebugSandbox: () -> Unit,
    onBackToHome: () -> Unit,
) {
    var showDisclaimerModal by rememberSaveable { mutableStateOf(false) }
    var reportConfirmationText by rememberSaveable { mutableStateOf<String?>(null) }
    val reportTextFieldState = rememberTextFieldState()

    BackHandler(enabled = enableBackHandler) {
        if (showDisclaimerModal) {
            showDisclaimerModal = false
        } else {
            onBackToHome()
        }
    }

    var revealInput by rememberSaveable { mutableStateOf(false) }
    val activeTab = osWorldState.transientUi.activeSettingsTab
    val vsyncState = rememberUncappedVsyncClock(active = !style.isRetroWin95)
    val hasEffectiveSim = uiState.hasActiveCloudSignal || osWorldState.hasCustomApiKeyOverride
    val hasStoredKey = uiState.hasStoredSimKey || osWorldState.hasCustomApiKeyOverride
    val sharedBoundsModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        Modifier.expressiveSharedBounds(
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope,
            key = "sim_settings_bounds",
            clipShape = RoundedCornerShape(style.containerRadius.coerceAtMost(16.dp)),
        )
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(sharedBoundsModifier)
            .testTag("sim_settings_screen"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "SETTINGS : SIM & NETWORK",
                    color = style.primaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )

                TextButton(
                    onClick = onBackToHome,
                    modifier = Modifier.testTag("settings_back_button"),
                ) {
                    Text(
                        text = "BACK",
                        color = style.accent,
                        fontFamily = style.fontFamily,
                        fontSize = 11.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Settings section tabs (`sim_network` | `os_display`)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SettingsTabButton(
                    title = "SIM OVERRIDE",
                    selected = activeTab != SETTINGS_TAB_OS_DISPLAY,
                    style = style,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_tab_sim"),
                    onClick = { onSelectSettingsTab(TransientOsUiFlags.DEFAULT_SETTINGS_TAB) },
                )
                SettingsTabButton(
                    title = "OS DISPLAY",
                    selected = activeTab == SETTINGS_TAB_OS_DISPLAY,
                    style = style,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_tab_os_display"),
                    onClick = { onSelectSettingsTab(SETTINGS_TAB_OS_DISPLAY) },
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (activeTab == SETTINGS_TAB_OS_DISPLAY) {
                OsDisplaySettingsSection(
                    osWorldState = osWorldState,
                    style = style,
                    isDebugBuild = isDebugBuild,
                    onSelectSkinMode = onSelectSkinMode,
                    onSelectPolarity = onSelectPolarity,
                    onUpdateExpressiveTuning = onUpdateExpressiveTuning,
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // SIM Signal Status Card
            FrostedGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(style.pillRadius.coerceAtMost(14.dp)),
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    hasEffectiveSim -> "CARRIER: CLOUD AI ACTIVE"
                                    uiState.isSimValidated && !uiState.isNetworkOnline ->
                                        "CARRIER: SIM READY (DEVICE OFFLINE)"
                                    else -> "CARRIER: NO SIM KEY ACTIVE"
                                },
                                color = if (hasEffectiveSim) {
                                    PhoneColors.SignalActive
                                } else {
                                    PhoneColors.SignalLost
                                },
                                fontFamily = style.fontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )

                            if (uiState.maskedSimKey != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "STORED SIM: ${uiState.maskedSimKey}",
                                    color = style.secondaryInk,
                                    fontFamily = style.fontFamily,
                                    fontSize = 11.sp,
                                )
                            }
                        }

                        if (uiState.isValidatingKey) {
                            Spacer(modifier = Modifier.width(10.dp))
                            LoadingIndicator(
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("sim_validating_loading_indicator"),
                                color = style.accent,
                            )
                        } else if (hasEffectiveSim) {
                            Spacer(modifier = Modifier.width(10.dp))
                            MorphingPolygonIndicator(
                                modifier = Modifier.size(26.dp),
                                preset = ExpressivePolygonPreset.SCALLOPED_ORBIT,
                                primaryColor = ExpressivePalette.CyanGlow,
                                secondaryColor = ExpressivePalette.MintSignal,
                            )
                        }
                    }

                    if (uiState.isValidatingKey) {
                        LinearWavyProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sim_validating_wavy_progress"),
                            color = style.accent,
                            trackColor = style.borderColor.copy(alpha = 0.35f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedSecureTextField(
                state = simKeyTextFieldState,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sim_key_input"),
                label = {
                    Text(
                        text = "GEMINI API SIM KEY",
                        fontFamily = style.fontFamily,
                        fontSize = 11.sp,
                    )
                },
                textObfuscationMode = if (revealInput) {
                    TextObfuscationMode.Visible
                } else {
                    TextObfuscationMode.Hidden
                },
                trailingIcon = {
                    TextButton(
                        onClick = { revealInput = !revealInput },
                        modifier = Modifier.testTag("sim_key_visibility_toggle"),
                    ) {
                        Text(
                            text = if (revealInput) "HIDE" else "SHOW",
                            color = style.secondaryInk,
                            fontFamily = style.fontFamily,
                            fontSize = 10.sp,
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = style.primaryInk,
                    unfocusedTextColor = style.primaryInk,
                    focusedBorderColor = style.accent,
                    unfocusedBorderColor = style.borderColor,
                    focusedLabelColor = style.accent,
                    unfocusedLabelColor = style.secondaryInk,
                ),
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = { onValidateSimKey(simKeyTextFieldState.text.toString()) },
                enabled = !uiState.isValidatingKey,
                modifier = Modifier
                    .fillMaxWidth()
                    .luminousGradientBorder(
                        shape = RoundedCornerShape(style.pillRadius.coerceAtMost(10.dp)),
                        angleDegreesProvider = { (vsyncState.value.elapsedSeconds * 70f) % 360f },
                        borderWidth = 1.2.dp,
                        glowWidth = 4.dp,
                        enabled = !style.isRetroWin95,
                    )
                    .then(
                        if (style.isRetroWin95) Modifier.win95BevelBorder(sunken = false) else Modifier
                    )
                    .testTag("sim_validate_button"),
                shape = RoundedCornerShape(style.pillRadius.coerceAtMost(10.dp)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (style.isRetroWin95) Win95Palette.ChromeSilver else PhoneColors.SignalActive,
                    contentColor = if (style.isRetroWin95) Win95Palette.TextBlack else Color(0xFF041014),
                ),
            ) {
                if (uiState.isValidatingKey) {
                    MorphingPolygonIndicator(
                        modifier = Modifier.size(18.dp),
                        preset = ExpressivePolygonPreset.STARBURST_PULSE,
                        primaryColor = if (style.isRetroWin95) Win95Palette.TextBlack else Color(0xFF041014),
                        secondaryColor = Color(0xFF173545),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "VALIDATING...",
                        fontFamily = style.fontFamily,
                        fontSize = 12.sp,
                    )
                } else {
                    Text(
                        text = "VALIDATE & SAVE SIM KEY",
                        fontFamily = style.fontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    simKeyTextFieldState.clearText()
                    onRemoveSimKey()
                },
                enabled = hasStoredKey && !uiState.isValidatingKey,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (style.isRetroWin95) Modifier.win95BevelBorder(sunken = false) else Modifier
                    )
                    .testTag("sim_remove_button"),
                shape = RoundedCornerShape(style.pillRadius.coerceAtMost(10.dp)),
                border = BorderStroke(1.dp, style.borderColor),
            ) {
                Text(
                    text = "REMOVE SIM KEY",
                    color = if (hasStoredKey) PhoneColors.SignalLost else style.dimInk,
                    fontFamily = style.fontFamily,
                    fontSize = 12.sp,
                )
            }

            if (!uiState.simStatusMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.simStatusMessage,
                    color = if (hasEffectiveSim) style.accent else style.secondaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 11.sp,
                    modifier = Modifier.testTag("sim_status_message"),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Sound & Haptics toggle inside Settings
            FrostedGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(style.pillRadius.coerceAtMost(14.dp)),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "MUTE SOUND & HAPTICS",
                        color = style.primaryInk,
                        fontFamily = style.fontFamily,
                        fontSize = 11.sp,
                    )
                    Switch(
                        checked = uiState.isMuted || osWorldState.isMuted,
                        onCheckedChange = { onToggleMute() },
                        modifier = Modifier.testTag("settings_mute_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = style.primaryInk,
                            checkedTrackColor = style.cardBg,
                            uncheckedThumbColor = style.accent,
                            uncheckedTrackColor = style.cardBg,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Permanent INV-04 plain-English AI/ARG Disclaimer & /report modal access
            FrostedGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(style.pillRadius.coerceAtMost(14.dp)),
                contentPadding = PaddingValues(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "AI / ARG DISCLOSURE & /REPORT",
                            color = style.primaryInk,
                            fontFamily = style.fontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (osWorldState.sysMirrorDisclaimerAccepted) "CONFIRMED" else "REVIEW",
                            color = if (osWorldState.sysMirrorDisclaimerAccepted) {
                                style.accent
                            } else {
                                PhoneColors.SignalLost
                            },
                            fontFamily = style.fontFamily,
                            fontSize = 9.sp,
                            modifier = Modifier.testTag("settings_disclaimer_status_badge"),
                        )
                    }
                    Text(
                        text = "Plain-English notice: interactive fiction & cloud AI simulation. Access /report anytime.",
                        color = style.secondaryInk,
                        fontFamily = style.fontFamily,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                    )
                    OutlinedButton(
                        onClick = { showDisclaimerModal = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (style.isRetroWin95) Modifier.win95BevelBorder(sunken = false) else Modifier
                            )
                            .testTag("settings_open_ai_disclaimer_button"),
                        shape = RoundedCornerShape(style.pillRadius.coerceAtMost(10.dp)),
                        border = BorderStroke(1.dp, style.borderColor),
                    ) {
                        Text(
                            text = "OPEN AI / ARG DISCLAIMER & /REPORT",
                            color = style.primaryInk,
                            fontFamily = style.fontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            if (isDebugBuild) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onOpenDebugSandbox,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (style.isRetroWin95) Modifier.win95BevelBorder(sunken = false) else Modifier
                        )
                        .testTag("debug_open_motion_sandbox_button"),
                    shape = RoundedCornerShape(style.pillRadius.coerceAtMost(10.dp)),
                    border = BorderStroke(1.dp, ExpressivePalette.VioletAurora.copy(alpha = 0.55f)),
                ) {
                    Text(
                        text = "DEV : 120HZ MOTION SANDBOX",
                        color = if (style.isRetroWin95) style.primaryInk else ExpressivePalette.CyanGlow,
                        fontFamily = style.fontFamily,
                        fontSize = 11.sp,
                    )
                }
            }
        }

        if (showDisclaimerModal) {
            AiDisclaimerAndReportModal(
                osWorldState = osWorldState,
                style = style,
                reportTextFieldState = reportTextFieldState,
                reportConfirmationText = reportConfirmationText,
                onAcknowledge = { onAcknowledgeDisclaimer(!osWorldState.sysMirrorDisclaimerAccepted) },
                onSubmitReport = {
                    val note = reportTextFieldState.text.toString().trim()
                    onSubmitAiReport(note)
                    reportTextFieldState.clearText()
                    reportConfirmationText = if (note.isEmpty()) {
                        "REPORT LOGGED (SAFETY REVIEW QUEUED)"
                    } else {
                        "REPORT LOGGED: ${note.take(40)}"
                    }
                },
                onDismiss = { showDisclaimerModal = false },
            )
        }
    }
}

@Composable
private fun AiDisclaimerAndReportModal(
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    reportTextFieldState: TextFieldState,
    reportConfirmationText: String?,
    onAcknowledge: () -> Unit,
    onSubmitReport: () -> Unit,
    onDismiss: () -> Unit,
) {
    val modalShape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 20.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(16.dp)
            .testTag("settings_ai_disclaimer_modal"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(modalShape)
                .background(if (style.isRetroWin95) Win95Palette.ChromeSilver else Color(0xFFFFFFFF))
                .then(
                    if (style.isRetroWin95) {
                        Modifier.win95BevelBorder(sunken = false)
                    } else {
                        Modifier.border(1.dp, Color(0xFF1F2430), modalShape)
                    }
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = SysMirrorDisclaimerCopy.HEADING,
                color = Color(0xFF0A0D14),
                fontFamily = AppFontFamilies.Sans,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = SysMirrorDisclaimerCopy.PARAGRAPH,
                color = Color(0xFF000000),
                fontFamily = AppFontFamilies.Sans,
                fontSize = 11.sp,
                lineHeight = 16.sp,
            )
            Text(
                text = SysMirrorDisclaimerCopy.BULLET_ZERO_SPYING,
                color = Color(0xFF000000),
                fontFamily = AppFontFamilies.Sans,
                fontSize = 10.sp,
                lineHeight = 15.sp,
            )
            Text(
                text = SysMirrorDisclaimerCopy.BULLET_REPORTING_EXIT,
                color = Color(0xFF000000),
                fontFamily = AppFontFamilies.Sans,
                fontSize = 10.sp,
                lineHeight = 15.sp,
            )

            OutlinedButton(
                onClick = onAcknowledge,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_acknowledge_disclaimer_button"),
                shape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 10.dp),
                border = BorderStroke(1.dp, Color(0xFF1F2430)),
            ) {
                Text(
                    text = if (osWorldState.sysMirrorDisclaimerAccepted) {
                        "ACKNOWLEDGED (TAP TO UNCHECK)"
                    } else {
                        "I UNDERSTAND (ACKNOWLEDGE)"
                    },
                    color = Color(0xFF0A0D14),
                    fontFamily = style.fontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            OutlinedTextField(
                state = reportTextFieldState,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_report_input"),
                lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 2, maxHeightInLines = 4),
                label = {
                    Text(
                        text = "/REPORT AI CONTENT NOTE",
                        fontFamily = style.fontFamily,
                        fontSize = 10.sp,
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFF0A0D14),
                    unfocusedTextColor = Color(0xFF0A0D14),
                    focusedBorderColor = Color(0xFF005B96),
                    unfocusedBorderColor = Color(0xFF5A6270),
                    focusedLabelColor = Color(0xFF005B96),
                    unfocusedLabelColor = Color(0xFF4A5260),
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onSubmitReport,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_submit_report_button"),
                    shape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0A0D14),
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = "SUBMIT /REPORT",
                        fontFamily = style.fontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("settings_close_ai_disclaimer_button"),
                    shape = RoundedCornerShape(if (style.isRetroWin95) 0.dp else 10.dp),
                    border = BorderStroke(1.dp, Color(0xFF1F2430)),
                ) {
                    Text(
                        text = "CLOSE",
                        color = Color(0xFF0A0D14),
                        fontFamily = style.fontFamily,
                        fontSize = 11.sp,
                    )
                }
            }

            if (reportConfirmationText != null) {
                Text(
                    text = reportConfirmationText,
                    color = Color(0xFF005B3C),
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("settings_report_confirmation"),
                )
            }
        }
    }
}

@Composable
private fun SettingsTabButton(
    title: String,
    selected: Boolean,
    style: CompactOsUmbrellaStyle,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(style.pillRadius.coerceAtMost(10.dp))
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                when {
                    !enabled -> style.cardBg.copy(alpha = 0.55f)
                    style.isRetroWin95 && selected -> Win95Palette.ActiveTitleNavy
                    selected -> style.accent.copy(alpha = 0.22f)
                    else -> style.cardBg
                },
            )
            .then(
                if (style.isRetroWin95) {
                    Modifier.win95BevelBorder(sunken = selected)
                } else {
                    Modifier.border(
                        width = 1.dp,
                        color = if (selected) style.accent else style.borderColor,
                        shape = shape,
                    )
                },
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            color = when {
                !enabled -> style.dimInk
                style.isRetroWin95 && selected -> Win95Palette.HighlightWhite
                selected -> style.primaryInk
                else -> style.secondaryInk
            },
            fontFamily = style.fontFamily,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

private data class CustomThemePresetSwatch(
    val tag: String,
    val label: String,
    val argb: Int,
)

private val CUSTOM_THEME_PRESET_SWATCHES: List<CustomThemePresetSwatch> = listOf(
    CustomThemePresetSwatch("settings_custom_preset_cyan", "CYAN", 0xFF5CE1E6.toInt()),
    CustomThemePresetSwatch("settings_custom_preset_violet", "VIOLET", 0xFFA882FF.toInt()),
    CustomThemePresetSwatch("settings_custom_preset_amber", "AMBER", 0xFFFFB74D.toInt()),
    CustomThemePresetSwatch("settings_custom_preset_emerald", "MINT", 0xFF3DDC97.toInt()),
)

@Composable
private fun OsDisplaySettingsSection(
    osWorldState: FakeOsWorldState,
    style: CompactOsUmbrellaStyle,
    isDebugBuild: Boolean,
    onSelectSkinMode: (OsSkinMode) -> Unit,
    onSelectPolarity: (OsThemePolarity) -> Unit,
    onUpdateExpressiveTuning: (ExpressiveTuningConfig) -> Unit,
) {
    val cardShape = RoundedCornerShape(style.pillRadius.coerceAtMost(14.dp))
    val currentSeedArgb = (osWorldState.themePolarity as? OsThemePolarity.CustomOverride)?.seedArgb
        ?: 0xFF5CE1E6.toInt()
    val customHexTextFieldState = rememberTextFieldState(initialText = formatArgbAsHex(currentSeedArgb))
    var customHexStatus by rememberSaveable { mutableStateOf<String?>(null) }

    val win95Unlocked = isDebugBuild ||
        osWorldState.skinMode == OsSkinMode.RetroWin95 ||
        osWorldState.cartridgeFlags[FakeOsViewModel.FLAG_UNLOCK_RETRO_WIN95] == "true"

    val tuning = osWorldState.expressiveTuning

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(style.cardBg)
            .then(
                if (style.isRetroWin95) {
                    Modifier.win95BevelBorder(sunken = false)
                } else {
                    Modifier.border(1.dp, style.borderColor, cardShape)
                },
            )
            .padding(14.dp)
            .testTag("os_display_settings_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "OS SKIN MODE",
            color = style.secondaryInk,
            fontFamily = style.fontFamily,
            fontSize = 10.sp,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SettingsTabButton(
                title = "EXPRESSIVE",
                selected = osWorldState.skinMode == OsSkinMode.WhiteLightExpressive,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_skin_expressive"),
                onClick = { onSelectSkinMode(OsSkinMode.WhiteLightExpressive) },
            )
            SettingsTabButton(
                title = if (win95Unlocked) "WIN95" else "WIN95 [LOCKED]",
                selected = osWorldState.skinMode == OsSkinMode.RetroWin95,
                style = style,
                enabled = win95Unlocked,
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_skin_win95"),
                onClick = { onSelectSkinMode(OsSkinMode.RetroWin95) },
            )
        }

        Text(
            text = "POLARITY",
            color = style.secondaryInk,
            fontFamily = style.fontFamily,
            fontSize = 10.sp,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SettingsTabButton(
                title = "AUTO",
                selected = osWorldState.themePolarity is OsThemePolarity.SystemDynamic,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_polarity_system"),
                onClick = { onSelectPolarity(OsThemePolarity.SystemDynamic) },
            )
            SettingsTabButton(
                title = "LIGHT",
                selected = osWorldState.themePolarity is OsThemePolarity.ForceLight,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_polarity_light"),
                onClick = { onSelectPolarity(OsThemePolarity.ForceLight) },
            )
            SettingsTabButton(
                title = "DARK",
                selected = osWorldState.themePolarity is OsThemePolarity.ForceDark,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_polarity_dark"),
                onClick = { onSelectPolarity(OsThemePolarity.ForceDark) },
            )
            SettingsTabButton(
                title = "CUSTOM",
                selected = osWorldState.themePolarity is OsThemePolarity.CustomOverride,
                style = style,
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_polarity_custom"),
                onClick = {
                    val parsed = parseCustomHexArgbOrNull(customHexTextFieldState.text.toString())
                        ?: currentSeedArgb
                    onSelectPolarity(OsThemePolarity.CustomOverride(seedArgb = parsed))
                },
            )
        }

        // CustomOverride TextFieldState hex & preset swatch picker
        Text(
            text = "CUSTOM THEME HEX / PRESETS",
            color = style.secondaryInk,
            fontFamily = style.fontFamily,
            fontSize = 10.sp,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                state = customHexTextFieldState,
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_custom_hex_input"),
                lineLimits = TextFieldLineLimits.SingleLine,
                label = {
                    Text(
                        text = "#RRGGBB",
                        fontFamily = style.fontFamily,
                        fontSize = 10.sp,
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = style.primaryInk,
                    unfocusedTextColor = style.primaryInk,
                    focusedBorderColor = style.accent,
                    unfocusedBorderColor = style.borderColor,
                    focusedLabelColor = style.accent,
                    unfocusedLabelColor = style.secondaryInk,
                ),
            )
            OutlinedButton(
                onClick = {
                    val parsed = parseCustomHexArgbOrNull(customHexTextFieldState.text.toString())
                    if (parsed != null) {
                        val normalized = formatArgbAsHex(parsed)
                        customHexTextFieldState.setTextAndPlaceCursorAtEnd(normalized)
                        customHexStatus = "APPLIED $normalized"
                        onSelectPolarity(OsThemePolarity.CustomOverride(seedArgb = parsed))
                    } else {
                        customHexStatus = "INVALID HEX (USE #RRGGBB)"
                    }
                },
                modifier = Modifier
                    .then(
                        if (style.isRetroWin95) Modifier.win95BevelBorder(sunken = false) else Modifier
                    )
                    .testTag("settings_apply_custom_hex_button"),
                shape = RoundedCornerShape(style.pillRadius.coerceAtMost(8.dp)),
                border = BorderStroke(1.dp, style.borderColor),
            ) {
                Text(
                    text = "APPLY HEX",
                    color = style.primaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        if (customHexStatus != null) {
            Text(
                text = customHexStatus!!,
                color = if (customHexStatus!!.startsWith("APPLIED")) style.accent else PhoneColors.SignalLost,
                fontFamily = style.fontFamily,
                fontSize = 10.sp,
                modifier = Modifier.testTag("settings_custom_hex_status"),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (swatch in CUSTOM_THEME_PRESET_SWATCHES) {
                val isSelected = (osWorldState.themePolarity as? OsThemePolarity.CustomOverride)?.seedArgb ==
                    swatch.argb
                val swatchShape = RoundedCornerShape(style.pillRadius.coerceAtMost(8.dp))
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(swatchShape)
                        .background(if (isSelected) Color(swatch.argb).copy(alpha = 0.25f) else style.surfaceBg)
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) Color(swatch.argb) else style.borderColor,
                            shape = swatchShape,
                        )
                        .clickable {
                            val hex = formatArgbAsHex(swatch.argb)
                            customHexTextFieldState.setTextAndPlaceCursorAtEnd(hex)
                            customHexStatus = "APPLIED $hex"
                            onSelectPolarity(OsThemePolarity.CustomOverride(seedArgb = swatch.argb))
                        }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag(swatch.tag),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(swatch.argb)),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = swatch.label,
                        color = style.primaryInk,
                        fontFamily = style.fontFamily,
                        fontSize = 8.sp,
                    )
                }
            }
        }

        // ExpressiveTuningConfig controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_expressive_tuning_section"),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "EXPRESSIVE TUNING",
                    color = style.secondaryInk,
                    fontFamily = style.fontFamily,
                    fontSize = 10.sp,
                )
                TextButton(
                    onClick = { onUpdateExpressiveTuning(ExpressiveTuningConfig()) },
                    modifier = Modifier.testTag("settings_tuning_reset_button"),
                ) {
                    Text(
                        text = "RESET TUNING",
                        color = style.accent,
                        fontFamily = style.fontFamily,
                        fontSize = 9.sp,
                    )
                }
            }

            ExpressiveTuningControlRow(
                label = "SPATIAL FAST DAMPING",
                valueText = String.format(Locale.US, "%.2f", tuning.spatialFastDamping),
                value = tuning.spatialFastDamping,
                valueRange = 0.4f..0.9f,
                step = 0.05f,
                decTag = "settings_tuning_spatial_fast_dec",
                incTag = "settings_tuning_spatial_fast_inc",
                style = style,
                onValueChange = { next ->
                    onUpdateExpressiveTuning(tuning.copy(spatialFastDamping = next))
                },
            )
            ExpressiveTuningControlRow(
                label = "HAZE BLUR RADIUS",
                valueText = "${tuning.backdropBlurRadiusDp.roundToInt()}dp",
                value = tuning.backdropBlurRadiusDp,
                valueRange = 8f..40f,
                step = 4f,
                decTag = "settings_tuning_blur_dec",
                incTag = "settings_tuning_blur_inc",
                style = style,
                onValueChange = { next ->
                    onUpdateExpressiveTuning(tuning.copy(backdropBlurRadiusDp = next))
                },
            )
            ExpressiveTuningControlRow(
                label = "POINTER FIELD INTENSITY",
                valueText = String.format(Locale.US, "%.2f", tuning.pointerFieldIntensity),
                value = tuning.pointerFieldIntensity,
                valueRange = 0f..2f,
                step = 0.2f,
                decTag = "settings_tuning_pointer_dec",
                incTag = "settings_tuning_pointer_inc",
                style = style,
                onValueChange = { next ->
                    onUpdateExpressiveTuning(tuning.copy(pointerFieldIntensity = next))
                },
            )
            ExpressiveTuningControlRow(
                label = "WHITE-LIGHT IGNITION",
                valueText = String.format(Locale.US, "%.2f", tuning.whiteLightIgnitionGain),
                value = tuning.whiteLightIgnitionGain,
                valueRange = 0f..2f,
                step = 0.2f,
                decTag = "settings_tuning_ignition_dec",
                incTag = "settings_tuning_ignition_inc",
                style = style,
                onValueChange = { next ->
                    onUpdateExpressiveTuning(tuning.copy(whiteLightIgnitionGain = next))
                },
            )
        }
    }
}

@Composable
private fun ExpressiveTuningControlRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
    decTag: String,
    incTag: String,
    style: CompactOsUmbrellaStyle,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "$label: $valueText",
                color = style.primaryInk,
                fontFamily = style.fontFamily,
                fontSize = 9.sp,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(if (style.isRetroWin95) 0.dp else 6.dp))
                        .background(style.surfaceBg)
                        .border(1.dp, style.borderColor, RoundedCornerShape(if (style.isRetroWin95) 0.dp else 6.dp))
                        .clickable {
                            onValueChange((value - step).coerceIn(valueRange.start, valueRange.endInclusive))
                        }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                        .testTag(decTag),
                ) {
                    Text(
                        text = "-",
                        color = style.primaryInk,
                        fontFamily = style.fontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(if (style.isRetroWin95) 0.dp else 6.dp))
                        .background(style.surfaceBg)
                        .border(1.dp, style.borderColor, RoundedCornerShape(if (style.isRetroWin95) 0.dp else 6.dp))
                        .clickable {
                            onValueChange((value + step).coerceIn(valueRange.start, valueRange.endInclusive))
                        }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                        .testTag(incTag),
                ) {
                    Text(
                        text = "+",
                        color = style.primaryInk,
                        fontFamily = style.fontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * `INV-02`: `Micro App 01` preserves a pure `#000000` pitch-black canvas (`0` headers/avatars/chrome).
 */
@Composable
private fun MicroApp01StagePlaceholder(
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    enableBackHandler: Boolean = true,
    onBackToHome: () -> Unit,
) {
    BackHandler(enabled = enableBackHandler, onBack = onBackToHome)
    val sharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        Modifier.expressiveSharedBounds(
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope,
            key = "slot_01_bounds",
            clipShape = RoundedCornerShape(0.dp),
        )
    } else {
        Modifier
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(sharedModifier)
            .background(Color.Black)
            .padding(24.dp)
            .testTag("stage_ready_app_01"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .background(Color.Black)
                .padding(horizontal = 20.dp, vertical = 28.dp)
                .testTag("app01_pure_black_canvas"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "[M3 STAGE READY: APP_01]",
                color = PhoneColors.PrimaryInk,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(22.dp))

            OutlinedButton(
                onClick = onBackToHome,
                modifier = Modifier.testTag("stage_back_button"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, PhoneColors.HairlineBorder),
            ) {
                Text(
                    text = "BACK TO HOME",
                    color = PhoneColors.PrimaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

/**
 * `INV-02`: `Slot 03` (`STACK`) preserves a `0%`-saturation `#0A0A0C`–`#FFFFFF` achromatic canvas
 * prior to full `54`-card procedural binder and `3D` pack opener assembly in `ENG-M5`.
 */
@Composable
private fun StackStagePlaceholder(
    stackCounterText: String,
    unopenedPackCount: Int = 0,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    enableBackHandler: Boolean = true,
    onBackToHome: () -> Unit,
) {
    BackHandler(enabled = enableBackHandler, onBack = onBackToHome)
    val sharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        Modifier.expressiveSharedBounds(
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope,
            key = "slot_03_bounds",
            clipShape = RoundedCornerShape(0.dp),
        )
    } else {
        Modifier
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(sharedModifier)
            .background(Color(0xFF0A0A0C))
            .padding(24.dp)
            .testTag("stage_ready_app_03"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = StackBinderIcons.BinderGrid2x2,
            contentDescription = "STACK",
            tint = Color.White,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "[ENG-M5 STAGE READY: STACK $stackCounterText]",
            color = Color.White,
            fontFamily = AppFontFamilies.Mono,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        if (unopenedPackCount > 0) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "UNOPENED PACKS: $unopenedPackCount",
                color = Color(0xFFD0D0D6),
                fontFamily = AppFontFamilies.Mono,
                fontSize = 11.sp,
                modifier = Modifier.testTag("stack_unopened_pack_count"),
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        OutlinedButton(
            onClick = onBackToHome,
            modifier = Modifier.testTag("stage_back_button"),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, Color(0xFF3A3A40)),
        ) {
            Text(
                text = "BACK TO HOME",
                color = Color.White,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 12.sp,
            )
        }
    }
}

private const val SETTINGS_TAB_OS_DISPLAY: String = "os_display"
