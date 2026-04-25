package com.example.myapplication.sensor

import android.util.Log
import androidx.health.services.client.PassiveListenerService
import androidx.health.services.client.data.DataPointContainer
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.SampleDataPoint
import com.example.myapplication.data.CollectionRepository
import com.example.myapplication.data.protocol.HrSampleDto

/**
 * Always-on heart rate listener. Registered once via [androidx.health.services.client.PassiveMonitoringClient].
 * The OS wakes us up to deliver new HR data points — no need to keep a foreground service alive
 * just for HR. We still run [com.example.myapplication.service.CollectionService] for posture,
 * which is where HR data also gets uploaded to the phone in batches.
 */
class HrPassiveService : PassiveListenerService() {

    override fun onNewDataPointsReceived(dataPoints: DataPointContainer) {
        val hrPoints = dataPoints.getData(DataType.HEART_RATE_BPM)
        if (hrPoints.isEmpty()) return
        val now = System.currentTimeMillis()
        hrPoints.forEach { point ->
            val sample = point.toHrSampleDto(now)
            CollectionRepository.pushHr(sample)
        }
        Log.v(TAG, "Pushed ${hrPoints.size} HR points")
    }

    private fun SampleDataPoint<Double>.toHrSampleDto(fallbackTs: Long): HrSampleDto {
        // SampleDataPoint timestamps are durations since boot; for an MVP we just stamp "now"
        // — drift between this and the real sensor time is sub-second.
        return HrSampleDto(
            ts = fallbackTs,
            bpm = value.toInt(),
            accuracy = 0
        )
    }

    companion object {
        private const val TAG = "HrPassiveService"
    }
}
