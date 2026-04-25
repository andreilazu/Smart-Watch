package com.example.myapplication.sensor

import com.example.myapplication.data.protocol.Posture
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Pure-Kotlin posture classifier. Given the gravity vector (in m/s², from
 * `Sensor.TYPE_GRAVITY`) plus a recent linear-acceleration magnitude, it
 * returns a coarse [Posture] bucket plus the wrist tilt in degrees.
 *
 * This is a wrist-tilt heuristic, not true body posture — but for POTS we
 * mostly need it to flag *transitions* (sit→stand) and detect "wrist hanging
 * down" (= likely upright body) vs "wrist horizontal & still" (= likely lying).
 * Layer 5 will use the HR delta on transitions to actually catch episodes.
 *
 * @param gravity 3-element gravity vector [x, y, z] in m/s² (length ≈ 9.81).
 * @param linearAccelMagnitude magnitude of `Sensor.TYPE_LINEAR_ACCELERATION`
 *        (gravity-removed). High values mean the wearer is moving.
 * @return classification result.
 */
data class PostureResult(val posture: Posture, val tiltDegrees: Float)

object SensorFusion {

    /** Above this linear acc magnitude (m/s²), classify as MOVING regardless of tilt. */
    private const val MOVING_THRESHOLD_MS2 = 1.6f

    /** Wrist tilt below this is "hanging down" → body likely upright/sitting. */
    private const val UPRIGHT_TILT_DEGREES = 35f

    /** Above this, wrist is roughly horizontal → body likely lying or arm extended. */
    private const val LYING_TILT_DEGREES = 60f

    fun classify(gravity: FloatArray, linearAccelMagnitude: Float): PostureResult {
        require(gravity.size >= 3) { "gravity must have at least 3 components" }

        // Tilt of the watch face away from "wrist hanging straight down".
        // When the arm hangs by the side, gravity in the watch frame is mostly along ±Y.
        // We compute the angle between the gravity vector and the ±Y axis using atan2 for
        // numerical stability (avoids acos near ±1).
        val gx = gravity[0]
        val gy = gravity[1]
        val gz = gravity[2]
        val horizontalComponent = sqrt(gx * gx + gz * gz)
        val tilt = Math.toDegrees(atan2(horizontalComponent, abs(gy)).toDouble()).toFloat()

        val posture = when {
            linearAccelMagnitude >= MOVING_THRESHOLD_MS2 -> Posture.MOVING
            tilt < UPRIGHT_TILT_DEGREES -> Posture.UPRIGHT
            tilt < LYING_TILT_DEGREES -> Posture.SITTING
            else -> Posture.LYING
        }
        return PostureResult(posture, tilt)
    }
}
