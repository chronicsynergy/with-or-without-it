/**
 * `Micro App 03` (`STACK` — `Slot 03`) `0%`-saturation achromatic greyscale Liquid Expressive
 * `54`-card binder, `3D` Booster Pack flip/rip stage, and `120Hz` touch + gyroscope `3D` card
 * inspection UI (`ENG-M5`, `INV-02`, `INV-03`, `INV-05`, `INV-06`, `0` raster assets).
 *
 * Optical & Architectural Isolation (`INV-02`):
 * - Hard-locked permanently to `StackAchromaticTokens` (`#0A0A0C` -> `#141416` -> `#1C1C1E` ->
 *   `#8E8E93` -> `#FFFFFF`) wrapped in an isolated `MaterialExpressiveTheme` (`120Hz` Spatial
 *   `0.6f`/`0.8f` vs. Effects `1.0f` springs) and dedicated `Haze 2.1.0` dark greyscale refraction
 *   (`LocalOsSkinMode provides OsSkinMode.WhiteLightExpressive`), `100%` immune to `SystemDynamic`,
 *   `CustomOverride`, `ForceLight`, and `RetroWin95`.
 * - Uses `LayerOutsets` + `Modifier.dropShadow` + `Modifier.innerShadow` silver-white specular
 *   meniscus borders (`Modifier.luminousGradientBorder` with `SilverSpecularBorderStops`).
 *
 * Attribution:
 * - Jetpack Compose Material 3 Expressive `1.5.0` (`MaterialExpressiveTheme`, `MotionScheme`) and
 *   Compose UI/Foundation/Animation `1.13.0` (`HorizontalPager`, `DeferredTransitionState`,
 *   `graphicsLayer`, `Modifier.innerShadow`, `VelocityTracker`, `PointerIcon`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - Chris Banes `Haze` (`dev.chrisbanes.haze:haze:2.1.0`, `dev.chrisbanes.haze:haze-glass:2.1.0`):
 *   Copyright (C) Chris Banes, Apache License 2.0 (`https://github.com/chrisbanes/haze`).
 * - AndroidX Activity Compose (`BackHandler`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0.
 * - Bundled offline fonts `sinscript.ttf` (`U+E000`–`U+E07F` PUA), `mono.ttf`, and `sans.ttf`:
 *   see `/THIRD_PARTY_NOTICES.md` Section 2.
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
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.DeferredTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicsynergy.withorwithoutit.os.ExpressiveTuningConfig
import com.chronicsynergy.withorwithoutit.os.FakeOsGridDefaults
import com.chronicsynergy.withorwithoutit.os.NoOpOsHapticsController
import com.chronicsynergy.withorwithoutit.os.OsHapticsController
import com.chronicsynergy.withorwithoutit.os.OsSkinMode
import com.chronicsynergy.withorwithoutit.os.StackBinderIcons
import com.chronicsynergy.withorwithoutit.stack.AndroidGameRotationTiltSensorSource
import com.chronicsynergy.withorwithoutit.stack.StackAchromaticTokens
import com.chronicsynergy.withorwithoutit.stack.StackCardRegistry
import com.chronicsynergy.withorwithoutit.stack.StackCardSpec
import com.chronicsynergy.withorwithoutit.stack.StackProceduralBoosterPackCanvas
import com.chronicsynergy.withorwithoutit.stack.StackProceduralCardBackCanvas
import com.chronicsynergy.withorwithoutit.stack.StackProceduralCardFaceCanvas
import com.chronicsynergy.withorwithoutit.stack.StackProceduralSuitCoverCanvas
import com.chronicsynergy.withorwithoutit.stack.StackSuitCategory
import com.chronicsynergy.withorwithoutit.stack.StackTiltSensorSource
import com.chronicsynergy.withorwithoutit.stack.TiltAnglesDegrees
import com.chronicsynergy.withorwithoutit.stack.buildInspectionSinscriptPillAnnotatedString
import com.chronicsynergy.withorwithoutit.stack.rememberAchromaticFoilGleamModifier
import com.chronicsynergy.withorwithoutit.ui.expressive.ExpressiveMotionTokens
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalExpressiveTuning
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalFakeOsHazeState
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalOsSkinMode
import com.chronicsynergy.withorwithoutit.ui.expressive.VsyncFrameSample
import com.chronicsynergy.withorwithoutit.ui.expressive.expressiveHazeGlass
import com.chronicsynergy.withorwithoutit.ui.expressive.expressiveSharedBounds
import com.chronicsynergy.withorwithoutit.ui.expressive.luminousGradientBorder
import com.chronicsynergy.withorwithoutit.ui.expressive.preferredHighFrameRate
import com.chronicsynergy.withorwithoutit.ui.expressive.rememberUncappedVsyncClock
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.ExpressiveOsShapes
import com.chronicsynergy.withorwithoutit.ui.theme.ExpressiveOsTypography
import com.chronicsynergy.withorwithoutit.ui.theme.MixedTerminalLineHeightStyle
import com.chronicsynergy.withorwithoutit.ui.theme.SinscriptFontFamily
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

internal val StackRootBgArgbSemanticsKey = SemanticsPropertyKey<Int>("StackRootBgArgb")
internal val StackPrimaryColorArgbSemanticsKey = SemanticsPropertyKey<Int>("StackPrimaryColorArgb")
internal val StackMotionSpatialFastDampingSemanticsKey =
    SemanticsPropertyKey<Float>("StackMotionSpatialFastDamping")
internal val StackMotionEffectsDampingSemanticsKey =
    SemanticsPropertyKey<Float>("StackMotionEffectsDamping")
internal val StackPackRotationYSemanticsKey = SemanticsPropertyKey<Float>("StackPackRotationY")
internal val StackPackShowingBackFaceSemanticsKey =
    SemanticsPropertyKey<Boolean>("StackPackShowingBackFace")
internal val StackCameraDistanceFactorSemanticsKey =
    SemanticsPropertyKey<Float>("StackCameraDistanceFactor")
internal val StackPackTearProgressSemanticsKey =
    SemanticsPropertyKey<Float>("StackPackTearProgress")
internal val StackPocketBgArgbSemanticsKey = SemanticsPropertyKey<Int>("StackPocketBgArgb")
internal val StackInspectRotationXSemanticsKey =
    SemanticsPropertyKey<Float>("StackInspectRotationX")
internal val StackInspectRotationYSemanticsKey =
    SemanticsPropertyKey<Float>("StackInspectRotationY")
internal val StackInspectShowingBackFaceSemanticsKey =
    SemanticsPropertyKey<Boolean>("StackInspectShowingBackFace")

private const val STACK_CAMERA_DISTANCE_FACTOR: Float = 14f
private const val STACK_CARD_ASPECT_RATIO: Float = 1f / 1.4f
private const val PACK_TEAR_COMMIT_PROGRESS: Float = 0.72f
private const val PACK_TEAR_VELOCITY_COMMIT_PROGRESS: Float = 0.35f
private const val PACK_TEAR_VELOCITY_THRESHOLD_PX_S: Float = 650f
private const val PACK_TEAR_AUTO_COMPLETE_PROGRESS: Float = 0.96f
private const val CARD_FLIP_ANGLE_THRESHOLD_DEG: Float = 90f
private const val CARD_FLIP_VELOCITY_THRESHOLD_PX_S: Float = 900f

internal enum class StackBinderViewMode {
    SUIT_TABS,
    PAGES_3X3,
}

private enum class StackPackOverlayPhase {
    SEALED_PACK,
    REVEALED_CARD,
}

internal fun isBackFaceAngle(rotationYDegrees: Float): Boolean {
    val norm = ((rotationYDegrees % 360f) + 360f) % 360f
    return norm > 90f && norm < 270f
}

@Composable
fun StackBinderApp(
    unlockedCards: Set<String>,
    unopenedPackQueue: List<String>,
    openedPendingCards: Set<String> = emptySet(),
    stackCounterText: String = FakeOsGridDefaults.formatStackCounter(unlockedCards.size),
    haptics: OsHapticsController = NoOpOsHapticsController,
    tiltSensorSource: StackTiltSensorSource? = null,
    onOpenNextPack: suspend () -> String?,
    onSlotCardIntoBinder: suspend (String) -> Boolean,
    onPlayPackSound: () -> Unit = {},
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    enableBackHandler: Boolean = true,
    onBackToHome: () -> Unit,
) {
    val context = LocalContext.current
    val effectiveTiltSource = remember(context, tiltSensorSource) {
        tiltSensorSource ?: AndroidGameRotationTiltSensorSource(context)
    }
    val stackHazeState = rememberHazeState()
    val vsyncState = rememberUncappedVsyncClock(active = true)
    val isolatedTuning = remember { ExpressiveTuningConfig() }
    val isolatedMotionScheme = remember(isolatedTuning) {
        ExpressiveMotionTokens.tunedExpressiveMotionScheme(isolatedTuning)
    }

    var viewModeName by rememberSaveable { mutableStateOf(StackBinderViewMode.SUIT_TABS.name) }
    val viewMode = remember(viewModeName) {
        runCatching { StackBinderViewMode.valueOf(viewModeName) }
            .getOrDefault(StackBinderViewMode.SUIT_TABS)
    }
    var selectedSuitName by rememberSaveable { mutableStateOf(StackSuitCategory.SPADES.name) }
    val selectedSuit = remember(selectedSuitName) {
        runCatching { StackSuitCategory.valueOf(selectedSuitName) }
            .getOrDefault(StackSuitCategory.SPADES)
    }

    var isPackStageDismissed by rememberSaveable { mutableStateOf(false) }
    var activeRevealedCardId by rememberSaveable { mutableStateOf(openedPendingCards.firstOrNull()) }
    var inspectedCardId by rememberSaveable { mutableStateOf<String?>(null) }
    var lastKnownQueueSize by remember { mutableIntStateOf(unopenedPackQueue.size) }

    LaunchedEffect(openedPendingCards) {
        if (activeRevealedCardId == null && openedPendingCards.isNotEmpty()) {
            activeRevealedCardId = openedPendingCards.first()
            isPackStageDismissed = false
        }
    }

    LaunchedEffect(unopenedPackQueue.size) {
        if (unopenedPackQueue.size > lastKnownQueueSize) {
            isPackStageDismissed = false
        }
        lastKnownQueueSize = unopenedPackQueue.size
    }

    val showPackOverlay = activeRevealedCardId != null ||
        (unopenedPackQueue.isNotEmpty() && !isPackStageDismissed)
    val inspectedCard = inspectedCardId?.let(StackCardRegistry::cardById)

    BackHandler(enabled = enableBackHandler) {
        when {
            inspectedCard != null -> inspectedCardId = null
            showPackOverlay && activeRevealedCardId == null -> isPackStageDismissed = true
            else -> onBackToHome()
        }
    }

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

    MaterialExpressiveTheme(
        colorScheme = StackAchromaticTokens.StackAchromaticColorScheme,
        motionScheme = isolatedMotionScheme,
        shapes = ExpressiveOsShapes,
        typography = ExpressiveOsTypography,
    ) {
        CompositionLocalProvider(
            LocalOsSkinMode provides OsSkinMode.WhiteLightExpressive,
            LocalFakeOsHazeState provides stackHazeState,
            LocalExpressiveTuning provides isolatedTuning,
        ) {
            val activePrimaryArgb = MaterialTheme.colorScheme.primary.toArgb()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(sharedModifier)
                    .preferredHighFrameRate(active = true)
                    .background(StackAchromaticTokens.ObsidianVoid)
                    .clipToBounds()
                    .onPreviewKeyEvent { keyEvent ->
                        if (keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.Escape) {
                            when {
                                inspectedCard != null -> {
                                    inspectedCardId = null
                                    true
                                }
                                showPackOverlay && activeRevealedCardId == null -> {
                                    isPackStageDismissed = true
                                    true
                                }
                                else -> false
                            }
                        } else {
                            false
                        }
                    }
                    .semantics {
                        set(StackRootBgArgbSemanticsKey, StackAchromaticTokens.ObsidianVoid.toArgb())
                        set(StackPrimaryColorArgbSemanticsKey, activePrimaryArgb)
                        set(StackMotionSpatialFastDampingSemanticsKey, ExpressiveMotionTokens.SPATIAL_FAST_DAMPING)
                        set(StackMotionEffectsDampingSemanticsKey, ExpressiveMotionTokens.EFFECTS_CRITICAL_DAMPING)
                    }
                    .testTag("stage_ready_app_03"),
            ) {
                // Underlying 0%-saturation greyscale ambient canvas sampled live by Haze 2.1.0
                StackAchromaticAmbientBackdrop(
                    vsyncState = vsyncState,
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(state = stackHazeState, zIndex = 0f),
                )

                // Primary 54-slot Dual-View Binder (always mounted beneath modals so Haze refracts real pixels)
                StackBinderWorkspace(
                    unlockedCards = unlockedCards,
                    unopenedPackCount = unopenedPackQueue.size,
                    stackCounterText = stackCounterText,
                    viewMode = viewMode,
                    selectedSuit = selectedSuit,
                    hazeState = stackHazeState,
                    vsyncState = vsyncState,
                    onSelectViewMode = { nextMode ->
                        haptics.performTick()
                        viewModeName = nextMode.name
                    },
                    onSelectSuit = { suit ->
                        haptics.performTick()
                        selectedSuitName = suit.name
                    },
                    onOpenPackStage = {
                        haptics.performClick()
                        isPackStageDismissed = false
                    },
                    onInspectUnlockedCard = { card ->
                        haptics.performClick()
                        inspectedCardId = card.id
                    },
                    onExitStack = onBackToHome,
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(state = stackHazeState, zIndex = 1f),
                )

                // Floating 3D Booster Pack & Revealed Card Overlay (auto-entered when unopenedPackQueue non-empty)
                if (showPackOverlay) {
                    StackBoosterPackStageOverlay(
                        unopenedPackCount = unopenedPackQueue.size,
                        activeRevealedCardId = activeRevealedCardId,
                        hazeState = stackHazeState,
                        vsyncState = vsyncState,
                        haptics = haptics,
                        tiltSensorSource = effectiveTiltSource,
                        onDismissToBinder = {
                            haptics.performClick()
                            isPackStageDismissed = true
                        },
                        onPackRipped = {
                            onPlayPackSound()
                            val opened = onOpenNextPack()
                            if (opened != null) {
                                activeRevealedCardId = opened
                            } else {
                                isPackStageDismissed = true
                            }
                        },
                        onSlotCard = { cardId ->
                            val slotted = onSlotCardIntoBinder(cardId)
                            haptics.performClick()
                            activeRevealedCardId = null
                            if (slotted || cardId in unlockedCards) {
                                isPackStageDismissed = true
                            }
                        },
                    )
                }

                // Full-screen 120Hz Touch + Gyroscope 3D Card Inspection Overlay
                if (inspectedCard != null) {
                    StackCardInspectionOverlay(
                        card = inspectedCard,
                        hazeState = stackHazeState,
                        vsyncState = vsyncState,
                        haptics = haptics,
                        tiltSensorSource = effectiveTiltSource,
                        onClose = {
                            haptics.performClick()
                            inspectedCardId = null
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun StackAchromaticAmbientBackdrop(
    vsyncState: State<VsyncFrameSample>,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier.drawWithCache {
            if (size.minDimension <= 0f) {
                return@drawWithCache onDrawBehind {}
            }
            val gridStepPx = 28.dp.toPx().coerceAtLeast(16f)
            onDrawBehind {
                drawRect(color = StackAchromaticTokens.ObsidianVoid, size = size)
                val t = vsyncState.value.elapsedSeconds
                val orb1X = size.width * (0.28f + 0.08f * kotlin.math.sin(t * 0.35f))
                val orb1Y = size.height * (0.24f + 0.06f * kotlin.math.cos(t * 0.28f))
                val orb2X = size.width * (0.74f + 0.08f * kotlin.math.cos(t * 0.31f))
                val orb2Y = size.height * (0.76f + 0.06f * kotlin.math.sin(t * 0.26f))
                drawCircle(
                    color = StackAchromaticTokens.ElevatedGraphite.copy(alpha = 0.42f),
                    radius = size.minDimension * 0.56f,
                    center = Offset(orb1X, orb1Y),
                )
                drawCircle(
                    color = StackAchromaticTokens.CardCharcoal.copy(alpha = 0.52f),
                    radius = size.minDimension * 0.48f,
                    center = Offset(orb2X, orb2Y),
                )
                val maxCols = (size.width / gridStepPx).toInt().coerceAtMost(24)
                val maxRows = (size.height / gridStepPx).toInt().coerceAtMost(38)
                for (r in 0..maxRows) {
                    val y = r * gridStepPx + gridStepPx * 0.5f
                    for (c in 0..maxCols) {
                        val x = c * gridStepPx + gridStepPx * 0.5f
                        drawCircle(
                            color = StackAchromaticTokens.RimHairline.copy(alpha = 0.24f),
                            radius = 1.1f,
                            center = Offset(x, y),
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun StackBinderWorkspace(
    unlockedCards: Set<String>,
    unopenedPackCount: Int,
    stackCounterText: String,
    viewMode: StackBinderViewMode,
    selectedSuit: StackSuitCategory,
    hazeState: HazeState,
    vsyncState: State<VsyncFrameSample>,
    onSelectViewMode: (StackBinderViewMode) -> Unit,
    onSelectSuit: (StackSuitCategory) -> Unit,
    onOpenPackStage: () -> Unit,
    onInspectUnlockedCard: (StackCardSpec) -> Unit,
    onExitStack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val headerShape = RoundedCornerShape(20.dp)
    val toggleShape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("stack_binder_workspace"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Top Liquid Expressive Greyscale Glass Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .expressiveHazeGlass(
                    hazeState = hazeState,
                    shape = headerShape,
                    skinMode = OsSkinMode.WhiteLightExpressive,
                    blurRadius = 22.dp,
                    tintColor = StackAchromaticTokens.CardCharcoal,
                    surfaceAlpha = 0.78f,
                )
                .luminousGradientBorder(
                    shape = headerShape,
                    angleDegreesProvider = { (vsyncState.value.elapsedSeconds * 32f) % 360f },
                    borderWidth = 1.dp,
                    glowWidth = 4.dp,
                    colors = StackAchromaticTokens.SilverSpecularBorderStops,
                )
                .clip(headerShape)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("stack_binder_header"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = StackBinderIcons.BinderGrid2x2,
                contentDescription = "STACK",
                tint = StackAchromaticTokens.PureWhite,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "STACK",
                color = StackAchromaticTokens.PureWhite,
                fontFamily = AppFontFamilies.Sans,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 1.2.sp,
                maxLines = 1,
                softWrap = false,
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(StackAchromaticTokens.RecessedPocket)
                    .border(1.dp, StackAchromaticTokens.RimHairline, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
                    .testTag("stack_binder_counter"),
            ) {
                Text(
                    text = stackCounterText,
                    color = StackAchromaticTokens.FoilHighlight,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            if (unopenedPackCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(StackAchromaticTokens.ElevatedGraphite)
                        .border(1.dp, StackAchromaticTokens.NeutralSilver, CircleShape)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(onClick = onOpenPackStage)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                        .testTag("stack_reopen_pack_stage_button"),
                ) {
                    Text(
                        text = "PACKS: $unopenedPackCount",
                        color = StackAchromaticTokens.PureWhite,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
            StackCloseGlyphButton(
                testTag = "stage_back_button",
                onClick = onExitStack,
            )
        }

        // Greyscale Liquid Glass Mode Toggle (`5` Suit Tabs vs. Continuous `01–54` `3x3` Pages)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .expressiveHazeGlass(
                    hazeState = hazeState,
                    shape = toggleShape,
                    skinMode = OsSkinMode.WhiteLightExpressive,
                    blurRadius = 18.dp,
                    tintColor = StackAchromaticTokens.CardCharcoal,
                    surfaceAlpha = 0.72f,
                )
                .border(1.dp, StackAchromaticTokens.RimHairline, toggleShape)
                .clip(toggleShape)
                .padding(4.dp)
                .testTag("stack_view_mode_toggle"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            StackModeSegmentButton(
                label = "SUIT TABS",
                selected = viewMode == StackBinderViewMode.SUIT_TABS,
                testTag = "stack_mode_suit_tabs",
                onClick = { onSelectViewMode(StackBinderViewMode.SUIT_TABS) },
                modifier = Modifier.weight(1f),
            )
            StackModeSegmentButton(
                label = "01–54 3x3 PAGES",
                selected = viewMode == StackBinderViewMode.PAGES_3X3,
                testTag = "stack_mode_pages_3x3",
                onClick = { onSelectViewMode(StackBinderViewMode.PAGES_3X3) },
                modifier = Modifier.weight(1f),
            )
        }

        // Dual-View Binder Content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            when (viewMode) {
                StackBinderViewMode.SUIT_TABS -> {
                    StackSuitTabsBinderView(
                        selectedSuit = selectedSuit,
                        unlockedCards = unlockedCards,
                        hazeState = hazeState,
                        vsyncState = vsyncState,
                        onSelectSuit = onSelectSuit,
                        onInspectUnlockedCard = onInspectUnlockedCard,
                    )
                }

                StackBinderViewMode.PAGES_3X3 -> {
                    StackContinuousThreeByThreeBinderView(
                        unlockedCards = unlockedCards,
                        hazeState = hazeState,
                        vsyncState = vsyncState,
                        onInspectUnlockedCard = onInspectUnlockedCard,
                    )
                }
            }
        }
    }
}

@Composable
private fun StackModeSegmentButton(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val segShape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .clip(segShape)
            .background(if (selected) StackAchromaticTokens.PureWhite else Color.Transparent)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) StackAchromaticTokens.ObsidianVoid else StackAchromaticTokens.NeutralSilver,
            fontFamily = AppFontFamilies.Mono,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StackSuitTabsBinderView(
    selectedSuit: StackSuitCategory,
    unlockedCards: Set<String>,
    hazeState: HazeState,
    vsyncState: State<VsyncFrameSample>,
    onSelectSuit: (StackSuitCategory) -> Unit,
    onInspectUnlockedCard: (StackCardSpec) -> Unit,
) {
    val suitCards = remember(selectedSuit) { StackCardRegistry.cardsForSuit(selectedSuit) }
    val suitUnlockedCount = remember(suitCards, unlockedCards) {
        suitCards.count { it.id in unlockedCards }
    }
    val suitCoverShape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("stack_suit_tabs_view"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // 5 Suit Tabs (`Spades [13]`, `Clubs [13]`, `Diamonds [13]`, `Hearts [13]`, `Extras [2]`)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("stack_suit_tabs_row"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (suit in StackSuitCategory.entries) {
                val active = suit == selectedSuit
                val tabShape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .clip(tabShape)
                        .background(
                            if (active) {
                                StackAchromaticTokens.ElevatedGraphite
                            } else {
                                StackAchromaticTokens.RecessedPocket
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = if (active) StackAchromaticTokens.PureWhite else StackAchromaticTokens.RimHairline,
                            shape = tabShape,
                        )
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable { onSelectSuit(suit) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("stack_suit_tab_${suit.name.lowercase(Locale.US)}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StackProceduralSuitCoverCanvas(
                        suit = suit,
                        inkColor = if (active) StackAchromaticTokens.PureWhite else StackAchromaticTokens.NeutralSilver,
                        backgroundColor = Color.Transparent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = suit.tabLabel,
                        color = if (active) StackAchromaticTokens.PureWhite else StackAchromaticTokens.NeutralSilver,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // Suit Cover Emblem Banner + Scrollable Suit Slot Grid
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .expressiveHazeGlass(
                        hazeState = hazeState,
                        shape = suitCoverShape,
                        skinMode = OsSkinMode.WhiteLightExpressive,
                        blurRadius = 18.dp,
                        tintColor = StackAchromaticTokens.CardCharcoal,
                        surfaceAlpha = 0.72f,
                    )
                    .border(1.dp, StackAchromaticTokens.RimHairline, suitCoverShape)
                    .clip(suitCoverShape)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("stack_suit_cover_${selectedSuit.name.lowercase(Locale.US)}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StackProceduralSuitCoverCanvas(
                    suit = selectedSuit,
                    modifier = Modifier
                        .size(38.dp)
                        .border(1.dp, StackAchromaticTokens.RimHairline, RoundedCornerShape(8.dp)),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedSuit.suitWordUppercase,
                        color = StackAchromaticTokens.PureWhite,
                        fontFamily = AppFontFamilies.Sans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(
                        text = String.format(Locale.US, "%02d / %02d SLOTTED", suitUnlockedCount, suitCards.size),
                        color = StackAchromaticTokens.NeutralSilver,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 10.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            val rows = remember(suitCards) { suitCards.chunked(3) }
            for (rowCards in rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (card in rowCards) {
                        StackBinderPocketSlot(
                            card = card,
                            isUnlocked = card.id in unlockedCards,
                            vsyncState = vsyncState,
                            onInspect = { onInspectUnlockedCard(card) },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(STACK_CARD_ASPECT_RATIO),
                        )
                    }
                    repeat(3 - rowCards.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun StackContinuousThreeByThreeBinderView(
    unlockedCards: Set<String>,
    hazeState: HazeState,
    vsyncState: State<VsyncFrameSample>,
    onInspectUnlockedCard: (StackCardSpec) -> Unit,
) {
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { StackCardRegistry.THREE_BY_THREE_PAGE_COUNT },
    )
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val pageStartSlot = currentPage * StackCardRegistry.THREE_BY_THREE_PAGE_SIZE + 1
    val pageEndSlot = pageStartSlot + StackCardRegistry.THREE_BY_THREE_PAGE_SIZE - 1
    val barShape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("stack_pages_3x3_view"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .expressiveHazeGlass(
                    hazeState = hazeState,
                    shape = barShape,
                    skinMode = OsSkinMode.WhiteLightExpressive,
                    blurRadius = 16.dp,
                    tintColor = StackAchromaticTokens.CardCharcoal,
                    surfaceAlpha = 0.72f,
                )
                .border(1.dp, StackAchromaticTokens.RimHairline, barShape)
                .clip(barShape)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(StackAchromaticTokens.RecessedPocket)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .clickable(enabled = currentPage > 0) {
                        scope.launch { pagerState.animateScrollToPage((currentPage - 1).coerceAtLeast(0)) }
                    }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("stack_page_prev"),
            ) {
                Text(
                    text = "<",
                    color = if (currentPage > 0) StackAchromaticTokens.PureWhite else StackAchromaticTokens.MutedPewter,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = String.format(
                    Locale.US,
                    "PAGE %d/%d  •  %02d–%02d",
                    currentPage + 1,
                    StackCardRegistry.THREE_BY_THREE_PAGE_COUNT,
                    pageStartSlot,
                    pageEndSlot,
                ),
                color = StackAchromaticTokens.FoilHighlight,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 11.sp,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.testTag("stack_page_indicator"),
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(StackAchromaticTokens.RecessedPocket)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .clickable(enabled = currentPage < StackCardRegistry.THREE_BY_THREE_PAGE_COUNT - 1) {
                        scope.launch {
                            pagerState.animateScrollToPage(
                                (currentPage + 1).coerceAtMost(StackCardRegistry.THREE_BY_THREE_PAGE_COUNT - 1)
                            )
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("stack_page_next"),
            ) {
                Text(
                    text = ">",
                    color = if (currentPage < StackCardRegistry.THREE_BY_THREE_PAGE_COUNT - 1) {
                        StackAchromaticTokens.PureWhite
                    } else {
                        StackAchromaticTokens.MutedPewter
                    },
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("stack_binder_3x3_pager"),
        ) { pageIndex ->
            val pageCards = remember(pageIndex) {
                StackCardRegistry.cardsForThreeByThreePage(pageIndex)
            }
            val gridRows = remember(pageCards) { pageCards.chunked(3) }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("stack_binder_3x3_page_$pageIndex"),
            ) {
                val fitsVertically = maxHeight >= 180.dp
                if (fitsVertically) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        for (rowCards in gridRows) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                for (card in rowCards) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        StackBinderPocketSlot(
                                            card = card,
                                            isUnlocked = card.id in unlockedCards,
                                            vsyncState = vsyncState,
                                            onInspect = { onInspectUnlockedCard(card) },
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .aspectRatio(
                                                    ratio = STACK_CARD_ASPECT_RATIO,
                                                    matchHeightConstraintsFirst = true,
                                                ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        for (rowCards in gridRows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                for (card in rowCards) {
                                    StackBinderPocketSlot(
                                        card = card,
                                        isUnlocked = card.id in unlockedCards,
                                        vsyncState = vsyncState,
                                        onInspect = { onInspectUnlockedCard(card) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(STACK_CARD_ASPECT_RATIO),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Single binder pocket cell (`01`–`54`):
 * - Locked: Recessed `#141416` `innerShadow` pocket stamped ONLY with `sinscript.ttf` PUA `01`–`54`
 *   (`0` face spoilers, `0` printable ASCII `U+0021`–`U+007E`).
 * - Unlocked: Procedural `Canvas` card face with silver-white specular meniscus border.
 */
@Composable
private fun StackBinderPocketSlot(
    card: StackCardSpec,
    isUnlocked: Boolean,
    vsyncState: State<VsyncFrameSample>,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pocketShape = RoundedCornerShape(12.dp)
    if (!isUnlocked) {
        Box(
            modifier = modifier
                .clip(pocketShape)
                .background(StackAchromaticTokens.RecessedPocket)
                .innerShadow(shape = pocketShape) {
                    radius = 7.dp.toPx()
                    spread = 0.5.dp.toPx()
                    color = Color.Black
                    alpha = 0.78f
                    offset = Offset(0f, 2.dp.toPx())
                }
                .border(1.dp, StackAchromaticTokens.ElevatedGraphite, pocketShape)
                .semantics(mergeDescendants = true) {
                    set(StackPocketBgArgbSemanticsKey, StackAchromaticTokens.RecessedPocket.toArgb())
                }
                .testTag("stack_locked_pocket_${card.id}"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = card.pocketIndexSinscriptPua,
                color = StackAchromaticTokens.MutedPewter,
                fontFamily = SinscriptFontFamily,
                fontSize = 15.sp,
                style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
                maxLines = 1,
                softWrap = false,
            )
        }
    } else {
        Box(
            modifier = modifier
                .luminousGradientBorder(
                    shape = pocketShape,
                    angleDegreesProvider = {
                        (vsyncState.value.elapsedSeconds * 34f + card.binderNumber * 19f) % 360f
                    },
                    borderWidth = 1.dp,
                    glowWidth = 3.dp,
                    colors = StackAchromaticTokens.SilverSpecularBorderStops,
                )
                .clip(pocketShape)
                .pointerHoverIcon(PointerIcon.Hand)
                .clickable(onClick = onInspect)
                .testTag("stack_unlocked_card_${card.id}"),
        ) {
            StackProceduralCardFaceCanvas(
                card = card,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * Floating `3D` Booster Pack & Revealed Card stage over dark greyscale `Haze 2.1.0` glass.
 */
@Composable
private fun StackBoosterPackStageOverlay(
    unopenedPackCount: Int,
    activeRevealedCardId: String?,
    hazeState: HazeState,
    vsyncState: State<VsyncFrameSample>,
    haptics: OsHapticsController,
    tiltSensorSource: StackTiltSensorSource,
    onDismissToBinder: () -> Unit,
    onPackRipped: suspend () -> Unit,
    onSlotCard: suspend (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val overlayPhase = if (activeRevealedCardId != null) {
        StackPackOverlayPhase.REVEALED_CARD
    } else {
        StackPackOverlayPhase.SEALED_PACK
    }
    val deferredPhase = remember { DeferredTransitionState(overlayPhase) }
    LaunchedEffect(overlayPhase) {
        deferredPhase.defer(overlayPhase)
    }

    val packRotationY = remember { mutableFloatStateOf(0f) }
    val tearProgress = remember { Animatable(0f) }
    var isRipInFlight by remember { mutableStateOf(false) }

    val latestOnPackRipped = rememberUpdatedState(onPackRipped)
    val latestHaptics = rememberUpdatedState(haptics)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .expressiveHazeGlass(
                hazeState = hazeState,
                shape = RoundedCornerShape(0.dp),
                skinMode = OsSkinMode.WhiteLightExpressive,
                blurRadius = 24.dp,
                tintColor = StackAchromaticTokens.ObsidianVoid,
                surfaceAlpha = 0.80f,
            )
            .background(StackAchromaticTokens.ObsidianVoid.copy(alpha = 0.42f))
            .pointerInput(Unit) {
                detectTapGestures {}
            }
            .padding(14.dp)
            .testTag("stack_pack_stage_overlay"),
    ) {
        // Top-end 32dp (`28dp`–`36dp`) `×` button to view Binder without ripping
        if (activeRevealedCardId == null) {
            StackCloseGlyphButton(
                testTag = "stack_pack_close_to_binder",
                onClick = onDismissToBinder,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }

        AnimatedContent(
            targetState = overlayPhase,
            transitionSpec = {
                (fadeIn(ExpressiveMotionTokens.effectsFastSpring()) +
                    slideInVertically(ExpressiveMotionTokens.spatialFastSpring()) { it / 4 } +
                    scaleIn(ExpressiveMotionTokens.spatialFastSpring(), initialScale = 0.88f))
                    .togetherWith(fadeOut(ExpressiveMotionTokens.effectsFastSpring()))
            },
            modifier = Modifier.fillMaxSize(),
            label = "stack_pack_phase_transition",
        ) { phase ->
            when (phase) {
                StackPackOverlayPhase.SEALED_PACK -> {
                    SealedBoosterPackStageContent(
                        unopenedPackCount = unopenedPackCount,
                        packRotationY = packRotationY,
                        tearProgress = tearProgress,
                        isRipInFlight = isRipInFlight,
                        vsyncState = vsyncState,
                        hapticsProvider = { latestHaptics.value },
                        onCommitRip = { initialNormVelocity ->
                            if (!isRipInFlight) {
                                isRipInFlight = true
                                scope.launch {
                                    tearProgress.animateTo(
                                        targetValue = 1f,
                                        initialVelocity = initialNormVelocity.coerceIn(0f, 8f),
                                        animationSpec = ExpressiveMotionTokens.spatialFastSpring(),
                                    )
                                    latestHaptics.value.performPackRipComplete()
                                    latestOnPackRipped.value.invoke()
                                    tearProgress.snapTo(0f)
                                    packRotationY.floatValue = 0f
                                    isRipInFlight = false
                                }
                            }
                        },
                        onAbortRip = {
                            if (!isRipInFlight) {
                                scope.launch {
                                    tearProgress.animateTo(
                                        targetValue = 0f,
                                        animationSpec = ExpressiveMotionTokens.spatialDefaultSpring(),
                                    )
                                }
                            }
                        },
                    )
                }

                StackPackOverlayPhase.REVEALED_CARD -> {
                    val revealedSpec = activeRevealedCardId?.let(StackCardRegistry::cardById)
                        ?: StackCardRegistry.ALL_CARDS.first()
                    RevealedCardSlotStageContent(
                        card = revealedSpec,
                        hazeState = hazeState,
                        vsyncState = vsyncState,
                        tiltSensorSource = tiltSensorSource,
                        onSlotIntoBinder = {
                            scope.launch { onSlotCard(revealedSpec.id) }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SealedBoosterPackStageContent(
    unopenedPackCount: Int,
    packRotationY: MutableState<Float>,
    tearProgress: Animatable<Float, *>,
    isRipInFlight: Boolean,
    vsyncState: State<VsyncFrameSample>,
    hapticsProvider: () -> OsHapticsController,
    onCommitRip: (initialNormVelocity: Float) -> Unit,
    onAbortRip: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val packShape = RoundedCornerShape(14.dp)
    val gleamModifier = rememberAchromaticFoilGleamModifier(
        tiltXProvider = { 0f },
        tiltYProvider = { packRotationY.value },
        elapsedSecondsProvider = { vsyncState.value.elapsedSeconds },
        intensity = 0.95f,
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val availH = (maxHeight - 86.dp).coerceIn(140.dp, 390.dp)
        val availW = (maxWidth - 36.dp).coerceIn(100.dp, 276.dp)
        val packW = minOf(availW, availH * STACK_CARD_ASPECT_RATIO)
        val packH = packW / STACK_CARD_ASPECT_RATIO
        val packWPx = with(density) { packW.toPx().coerceAtLeast(1f) }
        val crimpHitHeight = (packH * 0.24f).coerceIn(44.dp, 68.dp)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (unopenedPackCount == 1) "1 UNOPENED PACK" else "$unopenedPackCount UNOPENED PACKS",
                color = StackAchromaticTokens.FoilHighlight,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
                maxLines = 1,
                softWrap = false,
            )

            Box(
                modifier = Modifier
                    .size(width = packW, height = packH)
                    .semantics {
                        set(StackPackRotationYSemanticsKey, packRotationY.value)
                        set(StackPackShowingBackFaceSemanticsKey, isBackFaceAngle(packRotationY.value))
                        set(StackCameraDistanceFactorSemanticsKey, STACK_CAMERA_DISTANCE_FACTOR)
                        set(StackPackTearProgressSemanticsKey, tearProgress.value)
                    }
                    .testTag("stack_booster_pack_3d"),
            ) {
                // 3D rotated visual Booster Pack layer (`graphicsLayer` cameraDistance >= 12f * density)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            cameraDistance = STACK_CAMERA_DISTANCE_FACTOR * this.density
                            rotationY = packRotationY.value
                        }
                        .luminousGradientBorder(
                            shape = packShape,
                            angleDegreesProvider = {
                                (vsyncState.value.elapsedSeconds * 44f + packRotationY.value) % 360f
                            },
                            borderWidth = 1.5.dp,
                            glowWidth = 6.dp,
                            colors = StackAchromaticTokens.SilverSpecularBorderStops,
                        )
                        .clip(packShape)
                        .then(gleamModifier),
                ) {
                    StackProceduralBoosterPackCanvas(
                        showingBackFaceProvider = { isBackFaceAngle(packRotationY.value) },
                        tearProgressProvider = { tearProgress.value },
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Screen-space non-rotated touch targets so 360° horizontal drag never inverts past 90°
                // Top-Crimp Horizontal Tear Slicing Strip (`0.0f..1.0f`)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(crimpHitHeight)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .pointerInput(isRipInFlight, packWPx) {
                            if (isRipInFlight) return@pointerInput
                            val tracker = VelocityTracker()
                            var lastNotch = 0
                            var dragStartProgress = 0f
                            var accumDx = 0f
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    tracker.resetTracking()
                                    dragStartProgress = tearProgress.value
                                    accumDx = 0f
                                    lastNotch = (dragStartProgress * 8f).toInt()
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    tracker.addPosition(change.uptimeMillis, change.position)
                                    accumDx += dragAmount
                                    val nextProgress = (dragStartProgress + accumDx / packWPx).coerceIn(0f, 1f)
                                    val notch = (nextProgress * 8f).toInt()
                                    if (notch > lastNotch && notch in 1..7) {
                                        lastNotch = notch
                                        hapticsProvider().performTick()
                                    }
                                    scope.launch {
                                        tearProgress.snapTo(nextProgress)
                                    }
                                    if (nextProgress >= PACK_TEAR_AUTO_COMPLETE_PROGRESS) {
                                        val vx = tracker.calculateVelocity().x
                                        onCommitRip(vx / packWPx)
                                    }
                                },
                                onDragEnd = {
                                    val vx = tracker.calculateVelocity().x
                                    val cur = tearProgress.value
                                    if (cur >= PACK_TEAR_COMMIT_PROGRESS ||
                                        (cur >= PACK_TEAR_VELOCITY_COMMIT_PROGRESS && vx >= PACK_TEAR_VELOCITY_THRESHOLD_PX_S)
                                    ) {
                                        onCommitRip(vx / packWPx)
                                    } else {
                                        onAbortRip()
                                    }
                                },
                                onDragCancel = {
                                    onAbortRip()
                                },
                            )
                        }
                        .testTag("stack_pack_crimp_strip"),
                )

                // Main Booster Pack Body (`360°` horizontal drag flip in stable screen coordinates)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height((packH - crimpHitHeight).coerceAtLeast(48.dp))
                        .pointerHoverIcon(PointerIcon.Hand)
                        .pointerInput(packWPx) {
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    packRotationY.value += (dragAmount / packWPx) * 260f
                                },
                            )
                        }
                        .testTag("stack_booster_pack_body"),
                )
            }

            Text(
                text = "SLICE TOP CRIMP TO RIP  •  DRAG BODY TO FLIP",
                color = StackAchromaticTokens.NeutralSilver,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun RevealedCardSlotStageContent(
    card: StackCardSpec,
    hazeState: HazeState,
    vsyncState: State<VsyncFrameSample>,
    tiltSensorSource: StackTiltSensorSource,
    onSlotIntoBinder: () -> Unit,
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val cardShape = RoundedCornerShape(16.dp)
    val gyroTiltState = remember { mutableStateOf(TiltAnglesDegrees.Zero) }
    val touchTiltX = remember { Animatable(0f) }
    val touchTiltY = remember { Animatable(0f) }
    var isSlotting by remember { mutableStateOf(false) }

    LaunchedEffect(tiltSensorSource) {
        tiltSensorSource.observeTiltDeltas().collect { sample ->
            gyroTiltState.value = sample
        }
    }

    val gleamModifier = rememberAchromaticFoilGleamModifier(
        tiltXProvider = { touchTiltX.value + gyroTiltState.value.pitchX },
        tiltYProvider = { touchTiltY.value + gyroTiltState.value.rollY },
        elapsedSecondsProvider = { vsyncState.value.elapsedSeconds },
        intensity = 1.0f,
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("stack_revealed_card_stage"),
        contentAlignment = Alignment.Center,
    ) {
        val availH = (maxHeight - 92.dp).coerceIn(136.dp, 380.dp)
        val availW = (maxWidth - 36.dp).coerceIn(98.dp, 270.dp)
        val cardW = minOf(availW, availH * STACK_CARD_ASPECT_RATIO)
        val cardH = cardW / STACK_CARD_ASPECT_RATIO
        val cardWPx = with(density) { cardW.toPx().coerceAtLeast(1f) }
        val cardHPx = with(density) { cardH.toPx().coerceAtLeast(1f) }
        val pillShape = CircleShape

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(width = cardW, height = cardH)
                    .graphicsLayer {
                        cameraDistance = STACK_CAMERA_DISTANCE_FACTOR * this.density
                        rotationX = (touchTiltX.value + gyroTiltState.value.pitchX).coerceIn(-28f, 28f)
                        rotationY = (touchTiltY.value + gyroTiltState.value.rollY).coerceIn(-34f, 34f)
                    }
                    .luminousGradientBorder(
                        shape = cardShape,
                        angleDegreesProvider = {
                            (vsyncState.value.elapsedSeconds * 52f + touchTiltY.value) % 360f
                        },
                        borderWidth = 1.5.dp,
                        glowWidth = 6.dp,
                        colors = StackAchromaticTokens.SilverSpecularBorderStops,
                    )
                    .clip(cardShape)
                    .then(gleamModifier)
                    .pointerInput(card.id, isSlotting) {
                        if (isSlotting) return@pointerInput
                        val tracker = VelocityTracker()
                        var totalDy = 0f
                        detectDragGestures(
                            onDragStart = {
                                tracker.resetTracking()
                                totalDy = 0f
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                tracker.addPosition(change.uptimeMillis, change.position)
                                totalDy += dragAmount.y
                                val nextX = (touchTiltX.value - (dragAmount.y / cardHPx) * 32f).coerceIn(-24f, 24f)
                                val nextY = (touchTiltY.value + (dragAmount.x / cardWPx) * 36f).coerceIn(-28f, 28f)
                                scope.launch {
                                    touchTiltX.snapTo(nextX)
                                    touchTiltY.snapTo(nextY)
                                }
                            },
                            onDragEnd = {
                                val vy = tracker.calculateVelocity().y
                                if (totalDy < -72f || vy < -600f) {
                                    isSlotting = true
                                    onSlotIntoBinder()
                                } else {
                                    scope.launch {
                                        launch { touchTiltX.animateTo(0f, ExpressiveMotionTokens.spatialDefaultSpring()) }
                                        launch { touchTiltY.animateTo(0f, ExpressiveMotionTokens.spatialDefaultSpring()) }
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    launch { touchTiltX.animateTo(0f, ExpressiveMotionTokens.spatialDefaultSpring()) }
                                    launch { touchTiltY.animateTo(0f, ExpressiveMotionTokens.spatialDefaultSpring()) }
                                }
                            },
                        )
                    }
                    .testTag("stack_revealed_card_3d"),
            ) {
                StackProceduralCardFaceCanvas(
                    card = card,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // `[ SLOT INTO BINDER ]` greyscale glass CTA pill
            Box(
                modifier = Modifier
                    .expressiveHazeGlass(
                        hazeState = hazeState,
                        shape = pillShape,
                        skinMode = OsSkinMode.WhiteLightExpressive,
                        blurRadius = 20.dp,
                        tintColor = StackAchromaticTokens.ElevatedGraphite,
                        surfaceAlpha = 0.86f,
                    )
                    .luminousGradientBorder(
                        shape = pillShape,
                        angleDegreesProvider = { (vsyncState.value.elapsedSeconds * 64f) % 360f },
                        borderWidth = 1.25.dp,
                        glowWidth = 4.dp,
                        colors = StackAchromaticTokens.SilverSpecularBorderStops,
                    )
                    .clip(pillShape)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .clickable(enabled = !isSlotting) {
                        isSlotting = true
                        onSlotIntoBinder()
                    }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .testTag("stack_slot_into_binder_button"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "[ SLOT INTO BINDER ]",
                    color = StackAchromaticTokens.PureWhite,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

/**
 * Full-screen `120Hz` Touch + Passive Gyroscope `3D` Card Inspection (`> 90°` flick/drag `180°`
 * flip onto `back.png` + bottom greyscale glass pill `<PUA: / 02 54> • <PUA: OF SPADES TWO>`).
 */
@Composable
private fun StackCardInspectionOverlay(
    card: StackCardSpec,
    hazeState: HazeState,
    vsyncState: State<VsyncFrameSample>,
    haptics: OsHapticsController,
    tiltSensorSource: StackTiltSensorSource,
    onClose: () -> Unit,
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val cardShape = RoundedCornerShape(16.dp)
    val pillShape = CircleShape

    val gyroTiltState = remember { mutableStateOf(TiltAnglesDegrees.Zero) }
    val touchPitchX = remember { Animatable(0f) }
    val baseFlipYaw = remember(card.id) { Animatable(0f) }
    val dragYawOffset = remember(card.id) { mutableFloatStateOf(0f) }
    var isFlippedToBack by rememberSaveable(card.id) { mutableStateOf(false) }

    LaunchedEffect(tiltSensorSource, card.id) {
        tiltSensorSource.observeTiltDeltas().collect { sample ->
            gyroTiltState.value = sample
        }
    }

    val combinedPitchX = (touchPitchX.value + gyroTiltState.value.pitchX).coerceIn(-28f, 28f)
    val combinedYawY = baseFlipYaw.value + dragYawOffset.floatValue + gyroTiltState.value.rollY
    val showingBack = isBackFaceAngle(combinedYawY)

    val gleamModifier = rememberAchromaticFoilGleamModifier(
        tiltXProvider = { (touchPitchX.value + gyroTiltState.value.pitchX).coerceIn(-28f, 28f) },
        tiltYProvider = { baseFlipYaw.value + dragYawOffset.floatValue + gyroTiltState.value.rollY },
        elapsedSecondsProvider = { vsyncState.value.elapsedSeconds },
        intensity = 1.0f,
    )
    val pillAnnotated = remember(card) { buildInspectionSinscriptPillAnnotatedString(card) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .expressiveHazeGlass(
                hazeState = hazeState,
                shape = RoundedCornerShape(0.dp),
                skinMode = OsSkinMode.WhiteLightExpressive,
                blurRadius = 24.dp,
                tintColor = StackAchromaticTokens.ObsidianVoid,
                surfaceAlpha = 0.84f,
            )
            .background(StackAchromaticTokens.ObsidianVoid.copy(alpha = 0.48f))
            .pointerInput(Unit) {
                detectTapGestures {}
            }
            .padding(14.dp)
            .testTag("stack_card_inspection_overlay"),
    ) {
        StackCloseGlyphButton(
            testTag = "stack_inspect_close_button",
            onClick = onClose,
            modifier = Modifier.align(Alignment.TopEnd),
        )

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            val availH = (maxHeight - 104.dp).coerceIn(132.dp, 400.dp)
            val availW = (maxWidth - 36.dp).coerceIn(94.dp, 286.dp)
            val cardW = minOf(availW, availH * STACK_CARD_ASPECT_RATIO)
            val cardH = cardW / STACK_CARD_ASPECT_RATIO
            val cardWPx = with(density) { cardW.toPx().coerceAtLeast(1f) }
            val cardHPx = with(density) { cardH.toPx().coerceAtLeast(1f) }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = cardW, height = cardH)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .pointerInput(card.id, cardWPx, cardHPx) {
                            val tracker = VelocityTracker()
                            detectDragGestures(
                                onDragStart = {
                                    tracker.resetTracking()
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    tracker.addPosition(change.uptimeMillis, change.position)
                                    val nextPitch = (touchPitchX.value - (dragAmount.y / cardHPx) * 32f)
                                        .coerceIn(-24f, 24f)
                                    scope.launch { touchPitchX.snapTo(nextPitch) }
                                    dragYawOffset.floatValue += (dragAmount.x / cardWPx) * 195f
                                },
                                onDragEnd = {
                                    val vx = tracker.calculateVelocity().x
                                    val deltaYaw = dragYawOffset.floatValue
                                    val shouldFlip = abs(deltaYaw) > CARD_FLIP_ANGLE_THRESHOLD_DEG ||
                                        (abs(vx) > CARD_FLIP_VELOCITY_THRESHOLD_PX_S && abs(deltaYaw) > 22f)
                                    val currentTotal = baseFlipYaw.value + deltaYaw
                                    if (shouldFlip) {
                                        isFlippedToBack = !isFlippedToBack
                                        haptics.performTick()
                                    }
                                    val targetYaw = if (isFlippedToBack) 180f else 0f
                                    dragYawOffset.floatValue = 0f
                                    scope.launch {
                                        launch {
                                            baseFlipYaw.snapTo(currentTotal)
                                            baseFlipYaw.animateTo(
                                                targetValue = targetYaw,
                                                animationSpec = ExpressiveMotionTokens.spatialDefaultSpring(),
                                            )
                                        }
                                        launch {
                                            touchPitchX.animateTo(
                                                targetValue = 0f,
                                                animationSpec = ExpressiveMotionTokens.spatialDefaultSpring(),
                                            )
                                        }
                                    }
                                },
                                onDragCancel = {
                                    dragYawOffset.floatValue = 0f
                                    scope.launch {
                                        launch {
                                            baseFlipYaw.animateTo(
                                                targetValue = if (isFlippedToBack) 180f else 0f,
                                                animationSpec = ExpressiveMotionTokens.spatialDefaultSpring(),
                                            )
                                        }
                                        launch {
                                            touchPitchX.animateTo(
                                                targetValue = 0f,
                                                animationSpec = ExpressiveMotionTokens.spatialDefaultSpring(),
                                            )
                                        }
                                    }
                                },
                            )
                        }
                        .semantics {
                            set(StackInspectRotationXSemanticsKey, combinedPitchX)
                            set(StackInspectRotationYSemanticsKey, combinedYawY)
                            set(StackInspectShowingBackFaceSemanticsKey, showingBack)
                            set(StackCameraDistanceFactorSemanticsKey, STACK_CAMERA_DISTANCE_FACTOR)
                        }
                        .testTag("stack_inspected_card_3d"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                cameraDistance = STACK_CAMERA_DISTANCE_FACTOR * this.density
                                rotationX = (touchPitchX.value + gyroTiltState.value.pitchX).coerceIn(-28f, 28f)
                                rotationY = baseFlipYaw.value + dragYawOffset.floatValue + gyroTiltState.value.rollY
                            }
                            .luminousGradientBorder(
                                shape = cardShape,
                                angleDegreesProvider = {
                                    (vsyncState.value.elapsedSeconds * 48f + baseFlipYaw.value + dragYawOffset.floatValue) % 360f
                                },
                                borderWidth = 1.5.dp,
                                glowWidth = 6.dp,
                                colors = StackAchromaticTokens.SilverSpecularBorderStops,
                            )
                            .clip(cardShape)
                            .then(gleamModifier),
                    ) {
                        if (showingBack) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { scaleX = -1f }
                                    .testTag("stack_inspected_card_back_face"),
                            ) {
                                StackProceduralCardBackCanvas(modifier = Modifier.fillMaxSize())
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("stack_inspected_card_front_face"),
                            ) {
                                StackProceduralCardFaceCanvas(
                                    card = card,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }

                // Bottom Greyscale Glass Pill: `<PUA: / 02 54> • <PUA: OF SPADES TWO>`
                Box(
                    modifier = Modifier
                        .expressiveHazeGlass(
                            hazeState = hazeState,
                            shape = pillShape,
                            skinMode = OsSkinMode.WhiteLightExpressive,
                            blurRadius = 20.dp,
                            tintColor = StackAchromaticTokens.CardCharcoal,
                            surfaceAlpha = 0.84f,
                        )
                        .luminousGradientBorder(
                            shape = pillShape,
                            angleDegreesProvider = { (vsyncState.value.elapsedSeconds * 40f) % 360f },
                            borderWidth = 1.dp,
                            glowWidth = 4.dp,
                            colors = StackAchromaticTokens.SilverSpecularBorderStops,
                        )
                        .clip(pillShape)
                        .padding(horizontal = 18.dp, vertical = 9.dp)
                        .semantics(mergeDescendants = true) {}
                        .testTag("stack_inspect_sinscript_pill"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = pillAnnotated,
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            lineHeightStyle = MixedTerminalLineHeightStyle,
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun StackCloseGlyphButton(
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(StackAchromaticTokens.ElevatedGraphite.copy(alpha = 0.88f))
            .border(1.dp, StackAchromaticTokens.RimHairline, CircleShape)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "×",
            color = StackAchromaticTokens.PureWhite,
            fontFamily = AppFontFamilies.Mono,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
        )
    }
}
