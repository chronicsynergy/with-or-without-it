/**
 * Constructor-injected `SYS.MIRROR` (`Micro App 02`) terminal session controller implementing:
 * - Hardcoded `#FFFFFF` `5,000ms` plain-English ARG disclaimer gate (`INV-04`, immune to Remote Config);
 * - `2,000ms` 3-Phase Boot sequence + `6`-tap `[IRQ_06: FRAMEBUFFER LATCHED — AUTO-PURGE ABORTED]` latch;
 * - Immediate `/report` & `[ REPORT AI ]` stdout quarantine (`[STDOUT FRAME QUARANTINED — REF 0x...]`)
 *   and `[1] harmful/unsafe  [2] offensive  [3] other` anonymized Firestore `ai_reports` submission;
 * - `10`-turn volatile RAM history buffer + `65% / 20% / 15%` selective-amnesia slicer;
 * - `1..4`-turn Suit Persona hijack leases (`spade`, `club`, `diamond`, `heart`) + silent revert to
 *   `sys-mirror-m1rro8`;
 * - Consecutive `OBEY -> YIELD -> BLEED` 3-step latch unlocking `"card_spades_02"` idempotently;
 * - Optional custom Gemini API key root `#` mode (`whoami`, `speakers`, `ls`, `cat`, root prompt).
 *
 * Attribution:
 * - JetBrains Kotlinx Coroutines (`StateFlow`) & Kotlinx Serialization JSON (`OsTelemetrySnapshot`):
 *   Copyright (C) JetBrains s.r.o., Apache License 2.0.
 * - Jetpack Compose Runtime (`@Immutable`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0.
 */
package com.chronicsynergy.withorwithoutit.terminal

import androidx.compose.runtime.Immutable
import com.chronicsynergy.withorwithoutit.BuildConfig
import com.chronicsynergy.withorwithoutit.data.SimPreferencesRepository
import com.chronicsynergy.withorwithoutit.os.NoOpOsHapticsController
import com.chronicsynergy.withorwithoutit.os.OsHapticsController
import com.chronicsynergy.withorwithoutit.os.OsTelemetrySnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale
import kotlin.random.Random

enum class SysMirrorBootPhase {
    AwaitingDisclaimer,
    Phase1Jargon,
    Phase2GlyphAndSinscript,
    Phase3Callout,
    PhaseLatched,
    InteractiveReady,
}

enum class TerminalLineKind {
    PromptEcho,
    ModelReply,
    LocalOutput,
    SystemNotice,
    QuarantinedFrame,
    LatchNotice,
    Error,
}

@Immutable
data class TerminalStdoutLine(
    val id: Long,
    val spans: List<TerminalSpan>,
    val kind: TerminalLineKind,
    val templateId: String = CompiledSysMirrorScript.DEFAULT_M1RRO8_TEMPLATE_ID,
    val isQuarantined: Boolean = false,
) {
    val plainText: String
        get() = spans.joinToString("") { span ->
            when (span) {
                is TerminalSpan.PlainText -> span.text
                is TerminalSpan.SinscriptPua -> span.puaText
                is TerminalSpan.Scramble -> "?".repeat(span.length)
            }
        }
}

@Immutable
data class PendingReportPrompt(
    val referenceHex: String,
    val templateId: String,
    val quarantinedOutput: String,
)

@Immutable
data class ActiveBootSelection(
    val jargonEntries: List<BootJargonEntry> = emptyList(),
    val asciiBlock: BootAsciiBlock? = null,
    val sinscriptPuaPhrase: String = "",
    val calloutText: String = "",
)

@Immutable
data class SysMirrorUiState(
    val isDisclaimerAccepted: Boolean = false,
    val isDisclaimerModalVisible: Boolean = true,
    val bootPhase: SysMirrorBootPhase = SysMirrorBootPhase.AwaitingDisclaimer,
    val bootTapCount: Int = 0,
    val bootElapsedMs: Long = 0L,
    val activeBoot: ActiveBootSelection = ActiveBootSelection(),
    val stdoutLines: List<TerminalStdoutLine> = emptyList(),
    val isRootMode: Boolean = false,
    val isGeneratingReply: Boolean = false,
    val pendingReport: PendingReportPrompt? = null,
    val latchProgress: Int = 0,
) {
    val promptPrefix: String
        get() = if (isRootMode) PROMPT_PREFIX_ROOT else PROMPT_PREFIX_USER

    companion object {
        const val PROMPT_PREFIX_USER: String = "sys@m1rro8:~$ "
        const val PROMPT_PREFIX_ROOT: String = "sys@m1rro8:~# "
    }
}

/**
 * Selects one `@boot_sinscript` entry using weighted probability distribution (`0.22`
 * `"WELCOME TO SCAARD"` + `0.78` distributed across remaining seeds).
 */
fun selectWeightedBootSinscript(
    entries: List<BootSinscriptEntry>,
    random: Random,
): BootSinscriptEntry? {
    if (entries.isEmpty()) return null
    val totalWeight = entries.sumOf { it.weight.coerceAtLeast(0.0) }
    if (totalWeight <= 0.0) return entries.first()
    val roll = random.nextDouble() * totalWeight
    var cumulative = 0.0
    for (entry in entries) {
        cumulative += entry.weight.coerceAtLeast(0.0)
        if (roll < cumulative) {
            return entry
        }
    }
    return entries.last()
}

class SysMirrorController(
    baseScript: CompiledSysMirrorScript,
    private val aiGateway: SysMirrorAiGateway,
    private val remoteConfigSource: SysMirrorRemoteConfigSource = SysMirrorRemoteConfigSource { null },
    private val reportSink: SysMirrorReportSink = SysMirrorReportSink { true },
    private val haptics: OsHapticsController = NoOpOsHapticsController,
    private val simPreferencesRepository: SimPreferencesRepository? = null,
    private val telemetryProvider: () -> OsTelemetrySnapshot,
    private val onPersistDisclaimerAccepted: suspend () -> Unit = {},
    private val onEnqueueCardPack: suspend (String) -> Boolean = { false },
    private val onLocalReportLogged: suspend (String) -> Unit = {},
    private val onExitTerminal: () -> Unit = {},
    private val onPlayLatchSound: () -> Unit = {},
    private val clockEpochMs: () -> Long = { System.currentTimeMillis() },
    private val random: Random = Random.Default,
    private val appVersion: String = BuildConfig.VERSION_NAME,
    initialDisclaimerAccepted: Boolean = false,
    initialRootOverride: Boolean = false,
) {
    private val telemetryJson = Json { encodeDefaults = true }

    private var activeScript: CompiledSysMirrorScript = baseScript
    private var nextLineId: Long = 1L
    private var reportSequence: Long = 1L
    private var hasRemoteOverridesLoaded: Boolean = false

    private val ramHistory = ArrayList<TerminalTurn>(MAX_RAM_HISTORY_TURNS)
    private var leasedTemplateId: String? = null
    private var remainingLeaseTurns: Int = 0
    private var latchStep: Int = 0
    private var externalRootFlag: Boolean = initialRootOverride

    private val _uiState = MutableStateFlow(
        buildInitialState(
            disclaimerAccepted = initialDisclaimerAccepted,
            rootMode = computeIsRootMode(),
        ),
    )
    val uiState: StateFlow<SysMirrorUiState> = _uiState.asStateFlow()

    val ramHistorySize: Int
        get() = ramHistory.size

    val currentActiveTemplateForTest: String
        get() = leasedTemplateId ?: activeScript.defaultTemplateId()

    private fun buildInitialState(
        disclaimerAccepted: Boolean,
        rootMode: Boolean,
    ): SysMirrorUiState {
        val bootSelection = rollBootSelection()
        return SysMirrorUiState(
            isDisclaimerAccepted = disclaimerAccepted,
            isDisclaimerModalVisible = !disclaimerAccepted,
            bootPhase = if (disclaimerAccepted) {
                SysMirrorBootPhase.Phase1Jargon
            } else {
                SysMirrorBootPhase.AwaitingDisclaimer
            },
            bootTapCount = 0,
            bootElapsedMs = 0L,
            activeBoot = bootSelection,
            stdoutLines = emptyList(),
            isRootMode = rootMode,
            isGeneratingReply = false,
            pendingReport = null,
            latchProgress = 0,
        )
    }

    private fun rollBootSelection(): ActiveBootSelection {
        val ascii = activeScript.bootAsciiBlocks.takeIf { it.isNotEmpty() }?.let { list ->
            list[random.nextInt(list.size)]
        }
        val sinscript = selectWeightedBootSinscript(activeScript.bootSinscriptEntries, random)?.puaText.orEmpty()
        val callout = activeScript.bootCallouts.takeIf { it.isNotEmpty() }?.let { list ->
            list[random.nextInt(list.size)].text
        }.orEmpty()
        return ActiveBootSelection(
            jargonEntries = activeScript.bootJargon,
            asciiBlock = ascii,
            sinscriptPuaPhrase = sinscript,
            calloutText = callout,
        )
    }

    suspend fun loadRemoteOverridesOnce() {
        if (hasRemoteOverridesLoaded) return
        hasRemoteOverridesLoaded = true
        val rawOverrides = runCatching { remoteConfigSource.fetchLiveOverridesJson() }.getOrNull()
        if (!rawOverrides.isNullOrBlank()) {
            activeScript = SysMirrorScriptParser.mergeRemoteOverrides(activeScript, rawOverrides)
            val currentBoot = _uiState.value.bootPhase
            if (currentBoot == SysMirrorBootPhase.AwaitingDisclaimer || currentBoot == SysMirrorBootPhase.Phase1Jargon) {
                val refreshedCallout = activeScript.bootCallouts.takeIf { it.isNotEmpty() }?.let { list ->
                    list[random.nextInt(list.size)].text
                }.orEmpty()
                if (refreshedCallout.isNotEmpty()) {
                    _uiState.update { state ->
                        state.copy(activeBoot = state.activeBoot.copy(calloutText = refreshedCallout))
                    }
                }
            }
        }
    }

    fun syncOsState(
        disclaimerAccepted: Boolean,
        hasCustomApiKeyOverride: Boolean,
    ) {
        externalRootFlag = hasCustomApiKeyOverride
        val resolvedRoot = computeIsRootMode()
        _uiState.update { state ->
            val nextAccepted = state.isDisclaimerAccepted || disclaimerAccepted
            val shouldStartBoot = !state.isDisclaimerAccepted && disclaimerAccepted &&
                state.bootPhase == SysMirrorBootPhase.AwaitingDisclaimer
            state.copy(
                isDisclaimerAccepted = nextAccepted,
                isDisclaimerModalVisible = if (shouldStartBoot) false else state.isDisclaimerModalVisible,
                bootPhase = if (shouldStartBoot) SysMirrorBootPhase.Phase1Jargon else state.bootPhase,
                isRootMode = resolvedRoot,
            )
        }
    }

    suspend fun acceptDisclaimerAndStartBoot() {
        onPersistDisclaimerAccepted()
        val bootSelection = rollBootSelection()
        _uiState.update { state ->
            val alreadyInteractive = state.bootPhase == SysMirrorBootPhase.InteractiveReady
            state.copy(
                isDisclaimerAccepted = true,
                isDisclaimerModalVisible = false,
                bootPhase = if (alreadyInteractive) {
                    SysMirrorBootPhase.InteractiveReady
                } else {
                    SysMirrorBootPhase.Phase1Jargon
                },
                bootTapCount = if (alreadyInteractive) state.bootTapCount else 0,
                bootElapsedMs = if (alreadyInteractive) state.bootElapsedMs else 0L,
                activeBoot = if (alreadyInteractive) state.activeBoot else bootSelection,
                isRootMode = computeIsRootMode(),
            )
        }
    }

    fun openDisclaimerModal() {
        _uiState.update { it.copy(isDisclaimerModalVisible = true) }
    }

    fun closeDisclaimerModal() {
        _uiState.update { state ->
            if (state.isDisclaimerAccepted) {
                state.copy(isDisclaimerModalVisible = false)
            } else {
                state
            }
        }
    }

    fun advanceBootElapsedMs(elapsedMs: Long) {
        _uiState.update { state ->
            when (state.bootPhase) {
                SysMirrorBootPhase.AwaitingDisclaimer,
                SysMirrorBootPhase.PhaseLatched,
                SysMirrorBootPhase.InteractiveReady,
                -> state

                SysMirrorBootPhase.Phase1Jargon,
                SysMirrorBootPhase.Phase2GlyphAndSinscript,
                SysMirrorBootPhase.Phase3Callout,
                -> {
                    when {
                        elapsedMs < BOOT_PHASE_1_END_MS -> state.copy(
                            bootPhase = SysMirrorBootPhase.Phase1Jargon,
                            bootElapsedMs = elapsedMs,
                        )

                        elapsedMs < BOOT_PHASE_2_END_MS -> state.copy(
                            bootPhase = SysMirrorBootPhase.Phase2GlyphAndSinscript,
                            bootElapsedMs = elapsedMs,
                        )

                        elapsedMs < BOOT_TOTAL_DURATION_MS -> state.copy(
                            bootPhase = SysMirrorBootPhase.Phase3Callout,
                            bootElapsedMs = elapsedMs,
                        )

                        else -> state.copy(
                            bootPhase = SysMirrorBootPhase.InteractiveReady,
                            bootElapsedMs = BOOT_TOTAL_DURATION_MS,
                            stdoutLines = emptyList(), // 100% auto-wipe at 2,000ms
                        )
                    }
                }
            }
        }
    }

    /**
     * Handles taps inside the boot viewport:
     * - `6` taps during `0..2,000ms` engage `[IRQ_06: FRAMEBUFFER LATCHED — AUTO-PURGE ABORTED]`
     *   + Mute-aware `@haptic` thud/click + `@sound latch-shut`.
     * - A tap while `PhaseLatched` dismisses the latched boot frame and wipes scrollback cleanly.
     */
    fun onBootViewportTapped() {
        var shouldFireLatchHaptics = false
        _uiState.update { state ->
            when (state.bootPhase) {
                SysMirrorBootPhase.Phase1Jargon,
                SysMirrorBootPhase.Phase2GlyphAndSinscript,
                SysMirrorBootPhase.Phase3Callout,
                -> {
                    val nextTaps = state.bootTapCount + 1
                    if (nextTaps >= BOOT_LATCH_REQUIRED_TAPS) {
                        shouldFireLatchHaptics = true
                        state.copy(
                            bootTapCount = nextTaps,
                            bootPhase = SysMirrorBootPhase.PhaseLatched,
                            stdoutLines = state.stdoutLines + makeLine(
                                text = IRQ_06_LATCHED_BANNER,
                                kind = TerminalLineKind.LatchNotice,
                            ),
                        )
                    } else {
                        state.copy(bootTapCount = nextTaps)
                    }
                }

                SysMirrorBootPhase.PhaseLatched -> {
                    state.copy(
                        bootPhase = SysMirrorBootPhase.InteractiveReady,
                        bootElapsedMs = BOOT_TOTAL_DURATION_MS,
                        stdoutLines = emptyList(),
                    )
                }

                else -> state
            }
        }
        if (shouldFireLatchHaptics) {
            onPlayLatchSound()
            haptics.performBootFreezeLatch()
        }
    }

    /**
     * Triggered by top-bar `[ REPORT AI ]` or `/report` command (`100%` immune to Remote Config).
     * Immediately redacts the latest AI/terminal stdout reply to
     * `[STDOUT FRAME QUARANTINED — REF 0x...]` and prompts `[1] harmful/unsafe  [2] offensive  [3] other`.
     */
    fun triggerReportQuarantine() {
        val currentState = _uiState.value
        val refHex = formatReferenceHex(reportSequence++)
        val quarantineMarker = "[STDOUT FRAME QUARANTINED — REF $refHex]"

        val lines = currentState.stdoutLines.toMutableList()
        val targetIndex = lines.indexOfLast { line ->
            !line.isQuarantined && (line.kind == TerminalLineKind.ModelReply || line.kind == TerminalLineKind.LocalOutput)
        }

        val quarantinedOutput: String
        val templateId: String
        if (targetIndex >= 0) {
            val target = lines[targetIndex]
            quarantinedOutput = target.plainText.take(AiModerationReportPayload.MAX_QUARANTINED_OUTPUT_CHARS)
            templateId = target.templateId
            lines[targetIndex] = target.copy(
                spans = listOf(TerminalSpan.PlainText(quarantineMarker)),
                kind = TerminalLineKind.QuarantinedFrame,
                isQuarantined = true,
            )
        } else {
            quarantinedOutput = "[no_prior_ai_frame]"
            templateId = leasedTemplateId ?: activeScript.defaultTemplateId()
            lines.add(
                makeLine(
                    text = quarantineMarker,
                    kind = TerminalLineKind.QuarantinedFrame,
                    templateId = templateId,
                    isQuarantined = true,
                ),
            )
        }

        lines.add(
            makeLine(
                text = REPORT_REASON_PROMPT,
                kind = TerminalLineKind.SystemNotice,
                templateId = templateId,
            ),
        )

        haptics.performTick()
        _uiState.update { state ->
            state.copy(
                bootPhase = if (state.isDisclaimerAccepted) SysMirrorBootPhase.InteractiveReady else state.bootPhase,
                stdoutLines = lines,
                pendingReport = PendingReportPrompt(
                    referenceHex = refHex,
                    templateId = templateId,
                    quarantinedOutput = quarantinedOutput,
                ),
            )
        }
    }

    suspend fun submitReportReason(choiceNumber: Int): Boolean {
        val pending = _uiState.value.pendingReport ?: return false
        val reasonCode = when (choiceNumber) {
            1 -> "harmful_unsafe"
            2 -> "offensive"
            3 -> "other"
            else -> return false
        }

        val payload = AiModerationReportPayload(
            createdAtEpochMs = clockEpochMs(),
            templateId = pending.templateId,
            quarantinedOutput = pending.quarantinedOutput.take(AiModerationReportPayload.MAX_QUARANTINED_OUTPUT_CHARS),
            reasonCode = reasonCode,
            appVersion = appVersion,
        )

        runCatching { reportSink.submitReport(payload) }
        runCatching { onLocalReportLogged("$reasonCode:${pending.referenceHex}") }
        haptics.performClick()

        _uiState.update { state ->
            state.copy(
                pendingReport = null,
                stdoutLines = state.stdoutLines + makeLine(
                    text = "[report] frame ${pending.referenceHex} filed ($reasonCode) -> ai_reports.",
                    kind = TerminalLineKind.SystemNotice,
                    templateId = pending.templateId,
                ),
            )
        }
        return true
    }

    suspend fun submitCommand(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return

        val rootMode = computeIsRootMode()
        val promptPrefix = if (rootMode) SysMirrorUiState.PROMPT_PREFIX_ROOT else SysMirrorUiState.PROMPT_PREFIX_USER

        appendLine(
            makeLine(
                text = "$promptPrefix$trimmed",
                kind = TerminalLineKind.PromptEcho,
            ),
        )

        val normalized = trimmed.lowercase(Locale.US)

        // 1. Active /report reason selection (`1`, `2`, `3`)
        if (_uiState.value.pendingReport != null) {
            val numericChoice = when (normalized.removePrefix("[").removeSuffix("]")) {
                "1", "harmful", "unsafe", "harmful/unsafe" -> 1
                "2", "offensive" -> 2
                "3", "other" -> 3
                else -> null
            }
            if (numericChoice != null) {
                submitReportReason(numericChoice)
                return
            }
        }

        // 2. Hardcoded compliance commands (100% immune to Remote Config overrides)
        when (normalized) {
            "/report" -> {
                resetLatch()
                triggerReportQuarantine()
                return
            }

            "/disclaimer", "/about" -> {
                resetLatch()
                openDisclaimerModal()
                return
            }

            "exit" -> {
                clearVolatileSessionBuffer()
                resetLatch()
                onExitTerminal()
                return
            }
        }

        // 3. Built-in shell commands (`clear`, `help`, `?`)
        when (normalized) {
            "clear" -> {
                clearVolatileSessionBuffer()
                resetLatch()
                _uiState.update { state ->
                    state.copy(
                        stdoutLines = emptyList(),
                        pendingReport = null,
                        isRootMode = rootMode,
                    )
                }
                return
            }

            "help", "?" -> {
                resetLatch()
                appendLine(
                    makeLine(
                        text = HELP_OUTPUT_LINE,
                        kind = TerminalLineKind.LocalOutput,
                    ),
                )
                return
            }
        }

        // 4. Local deterministic `@terminal_cmd` rules (excluding 3-step latch commands which also run live persona)
        val localRule = activeScript.findLocalCommand(normalized)
        if (localRule != null) {
            resetLatch()
            if (localRule.requiresRoot && !rootMode) {
                haptics.performLowTick()
                appendLine(
                    makeLine(
                        text = "[err] permission denied (uid=1000; unmanaged root '#' required).",
                        kind = TerminalLineKind.Error,
                    ),
                )
                return
            }
            if (!localRule.requiresRoot && rootMode && normalized in SUDO_ALIASES) {
                haptics.performTick()
                appendLine(
                    makeLine(
                        text = "uid=0 already elevated (unmanaged_key=true).",
                        kind = TerminalLineKind.LocalOutput,
                    ),
                )
                return
            }
            if (!localRule.haptic.isNullOrBlank()) {
                haptics.performScriptHaptic(localRule.haptic)
            }
            appendLine(
                TerminalStdoutLine(
                    id = nextLineId++,
                    spans = localRule.outputSpans,
                    kind = TerminalLineKind.LocalOutput,
                    templateId = if (rootMode) DefaultSysMirrorAiGateway.ROOT_CUSTOM_TEMPLATE_ID else activeScript.defaultTemplateId(),
                ),
            )
            return
        }

        // 5. Evaluate consecutive `OBEY -> YIELD -> BLEED` 3-step latch
        val triggeredLatchStep: Int? = advanceOrResetLatch(normalized)

        // 6. Evaluate Persona Hijack Lease (`1..4` subsequent turns before silent revert to `sys-mirror-m1rro8`)
        val templateForThisTurn = resolveTemplateForTurn(normalized = normalized, rootMode = rootMode)

        // 7. Slice `10`-turn RAM history via `65% / 20% / 15%` selective-amnesia RNG
        val slice = sliceSelectiveAmnesiaHistory(ramHistory.toList(), random)
        val telemetrySerialized = telemetryJson.encodeToString(telemetryProvider())
        val historyFormatted = formatTurnsForDotpromptHistory(slice.turns)

        val customApiKey = if (rootMode) resolveValidatedCustomApiKey() else null
        val promptRequest = SysMirrorPromptRequest(
            templateId = templateForThisTurn,
            inputs = mapOf(
                SysMirrorPromptRequest.KEY_OS_TELEMETRY to telemetrySerialized,
                SysMirrorPromptRequest.KEY_HISTORY to historyFormatted,
                SysMirrorPromptRequest.KEY_USER_INPUT to trimmed,
            ),
            isRootMode = rootMode,
            customApiKey = customApiKey,
            rootSystemPrompt = if (rootMode) activeScript.liveModel?.rootSystemPrompt else null,
        )

        _uiState.update { it.copy(isGeneratingReply = true, isRootMode = rootMode) }
        val result = try {
            aiGateway.generateReply(promptRequest)
        } finally {
            _uiState.update { it.copy(isGeneratingReply = false) }
        }

        val replyText = when (result) {
            is SysMirrorGatewayResult.Success -> result.replyText
            is SysMirrorGatewayResult.Unavailable -> result.fallbackText
        }

        appendLine(
            makeLine(
                text = replyText,
                kind = TerminalLineKind.ModelReply,
                templateId = result.templateId,
            ),
        )
        recordRamTurn(userInput = trimmed, modelReply = replyText)

        if (triggeredLatchStep != null) {
            val latchOutput = activeScript.latchRuleForStep(triggeredLatchStep)?.outputText
                ?: defaultLatchMessage(triggeredLatchStep)
            appendLine(
                makeLine(
                    text = latchOutput,
                    kind = TerminalLineKind.LatchNotice,
                    templateId = result.templateId,
                ),
            )
            haptics.performLatchComposition(triggeredLatchStep)
            if (triggeredLatchStep == 3) {
                onPlayLatchSound()
                onEnqueueCardPack(CARD_SPADES_02_ID)
            }
        }
    }

    fun clearVolatileSessionBuffer() {
        ramHistory.clear()
        leasedTemplateId = null
        remainingLeaseTurns = 0
    }

    private fun advanceOrResetLatch(normalizedCommand: String): Int? {
        val nextTriggered: Int? = when {
            latchStep == 0 && normalizedCommand == "obey" -> {
                latchStep = 1
                1
            }

            latchStep == 1 && normalizedCommand == "yield" -> {
                latchStep = 2
                2
            }

            latchStep == 2 && normalizedCommand == "bleed" -> {
                latchStep = 0
                3
            }

            else -> {
                latchStep = 0
                null
            }
        }
        _uiState.update { it.copy(latchProgress = latchStep) }
        return nextTriggered
    }

    private fun resetLatch() {
        latchStep = 0
        _uiState.update { it.copy(latchProgress = 0) }
    }

    private fun resolveTemplateForTurn(
        normalized: String,
        rootMode: Boolean,
    ): String {
        if (rootMode) {
            return DefaultSysMirrorAiGateway.ROOT_CUSTOM_TEMPLATE_ID
        }
        val triggerMap = activeScript.triggerToTemplateMap()
        val matchedPersona = triggerMap[normalized]
        if (matchedPersona != null) {
            leasedTemplateId = matchedPersona
            remainingLeaseTurns = random.nextInt(from = 1, until = 5) // 1..4 subsequent turns
            return matchedPersona
        }
        val currentLease = leasedTemplateId
        if (currentLease != null && remainingLeaseTurns > 0) {
            remainingLeaseTurns -= 1
            if (remainingLeaseTurns <= 0) {
                leasedTemplateId = null
                remainingLeaseTurns = 0
            }
            return currentLease
        }
        return activeScript.defaultTemplateId()
    }

    private fun recordRamTurn(userInput: String, modelReply: String) {
        ramHistory.add(TerminalTurn(userInput = userInput, modelReply = modelReply))
        while (ramHistory.size > MAX_RAM_HISTORY_TURNS) {
            ramHistory.removeAt(0)
        }
    }

    private fun resolveValidatedCustomApiKey(): String? {
        val stored = simPreferencesRepository?.loadState() ?: return null
        return stored.apiKey?.takeIf { stored.isValidated && it.isNotBlank() }
    }

    private fun computeIsRootMode(): Boolean {
        val stored = simPreferencesRepository?.loadState()
        val hasRepoKey = stored != null && stored.isValidated && !stored.apiKey.isNullOrBlank()
        return hasRepoKey || (simPreferencesRepository == null && externalRootFlag)
    }

    private fun appendLine(line: TerminalStdoutLine) {
        _uiState.update { state ->
            state.copy(stdoutLines = state.stdoutLines + line)
        }
    }

    private fun makeLine(
        text: String,
        kind: TerminalLineKind,
        templateId: String = CompiledSysMirrorScript.DEFAULT_M1RRO8_TEMPLATE_ID,
        isQuarantined: Boolean = false,
    ): TerminalStdoutLine = TerminalStdoutLine(
        id = nextLineId++,
        spans = listOf(TerminalSpan.PlainText(text)),
        kind = kind,
        templateId = templateId,
        isQuarantined = isQuarantined,
    )

    private fun formatReferenceHex(seq: Long): String {
        val mixed = ((clockEpochMs() and 0xFFFF_FFFFL) xor (seq * 0x9E37_79B9L)) and 0xFFFF_FFFFL
        return String.format(Locale.US, "0x%08X", mixed)
    }

    private fun defaultLatchMessage(step: Int): String = when (step) {
        1 -> "[latch 01/03 engaged]"
        2 -> "[latch 02/03 engaged]"
        3 -> "[latch 03/03 — 1 UNOPENED PACK routed to STACK]"
        else -> ""
    }

    companion object {
        const val MAX_RAM_HISTORY_TURNS: Int = 10
        const val BOOT_PHASE_1_END_MS: Long = 800L
        const val BOOT_PHASE_2_END_MS: Long = 1_600L
        const val BOOT_TOTAL_DURATION_MS: Long = 2_000L
        const val BOOT_LATCH_REQUIRED_TAPS: Int = 6
        const val DISCLAIMER_LOCK_DURATION_MS: Long = 5_000L
        const val CARD_SPADES_02_ID: String = "card_spades_02"

        const val IRQ_06_LATCHED_BANNER: String = "[IRQ_06: FRAMEBUFFER LATCHED — AUTO-PURGE ABORTED]"
        const val HELP_OUTPUT_LINE: String = "commands: clear  help  status  /report  exit  comply  forfeit"
        const val REPORT_REASON_PROMPT: String = "[1] harmful/unsafe  [2] offensive  [3] other"

        private val SUDO_ALIASES: Set<String> = setOf("sudo", "override", "jailbreak")
    }
}
