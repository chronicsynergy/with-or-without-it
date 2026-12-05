/**
 * Deterministic kinetic cadence, tap-to-advance / hold-to-accelerate progression, Mute-aware
 * `@haptic`/`@sound` trigger controller, and `ArgPersistenceRepository` (`cartridgeFlags["app_01_cursor"]`)
 * bookmark manager for `Micro App 01` (`EndReaderApp`, `ENG-M4`, `INV-02`, `INV-05`, `INV-06`).
 *
 * Attribution:
 * - JetBrains Kotlinx Coroutines `StateFlow` (`org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0`):
 *   Copyright (C) JetBrains s.r.o., Apache License 2.0
 *   (`https://github.com/Kotlin/kotlinx.coroutines`).
 * - Jetpack Compose `@Immutable`:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 */
package com.chronicsynergy.withorwithoutit.reader

import androidx.compose.runtime.Immutable
import com.chronicsynergy.withorwithoutit.os.NoOpOsHapticsController
import com.chronicsynergy.withorwithoutit.os.OsHapticsController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Immutable
data class EndReaderUiState(
    val bundle: CompiledEndReaderBundle = CompiledEndReaderBundle(),
    val activeBlockIndex: Int = 0,
    val revealedChars: Int = 0,
    val pauseRemainingMs: Long = 0L,
    val interruptRemainingMs: Long = 0L,
    val awaitingTapGate: Boolean = false,
    val isHoldingAccelerate: Boolean = false,
    val isScreenShattered: Boolean = false,
    val activeClockText: String? = null,
    val pronounSelections: Map<String, Int> = emptyMap(),
    val expandedPryKeys: Set<String> = emptySet(),
    val isAtEnd: Boolean = false,
) {
    val activeBlock: ReaderBeatBlock?
        get() = bundle.blocks.getOrNull(activeBlockIndex)

    val currentBlockTotalChars: Int
        get() = activeBlock?.totalCharCount ?: 0

    val isCurrentBlockRevealed: Boolean
        get() = !awaitingTapGate && pauseRemainingMs <= 0L && revealedChars >= currentBlockTotalChars

    val hasNextBlock: Boolean
        get() = activeBlockIndex < bundle.blocks.lastIndex

    val needsCadenceLoop: Boolean
        get() {
            if (bundle.blocks.isEmpty() || awaitingTapGate) return false
            if (pauseRemainingMs > 0L) return true
            if (revealedChars < currentBlockTotalChars) return true
            if (interruptRemainingMs > 0L) return true
            return isHoldingAccelerate && hasNextBlock
        }
}

class EndReaderController(
    private val bundle: CompiledEndReaderBundle,
    private val haptics: OsHapticsController = NoOpOsHapticsController,
    private val isMutedProvider: () -> Boolean = { false },
    private val onPlaySoundCue: (String) -> Unit = {},
    private val onPersistCursor: (Int) -> Unit = {},
    initialCursorRaw: String? = null,
) {
    private var charCarryMs: Long = 0L
    private var holdAdvanceCarryMs: Long = 0L
    private var prePauseCuesDispatchedForBlock: Int = -1
    private var postPauseCuesDispatchedForBlock: Int = -1
    private var lastPersistedCursor: Int = -1

    private val _uiState: MutableStateFlow<EndReaderUiState>

    init {
        val parsedCursor = parseClampedCursor(initialCursorRaw)
        val restoredFromBookmark = parsedCursor > 0
        val initialBlock = bundle.blocks.getOrNull(parsedCursor)
        val initialClock = resolveLatestClockUpTo(parsedCursor)

        val seedState = if (initialBlock == null) {
            EndReaderUiState(
                bundle = bundle,
                activeBlockIndex = 0,
                revealedChars = 0,
                isAtEnd = true,
            )
        } else if (restoredFromBookmark) {
            prePauseCuesDispatchedForBlock = parsedCursor
            postPauseCuesDispatchedForBlock = parsedCursor
            lastPersistedCursor = parsedCursor
            EndReaderUiState(
                bundle = bundle,
                activeBlockIndex = parsedCursor,
                revealedChars = initialBlock.totalCharCount,
                pauseRemainingMs = 0L,
                interruptRemainingMs = 0L,
                awaitingTapGate = false,
                isHoldingAccelerate = false,
                isScreenShattered = false,
                activeClockText = initialClock,
                isAtEnd = parsedCursor >= bundle.blocks.lastIndex,
            )
        } else {
            val startInstant = speedMillisForBlock(initialBlock) == 0L
            lastPersistedCursor = 0
            EndReaderUiState(
                bundle = bundle,
                activeBlockIndex = 0,
                revealedChars = if (initialBlock.pauseBeforeMs <= 0L && startInstant) initialBlock.totalCharCount else 0,
                pauseRemainingMs = initialBlock.pauseBeforeMs,
                interruptRemainingMs = if (initialBlock.pauseBeforeMs <= 0L && startInstant) initialBlock.interruptAfterMs else 0L,
                awaitingTapGate = initialBlock.requireTapBefore,
                isHoldingAccelerate = false,
                isScreenShattered = initialBlock.screenEffectBefore == "shatter",
                activeClockText = initialClock,
                isAtEnd = bundle.blocks.size <= 1 && startInstant && initialBlock.pauseBeforeMs <= 0L,
            )
        }

        _uiState = MutableStateFlow(seedState)

        if (!restoredFromBookmark && initialBlock != null && !seedState.awaitingTapGate) {
            dispatchPrePauseCues(initialBlock)
            if (seedState.pauseRemainingMs <= 0L) {
                dispatchPostPauseCues(initialBlock)
            }
        }
    }

    val uiState: StateFlow<EndReaderUiState> = _uiState.asStateFlow()

    fun syncPersistedCursor(rawCursor: String?) {
        if (bundle.blocks.isEmpty()) return
        val parsed = parseClampedCursor(rawCursor)
        val current = _uiState.value
        if (parsed == current.activeBlockIndex || parsed == lastPersistedCursor) {
            return
        }
        val targetBlock = bundle.blocks.getOrNull(parsed) ?: return
        charCarryMs = 0L
        holdAdvanceCarryMs = 0L
        prePauseCuesDispatchedForBlock = parsed
        postPauseCuesDispatchedForBlock = parsed
        lastPersistedCursor = parsed
        _uiState.value = current.copy(
            activeBlockIndex = parsed,
            revealedChars = targetBlock.totalCharCount,
            pauseRemainingMs = 0L,
            interruptRemainingMs = 0L,
            awaitingTapGate = false,
            isHoldingAccelerate = false,
            isScreenShattered = false,
            activeClockText = resolveLatestClockUpTo(parsed),
            isAtEnd = parsed >= bundle.blocks.lastIndex,
        )
    }

    fun setHoldAccelerate(holding: Boolean) {
        val current = _uiState.value
        if (current.isHoldingAccelerate == holding) return
        holdAdvanceCarryMs = 0L
        _uiState.value = current.copy(isHoldingAccelerate = holding)
    }

    fun onTapAdvance() {
        val current = _uiState.value
        val activeBlock = current.activeBlock ?: return

        // 1. Release explicit `@require tap` gate on current block
        if (current.awaitingTapGate) {
            charCarryMs = 0L
            holdAdvanceCarryMs = 0L
            val nextShattered = applyScreenEffect(current.isScreenShattered, activeBlock.screenEffectBefore)
            dispatchPrePauseCues(activeBlock)
            val pauseMs = activeBlock.pauseBeforeMs
            val isInstant = speedMillisForBlock(activeBlock) == 0L
            val nextRevealed = if (pauseMs <= 0L && isInstant) activeBlock.totalCharCount else 0
            val finalShattered = if (pauseMs <= 0L) {
                if (nextRevealed >= activeBlock.totalCharCount) {
                    applyScreenEffect(nextShattered, activeBlock.screenEffectAfter)
                } else {
                    nextShattered
                }
            } else {
                nextShattered
            }
            if (pauseMs <= 0L) {
                dispatchPostPauseCues(activeBlock)
            }
            _uiState.value = current.copy(
                awaitingTapGate = false,
                pauseRemainingMs = pauseMs,
                revealedChars = nextRevealed,
                interruptRemainingMs = if (pauseMs <= 0L && nextRevealed >= activeBlock.totalCharCount) {
                    activeBlock.interruptAfterMs
                } else {
                    0L
                },
                isScreenShattered = finalShattered,
                activeClockText = activeBlock.clockCue ?: current.activeClockText,
                isAtEnd = current.activeBlockIndex >= bundle.blocks.lastIndex && nextRevealed >= activeBlock.totalCharCount,
            )
            return
        }

        // 2. Skip remaining `@pause` beat immediately on tap
        if (current.pauseRemainingMs > 0L) {
            charCarryMs = 0L
            dispatchPostPauseCues(activeBlock)
            val isInstant = speedMillisForBlock(activeBlock) == 0L
            val nextRevealed = if (isInstant) activeBlock.totalCharCount else 0
            val nextShattered = applyScreenEffect(current.isScreenShattered, activeBlock.screenEffectAfter)
            _uiState.value = current.copy(
                pauseRemainingMs = 0L,
                revealedChars = nextRevealed,
                interruptRemainingMs = if (nextRevealed >= activeBlock.totalCharCount) activeBlock.interruptAfterMs else 0L,
                isScreenShattered = nextShattered,
                isAtEnd = current.activeBlockIndex >= bundle.blocks.lastIndex && nextRevealed >= activeBlock.totalCharCount,
            )
            return
        }

        // 3. Snap active block character reveal to 100% if mid-cadence
        if (current.revealedChars < activeBlock.totalCharCount) {
            charCarryMs = 0L
            val nextShattered = applyScreenEffect(current.isScreenShattered, activeBlock.screenEffectAfter)
            _uiState.value = current.copy(
                revealedChars = activeBlock.totalCharCount,
                interruptRemainingMs = activeBlock.interruptAfterMs,
                isScreenShattered = nextShattered,
                isAtEnd = current.activeBlockIndex >= bundle.blocks.lastIndex,
            )
            return
        }

        // 4. Advance to next block and persist bookmark cursor
        advanceToNextBlock()
    }

    fun advanceCadenceByMs(rawDeltaMs: Long) {
        if (rawDeltaMs <= 0L) return
        val current = _uiState.value
        val activeBlock = current.activeBlock ?: return
        if (current.awaitingTapGate) return

        val effectiveDelta = if (current.isHoldingAccelerate) {
            rawDeltaMs * HOLD_ACCELERATION_MULTIPLIER
        } else {
            rawDeltaMs
        }

        // Phase A: Count down `@pause <n>s` beat
        if (current.pauseRemainingMs > 0L) {
            val remaining = (current.pauseRemainingMs - effectiveDelta).coerceAtLeast(0L)
            if (remaining > 0L) {
                _uiState.value = current.copy(pauseRemainingMs = remaining)
                return
            }
            val leftoverDelta = (effectiveDelta - current.pauseRemainingMs).coerceAtLeast(0L)
            // Pause just elapsed -> dispatch post-pause cues and carry any leftover time into reveal
            dispatchPostPauseCues(activeBlock)
            val msPerChar = speedMillisForBlock(activeBlock)
            val nextRevealed = if (msPerChar <= 0L) {
                charCarryMs = 0L
                activeBlock.totalCharCount
            } else if (leftoverDelta > 0L) {
                charCarryMs += leftoverDelta
                val charsToAdd = (charCarryMs / msPerChar).toInt()
                charCarryMs %= msPerChar
                charsToAdd.coerceAtMost(activeBlock.totalCharCount)
            } else {
                0
            }
            val finishedReveal = nextRevealed >= activeBlock.totalCharCount
            val nextShattered = applyScreenEffect(current.isScreenShattered, activeBlock.screenEffectAfter)
            _uiState.value = current.copy(
                pauseRemainingMs = 0L,
                revealedChars = nextRevealed,
                interruptRemainingMs = if (finishedReveal) activeBlock.interruptAfterMs else 0L,
                isScreenShattered = nextShattered,
                isAtEnd = current.activeBlockIndex >= bundle.blocks.lastIndex && finishedReveal,
            )
            return
        }

        // Phase B: Kinetic character-by-character cadence reveal
        if (current.revealedChars < activeBlock.totalCharCount) {
            val msPerChar = speedMillisForBlock(activeBlock)
            val nextRevealed = if (msPerChar <= 0L) {
                charCarryMs = 0L
                activeBlock.totalCharCount
            } else {
                charCarryMs += effectiveDelta
                val charsToAdd = (charCarryMs / msPerChar).toInt()
                if (charsToAdd <= 0) {
                    return
                }
                charCarryMs %= msPerChar
                (current.revealedChars + charsToAdd).coerceAtMost(activeBlock.totalCharCount)
            }
            val finishedReveal = nextRevealed >= activeBlock.totalCharCount
            val nextShattered = if (finishedReveal) {
                applyScreenEffect(current.isScreenShattered, activeBlock.screenEffectAfter)
            } else {
                current.isScreenShattered
            }
            _uiState.value = current.copy(
                revealedChars = nextRevealed,
                interruptRemainingMs = if (finishedReveal) activeBlock.interruptAfterMs else 0L,
                isScreenShattered = nextShattered,
                isAtEnd = current.activeBlockIndex >= bundle.blocks.lastIndex && finishedReveal,
            )
            return
        }

        // Phase C: `@interrupt <n>s` automatic progression into next block
        if (current.interruptRemainingMs > 0L) {
            val remaining = (current.interruptRemainingMs - effectiveDelta).coerceAtLeast(0L)
            if (remaining > 0L) {
                _uiState.value = current.copy(interruptRemainingMs = remaining)
            } else {
                advanceToNextBlock()
            }
            return
        }

        // Phase D: Hold-to-accelerate continuous beat advancement (halts cleanly at `@require tap`)
        if (current.isHoldingAccelerate && current.hasNextBlock) {
            holdAdvanceCarryMs += rawDeltaMs
            if (holdAdvanceCarryMs >= HOLD_AUTO_ADVANCE_BEAT_MS) {
                holdAdvanceCarryMs = 0L
                advanceToNextBlock()
            }
        }
    }

    fun cyclePronoun(spanKey: String, optionCount: Int) {
        if (optionCount <= 1) return
        val current = _uiState.value
        val existing = current.pronounSelections[spanKey] ?: 0
        val next = (existing + 1) % optionCount
        _uiState.value = current.copy(
            pronounSelections = current.pronounSelections + (spanKey to next),
        )
    }

    fun togglePry(spanKey: String) {
        val current = _uiState.value
        val nextSet = if (spanKey in current.expandedPryKeys) {
            current.expandedPryKeys - spanKey
        } else {
            current.expandedPryKeys + spanKey
        }
        _uiState.value = current.copy(expandedPryKeys = nextSet)
    }

    fun resetToStart() {
        val firstBlock = bundle.blocks.firstOrNull()
        charCarryMs = 0L
        holdAdvanceCarryMs = 0L
        prePauseCuesDispatchedForBlock = -1
        postPauseCuesDispatchedForBlock = -1
        persistCursorIfChanged(0, force = true)

        if (firstBlock == null) {
            _uiState.value = EndReaderUiState(bundle = bundle, activeBlockIndex = 0, isAtEnd = true)
            return
        }

        val isInstant = speedMillisForBlock(firstBlock) == 0L
        val awaitingTap = firstBlock.requireTapBefore
        val pauseMs = if (awaitingTap) firstBlock.pauseBeforeMs else firstBlock.pauseBeforeMs
        val initialRevealed = if (!awaitingTap && pauseMs <= 0L && isInstant) firstBlock.totalCharCount else 0
        val initialShattered = if (!awaitingTap) firstBlock.screenEffectBefore == "shatter" else false

        _uiState.value = EndReaderUiState(
            bundle = bundle,
            activeBlockIndex = 0,
            revealedChars = initialRevealed,
            pauseRemainingMs = if (awaitingTap) 0L else pauseMs,
            interruptRemainingMs = if (!awaitingTap && pauseMs <= 0L && initialRevealed >= firstBlock.totalCharCount) {
                firstBlock.interruptAfterMs
            } else {
                0L
            },
            awaitingTapGate = awaitingTap,
            isHoldingAccelerate = false,
            isScreenShattered = initialShattered,
            activeClockText = firstBlock.clockCue,
            pronounSelections = emptyMap(),
            expandedPryKeys = emptySet(),
            isAtEnd = bundle.blocks.size <= 1 && initialRevealed >= firstBlock.totalCharCount,
        )

        if (!awaitingTap) {
            dispatchPrePauseCues(firstBlock)
            if (pauseMs <= 0L) {
                dispatchPostPauseCues(firstBlock)
            }
        }
    }

    private fun advanceToNextBlock() {
        val current = _uiState.value
        val nextIndex = current.activeBlockIndex + 1
        val nextBlock = bundle.blocks.getOrNull(nextIndex) ?: return

        charCarryMs = 0L
        holdAdvanceCarryMs = 0L
        persistCursorIfChanged(nextIndex, force = false)

        if (nextBlock.requireTapBefore) {
            _uiState.value = current.copy(
                activeBlockIndex = nextIndex,
                revealedChars = 0,
                pauseRemainingMs = 0L,
                interruptRemainingMs = 0L,
                awaitingTapGate = true,
                isHoldingAccelerate = false,
                activeClockText = nextBlock.clockCue ?: current.activeClockText,
                isAtEnd = false,
            )
            return
        }

        val pauseMs = nextBlock.pauseBeforeMs
        val isInstant = speedMillisForBlock(nextBlock) == 0L
        val nextShattered = applyScreenEffect(current.isScreenShattered, nextBlock.screenEffectBefore)
        dispatchPrePauseCues(nextBlock)

        val nextRevealed = if (pauseMs <= 0L && isInstant) nextBlock.totalCharCount else 0
        val finalShattered = if (pauseMs <= 0L) {
            dispatchPostPauseCues(nextBlock)
            if (nextRevealed >= nextBlock.totalCharCount) {
                applyScreenEffect(nextShattered, nextBlock.screenEffectAfter)
            } else {
                nextShattered
            }
        } else {
            nextShattered
        }

        _uiState.value = current.copy(
            activeBlockIndex = nextIndex,
            revealedChars = nextRevealed,
            pauseRemainingMs = pauseMs,
            interruptRemainingMs = if (pauseMs <= 0L && nextRevealed >= nextBlock.totalCharCount) {
                nextBlock.interruptAfterMs
            } else {
                0L
            },
            awaitingTapGate = false,
            isScreenShattered = finalShattered,
            activeClockText = nextBlock.clockCue ?: current.activeClockText,
            isAtEnd = nextIndex >= bundle.blocks.lastIndex && pauseMs <= 0L && nextRevealed >= nextBlock.totalCharCount,
        )
    }

    private fun dispatchPrePauseCues(block: ReaderBeatBlock) {
        if (prePauseCuesDispatchedForBlock == block.blockIndex) return
        prePauseCuesDispatchedForBlock = block.blockIndex
        if (!isMutedProvider()) {
            for (pattern in block.prePauseHapticCues) {
                haptics.performScriptHaptic(pattern)
            }
            for (cue in block.prePauseSoundCues) {
                onPlaySoundCue(cue)
            }
        }
    }

    private fun dispatchPostPauseCues(block: ReaderBeatBlock) {
        if (postPauseCuesDispatchedForBlock == block.blockIndex) return
        postPauseCuesDispatchedForBlock = block.blockIndex
        if (!isMutedProvider()) {
            for (pattern in block.postPauseHapticCues) {
                haptics.performScriptHaptic(pattern)
            }
            for (cue in block.postPauseSoundCues) {
                onPlaySoundCue(cue)
            }
        }
    }

    private fun persistCursorIfChanged(index: Int, force: Boolean) {
        if (force || index != lastPersistedCursor) {
            lastPersistedCursor = index
            onPersistCursor(index)
        }
    }

    private fun parseClampedCursor(raw: String?): Int {
        if (bundle.blocks.isEmpty()) return 0
        val parsed = raw?.trim()?.toIntOrNull() ?: 0
        return parsed.coerceIn(0, bundle.blocks.lastIndex)
    }

    private fun speedMillisForBlock(block: ReaderBeatBlock): Long =
        bundle.speakerFor(block.primarySpeakerId).millisPerChar()

    private fun resolveLatestClockUpTo(index: Int): String? {
        var latest: String? = null
        val limit = index.coerceAtMost(bundle.blocks.lastIndex)
        for (i in 0..limit) {
            bundle.blocks[i].clockCue?.let { latest = it }
        }
        return latest
    }

    private fun applyScreenEffect(currentShattered: Boolean, effect: String?): Boolean = when (effect) {
        "shatter" -> true
        "clear" -> false
        else -> currentShattered
    }

    companion object {
        const val CARTRIDGE_FLAG_APP_01_CURSOR: String = "app_01_cursor"
        const val HOLD_ACCELERATION_MULTIPLIER: Long = 4L
        const val HOLD_AUTO_ADVANCE_BEAT_MS: Long = 120L
        const val CADENCE_TICK_MS: Long = 16L
    }
}
