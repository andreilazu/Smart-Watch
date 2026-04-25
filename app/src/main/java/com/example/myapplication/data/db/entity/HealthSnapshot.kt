package com.example.myapplication.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A daily roll-up pulled from Health Connect (HRV, sleep, skin temp, baseline HR).
 * One row per day. Lets the journal/status screens show trends without rescanning HC each time.
 */
@Entity(tableName = "health_snapshots")
data class HealthSnapshot(
    /** YYYYMMDD as int, e.g. 20260425. */
    @PrimaryKey val dayKey: Int,
    /** Average overnight HRV (RMSSD, ms). */
    val hrvRmssdMs: Float?,
    /** Total sleep duration in minutes. */
    val sleepMinutes: Int?,
    /** Average skin temperature deviation from baseline (°C). */
    val skinTempDeviationC: Float?,
    /** Resting / baseline HR for the day (bpm). */
    val restingBpm: Int?,
    /** Step count. */
    val steps: Int?
)
