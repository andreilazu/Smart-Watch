package com.example.myapplication.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import com.example.myapplication.data.CollectionRepository
import com.example.myapplication.data.protocol.PostureSampleDto
import kotlin.math.sqrt

/**
 * Listens to gravity + linear-acceleration sensors and pushes [PostureSampleDto] entries
 * to the [CollectionRepository]. Throttled to ~1 sample/second to keep the batch small.
 *
 * Owned by [com.example.myapplication.service.CollectionService].
 */
class PostureClassifier(private val context: Context) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val gravitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
    private val linearAccelSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)

    /** Latest gravity vector, in m/s² (length ≈ 9.81). */
    private val gravity = FloatArray(3) { 0f }

    /** Latest linear-accel magnitude (gravity-removed, m/s²). */
    private var linearAccelMag: Float = 0f

    private var lastEmitMs: Long = 0L

    fun start() {
        if (gravitySensor == null) {
            Log.w(TAG, "No gravity sensor on this device; posture classification disabled.")
            return
        }
        sensorManager.registerListener(this, gravitySensor, SensorManager.SENSOR_DELAY_UI)
        if (linearAccelSensor != null) {
            sensorManager.registerListener(this, linearAccelSensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_GRAVITY -> {
                gravity[0] = event.values[0]
                gravity[1] = event.values[1]
                gravity[2] = event.values[2]
            }
            Sensor.TYPE_LINEAR_ACCELERATION -> {
                val x = event.values[0]; val y = event.values[1]; val z = event.values[2]
                linearAccelMag = sqrt(x * x + y * y + z * z)
            }
        }
        maybeEmit()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { /* no-op */ }

    private fun maybeEmit() {
        val now = System.currentTimeMillis()
        if (now - lastEmitMs < EMIT_INTERVAL_MS) return
        lastEmitMs = now

        val result = SensorFusion.classify(gravity, linearAccelMag)
        CollectionRepository.pushPosture(
            PostureSampleDto(
                ts = now,
                posture = result.posture.name,
                tiltDegrees = result.tiltDegrees,
                movementMagnitude = linearAccelMag
            )
        )
    }

    companion object {
        private const val TAG = "PostureClassifier"
        /** Emit one posture sample per second. */
        private const val EMIT_INTERVAL_MS = 1_000L
    }
}
