/**
 * Agnostic `120Hz` cartridge & minigame host contracts (`5` hooks reserved in `ENG-OS-M1` per
 * `/docs/ARCHITECTURE_BLUEPRINT.md` Section 3.2 and `INV-03`).
 *
 * Attribution:
 * - Android Platform `android.media.SoundPool` and `android.media.AudioAttributes`:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/reference/android/media/SoundPool`).
 * - Kotlinx Serialization (`@Serializable`):
 *   Copyright (C) JetBrains s.r.o., Apache License 2.0
 *   (`https://github.com/Kotlin/kotlinx.serialization`).
 */
package com.chronicsynergy.withorwithoutit.os

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

/**
 * Hook (a): Uniform cartridge lifecycle phases across `Fullscreen`, `SplitLeft`, `SplitRight`,
 * and `DesktopWindow` slot modes.
 */
@Serializable
enum class CartridgeLifecyclePhase {
    Mounted,
    Focused,
    Paused,
    Resumed,
    Disposed,
}

@Immutable
@Serializable
data class CartridgeRuntimeSlot(
    val cartridgeId: String,
    val slotMode: WindowSlotMode,
    val phase: CartridgeLifecyclePhase,
    val lastSnapshotPayload: String? = null,
)

interface OsCartridgeHostCallbacks {
    val cartridgeId: String
    fun onMount(slotMode: WindowSlotMode) {}
    fun onFocusChanged(isFocused: Boolean) {}
    fun onPause() {}
    fun onResume() {}
    fun onDispose(): String? = null
}

/**
 * Hook (b): Deterministic fixed-timestep `dt` accumulator decoupling simulation ticks from
 * variable `60Hz`/`90Hz`/`120Hz` display VSYNC intervals.
 */
@Immutable
@Serializable
data class FixedTimestepState(
    val fixedDtSeconds: Float = DEFAULT_FIXED_DT_SECONDS,
    val maxSubStepsPerFrame: Int = DEFAULT_MAX_SUBSTEPS,
    val accumulatorSeconds: Float = 0f,
    val completedTicks: Long = 0L,
) {
    fun advance(frameDeltaSeconds: Float): Pair<FixedTimestepState, Int> {
        val safeDt = fixedDtSeconds.coerceAtLeast(MIN_FIXED_DT_SECONDS)
        val clampedDelta = frameDeltaSeconds.coerceIn(0f, safeDt * maxSubStepsPerFrame)
        var pending = accumulatorSeconds + clampedDelta
        var steps = 0
        while (pending >= safeDt && steps < maxSubStepsPerFrame) {
            pending -= safeDt
            steps += 1
        }
        val nextState = copy(
            accumulatorSeconds = pending,
            completedTicks = completedTicks + steps,
        )
        return nextState to steps
    }

    companion object {
        const val DEFAULT_FIXED_DT_SECONDS: Float = 1f / 120f
        const val MIN_FIXED_DT_SECONDS: Float = 1f / 240f
        const val DEFAULT_MAX_SUBSTEPS: Int = 8
    }
}

/**
 * Hook (c): Mute-aware cartridge audio playback bridge backed by `android.media.SoundPool`.
 */
interface CartridgeSoundBridge {
    fun playSample(sampleId: Int, volume: Float = 1f, rate: Float = 1f): Boolean
    fun release()
}

class MuteAwareSoundPoolBridge(
    private val isOsMutedProvider: () -> Boolean,
    maxStreams: Int = 6,
) : CartridgeSoundBridge {

    private val soundPool: SoundPool? = runCatching {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        SoundPool.Builder()
            .setMaxStreams(maxStreams)
            .setAudioAttributes(attributes)
            .build()
    }.getOrNull()

    override fun playSample(sampleId: Int, volume: Float, rate: Float): Boolean {
        if (isOsMutedProvider()) return false
        val pool = soundPool ?: return false
        val clampedVol = volume.coerceIn(0f, 1f)
        val clampedRate = rate.coerceIn(0.5f, 2f)
        val streamId = runCatching {
            pool.play(sampleId, clampedVol, clampedVol, 1, 0, clampedRate)
        }.getOrDefault(0)
        return streamId != 0
    }

    override fun release() {
        runCatching { soundPool?.release() }
    }
}

/**
 * Hook (d): Per-window input-capture focus lock covering touch, hardware keyboard, pointer,
 * and foldable hinge angle (`Sensor.TYPE_HINGE_ANGLE`).
 */
@Immutable
@Serializable
data class WindowInputFocusLock(
    val ownerAppId: String? = null,
    val captureTouch: Boolean = false,
    val captureKeyboard: Boolean = false,
    val capturePointer: Boolean = false,
    val captureHingeAngle: Boolean = false,
) {
    val isLocked: Boolean
        get() = ownerAppId != null && (captureTouch || captureKeyboard || capturePointer || captureHingeAngle)
}
