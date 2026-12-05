/**
 * `Micro App 02` (`SYS.MIRROR`) isolated `#000000` stdout terminal UI (`ENG-M3`, `INV-02`,
 * `INV-04`, `INV-05`, `INV-06`):
 * - Hardcoded `#FFFFFF` plain-English ARG notice modal (`#000000` `sans.ttf`, `5,000ms` lock);
 * - Pinned `40dp` (`36dp`–`44dp`) compliance bar `SYS.MIRROR [FICTIONAL AI]  [ REPORT AI ]  [ ? ]`;
 * - `2,000ms` 3-phase boot sequence (`0`–`800ms` clashing-color jargon + `120Hz` draw-phase
 *   `sinscript.ttf`/`galactic.ttf`/`mono.ttf` `§k` scramble, `800`–`1,600ms` `<= 34`-col glyph
 *   block + resolving PUA `SINSCRIPT`, `1,600`–`2,000ms` callout + `100%` wipe or `6`-tap latch);
 * - `TextFieldState`-backed `sys@m1rro8:~$ █` / `sys@m1rro8:~# █` input with `530ms` hard-step
 *   toggling block cursor driven strictly inside `graphicsLayer` (`0` per-frame recompositions).
 *
 * Attribution:
 * - Jetpack Compose Foundation (`BasicTextField`, `TextFieldState`, `rememberTextFieldState`,
 *   `LazyColumn`, `Canvas`), UI Text (`rememberTextMeasurer`, `drawText`, `LineHeightStyle`), and
 *   UI Graphics (`graphicsLayer`): Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - AndroidX Activity Compose (`BackHandler`): Copyright (C) The Android Open Source Project,
 *   Apache License 2.0.
 * - Bundled offline fonts (`mono.ttf`, `sans.ttf`, `sinscript.ttf`, `galactic.ttf` [`IdreesInc/Monocraft`
 *   `v4.2.1`, `SIL OFL-1.1`]): see `/THIRD_PARTY_NOTICES.md` Section 2.
 */
package com.chronicsynergy.withorwithoutit.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicsynergy.withorwithoutit.terminal.BootJargonEntry
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorBootPhase
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorController
import com.chronicsynergy.withorwithoutit.terminal.SysMirrorUiState
import com.chronicsynergy.withorwithoutit.terminal.TerminalLineKind
import com.chronicsynergy.withorwithoutit.terminal.TerminalSpan
import com.chronicsynergy.withorwithoutit.terminal.TerminalStdoutLine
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
import kotlin.math.ceil

internal val SysMirrorModalBgArgbSemanticsKey =
    SemanticsPropertyKey<Int>("SysMirrorModalBgArgb")

internal val SysMirrorTerminalBgArgbSemanticsKey =
    SemanticsPropertyKey<Int>("SysMirrorTerminalBgArgb")

private val BOOT_CLASH_PALETTE: List<Color> = listOf(
    Color(0xFF00FF41),
    Color(0xFFFF00FF),
    Color(0xFF00FFFF),
    Color(0xFFFF2A2A),
    Color(0xFFFFE600),
    Color(0xFFFFFFFF),
)

private val TERMINAL_TEXT_WHITE: Color = Color(0xFFEAEAEA)
private val TERMINAL_TEXT_DIM: Color = Color(0xFF9A9A9A)
private val TERMINAL_TEXT_PROMPT: Color = Color(0xFFFFFFFF)
private val TERMINAL_TEXT_LATCH: Color = Color(0xFF00FF41)
private val TERMINAL_TEXT_QUARANTINE: Color = Color(0xFFFF5252)
private val TERMINAL_HAIRLINE: Color = Color(0xFF3A3A3A)

internal object SysMirrorDisclaimerCopy {
    const val HEADING: String = "PLAIN-ENGLISH NOTICE — FICTIONAL AI GAME"
    const val PARAGRAPH: String =
        "SYS.MIRROR is a fictional Alternate Reality Game (ARG) terminal. All responses are generated by an automated AI character or pre-written game rules."
    const val BULLET_ZERO_SPYING: String =
        "• Zero Spying: This app NEVER accesses your camera, microphone, screen, photos, contacts, or personal files. Any eerie remarks about pausing, screenshots, or typing speed are fictional game effects."
    const val BULLET_REPORTING_EXIT: String =
        "• Reporting & Exit: Tap [ REPORT AI ] at the top of the screen or type /report at any time to quarantine and report an AI message. Tap [ ? ] to read this notice again, or type exit to leave."
    const val ACCEPT_BUTTON_LABEL: String = "I Understand — Enter Fictional ARG Terminal"
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SysMirrorApp(
    controller: SysMirrorController,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    enableBackHandler: Boolean = true,
    onBackToHome: () -> Unit,
) {
    val uiState by controller.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val promptTextFieldState = rememberTextFieldState()
    val listState = rememberLazyListState()

    val isBootActive = uiState.bootPhase == SysMirrorBootPhase.Phase1Jargon ||
        uiState.bootPhase == SysMirrorBootPhase.Phase2GlyphAndSinscript ||
        uiState.bootPhase == SysMirrorBootPhase.Phase3Callout
    val isVsyncNeeded = isBootActive ||
        uiState.bootPhase == SysMirrorBootPhase.PhaseLatched ||
        uiState.bootPhase == SysMirrorBootPhase.InteractiveReady
    val vsyncState = rememberUncappedVsyncClock(active = isVsyncNeeded && !uiState.isDisclaimerModalVisible)

    LaunchedEffect(controller) {
        controller.loadRemoteOverridesOnce()
    }

    // Drive `2,000ms` 3-Phase Boot via deterministic coroutine `delay` steps (aborted immediately on 6-tap latch)
    val isBootLoopActive = uiState.isDisclaimerAccepted && isBootActive
    LaunchedEffect(controller, isBootLoopActive) {
        if (isBootLoopActive) {
            var elapsed = controller.uiState.value.bootElapsedMs
            while (elapsed < SysMirrorController.BOOT_TOTAL_DURATION_MS) {
                val livePhase = controller.uiState.value.bootPhase
                if (livePhase == SysMirrorBootPhase.PhaseLatched ||
                    livePhase == SysMirrorBootPhase.InteractiveReady ||
                    livePhase == SysMirrorBootPhase.AwaitingDisclaimer
                ) {
                    break
                }
                delay(BOOT_TICK_MS)
                elapsed += BOOT_TICK_MS
                controller.advanceBootElapsedMs(elapsed)
            }
        }
    }

    LaunchedEffect(uiState.stdoutLines.size) {
        if (uiState.stdoutLines.isNotEmpty()) {
            listState.scrollToItem(uiState.stdoutLines.lastIndex)
        }
    }

    BackHandler(enabled = enableBackHandler) {
        if (uiState.isDisclaimerModalVisible && uiState.isDisclaimerAccepted) {
            controller.closeDisclaimerModal()
        } else {
            controller.clearVolatileSessionBuffer()
            onBackToHome()
        }
    }

    val sharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        Modifier.expressiveSharedBounds(
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope,
            key = "slot_02_bounds",
            clipShape = RoundedCornerShape(0.dp),
        )
    } else {
        Modifier
    }

    val dispatchCurrentInput: () -> Unit = {
        val textToSend = promptTextFieldState.text.toString().trim()
        if (textToSend.isNotEmpty()) {
            promptTextFieldState.clearText()
            coroutineScope.launch {
                controller.submitCommand(textToSend)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(sharedModifier)
            .preferredHighFrameRate(active = isVsyncNeeded)
            .background(Color.Black)
            .semantics {
                set(SysMirrorTerminalBgArgbSemanticsKey, 0xFF000000.toInt())
            }
            .testTag("stage_ready_app_02"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .testTag("sys_mirror_terminal_surface"),
        ) {
            // Pinned `40dp` (`36dp`–`44dp`) High-Contrast Top Compliance Bar
            SysMirrorTopComplianceBar(
                onReportClick = { controller.triggerReportQuarantine() },
                onDisclaimerClick = { controller.openDisclaimerModal() },
            )

            // Main `#000000` Single-Column Left-Aligned Terminal Viewport
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color.Black),
            ) {
                when (uiState.bootPhase) {
                    SysMirrorBootPhase.AwaitingDisclaimer -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black)
                                .testTag("sys_mirror_awaiting_disclaimer_canvas"),
                        )
                    }

                    SysMirrorBootPhase.Phase1Jargon,
                    SysMirrorBootPhase.Phase2GlyphAndSinscript,
                    SysMirrorBootPhase.Phase3Callout,
                    SysMirrorBootPhase.PhaseLatched,
                    -> {
                        SysMirrorBootViewport(
                            uiState = uiState,
                            vsyncState = vsyncState,
                            onViewportTap = { controller.onBootViewportTapped() },
                        )
                    }

                    SysMirrorBootPhase.InteractiveReady -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("sys_mirror_interactive_viewport"),
                        ) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .testTag("sys_mirror_stdout_list"),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                items(
                                    items = uiState.stdoutLines,
                                    key = { it.id },
                                ) { line ->
                                    TerminalStdoutLineView(line = line)
                                }
                            }

                            if (uiState.pendingReport != null) {
                                ReportReasonQuickBar(
                                    onSelectReason = { choice ->
                                        coroutineScope.launch {
                                            controller.submitReportReason(choice)
                                        }
                                    },
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // `TextFieldState` Input Row (`sys@m1rro8:~$ █` / `sys@m1rro8:~# █`)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, TERMINAL_HAIRLINE, RoundedCornerShape(0.dp))
                                    .background(Color.Black)
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                                    .testTag("sys_mirror_prompt_row"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = uiState.promptPrefix,
                                    color = TERMINAL_TEXT_PROMPT,
                                    fontFamily = AppFontFamilies.Mono,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.testTag("sys_mirror_prompt_prefix"),
                                )

                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    BasicTextField(
                                        state = promptTextFieldState,
                                        enabled = !uiState.isGeneratingReply,
                                        lineLimits = TextFieldLineLimits.SingleLine,
                                        textStyle = TextStyle(
                                            color = TERMINAL_TEXT_WHITE,
                                            fontFamily = AppFontFamilies.Mono,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            lineHeightStyle = MixedTerminalLineHeightStyle,
                                        ),
                                        cursorBrush = SolidColor(Color.Transparent),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                        onKeyboardAction = { dispatchCurrentInput() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onPreviewKeyEvent { event ->
                                                if (event.type == KeyEventType.KeyDown &&
                                                    (event.key == Key.Enter || event.key == Key.NumPadEnter)
                                                ) {
                                                    dispatchCurrentInput()
                                                    true
                                                } else {
                                                    false
                                                }
                                            }
                                            .testTag("sys_mirror_prompt_input"),
                                    )
                                }

                                // Hard-step `530ms` toggling block cursor `█` read strictly in `graphicsLayer`
                                Text(
                                    text = "█",
                                    color = TERMINAL_TEXT_PROMPT,
                                    fontFamily = AppFontFamilies.Mono,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    modifier = Modifier
                                        .graphicsLayer {
                                            val elapsedMs = (vsyncState.value.elapsedSeconds * 1000f).toLong()
                                            val on = ((elapsedMs / CURSOR_BLINK_STEP_MS) % 2L) == 0L
                                            alpha = if (on) 1f else 0f
                                        }
                                        .testTag("sys_mirror_block_cursor"),
                                )

                                Spacer(modifier = Modifier.width(6.dp))

                                Box(
                                    modifier = Modifier
                                        .border(1.dp, TERMINAL_HAIRLINE, RoundedCornerShape(0.dp))
                                        .background(Color.Black)
                                        .clickable(
                                            enabled = !uiState.isGeneratingReply,
                                            onClick = dispatchCurrentInput,
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .testTag("sys_mirror_submit_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (uiState.isGeneratingReply) "..." else "[↵]",
                                        color = TERMINAL_TEXT_WHITE,
                                        fontFamily = AppFontFamilies.Mono,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Hardcoded `#FFFFFF` Plain-English ARG Disclaimer Modal (`5,000ms` lock until accepted)
        if (uiState.isDisclaimerModalVisible) {
            SysMirrorHardcodedDisclaimerModal(
                isAlreadyAccepted = uiState.isDisclaimerAccepted,
                onAccept = {
                    coroutineScope.launch {
                        controller.acceptDisclaimerAndStartBoot()
                    }
                },
                onCloseAfterAccepted = { controller.closeDisclaimerModal() },
                onExitWithoutAccepting = {
                    controller.clearVolatileSessionBuffer()
                    onBackToHome()
                },
            )
        }
    }
}

@Composable
private fun SysMirrorTopComplianceBar(
    onReportClick: () -> Unit,
    onDisclaimerClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(Color.Black)
            .border(1.dp, TERMINAL_HAIRLINE, RoundedCornerShape(0.dp))
            .padding(horizontal = 8.dp)
            .testTag("sys_mirror_top_compliance_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "SYS.MIRROR [FICTIONAL AI]",
            color = Color.White,
            fontFamily = AppFontFamilies.Mono,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .testTag("sys_mirror_top_bar_title"),
        )

        Box(
            modifier = Modifier
                .border(1.dp, Color.White, RoundedCornerShape(0.dp))
                .background(Color.Black)
                .clickable(onClick = onReportClick)
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .testTag("sys_mirror_report_button"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "[ REPORT AI ]",
                color = Color.White,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
            )
        }

        Box(
            modifier = Modifier
                .border(1.dp, Color.White, RoundedCornerShape(0.dp))
                .background(Color.Black)
                .clickable(onClick = onDisclaimerClick)
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .testTag("sys_mirror_help_disclaimer_button"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "[ ? ]",
                color = Color.White,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun SysMirrorHardcodedDisclaimerModal(
    isAlreadyAccepted: Boolean,
    onAccept: () -> Unit,
    onCloseAfterAccepted: () -> Unit,
    onExitWithoutAccepting: () -> Unit,
) {
    var remainingMs by remember(isAlreadyAccepted) {
        mutableLongStateOf(if (isAlreadyAccepted) 0L else SysMirrorController.DISCLAIMER_LOCK_DURATION_MS)
    }

    LaunchedEffect(isAlreadyAccepted) {
        if (!isAlreadyAccepted) {
            var left = SysMirrorController.DISCLAIMER_LOCK_DURATION_MS
            remainingMs = left
            while (left > 0L) {
                delay(DISCLAIMER_TICK_MS)
                left = (left - DISCLAIMER_TICK_MS).coerceAtLeast(0L)
                remainingMs = left
            }
        } else {
            remainingMs = 0L
        }
    }

    val isButtonUnlocked = isAlreadyAccepted || remainingMs <= 0L
    val remainingSeconds = ceil(remainingMs / 1000.0).toInt().coerceAtLeast(1)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.88f))
            .padding(14.dp)
            .semantics {
                set(SysMirrorModalBgArgbSemanticsKey, 0xFFFFFFFF.toInt())
            }
            .testTag("sys_mirror_disclaimer_modal"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .background(Color.White)
                .border(2.dp, Color.Black, RoundedCornerShape(0.dp))
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = SysMirrorDisclaimerCopy.HEADING,
                color = Color.Black,
                fontFamily = AppFontFamilies.Sans,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp,
                modifier = Modifier.testTag("sys_mirror_disclaimer_heading"),
            )

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontFamily = AppFontFamilies.Mono, fontWeight = FontWeight.Bold)) {
                        append("SYS.MIRROR")
                    }
                    append(
                        " is a fictional Alternate Reality Game (ARG) terminal. All responses are generated by an automated AI character or pre-written game rules.",
                    )
                },
                color = Color.Black,
                fontFamily = AppFontFamilies.Sans,
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )

            Text(
                text = buildAnnotatedString {
                    append("• ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("Zero Spying:")
                    }
                    append(
                        " This app NEVER accesses your camera, microphone, screen, photos, contacts, or personal files. Any eerie remarks about pausing, screenshots, or typing speed are fictional game effects.",
                    )
                },
                color = Color.Black,
                fontFamily = AppFontFamilies.Sans,
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )

            Text(
                text = buildAnnotatedString {
                    append("• ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("Reporting & Exit:")
                    }
                    append(" Tap ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("[ REPORT AI ]")
                    }
                    append(" at the top of the screen or type ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("/report")
                    }
                    append(" at any time to quarantine and report an AI message. Tap ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("[ ? ]")
                    }
                    append(" to read this notice again, or type ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("exit")
                    }
                    append(" to leave.")
                },
                color = Color.Black,
                fontFamily = AppFontFamilies.Sans,
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isButtonUnlocked) Color.Black else Color(0xFFD6D6D6))
                    .border(1.dp, Color.Black, RoundedCornerShape(0.dp))
                    .then(
                        if (!isButtonUnlocked) {
                            Modifier.semantics { disabled() }
                        } else {
                            Modifier
                        },
                    )
                    .clickable(
                        enabled = isButtonUnlocked,
                        onClick = if (isAlreadyAccepted) onCloseAfterAccepted else onAccept,
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .testTag("sys_mirror_accept_disclaimer_button"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isButtonUnlocked) {
                        SysMirrorDisclaimerCopy.ACCEPT_BUTTON_LABEL
                    } else {
                        "Wait ${remainingSeconds}s..."
                    },
                    color = if (isButtonUnlocked) Color.White else Color(0xFF4A4A4A),
                    fontFamily = AppFontFamilies.Sans,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .border(1.dp, Color.Black, RoundedCornerShape(0.dp))
                    .clickable(
                        onClick = if (isAlreadyAccepted) onCloseAfterAccepted else onExitWithoutAccepting,
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag(
                        if (isAlreadyAccepted) "sys_mirror_close_disclaimer_button" else "stage_back_button",
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isAlreadyAccepted) "CLOSE" else "EXIT TO OS",
                    color = Color.Black,
                    fontFamily = AppFontFamilies.Sans,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun SysMirrorBootViewport(
    uiState: SysMirrorUiState,
    vsyncState: State<VsyncFrameSample>,
    onViewportTap: () -> Unit,
) {
    val activeBoot = uiState.activeBoot
    val phase = uiState.bootPhase
    val showPhase2 = phase == SysMirrorBootPhase.Phase2GlyphAndSinscript ||
        phase == SysMirrorBootPhase.Phase3Callout ||
        phase == SysMirrorBootPhase.PhaseLatched
    val showPhase3 = phase == SysMirrorBootPhase.Phase3Callout ||
        phase == SysMirrorBootPhase.PhaseLatched

    val visibleJargonCount = when (phase) {
        SysMirrorBootPhase.Phase1Jargon -> {
            val total = activeBoot.jargonEntries.size.coerceAtLeast(1)
            val fraction = (uiState.bootElapsedMs.toFloat() / SysMirrorController.BOOT_PHASE_1_END_MS.toFloat())
                .coerceIn(0.15f, 1f)
            (total * fraction).toInt().coerceIn(1, total)
        }
        else -> activeBoot.jargonEntries.size
    }

    val jargonEnd = visibleJargonCount.coerceAtMost(activeBoot.jargonEntries.size)
    val jargonStart = if (showPhase2) (jargonEnd - 1).coerceAtLeast(0) else 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Full-viewport tap catcher kept as a sibling so child boot nodes remain unmerged in semantics
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onViewportTap,
                )
                .testTag("sys_mirror_boot_viewport"),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            // Flexible upper region: Phase 1 jargon + Phase 2 consolidated ASCII block
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds(),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                for (idx in jargonStart until jargonEnd) {
                    val lineColor = BOOT_CLASH_PALETTE[idx % BOOT_CLASH_PALETTE.size]
                    BootJargonRow(
                        entry = activeBoot.jargonEntries[idx],
                        lineSeed = idx + 1,
                        color = lineColor,
                        vsyncState = vsyncState,
                    )
                }

                // Phase 2 (`800`–`1,600ms`): `<= 34`-col glyph block rendered in a single Text
                if (showPhase2) {
                    val ascii = activeBoot.asciiBlock
                    if (ascii != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        val styledAscii = remember(ascii) {
                            buildAnnotatedString {
                                ascii.rows.forEachIndexed { rowIdx, rowText ->
                                    if (rowIdx > 0) append('\n')
                                    withStyle(
                                        SpanStyle(
                                            color = BOOT_CLASH_PALETTE[(rowIdx + 2) % BOOT_CLASH_PALETTE.size],
                                        ),
                                    ) {
                                        append(rowText)
                                    }
                                }
                            }
                        }
                        Text(
                            text = styledAscii,
                            fontFamily = AppFontFamilies.Mono,
                            fontSize = 10.sp,
                            lineHeight = 11.sp,
                            softWrap = false,
                            style = TextStyle(
                                lineHeightStyle = MixedTerminalLineHeightStyle,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sys_mirror_boot_ascii_block"),
                        )
                    }
                }
            }

            // Pinned non-weighted footer: Phase 2 SINSCRIPT + Phase 3 callout + IRQ_06 latch banner
            if (showPhase2 && activeBoot.sinscriptPuaPhrase.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                val resolveProgress = when (phase) {
                    SysMirrorBootPhase.Phase2GlyphAndSinscript -> {
                        ((uiState.bootElapsedMs - SysMirrorController.BOOT_PHASE_1_END_MS).toFloat() /
                            (SysMirrorController.BOOT_PHASE_2_END_MS - SysMirrorController.BOOT_PHASE_1_END_MS).toFloat())
                            .coerceIn(0f, 1f)
                    }
                    else -> 1f
                }
                DrawPhaseResolvingSinscript(
                    puaPhrase = activeBoot.sinscriptPuaPhrase,
                    resolveProgress = resolveProgress,
                    color = Color(0xFF00FFFF),
                    vsyncState = vsyncState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .testTag("sys_mirror_boot_sinscript_phrase"),
                )
            }

            // Phase 3 (`1,600`–`2,000ms`): Stark English freeze-frame callout
            if (showPhase3 && activeBoot.calloutText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = activeBoot.calloutText,
                    color = Color(0xFFFF2A2A),
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
                    modifier = Modifier.testTag("sys_mirror_boot_callout"),
                )
            }

            // `6`-tap latched banner (`[IRQ_06: FRAMEBUFFER LATCHED — AUTO-PURGE ABORTED]`)
            if (phase == SysMirrorBootPhase.PhaseLatched) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = SysMirrorController.IRQ_06_LATCHED_BANNER,
                    color = TERMINAL_TEXT_LATCH,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
                    modifier = Modifier.testTag("sys_mirror_boot_latched_banner"),
                )
            }
        }
    }
}

@Composable
private fun BootJargonRow(
    entry: BootJargonEntry,
    lineSeed: Int,
    color: Color,
    vsyncState: State<VsyncFrameSample>,
) {
    val hasScramble = entry.spans.any { it is TerminalSpan.Scramble }
    if (!hasScramble) {
        Text(
            text = buildStyledTerminalSpans(entry.spans, color),
            style = TextStyle(
                fontFamily = AppFontFamilies.Mono,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                lineHeightStyle = MixedTerminalLineHeightStyle,
            ),
        )
        return
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        entry.spans.forEachIndexed { spanIdx, span ->
            when (span) {
                is TerminalSpan.PlainText -> {
                    Text(
                        text = span.text,
                        color = color,
                        fontFamily = AppFontFamilies.Mono,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
                    )
                }

                is TerminalSpan.SinscriptPua -> {
                    Text(
                        text = span.puaText,
                        color = color,
                        fontFamily = SinscriptFontFamily,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        style = TextStyle(lineHeightStyle = MixedTerminalLineHeightStyle),
                    )
                }

                is TerminalSpan.Scramble -> {
                    DrawPhaseThreeScriptScramble(
                        length = span.length,
                        seed = lineSeed * 31 + spanIdx,
                        color = color,
                        fontSize = 11.sp,
                        vsyncState = vsyncState,
                    )
                }
            }
        }
    }
}

/**
 * `120Hz` draw-phase `3`-script (`sinscript.ttf`, `galactic.ttf`, `mono.ttf`) `§k` glyph scramble.
 * Pre-measures `48` single-character layouts once in `remember` and reads `vsyncState.value.frameCount`
 * strictly inside `Canvas` (`DrawScope`), causing `0` per-frame `@Composable` recompositions and
 * `0` per-frame heap/Brush allocations (`INV-05`, `INV-06`).
 */
@Composable
private fun DrawPhaseThreeScriptScramble(
    length: Int,
    seed: Int,
    color: Color,
    fontSize: TextUnit,
    vsyncState: State<VsyncFrameSample>,
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val glyphTable = remember(textMeasurer, fontSize) {
        buildThreeScriptGlyphPool(textMeasurer, fontSize)
    }
    val cellWidthPx = remember(glyphTable) {
        glyphTable.maxOfOrNull { it.size.width }?.coerceAtLeast(6) ?: 8
    }
    val cellHeightPx = remember(glyphTable) {
        glyphTable.maxOfOrNull { it.size.height }?.coerceAtLeast(12) ?: 14
    }
    val totalWidthDp = with(density) { (cellWidthPx * length).toDp() }
    val totalHeightDp = with(density) { cellHeightPx.toDp() }

    Canvas(
        modifier = Modifier
            .width(totalWidthDp)
            .height(totalHeightDp)
            .testTag("sys_mirror_scramble_span"),
    ) {
        if (size.minDimension <= 0f || glyphTable.isEmpty()) return@Canvas
        val frame = vsyncState.value.frameCount
        val poolSize = glyphTable.size
        for (i in 0 until length) {
            val hash = ((frame * 1103515245L + (seed + i * 97L) * 12345L) ushr 8).toInt() and Int.MAX_VALUE
            val glyphLayout = glyphTable[hash % poolSize]
            drawText(
                textLayoutResult = glyphLayout,
                color = color,
                topLeft = Offset(x = i * cellWidthPx.toFloat(), y = 0f),
            )
        }
    }
}

/**
 * Phase 2 resolving `SINSCRIPT` PUA phrase (`U+E000`–`U+E07F`): locked characters render their
 * compiled `sinscript.ttf` PUA glyphs while unresolved tail characters cycle through `3`-script
 * `§k` glyphs at `120Hz` strictly inside `DrawScope`. Semantics exposes ONLY PUA codepoints
 * (`0` plaintext English ASCII leak).
 */
@Composable
private fun DrawPhaseResolvingSinscript(
    puaPhrase: String,
    resolveProgress: Float,
    color: Color,
    vsyncState: State<VsyncFrameSample>,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val fontSize = 14.sp
    val scramblePool = remember(textMeasurer, fontSize) {
        buildThreeScriptGlyphPool(textMeasurer, fontSize)
    }
    val targetGlyphs = remember(textMeasurer, puaPhrase, fontSize) {
        val style = TextStyle(
            fontFamily = SinscriptFontFamily,
            fontSize = fontSize,
            lineHeight = 18.sp,
            lineHeightStyle = MixedTerminalLineHeightStyle,
        )
        puaPhrase.map { ch -> textMeasurer.measure(AnnotatedString(ch.toString()), style = style) }
    }
    val cellWidthPx = remember(scramblePool, targetGlyphs) {
        maxOf(
            scramblePool.maxOfOrNull { it.size.width } ?: 10,
            targetGlyphs.maxOfOrNull { it.size.width } ?: 10,
        ).coerceAtLeast(8)
    }

    Canvas(
        modifier = modifier.semantics {
            text = AnnotatedString(puaPhrase)
        },
    ) {
        if (size.minDimension <= 0f || targetGlyphs.isEmpty()) return@Canvas
        val frame = vsyncState.value.frameCount
        val lockedCount = (targetGlyphs.size * resolveProgress.coerceIn(0f, 1f)).toInt()
        val poolSize = scramblePool.size
        for (i in targetGlyphs.indices) {
            val layout = if (i < lockedCount || poolSize == 0) {
                targetGlyphs[i]
            } else {
                val hash = ((frame * 1664525L + (i + 17L) * 1013904223L) ushr 8).toInt() and Int.MAX_VALUE
                scramblePool[hash % poolSize]
            }
            val x = i * cellWidthPx.toFloat()
            if (x + cellWidthPx > size.width) break
            drawText(
                textLayoutResult = layout,
                color = color,
                topLeft = Offset(x = x, y = 0f),
            )
        }
    }
}

private fun buildThreeScriptGlyphPool(
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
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

@Composable
private fun TerminalStdoutLineView(line: TerminalStdoutLine) {
    val lineColor = when (line.kind) {
        TerminalLineKind.PromptEcho -> TERMINAL_TEXT_PROMPT
        TerminalLineKind.ModelReply -> TERMINAL_TEXT_WHITE
        TerminalLineKind.LocalOutput -> TERMINAL_TEXT_WHITE
        TerminalLineKind.SystemNotice -> TERMINAL_TEXT_DIM
        TerminalLineKind.QuarantinedFrame -> TERMINAL_TEXT_QUARANTINE
        TerminalLineKind.LatchNotice -> TERMINAL_TEXT_LATCH
        TerminalLineKind.Error -> TERMINAL_TEXT_QUARANTINE
    }

    Text(
        text = buildStyledTerminalSpans(line.spans, lineColor),
        style = TextStyle(
            fontFamily = AppFontFamilies.Mono,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            lineHeightStyle = MixedTerminalLineHeightStyle,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sys_mirror_stdout_line_${line.id}"),
    )
}

private fun buildStyledTerminalSpans(
    spans: List<TerminalSpan>,
    color: Color,
): AnnotatedString = buildAnnotatedString {
    for (span in spans) {
        when (span) {
            is TerminalSpan.PlainText -> {
                withStyle(SpanStyle(color = color, fontFamily = AppFontFamilies.Mono)) {
                    append(span.text)
                }
            }

            is TerminalSpan.SinscriptPua -> {
                withStyle(SpanStyle(color = color, fontFamily = SinscriptFontFamily)) {
                    append(span.puaText)
                }
            }

            is TerminalSpan.Scramble -> {
                withStyle(SpanStyle(color = color, fontFamily = GalacticFontFamily)) {
                    append("\uEB40".repeat(span.length))
                }
            }
        }
    }
}

@Composable
private fun ReportReasonQuickBar(
    onSelectReason: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .border(1.dp, TERMINAL_TEXT_QUARANTINE, RoundedCornerShape(0.dp))
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .testTag("sys_mirror_report_reason_bar"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ReportReasonButton(
            label = "[1] harmful/unsafe",
            tag = "sys_mirror_report_reason_1",
            modifier = Modifier.weight(1f),
            onClick = { onSelectReason(1) },
        )
        ReportReasonButton(
            label = "[2] offensive",
            tag = "sys_mirror_report_reason_2",
            modifier = Modifier.weight(1f),
            onClick = { onSelectReason(2) },
        )
        ReportReasonButton(
            label = "[3] other",
            tag = "sys_mirror_report_reason_3",
            modifier = Modifier.weight(1f),
            onClick = { onSelectReason(3) },
        )
    }
}

@Composable
private fun ReportReasonButton(
    label: String,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .border(1.dp, Color.White, RoundedCornerShape(0.dp))
            .background(Color.Black)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = Color.White,
            fontFamily = AppFontFamilies.Mono,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private const val BOOT_TICK_MS: Long = 50L
private const val DISCLAIMER_TICK_MS: Long = 100L
private const val CURSOR_BLINK_STEP_MS: Long = 530L
