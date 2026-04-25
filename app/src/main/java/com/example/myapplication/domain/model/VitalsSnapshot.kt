package com.example.myapplication.domain.model

import com.example.myapplication.data.db.entity.Posture

/**
 * Latest known vitals at a single moment in time. Drives the StatusScreen header
 * and the Home connection chip.
 */
data class VitalsSnapshot(
    val heartRateBpm: Int? = null,
    val posture: Posture = Posture.UNKNOWN,
    val hrvRmssdMs: Float? = null,
    val sleepMinutesLastNight: Int? = null,
    val lastSampleAtMs: Long? = null
) {
    val isStale: Boolean
        get() {
            val ts = lastSampleAtMs ?: return true
            return System.currentTimeMillis() - ts > STALE_THRESHOLD_MS
        }

    companion object {
        const val STALE_THRESHOLD_MS = 5 * 60_000L // 5 min
    }
}
