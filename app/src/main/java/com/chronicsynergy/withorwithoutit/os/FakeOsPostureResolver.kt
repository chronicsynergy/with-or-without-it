/**
 * Adaptive `DevicePosture` resolver and live sensor/fold observer (`ENG-OS-M1`, `INV-03`).
 *
 * Attribution:
 * - AndroidX WindowManager (`androidx.window:window:1.5.0`, `WindowSizeClass.BREAKPOINTS_V2`,
 *   `WindowMetricsCalculator`, `WindowInfoTracker`, `FoldingFeature`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/androidx/releases/window`).
 * - Android Platform `SensorManager` and `Sensor.TYPE_HINGE_ANGLE`:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/reference/android/hardware/Sensor#TYPE_HINGE_ANGLE`).
 */
package com.chronicsynergy.withorwithoutit.os

import android.app.Activity
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.computeWindowSizeClass
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo
import androidx.window.layout.WindowMetricsCalculator
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine

data class PostureObservation(
    val posture: DevicePosture,
    val hingeAngleDegrees: Float,
    val widthDp: Float,
    val heightDp: Float,
    val hingeBoundsPx: HingeBoundsPx = HingeBoundsPx.Empty,
    val isHingeSeparating: Boolean = false,
    val hingeOrientation: HingeOrientation = HingeOrientation.None,
)

object FakeOsPostureResolver {
    const val TABLETOP_MIN_HINGE_DEGREES: Float = 75f
    const val TABLETOP_MAX_HINGE_DEGREES: Float = 150f
    const val DEFAULT_FLAT_HINGE_DEGREES: Float = 180f

    fun resolve(
        widthDp: Float,
        heightDp: Float,
        isFoldingHalfOpened: Boolean = false,
        hingeAngleDegrees: Float? = null,
    ): DevicePosture {
        val safeWidth = widthDp.coerceAtLeast(0f)
        val safeHeight = heightDp.coerceAtLeast(0f)
        val windowSizeClass = WindowSizeClass.BREAKPOINTS_V2.computeWindowSizeClass(
            widthDp = safeWidth,
            heightDp = safeHeight,
        )

        if (!windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)) {
            return DevicePosture.CompactPhone
        }

        val hingeHalfOpened = isFoldingHalfOpened ||
            (hingeAngleDegrees != null &&
                hingeAngleDegrees in TABLETOP_MIN_HINGE_DEGREES..TABLETOP_MAX_HINGE_DEGREES)

        if (windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) && !hingeHalfOpened) {
            return DevicePosture.ExpandedDesktop
        }

        return if (hingeHalfOpened) {
            DevicePosture.MediumTabletopHinge
        } else {
            DevicePosture.MediumFoldFlat
        }
    }

    fun computeCurrentPosture(
        activity: Activity,
        layoutInfo: WindowLayoutInfo? = null,
        hingeAngleDegrees: Float? = null,
    ): PostureObservation {
        val metrics = WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(activity)
        val widthDp = metrics.widthDp
        val heightDp = metrics.heightDp
        val foldingFeature = layoutInfo?.displayFeatures
            ?.filterIsInstance<FoldingFeature>()
            ?.firstOrNull()
        val halfOpened = foldingFeature?.state == FoldingFeature.State.HALF_OPENED
        val resolvedAngle = hingeAngleDegrees
            ?: if (halfOpened) 105f else DEFAULT_FLAT_HINGE_DEGREES
        val resolvedBounds = foldingFeature?.bounds?.let { rect ->
            HingeBoundsPx(
                left = rect.left,
                top = rect.top,
                right = rect.right,
                bottom = rect.bottom,
            )
        } ?: HingeBoundsPx.Empty
        val resolvedOrientation = when (foldingFeature?.orientation) {
            FoldingFeature.Orientation.VERTICAL -> HingeOrientation.Vertical
            FoldingFeature.Orientation.HORIZONTAL -> HingeOrientation.Horizontal
            else -> resolvedBounds.inferredOrientation()
        }

        return PostureObservation(
            posture = resolve(
                widthDp = widthDp,
                heightDp = heightDp,
                isFoldingHalfOpened = halfOpened,
                hingeAngleDegrees = hingeAngleDegrees,
            ),
            hingeAngleDegrees = resolvedAngle.coerceIn(0f, 180f),
            widthDp = widthDp,
            heightDp = heightDp,
            hingeBoundsPx = resolvedBounds,
            isHingeSeparating = foldingFeature?.isSeparating == true,
            hingeOrientation = resolvedOrientation,
        )
    }

    fun observeActivityPosture(activity: Activity): Flow<PostureObservation> {
        val layoutFlow = WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity)
        val hingeFlow = observeHingeAngle(activity)
        return combine(layoutFlow, hingeFlow) { layoutInfo, hingeAngle ->
            computeCurrentPosture(
                activity = activity,
                layoutInfo = layoutInfo,
                hingeAngleDegrees = hingeAngle,
            )
        }
    }

    private fun observeHingeAngle(activity: Activity): Flow<Float?> = callbackFlow {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            trySend(null)
            awaitClose {}
            return@callbackFlow
        }

        val sensorManager = activity.applicationContext.getSystemService(SensorManager::class.java)
        val hingeSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_HINGE_ANGLE)
        if (sensorManager == null || hingeSensor == null) {
            trySend(null)
            awaitClose {}
            return@callbackFlow
        }

        trySend(null)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val raw = event?.values?.firstOrNull() ?: return
                trySend(raw.coerceIn(0f, 180f))
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val registered = runCatching {
            sensorManager.registerListener(listener, hingeSensor, SensorManager.SENSOR_DELAY_UI)
        }.getOrDefault(false)
        if (!registered) {
            trySend(null)
        }

        awaitClose {
            if (registered) {
                runCatching { sensorManager.unregisterListener(listener) }
            }
        }
    }
}
