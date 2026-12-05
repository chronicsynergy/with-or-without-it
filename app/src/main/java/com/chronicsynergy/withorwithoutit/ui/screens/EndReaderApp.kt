/**
 * `Micro App 01` (`EndReaderApp`) isolated `#000000` nameless kinetic reader UI (`ENG-M4`, `INV-02`,
 * `INV-05`, `INV-06`):
 * - Pitch-black `#000000` viewport (`0` OS Haze glass, `0` Aurora/Sparkle shaders, `0` `RetroWin95`
 *   bevel bleed, `0` speaker headers/avatars/chrome when `Name: NONE`, `32dp` [`28dp`–`36dp`]
 *   top-end `×` exit target + `32dp` `↺` reset-to-start control);
 * - Renders compiled `app_01_end_reader.json` + `speakers.json` (`0` prose hardcoded in `.kt`) with
 *   character/beat cadence reveals, tap-to-advance / hold-to-accelerate (`4x`), `@layout` (`stream`,
 *   `clash 2`, `clash 3`, `crush`, `scatter`), `@space`, `@pause`, `@interrupt`, `@require tap`,
 *   procedural `@screen shatter`/`clear`, Mute-aware `OsHapticsController` `@haptic` triggers,
 *   `MixedTerminalLineHeightStyle` across mixed bundled fonts (`serif.ttf`, `sans.ttf`, `mono.ttf`,
 *   `pixel.ttf`, `handwritten.ttf`, `sinscript.ttf`, `galactic.ttf`), and `120Hz` VSYNC draw-phase
 *   `§k` `{{omit: scramble N}}`, `{{bend}}`, and `{{anim}}` primitives (`0` per-frame recompositions).
 *
 * Attribution:
 * - Jetpack Compose Foundation (`LazyColumn`, `Canvas`, `FlowRow`),
 *   UI Text (`rememberTextMeasurer`, `drawText`, `LineHeightStyle`), and UI Graphics (`graphicsLayer`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - AndroidX Activity Compose (`BackHandler`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0.
 * - Bundled offline fonts (`serif.ttf`, `sans.ttf`, `mono.ttf`, `pixel.ttf`, `handwritten.ttf`,
 *   `sinscript.ttf`, `galactic.ttf` [`IdreesInc/Monocraft` `v4.2.1`, `SIL OFL-1.1`]):
 *   see `/THIRD_PARTY_NOTICES.md` Section 2.
 * - Conceptual literary homage to Julian Gough's *Minecraft* End Poem (`CC0`, `2022`) and `§k`
 *   width-matched glyph scrambling (`0` proprietary assets or code; `/THIRD_PARTY_NOTICES.md` Section 4.4).
 */
package com.chronicsynergy.withorwithoutit.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicsynergy.withorwithoutit.reader.EndReaderController
import com.chronicsynergy.withorwithoutit.reader.EndReaderUiState
import com.chronicsynergy.withorwithoutit.reader.ReaderBeatBlock
import com.chronicsynergy.withorwithoutit.reader.ReaderBlockContent
import com.chronicsynergy.withorwithoutit.reader.ReaderSpan
import com.chronicsynergy.withorwithoutit.reader.ReaderSpeakerSpec
import com.chronicsynergy.withorwithoutit.reader.ReaderUtterance
import com.chronicsynergy.withorwithoutit.ui.expressive.LocalFakeOsHazeState
import com.chronicsynergy.withorwithoutit.ui.expressive.VsyncFrameSample
import com.chronicsynergy.withorwithoutit.ui.expressive.expressiveSharedBounds
import com.chronicsynergy.withorwithoutit.ui.expressive.preferredHighFrameRate
import com.chronicsynergy.withorwithoutit.ui.expressive.rememberUncappedVsyncClock
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.GalacticFontFamily
import com.chronicsynergy.withorwithoutit.ui.theme.MixedTerminalLineHeightStyle
import com.chronicsynergy.withorwithoutit.ui.theme.SinscriptFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal val EndReaderCanvasBgArgbSemanticsKey =
    SemanticsPropertyKey<Int>("EndReaderCanvasBgArgb")

internal val EndReaderScrambleLengthSemanticsKey =
    SemanticsPropertyKey<Int>("EndReaderScrambleLength")

private val READER_EXIT_GLYPH_COLOR: Color = Color(0xFFB6B6BE)
private val READER_SYSTEM_OMIT_COLOR: Color = Color(0xFFA0A0AA)
private val READER_REDACT_BG: Color = Color(0xFF18181C)
private val READER_SHATTER_STROKE: Color = Color(0xCCFFFFFF)

private const val HOLD_GESTURE_THRESHOLD_MS: Long = 220L

/**
 * Deterministic `3`-script (`sinscript.ttf`, `galactic.ttf`, `mono.ttf`) `§k` glyph index selector
 * evaluated strictly inside `DrawScope` at native display VSYNC (`120Hz`/`90Hz`/`60Hz`).
 */
internal fun selectThreeScriptScrambleGlyphIndex(
    frameCount: Long,
    seed: Int,
    charIndex: Int,
    poolSize: Int,
): Int {
    if (poolSize <= 0) return 0
    val hash = ((frameCount * 1103515245L + (seed + charIndex * 97L) * 12345L) ushr 8).toInt() and Int.MAX_VALUE
    return hash % poolSize
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun EndReaderApp(
    controller: EndReaderController,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    enableBackHandler: Boolean = true,
    onBackToHome: () -> Unit,
) {
    val uiState by controller.uiState.collectAsState()
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (uiState.activeBlockIndex - 1).coerceAtLeast(0),
    )
    val coroutineScope = rememberCoroutineScope()
    val vsyncState = rememberUncappedVsyncClock(active = true)

    BackHandler(enabled = enableBackHandler, onBack = onBackToHome)

    // Bounded cadence ticker: exits cleanly at rest so `waitForIdle()` never hangs
    val needsLoop = uiState.needsCadenceLoop
    LaunchedEffect(controller, needsLoop) {
        while (controller.uiState.value.needsCadenceLoop) {
            delay(EndReaderController.CADENCE_TICK_MS)
            controller.advanceCadenceByMs(EndReaderController.CADENCE_TICK_MS)
        }
    }

    LaunchedEffect(uiState.activeBlockIndex) {
        if (uiState.bundle.blocks.isNotEmpty()) {
            val targetIndex = uiState.activeBlockIndex.coerceIn(0, uiState.bundle.blocks.lastIndex)
            val isAlreadyVisible = listState.layoutInfo.visibleItemsInfo.any { it.index == targetIndex }
            if (!isAlreadyVisible) {
                listState.scrollToItem((targetIndex - 1).coerceAtLeast(0))
            }
        }
    }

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

    val visibleBlocks = remember(uiState.bundle.blocks, uiState.activeBlockIndex) {
        if (uiState.bundle.blocks.isEmpty()) {
            emptyList()
        } else {
            val endExclusive = (uiState.activeBlockIndex + 1).coerceAtMost(uiState.bundle.blocks.size)
            uiState.bundle.blocks.subList(0, endExclusive)
        }
    }

    CompositionLocalProvider(
        LocalFakeOsHazeState provides null,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(sharedModifier)
                .preferredHighFrameRate(active = true)
                .background(Color.Black)
                .semantics {
                    set(EndReaderCanvasBgArgbSemanticsKey, 0xFF000000.toInt())
                }
                .testTag("stage_ready_app_01"),
        ) {
            // Isolated `#000000` reader canvas with tap-to-advance & hold-to-accelerate gesture surface
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clipToBounds()
                    .semantics {
                        onClick {
                            controller.onTapAdvance()
                            true
                        }
                    }
                    .pointerInput(controller) {
                        val slop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val downPos = down.position
                            var movedBeyondSlop = false
                            var holdEngaged = false
                            var upConsumedByChild = false

                            val holdJob = coroutineScope.launch {
                                delay(HOLD_GESTURE_THRESHOLD_MS)
                                if (!movedBeyondSlop) {
                                    holdEngaged = true
                                    controller.setHoldAccelerate(true)
                                }
                            }

                            try {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val matching = event.changes.firstOrNull { it.id == down.id }
                                        ?: event.changes.firstOrNull()
                                    if (matching == null) break
                                    val delta = matching.position - downPos
                                    if (delta.getDistance() > slop) {
                                        movedBeyondSlop = true
                                        holdJob.cancel()
                                    }
                                    if (!matching.pressed) {
                                        upConsumedByChild = matching.isConsumed
                                        break
                                    }
                                }
                            } finally {
                                holdJob.cancel()
                                if (holdEngaged) {
                                    controller.setHoldAccelerate(false)
                                }
                            }

                            if (!holdEngaged && !movedBeyondSlop && !upConsumedByChild) {
                                controller.onTapAdvance()
                            }
                        }
                    }
                    .testTag("app01_pure_black_canvas"),
            ) {
                // Dedicated transparent semantic target for deterministic tap tests
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .semantics {
                            onClick {
                                controller.onTapAdvance()
                                true
                            }
                        }
                        .testTag("end_reader_tap_catcher"),
                )

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .testTag("end_reader_stream_list"),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 44.dp,
                        bottom = 40.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        items = visibleBlocks,
                        key = { block -> "${block.blockIndex}_${block.sourceLine}" },
                    ) { block ->
                        val isActiveBlock = block.blockIndex == uiState.activeBlockIndex
                        val charLimit = when {
                            !isActiveBlock -> block.totalCharCount
                            uiState.awaitingTapGate || uiState.pauseRemainingMs > 0L -> 0
                            else -> uiState.revealedChars
                        }
                        EndReaderBlockView(
                            block = block,
                            uiState = uiState,
                            revealedCharLimit = charLimit,
                            vsyncState = vsyncState,
                            onCyclePronoun = { spanKey, optionCount ->
                                controller.cyclePronoun(spanKey, optionCount)
                            },
                            onTogglePry = { spanKey ->
                                controller.togglePry(spanKey)
                            },
                        )
                    }
                }

                // Procedural `@screen shatter` draw-phase fracture overlay (`0` raster art)
                if (uiState.isScreenShattered) {
                    Canvas(
                        modifier = Modifier
                            .matchParentSize()
                            .testTag("end_reader_screen_shatter_overlay"),
                    ) {
                        if (size.minDimension <= 0f) return@Canvas
                        val cx = size.width * 0.52f
                        val cy = size.height * 0.46f
                        val rays = 9
                        val radius = maxOf(size.width, size.height) * 0.65f
                        for (i in 0 until rays) {
                            val angle = (i * 0.71f) + 0.18f
                            val midX = cx + cos(angle) * (radius * 0.38f)
                            val midY = cy + sin(angle) * (radius * 0.38f)
                            val endX = cx + cos(angle + 0.08f) * radius
                            val endY = cy + sin(angle + 0.08f) * radius
                            drawLine(
                                color = READER_SHATTER_STROKE,
                                start = Offset(cx, cy),
                                end = Offset(midX, midY),
                                strokeWidth = 1.6f,
                            )
                            drawLine(
                                color = READER_SHATTER_STROKE.copy(alpha = 0.55f),
                                start = Offset(midX, midY),
                                end = Offset(endX, endY),
                                strokeWidth = 1.0f,
                            )
                        }
                    }
                }
            }

            // Floating minimal top-end controls (`0` header bar, `0` bevels, `0` glass, `0` prose)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { controller.resetToStart() },
                        )
                        .testTag("end_reader_reset_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "↺",
                        color = READER_EXIT_GLYPH_COLOR,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 15.sp,
                        style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onBackToHome,
                        )
                        .testTag("stage_back_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "×",
                        color = READER_EXIT_GLYPH_COLOR,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Normal,
                        style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
                    )
                }
            }
        }
    }
}

@Composable
private fun EndReaderBlockView(
    block: ReaderBeatBlock,
    uiState: EndReaderUiState,
    revealedCharLimit: Int,
    vsyncState: State<VsyncFrameSample>,
    onCyclePronoun: (String, Int) -> Unit,
    onTogglePry: (String) -> Unit,
) {
    val spaceHeight = spaceSizeToDp(block.spaceBefore)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("end_reader_block_${block.blockIndex}"),
    ) {
        if (spaceHeight > 0.dp) {
            Spacer(
                modifier = Modifier
                    .height(spaceHeight)
                    .testTag("end_reader_space_${block.blockIndex}"),
            )
        }

        if (revealedCharLimit <= 0) {
            return@Column
        }

        when (val content = block.content) {
            is ReaderBlockContent.Single -> {
                val speaker = uiState.bundle.speakerFor(content.utterance.speakerId)
                EndReaderUtteranceView(
                    blockIndex = block.blockIndex,
                    utterance = content.utterance,
                    speaker = speaker,
                    revealedCharLimit = revealedCharLimit,
                    pronounSelections = uiState.pronounSelections,
                    expandedPryKeys = uiState.expandedPryKeys,
                    vsyncState = vsyncState,
                    onCyclePronoun = onCyclePronoun,
                    onTogglePry = onTogglePry,
                )
            }

            is ReaderBlockContent.Clash -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .testTag("end_reader_clash_${content.columnCount}_${block.blockIndex}"),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    for (column in content.columns) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            var colRemaining = revealedCharLimit
                            for ((uttIdx, utt) in column.utterances.withIndex()) {
                                if (colRemaining <= 0) break
                                val speaker = uiState.bundle.speakerFor(utt.speakerId)
                                val uttLimit = colRemaining.coerceAtMost(utt.totalCharCount)
                                EndReaderUtteranceView(
                                    blockIndex = block.blockIndex * 10 + column.index * 3 + uttIdx,
                                    utterance = utt,
                                    speaker = speaker,
                                    revealedCharLimit = uttLimit,
                                    pronounSelections = uiState.pronounSelections,
                                    expandedPryKeys = uiState.expandedPryKeys,
                                    vsyncState = vsyncState,
                                    onCyclePronoun = onCyclePronoun,
                                    onTogglePry = onTogglePry,
                                )
                                colRemaining -= uttLimit
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EndReaderUtteranceView(
    blockIndex: Int,
    utterance: ReaderUtterance,
    speaker: ReaderSpeakerSpec,
    revealedCharLimit: Int,
    pronounSelections: Map<String, Int>,
    expandedPryKeys: Set<String>,
    vsyncState: State<VsyncFrameSample>,
    onCyclePronoun: (String, Int) -> Unit,
    onTogglePry: (String) -> Unit,
) {
    val speakerColor = Color(speaker.colorArgb)
    val baseFontFamily = AppFontFamilies.forScriptFontKey(speaker.fontKey)
    val baseFontSize = sizeKeyToSp(speaker.sizeKey)
    val lineHeight = when (utterance.layoutMode) {
        "crush" -> (baseFontSize.value * 1.15f).sp
        else -> (baseFontSize.value * 1.48f).sp
    }
    val textAlign = when (speaker.alignKey) {
        "center" -> TextAlign.Center
        "right" -> TextAlign.End
        else -> TextAlign.Start
    }
    val textStyle = TextStyle(
        color = speakerColor,
        fontFamily = baseFontFamily,
        fontSize = baseFontSize,
        lineHeight = lineHeight,
        textAlign = textAlign,
        lineHeightStyle = MixedTerminalLineHeightStyle,
    )

    val layoutPadding = when (utterance.layoutMode) {
        "crush" -> Modifier.padding(horizontal = 24.dp, vertical = 1.dp)
        "scatter" -> {
            val slot = abs(utterance.sourceLine + blockIndex) % 3
            when (slot) {
                0 -> Modifier.padding(start = 6.dp, end = 48.dp, top = 8.dp, bottom = 8.dp)
                1 -> Modifier.padding(start = 48.dp, end = 6.dp, top = 12.dp, bottom = 8.dp)
                else -> Modifier.padding(start = 24.dp, end = 24.dp, top = 10.dp, bottom = 10.dp)
            }
        }

        else -> Modifier.padding(vertical = 4.dp)
    }

    val hasWidgetSpans = utterance.spans.any {
        it is ReaderSpan.OmitScramble ||
            it is ReaderSpan.Bend ||
            it is ReaderSpan.Anim ||
            it is ReaderSpan.Pronoun ||
            it is ReaderSpan.Pry
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(layoutPadding),
    ) {
        // `INV-02`: `0` speaker headers/avatars/chrome when `speaker.name == null` (`Name: NONE`)
        if (!speaker.name.isNullOrBlank()) {
            Text(
                text = speaker.name,
                color = speakerColor.copy(alpha = 0.72f),
                fontFamily = AppFontFamilies.Mono,
                fontSize = 10.sp,
                style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .testTag("end_reader_speaker_header_$blockIndex"),
            )
        }

        if (!hasWidgetSpans) {
            val annotated = buildAnnotatedString {
                var remaining = revealedCharLimit
                for (span in utterance.spans) {
                    if (remaining <= 0) break
                    val spanBudget = remaining.coerceAtMost(span.charCount)
                    remaining -= spanBudget
                    appendTextOnlySpan(
                        span = span,
                        spanBudget = spanBudget,
                        baseFontFamily = baseFontFamily,
                        baseFontSize = baseFontSize,
                        speakerColor = speakerColor,
                    )
                }
            }
            Text(
                text = annotated,
                style = textStyle,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("end_reader_utterance_$blockIndex"),
            )
        } else {
            val flowHorizontalArrangement = when (speaker.alignKey) {
                "center" -> Arrangement.Center
                "right" -> Arrangement.End
                else -> Arrangement.Start
            }
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {}
                    .testTag("end_reader_utterance_$blockIndex"),
                horizontalArrangement = flowHorizontalArrangement,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                var remaining = revealedCharLimit
                utterance.spans.forEachIndexed { spanIdx, span ->
                    if (remaining <= 0) return@forEachIndexed
                    val spanBudget = remaining.coerceAtMost(span.charCount)
                    remaining -= spanBudget

                    when (span) {
                        is ReaderSpan.PlainText,
                        is ReaderSpan.SinscriptPua,
                        is ReaderSpan.Sized,
                        is ReaderSpan.OmitRedact,
                        is ReaderSpan.OmitStrike,
                        is ReaderSpan.OmitBackspace,
                        is ReaderSpan.OmitSystem,
                        -> {
                            val spanText = buildAnnotatedString {
                                appendTextOnlySpan(
                                    span = span,
                                    spanBudget = spanBudget,
                                    baseFontFamily = baseFontFamily,
                                    baseFontSize = baseFontSize,
                                    speakerColor = speakerColor,
                                )
                            }
                            if (spanText.isNotEmpty()) {
                                Text(
                                    text = spanText,
                                    style = textStyle,
                                )
                            }
                        }

                        is ReaderSpan.OmitScramble -> {
                            val visibleLen = spanBudget.coerceAtLeast(1)
                            DrawPhaseReaderScramble(
                                length = visibleLen,
                                seed = blockIndex * 37 + spanIdx + 1,
                                color = speakerColor,
                                fontSize = baseFontSize,
                                vsyncState = vsyncState,
                            )
                        }

                        is ReaderSpan.Bend -> {
                            val visiblePrimary = span.primary.take(spanBudget)
                            val visibleSecondary = span.secondary.take(spanBudget)
                            DrawPhaseBendSpan(
                                primary = visiblePrimary,
                                secondary = visibleSecondary,
                                color = speakerColor,
                                fontFamily = baseFontFamily,
                                fontSize = baseFontSize,
                                phaseOffset = (blockIndex + spanIdx) * 0.8f,
                                vsyncState = vsyncState,
                            )
                        }

                        is ReaderSpan.Anim -> {
                            val visibleText = span.text.take(spanBudget)
                            DrawPhaseAnimSpan(
                                effect = span.effect,
                                text = visibleText,
                                color = speakerColor,
                                fontFamily = baseFontFamily,
                                fontSize = baseFontSize,
                                seed = blockIndex * 19 + spanIdx,
                                vsyncState = vsyncState,
                            )
                        }

                        is ReaderSpan.Pronoun -> {
                            val spanKey = "pronoun_${blockIndex}_$spanIdx"
                            val selectedIdx = (pronounSelections[spanKey] ?: 0) % span.options.size
                            val chosen = span.options[selectedIdx].take(spanBudget.coerceAtLeast(1))
                            Box(
                                modifier = Modifier
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { onCyclePronoun(spanKey, span.options.size) },
                                    )
                                    .padding(horizontal = 2.dp)
                                    .testTag("end_reader_$spanKey"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = chosen,
                                    color = speakerColor,
                                    fontFamily = baseFontFamily,
                                    fontSize = baseFontSize,
                                    textDecoration = TextDecoration.Underline,
                                    maxLines = 1,
                                    softWrap = false,
                                    style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
                                )
                            }
                        }

                        is ReaderSpan.Pry -> {
                            val spanKey = "pry_${blockIndex}_$spanIdx"
                            val isExpanded = spanKey in expandedPryKeys
                            val displayText = if (isExpanded) span.hidden else span.surface.take(spanBudget)
                            Box(
                                modifier = Modifier
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { onTogglePry(spanKey) },
                                    )
                                    .padding(horizontal = 2.dp)
                                    .testTag("end_reader_$spanKey"),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Text(
                                    text = displayText,
                                    color = if (isExpanded) Color.White else speakerColor.copy(alpha = 0.88f),
                                    fontFamily = baseFontFamily,
                                    fontSize = baseFontSize,
                                    textDecoration = if (isExpanded) TextDecoration.None else TextDecoration.Underline,
                                    maxLines = 1,
                                    softWrap = false,
                                    style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun AnnotatedString.Builder.appendTextOnlySpan(
    span: ReaderSpan,
    spanBudget: Int,
    baseFontFamily: androidx.compose.ui.text.font.FontFamily,
    baseFontSize: TextUnit,
    speakerColor: Color,
) {
    when (span) {
        is ReaderSpan.PlainText -> {
            val slice = span.text.take(spanBudget)
            appendMixedFontRun(
                text = slice,
                defaultFont = baseFontFamily,
                color = speakerColor,
            )
        }

        is ReaderSpan.SinscriptPua -> {
            val slice = span.puaText.take(spanBudget)
            withStyle(SpanStyle(color = speakerColor, fontFamily = SinscriptFontFamily)) {
                append(slice)
            }
        }

        is ReaderSpan.Sized -> {
            val slice = span.text.take(spanBudget)
            val spanSize = sizeKeyToSp(span.sizeKey)
            withStyle(
                SpanStyle(
                    color = speakerColor,
                    fontFamily = baseFontFamily,
                    fontSize = spanSize,
                ),
            ) {
                append(slice)
            }
        }

        is ReaderSpan.OmitRedact -> {
            val blockLen = spanBudget.coerceAtLeast(1)
            withStyle(
                SpanStyle(
                    color = speakerColor.copy(alpha = 0.85f),
                    background = READER_REDACT_BG,
                    fontFamily = AppFontFamilies.Mono,
                ),
            ) {
                append("█".repeat(blockLen))
            }
        }

        is ReaderSpan.OmitStrike -> {
            val slice = span.text.take(spanBudget)
            withStyle(
                SpanStyle(
                    color = speakerColor.copy(alpha = 0.62f),
                    fontFamily = baseFontFamily,
                    textDecoration = TextDecoration.LineThrough,
                ),
            ) {
                append(slice)
            }
        }

        is ReaderSpan.OmitBackspace -> {
            if (spanBudget < span.charCount) {
                val erasedSlice = span.erased.take(spanBudget)
                withStyle(
                    SpanStyle(
                        color = speakerColor.copy(alpha = 0.55f),
                        fontFamily = baseFontFamily,
                        textDecoration = TextDecoration.LineThrough,
                    ),
                ) {
                    append(erasedSlice)
                }
            } else {
                withStyle(SpanStyle(color = speakerColor, fontFamily = baseFontFamily)) {
                    append(span.kept)
                }
            }
        }

        is ReaderSpan.OmitSystem -> {
            val slice = span.label.take(spanBudget)
            withStyle(
                SpanStyle(
                    color = READER_SYSTEM_OMIT_COLOR,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = (baseFontSize.value * 0.88f).sp,
                ),
            ) {
                append(slice)
            }
        }

        is ReaderSpan.OmitScramble,
        is ReaderSpan.Bend,
        is ReaderSpan.Anim,
        is ReaderSpan.Pronoun,
        is ReaderSpan.Pry,
        -> Unit
    }
}

private fun AnnotatedString.Builder.appendMixedFontRun(
    text: String,
    defaultFont: androidx.compose.ui.text.font.FontFamily,
    color: Color,
) {
    if (text.isEmpty()) return
    var runStart = 0
    var activeFamily = fontFamilyForCodePoint(text[0].code, defaultFont)
    for (idx in 1 until text.length) {
        val nextFamily = fontFamilyForCodePoint(text[idx].code, defaultFont)
        if (nextFamily != activeFamily) {
            withStyle(SpanStyle(color = color, fontFamily = activeFamily)) {
                append(text.substring(runStart, idx))
            }
            runStart = idx
            activeFamily = nextFamily
        }
    }
    withStyle(SpanStyle(color = color, fontFamily = activeFamily)) {
        append(text.substring(runStart))
    }
}

private fun fontFamilyForCodePoint(
    codePoint: Int,
    defaultFont: androidx.compose.ui.text.font.FontFamily,
): androidx.compose.ui.text.font.FontFamily = when (codePoint) {
    in 0xE000..0xE07F -> SinscriptFontFamily
    in 0xEB40..0xEB5F -> GalacticFontFamily
    else -> defaultFont
}

/**
 * `120Hz` VSYNC draw-phase `3`-script (`sinscript.ttf`, `galactic.ttf`, `mono.ttf`) `§k` glyph
 * scramble. Reads `vsyncState.value.frameCount` strictly inside `DrawScope` (`0` per-frame
 * recompositions, `0` per-frame allocations).
 */
@Composable
private fun DrawPhaseReaderScramble(
    length: Int,
    seed: Int,
    color: Color,
    fontSize: TextUnit,
    vsyncState: State<VsyncFrameSample>,
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val glyphTable = remember(textMeasurer, fontSize) {
        buildReaderThreeScriptGlyphPool(textMeasurer, fontSize)
    }
    val cellWidthPx = remember(glyphTable) {
        glyphTable.maxOfOrNull { it.size.width }?.coerceAtLeast(8) ?: 10
    }
    val cellHeightPx = remember(glyphTable) {
        glyphTable.maxOfOrNull { it.size.height }?.coerceAtLeast(14) ?: 16
    }
    val totalWidthDp = with(density) { (cellWidthPx * length.coerceAtLeast(1)).toDp() }
    val totalHeightDp = with(density) { cellHeightPx.toDp() }

    Canvas(
        modifier = Modifier
            .width(totalWidthDp)
            .height(totalHeightDp)
            .semantics {
                set(EndReaderScrambleLengthSemanticsKey, length)
            }
            .testTag("end_reader_scramble_span"),
    ) {
        if (size.minDimension <= 0f || glyphTable.isEmpty() || length <= 0) return@Canvas
        val frame = vsyncState.value.frameCount
        val poolSize = glyphTable.size
        val stepX = (size.width / length.toFloat()).coerceAtLeast(1f)
        for (i in 0 until length) {
            val idx = selectThreeScriptScrambleGlyphIndex(
                frameCount = frame,
                seed = seed,
                charIndex = i,
                poolSize = poolSize,
            )
            val glyphLayout = glyphTable[idx]
            val yOffset = ((size.height - glyphLayout.size.height) * 0.5f).coerceAtLeast(0f)
            drawText(
                textLayoutResult = glyphLayout,
                color = color,
                topLeft = Offset(x = i * stepX, y = yOffset),
            )
        }
    }
}

@Composable
private fun DrawPhaseBendSpan(
    primary: String,
    secondary: String,
    color: Color,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    fontSize: TextUnit,
    phaseOffset: Float,
    vsyncState: State<VsyncFrameSample>,
) {
    Box(
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = primary,
            color = color,
            fontFamily = fontFamily,
            fontSize = fontSize,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
            modifier = Modifier.graphicsLayer {
                val blend = (sin(vsyncState.value.elapsedSeconds * 2.4f + phaseOffset) * 0.5f + 0.5f)
                alpha = (1f - blend).coerceIn(0f, 1f)
            },
        )
        Text(
            text = secondary,
            color = color,
            fontFamily = fontFamily,
            fontSize = fontSize,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
            modifier = Modifier.graphicsLayer {
                val blend = (sin(vsyncState.value.elapsedSeconds * 2.4f + phaseOffset) * 0.5f + 0.5f)
                alpha = blend.coerceIn(0f, 1f)
            },
        )
    }
}

@Composable
private fun DrawPhaseAnimSpan(
    effect: String,
    text: String,
    color: Color,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    fontSize: TextUnit,
    seed: Int,
    vsyncState: State<VsyncFrameSample>,
) {
    Box(
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text,
            color = color,
            fontFamily = fontFamily,
            fontSize = fontSize,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
            modifier = Modifier.graphicsLayer {
                val t = vsyncState.value.elapsedSeconds
                when (effect) {
                    "tremble" -> {
                        translationX = sin(t * 42f + seed) * 1.6f
                        translationY = cos(t * 37f + seed) * 1.1f
                    }

                    "breathe" -> {
                        val s = 0.96f + (sin(t * 2.2f + seed) * 0.5f + 0.5f) * 0.08f
                        scaleX = s
                        scaleY = s
                        alpha = 0.78f + (sin(t * 2.2f + seed) * 0.5f + 0.5f) * 0.22f
                    }

                    "glitch" -> {
                        val frame = vsyncState.value.frameCount
                        val burst = ((frame + seed) % 19L) == 0L
                        translationX = if (burst) 3.5f else 0f
                        alpha = if (burst) 0.55f else 1f
                    }

                    "fade" -> {
                        alpha = 0.35f + (sin(t * 1.8f + seed) * 0.5f + 0.5f) * 0.65f
                    }
                }
            },
        )
    }
}

private fun buildReaderThreeScriptGlyphPool(
    textMeasurer: TextMeasurer,
    fontSize: TextUnit,
): List<TextLayoutResult> {
    val monoStyle = TextStyle(
        fontFamily = AppFontFamilies.Mono,
        fontSize = fontSize,
        lineHeightStyle = MixedTerminalLineHeightStyle,
    )
    val sinscriptStyle = TextStyle(
        fontFamily = SinscriptFontFamily,
        fontSize = fontSize,
        lineHeightStyle = MixedTerminalLineHeightStyle,
    )
    val galacticStyle = TextStyle(
        fontFamily = GalacticFontFamily,
        fontSize = fontSize,
        lineHeightStyle = MixedTerminalLineHeightStyle,
    )
    val pool = ArrayList<TextLayoutResult>(48)
    val monoChars = "#%@&*+=-/:;<>?!0"
    for (ch in monoChars) {
        pool.add(textMeasurer.measure(AnnotatedString(ch.toString()), style = monoStyle))
    }
    for (offset in 0 until 16) {
        val sinChar = (0xE041 + offset).toChar().toString()
        pool.add(textMeasurer.measure(AnnotatedString(sinChar), style = sinscriptStyle))
    }
    for (offset in 0 until 16) {
        val galChar = (0xEB40 + offset).toChar().toString()
        pool.add(textMeasurer.measure(AnnotatedString(galChar), style = galacticStyle))
    }
    return pool
}

private fun sizeKeyToSp(sizeKey: String): TextUnit = when (sizeKey) {
    "whisper" -> 11.sp
    "small" -> 13.sp
    "normal" -> 15.sp
    "large" -> 18.sp
    "shout" -> 22.sp
    "screen" -> 26.sp
    else -> 15.sp
}

private fun spaceSizeToDp(spaceKey: String?): Dp = when (spaceKey) {
    "small" -> 8.dp
    "normal" -> 16.dp
    "large" -> 32.dp
    "abyss" -> 64.dp
    else -> 0.dp
}
