package com.example.myapplication.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import com.example.myapplication.data.CollectionRepository
import com.example.myapplication.data.protocol.HrSampleDto

/**
 * Direct SensorManager-based heart-rate listener. Simpler and more responsive than the
 * Health Services PassiveListener — first sample typically arrives within 1–2 seconds
 * of registration. Only delivers data while [start] is active (i.e. while the
 * foreground [com.example.myapplication.service.CollectionService] is running).
 */
class HrSensorListener(private val context: Context) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val hrSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE)

    fun start() {
        if (hrSensor == null) {
            Log.w(TAG, "No heart-rate sensor on this device.")
            return
        }
        sensorManager.registerListener(this, hrSensor, SensorManager.SENSOR_DELAY_NORMAL)
        Log.i(TAG, "HR sensor registered (${hrSensor.name})")
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_HEART_RATE) return
        val bpm = event.values.firstOrNull()?.toInt() ?: return
        // Throw out clearly bogus readings (sensor reports 0 when no contact).
        if (bpm < 30 || bpm > 230) return
        CollectionRepository.pushHr(
            HrSampleDto(
                ts = System.currentTimeMillis(),
                bpm = bpm,
                accuracy = event.accuracy
            )
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { /* no-op */ }

    companion object { private const val TAG = "HrSensorListener" }
}
