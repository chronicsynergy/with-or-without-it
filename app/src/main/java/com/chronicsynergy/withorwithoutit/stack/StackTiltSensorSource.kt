/**
 * Passive `Sensor.TYPE_GAME_ROTATION_VECTOR` `3D` card tilt observer (`ENG-M5`, `INV-05`) with
 * deterministic `0f` fallback when gyroscope / rotation-vector sensor hardware is absent.
 *
 * Attribution:
 * - Android Platform `android.hardware.SensorManager`, `Sensor.TYPE_GAME_ROTATION_VECTOR`,
 *   `SensorManager.getRotationMatrixFromVector`, and `SensorManager.getOrientation`:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/reference/android/hardware/Sensor#TYPE_GAME_ROTATION_VECTOR`).
 * - JetBrains Kotlinx Coroutines `callbackFlow`:
 *   Copyright (C) JetBrains s.r.o., Apache License 2.0
 *   (`https://github.com/Kotlin/kotlinx.coroutines`).
 */
package com.chronicsynergy.withorwithoutit.stack

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf

@Immutable
data class TiltAnglesDegrees(
    val pitchX: Float = 0f,
    val rollY: Float = 0f,
) {
    companion object {
        val Zero: TiltAnglesDegrees = TiltAnglesDegrees(0f, 0f)
        const val MAX_GYRO_TILT_DEGREES: Float = 14f
    }
}

fun interface StackTiltSensorSource {
    fun observeTiltDeltas(): Flow<TiltAnglesDegrees>
}

object ZeroStackTiltSensorSource : StackTiltSensorSource {
    override fun observeTiltDeltas(): Flow<TiltAnglesDegrees> = flowOf(TiltAnglesDegrees.Zero)
}

/**
 * Queries `Context.getSystemService(SensorManager::class.java)` for passive
 * `Sensor.TYPE_GAME_ROTATION_VECTOR` events and computes clamped pitch/roll deltas relative to
 * the opening orientation, returning `TiltAnglesDegrees.Zero` (`0f, 0f`) when sensor hardware is
 * absent or registration is unavailable.
 */
class AndroidGameRotationTiltSensorSource(
    context: Context,
) : StackTiltSensorSource {

    private val appContext = context.applicationContext

    override fun observeTiltDeltas(): Flow<TiltAnglesDegrees> = callbackFlow {
        val sensorManager = runCatching {
            appContext.getSystemService(SensorManager::class.java)
        }.getOrNull()
        val rotationSensor = runCatching {
            sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
        }.getOrNull()

        trySend(TiltAnglesDegrees.Zero)

        if (sensorManager == null || rotationSensor == null) {
            awaitClose {}
            return@callbackFlow
        }

        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var baselinePitchDeg: Float? = null
        var baselineRollDeg: Float? = null

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val values = event?.values ?: return
                if (values.size < 3) return
                val computed = runCatching {
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, values)
                    SensorManager.getOrientation(rotationMatrix, orientation)
                    val pitchDeg = Math.toDegrees(orientation[1].toDouble()).toFloat()
                    val rollDeg = Math.toDegrees(orientation[2].toDouble()).toFloat()
                    val basePitch = baselinePitchDeg
                    val baseRoll = baselineRollDeg
                    if (basePitch == null || baseRoll == null) {
                        baselinePitchDeg = pitchDeg
                        baselineRollDeg = rollDeg
                        TiltAnglesDegrees.Zero
                    } else {
                        val deltaPitch = ((pitchDeg - basePitch) * 0.65f)
                            .coerceIn(-TiltAnglesDegrees.MAX_GYRO_TILT_DEGREES, TiltAnglesDegrees.MAX_GYRO_TILT_DEGREES)
                        val deltaRoll = ((rollDeg - baseRoll) * 0.65f)
                            .coerceIn(-TiltAnglesDegrees.MAX_GYRO_TILT_DEGREES, TiltAnglesDegrees.MAX_GYRO_TILT_DEGREES)
                        TiltAnglesDegrees(pitchX = deltaPitch, rollY = deltaRoll)
                    }
                }.getOrDefault(TiltAnglesDegrees.Zero)
                trySend(computed)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val registered = runCatching {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_GAME)
        }.getOrDefault(false)
        if (!registered) {
            trySend(TiltAnglesDegrees.Zero)
        }

        awaitClose {
            if (registered) {
                runCatching { sensorManager.unregisterListener(listener) }
            }
        }
    }
}
