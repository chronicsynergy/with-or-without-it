/**
 * Mute-aware pure haptics engine (`ENG-M3`, `INV-05`, `0` audio asset files) backed by Android
 * `VibratorManager` (`API 31+`) / `Context.getSystemService(Vibrator::class.java)` and
 * `VibrationEffect.Composition` primitives (`PRIMITIVE_CLICK`, `PRIMITIVE_TICK`, `PRIMITIVE_THUD`,
 * `PRIMITIVE_LOW_TICK`) with `VibrationEffect.createOneShot` fallback when hardware primitive
 * support is unavailable.
 *
 * Attribution:
 * - Android Platform `android.os.VibratorManager`, `android.os.Vibrator`,
 *   `android.os.VibrationEffect`, and `android.os.VibrationEffect.Composition`:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/develop/ui/views/haptics/custom-haptic-effects`).
 */
package com.chronicsynergy.withorwithoutit.os

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresApi

enum class HapticPrimitiveType {
    CLICK,
    TICK,
    THUD,
    LOW_TICK,
}

data class HapticPrimitiveStep(
    val primitive: HapticPrimitiveType,
    val scale: Float = 1.0f,
    val delayMs: Int = 0,
)

/**
 * Factory/hardware abstraction wrapping unmockable Android `VibratorManager` / `Vibrator` APIs so
 * `OsHapticsController` stays 100% deterministic in JVM and Robolectric tests.
 */
interface VibratorHardwareAdapter {
    fun hasVibrator(): Boolean
    fun supportsAllPrimitives(primitives: List<HapticPrimitiveType>): Boolean
    fun vibrateComposition(steps: List<HapticPrimitiveStep>): Boolean
    fun vibrateOneShotFallback(durationMs: Long, amplitude: Int): Boolean
}

interface OsHapticsController {
    fun performClick(): Boolean
    fun performTick(): Boolean
    fun performLowTick(): Boolean
    fun performThud(): Boolean
    fun performBootFreezeLatch(): Boolean
    fun performPackRipComplete(): Boolean = performBootFreezeLatch()
    fun performLatchComposition(step: Int): Boolean
    fun performScriptHaptic(pattern: String?): Boolean
}

@RequiresApi(Build.VERSION_CODES.R)
private object Api30VibrationCompositionHelper {
    fun areAllPrimitivesSupported(
        vibrator: Vibrator,
        primitives: List<HapticPrimitiveType>,
    ): Boolean {
        if (primitives.isEmpty()) return false
        for (primitive in primitives) {
            val supported = when (primitive) {
                HapticPrimitiveType.CLICK -> vibrator.areAllPrimitivesSupported(
                    VibrationEffect.Composition.PRIMITIVE_CLICK,
                )
                HapticPrimitiveType.TICK -> vibrator.areAllPrimitivesSupported(
                    VibrationEffect.Composition.PRIMITIVE_TICK,
                )
                HapticPrimitiveType.THUD -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Api31VibrationPrimitiveHelper.isThudSupported(vibrator)
                } else {
                    false
                }
                HapticPrimitiveType.LOW_TICK -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Api31VibrationPrimitiveHelper.isLowTickSupported(vibrator)
                } else {
                    false
                }
            }
            if (!supported) return false
        }
        return true
    }

    fun buildCompositionOrNull(steps: List<HapticPrimitiveStep>): VibrationEffect? {
        if (steps.isEmpty()) return null
        val composition = VibrationEffect.startComposition()
        for (step in steps) {
            val scale = step.scale.coerceIn(0f, 1f)
            val delay = step.delayMs.coerceAtLeast(0)
            when (step.primitive) {
                HapticPrimitiveType.CLICK -> composition.addPrimitive(
                    VibrationEffect.Composition.PRIMITIVE_CLICK,
                    scale,
                    delay,
                )
                HapticPrimitiveType.TICK -> composition.addPrimitive(
                    VibrationEffect.Composition.PRIMITIVE_TICK,
                    scale,
                    delay,
                )
                HapticPrimitiveType.THUD -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Api31VibrationPrimitiveHelper.addThud(composition, scale, delay)
                } else {
                    return null
                }
                HapticPrimitiveType.LOW_TICK -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Api31VibrationPrimitiveHelper.addLowTick(composition, scale, delay)
                } else {
                    return null
                }
            }
        }
        return composition.compose()
    }
}

@RequiresApi(Build.VERSION_CODES.S)
private object Api31VibrationPrimitiveHelper {
    fun resolveDefaultVibrator(context: Context): Vibrator? =
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator

    fun isThudSupported(vibrator: Vibrator): Boolean =
        vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_THUD)

    fun isLowTickSupported(vibrator: Vibrator): Boolean =
        vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_LOW_TICK)

    fun addThud(composition: VibrationEffect.Composition, scale: Float, delayMs: Int) {
        composition.addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, scale, delayMs)
    }

    fun addLowTick(composition: VibrationEffect.Composition, scale: Float, delayMs: Int) {
        composition.addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, scale, delayMs)
    }
}

class AndroidVibratorHardwareAdapter(
    context: Context,
) : VibratorHardwareAdapter {

    private val appContext = context.applicationContext

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Api31VibrationPrimitiveHelper.resolveDefaultVibrator(appContext)
        } else {
            appContext.getSystemService(Vibrator::class.java)
        }
    }

    override fun hasVibrator(): Boolean = runCatching {
        vibrator?.hasVibrator() == true
    }.getOrDefault(false)

    override fun supportsAllPrimitives(primitives: List<HapticPrimitiveType>): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false
        val vib = vibrator ?: return false
        return runCatching {
            vib.hasVibrator() && Api30VibrationCompositionHelper.areAllPrimitivesSupported(vib, primitives)
        }.getOrDefault(false)
    }

    override fun vibrateComposition(steps: List<HapticPrimitiveStep>): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false
        val vib = vibrator ?: return false
        return runCatching {
            if (!vib.hasVibrator()) return@runCatching false
            val effect = Api30VibrationCompositionHelper.buildCompositionOrNull(steps)
                ?: return@runCatching false
            vib.vibrate(effect)
            true
        }.getOrDefault(false)
    }

    override fun vibrateOneShotFallback(durationMs: Long, amplitude: Int): Boolean {
        val vib = vibrator ?: return false
        return runCatching {
            if (!vib.hasVibrator()) return@runCatching false
            val clampedDuration = durationMs.coerceAtLeast(1L)
            val clampedAmplitude = amplitude.coerceIn(1, 255)
            vib.vibrate(VibrationEffect.createOneShot(clampedDuration, clampedAmplitude))
            true
        }.getOrDefault(false)
    }
}

class DefaultOsHapticsController(
    private val isMutedProvider: () -> Boolean,
    private val hardware: VibratorHardwareAdapter,
) : OsHapticsController {

    constructor(
        context: Context,
        isMutedProvider: () -> Boolean,
    ) : this(
        isMutedProvider = isMutedProvider,
        hardware = AndroidVibratorHardwareAdapter(context),
    )

    override fun performClick(): Boolean = playPattern(
        steps = listOf(HapticPrimitiveStep(HapticPrimitiveType.CLICK, scale = 0.85f, delayMs = 0)),
        fallbackDurationMs = 14L,
        fallbackAmplitude = 140,
    )

    override fun performTick(): Boolean = playPattern(
        steps = listOf(HapticPrimitiveStep(HapticPrimitiveType.TICK, scale = 0.72f, delayMs = 0)),
        fallbackDurationMs = 10L,
        fallbackAmplitude = 95,
    )

    override fun performLowTick(): Boolean = playPattern(
        steps = listOf(HapticPrimitiveStep(HapticPrimitiveType.LOW_TICK, scale = 0.65f, delayMs = 0)),
        fallbackDurationMs = 12L,
        fallbackAmplitude = 72,
    )

    override fun performThud(): Boolean = playPattern(
        steps = listOf(HapticPrimitiveStep(HapticPrimitiveType.THUD, scale = 0.92f, delayMs = 0)),
        fallbackDurationMs = 26L,
        fallbackAmplitude = 190,
    )

    override fun performBootFreezeLatch(): Boolean = playPattern(
        steps = listOf(
            HapticPrimitiveStep(HapticPrimitiveType.THUD, scale = 1.0f, delayMs = 0),
            HapticPrimitiveStep(HapticPrimitiveType.CLICK, scale = 0.92f, delayMs = 36),
        ),
        fallbackDurationMs = 34L,
        fallbackAmplitude = 215,
    )

    override fun performPackRipComplete(): Boolean = playPattern(
        steps = listOf(
            HapticPrimitiveStep(HapticPrimitiveType.THUD, scale = 1.0f, delayMs = 0),
            HapticPrimitiveStep(HapticPrimitiveType.CLICK, scale = 0.94f, delayMs = 34),
        ),
        fallbackDurationMs = 36L,
        fallbackAmplitude = 220,
    )

    override fun performLatchComposition(step: Int): Boolean = when (step) {
        1 -> playPattern(
            steps = listOf(
                HapticPrimitiveStep(HapticPrimitiveType.TICK, scale = 0.78f, delayMs = 0),
                HapticPrimitiveStep(HapticPrimitiveType.CLICK, scale = 0.85f, delayMs = 28),
            ),
            fallbackDurationMs = 18L,
            fallbackAmplitude = 145,
        )
        2 -> playPattern(
            steps = listOf(
                HapticPrimitiveStep(HapticPrimitiveType.LOW_TICK, scale = 0.80f, delayMs = 0),
                HapticPrimitiveStep(HapticPrimitiveType.TICK, scale = 0.85f, delayMs = 26),
                HapticPrimitiveStep(HapticPrimitiveType.CLICK, scale = 0.90f, delayMs = 32),
            ),
            fallbackDurationMs = 24L,
            fallbackAmplitude = 178,
        )
        3 -> playPattern(
            steps = listOf(
                HapticPrimitiveStep(HapticPrimitiveType.THUD, scale = 1.0f, delayMs = 0),
                HapticPrimitiveStep(HapticPrimitiveType.CLICK, scale = 0.95f, delayMs = 40),
                HapticPrimitiveStep(HapticPrimitiveType.TICK, scale = 0.88f, delayMs = 34),
            ),
            fallbackDurationMs = 40L,
            fallbackAmplitude = 235,
        )
        else -> false
    }

    override fun performScriptHaptic(pattern: String?): Boolean = when (pattern?.trim()?.lowercase()) {
        "pulse" -> playPattern(
            steps = listOf(
                HapticPrimitiveStep(HapticPrimitiveType.CLICK, scale = 0.85f, delayMs = 0),
                HapticPrimitiveStep(HapticPrimitiveType.LOW_TICK, scale = 0.68f, delayMs = 24),
            ),
            fallbackDurationMs = 20L,
            fallbackAmplitude = 150,
        )
        "heartbeat" -> playPattern(
            steps = listOf(
                HapticPrimitiveStep(HapticPrimitiveType.THUD, scale = 0.95f, delayMs = 0),
                HapticPrimitiveStep(HapticPrimitiveType.LOW_TICK, scale = 0.76f, delayMs = 110),
            ),
            fallbackDurationMs = 34L,
            fallbackAmplitude = 195,
        )
        else -> false
    }

    private fun playPattern(
        steps: List<HapticPrimitiveStep>,
        fallbackDurationMs: Long,
        fallbackAmplitude: Int,
    ): Boolean {
        if (isMutedProvider()) return false
        if (!hardware.hasVibrator()) return false
        val primitiveTypes = steps.map { it.primitive }.distinct()
        return if (hardware.supportsAllPrimitives(primitiveTypes)) {
            hardware.vibrateComposition(steps)
        } else {
            hardware.vibrateOneShotFallback(fallbackDurationMs, fallbackAmplitude)
        }
    }
}

object NoOpOsHapticsController : OsHapticsController {
    override fun performClick(): Boolean = false
    override fun performTick(): Boolean = false
    override fun performLowTick(): Boolean = false
    override fun performThud(): Boolean = false
    override fun performBootFreezeLatch(): Boolean = false
    override fun performPackRipComplete(): Boolean = false
    override fun performLatchComposition(step: Int): Boolean = false
    override fun performScriptHaptic(pattern: String?): Boolean = false
}
