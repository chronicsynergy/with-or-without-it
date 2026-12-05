/**
 * High-refresh display mode selection, `FrameRateCategory.High` modifier hints, and uncapped
 * `withFrameNanos` VSYNC clock utilities (`ENG-EXP-REBUILD`, `INV-05`, `INV-06`).
 *
 * Attribution:
 * - Android Platform `DisplayManager`, `Display.Mode`, `WindowManager.LayoutParams.preferredDisplayModeId`,
 *   and `View.setRequestedFrameRate` contracts: Copyright (C) The Android Open Source Project,
 *   Apache License 2.0 (`https://developer.android.com/media/optimize/performance/frame-pacing`).
 * - Jetpack Compose `FrameRateCategory.High`, `Modifier.preferredFrameRate`, and `withFrameNanos`:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 */
package com.chronicsynergy.withorwithoutit.ui.expressive

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import android.view.View
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.FrameRateCategory
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.preferredFrameRate
import kotlinx.coroutines.isActive

data class DisplayModeCandidate(
    val modeId: Int,
    val width: Int,
    val height: Int,
    val refreshRate: Float,
)

data class DisplayRefreshProfile(
    val activeHz: Float,
    val maxSupportedHz: Float,
    val highRefreshCapable: Boolean,
    val preferredModeId: Int?,
)

data class VsyncFrameSample(
    val elapsedSeconds: Float = 0f,
    val frameDeltaMillis: Float = 8.33f,
    val smoothedHz: Float = 120f,
    val frameCount: Long = 0L,
)

fun selectOptimalDisplayMode(
    activeMode: DisplayModeCandidate,
    supportedModes: List<DisplayModeCandidate>,
): DisplayRefreshProfile {
    val matchingResolution = supportedModes.filter {
        it.width == activeMode.width && it.height == activeMode.height
    }
    val pool = when {
        matchingResolution.isNotEmpty() -> matchingResolution
        supportedModes.isNotEmpty() -> supportedModes
        else -> listOf(activeMode)
    }
    val best = pool.maxByOrNull { it.refreshRate } ?: activeMode
    return DisplayRefreshProfile(
        activeHz = activeMode.refreshRate,
        maxSupportedHz = best.refreshRate,
        highRefreshCapable = best.refreshRate >= 119.5f,
        preferredModeId = best.modeId,
    )
}

/**
 * Applies Compose `1.13.0` `Modifier.preferredFrameRate(FrameRateCategory.High)` on `120Hz`-capable
 * displays (`0` `16ms`/`60fps` caps; native VSYNC fallback on `60Hz`/`90Hz`).
 */
fun Modifier.preferredHighFrameRate(active: Boolean = true): Modifier =
    if (active) this.preferredFrameRate(FrameRateCategory.High) else this

@RequiresApi(Build.VERSION_CODES.R)
private object Api30DisplayHelper {
    fun resolveDisplay(activity: Activity): Display? = runCatching {
        activity.display
    }.getOrNull()
}

@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
private object Api35FrameRateHintHelper {
    fun setHighFrameRateHint(view: View, active: Boolean) {
        val hint = if (active) {
            View.REQUESTED_FRAME_RATE_CATEGORY_HIGH
        } else {
            View.REQUESTED_FRAME_RATE_CATEGORY_DEFAULT
        }
        view.setRequestedFrameRate(hint)
    }
}

private fun resolveDefaultDisplayViaManager(context: Context): Display? = runCatching {
    context.getSystemService(DisplayManager::class.java)?.getDisplay(Display.DEFAULT_DISPLAY)
}.getOrNull()

fun requestHighRefreshWindowMode(activity: Activity): DisplayRefreshProfile {
    val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Api30DisplayHelper.resolveDisplay(activity)
            ?: resolveDefaultDisplayViaManager(activity)
    } else {
        resolveDefaultDisplayViaManager(activity)
    }
    if (display == null) {
        return DisplayRefreshProfile(
            activeHz = 60f,
            maxSupportedHz = 60f,
            highRefreshCapable = false,
            preferredModeId = null,
        )
    }

    val activeMode = display.mode ?: return DisplayRefreshProfile(
        activeHz = display.refreshRate,
        maxSupportedHz = display.refreshRate,
        highRefreshCapable = display.refreshRate >= 119.5f,
        preferredModeId = null,
    )

    val activeCandidate = DisplayModeCandidate(
        modeId = activeMode.modeId,
        width = activeMode.physicalWidth,
        height = activeMode.physicalHeight,
        refreshRate = activeMode.refreshRate,
    )
    val supportedCandidates = display.supportedModes.orEmpty().map { mode ->
        DisplayModeCandidate(
            modeId = mode.modeId,
            width = mode.physicalWidth,
            height = mode.physicalHeight,
            refreshRate = mode.refreshRate,
        )
    }

    val profile = selectOptimalDisplayMode(activeCandidate, supportedCandidates)
    runCatching {
        val attrs = activity.window?.attributes ?: return@runCatching
        val desiredModeId = profile.preferredModeId
        var changed = false
        if (desiredModeId != null && attrs.preferredDisplayModeId != desiredModeId) {
            attrs.preferredDisplayModeId = desiredModeId
            changed = true
        }
        if (attrs.preferredRefreshRate != profile.maxSupportedHz) {
            attrs.preferredRefreshRate = profile.maxSupportedHz
            changed = true
        }
        if (changed) {
            activity.window.attributes = attrs
        }
    }
    return profile
}

private tailrec fun Context.findActivityOrNull(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivityOrNull()
    else -> null
}

@Composable
fun RequestHighRefreshRateEffect(
    active: Boolean = true,
) {
    val view = LocalView.current
    val context = LocalContext.current

    DisposableEffect(view, context, active) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            runCatching {
                Api35FrameRateHintHelper.setHighFrameRateHint(view, active)
            }
        }
        if (active) {
            context.findActivityOrNull()?.let { activity ->
                requestHighRefreshWindowMode(activity)
            }
        }

        onDispose {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                runCatching {
                    Api35FrameRateHintHelper.setHighFrameRateHint(view, active = false)
                }
            }
        }
    }
}

/**
 * Uncapped VSYNC clock driven by `withInfiniteAnimationFrameNanos` (which delegates directly to
 * `withFrameNanos` on production frames while respecting Compose's `InfiniteAnimationPolicy`),
 * returning a `State<VsyncFrameSample>`. Callers MUST read `.value` strictly inside
 * `drawWithCache` / `DrawScope` / `graphicsLayer` so `@Composable` functions incur `0`
 * per-frame recompositions.
 */
@Composable
fun rememberUncappedVsyncClock(active: Boolean = true): State<VsyncFrameSample> {
    val sampleState = remember { mutableStateOf(VsyncFrameSample()) }

    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        var startNanos = -1L
        var lastNanos = -1L
        var frameCount = 0L
        var smoothedHz = 120f

        while (isActive) {
            withInfiniteAnimationFrameNanos { frameNanos ->
                if (startNanos < 0L) {
                    startNanos = frameNanos
                    lastNanos = frameNanos
                }
                val deltaNanos = (frameNanos - lastNanos).coerceAtLeast(1L)
                lastNanos = frameNanos
                frameCount += 1L

                val deltaMillis = deltaNanos / 1_000_000f
                val instantHz = (1_000_000_000f / deltaNanos).coerceIn(1f, 360f)
                smoothedHz = if (frameCount <= 2L) {
                    instantHz
                } else {
                    smoothedHz * 0.85f + instantHz * 0.15f
                }

                sampleState.value = VsyncFrameSample(
                    elapsedSeconds = (frameNanos - startNanos) / 1_000_000_000f,
                    frameDeltaMillis = deltaMillis,
                    smoothedHz = smoothedHz,
                    frameCount = frameCount,
                )
            }
        }
    }

    return sampleState
}
