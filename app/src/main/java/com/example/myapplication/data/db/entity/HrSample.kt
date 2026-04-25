package com.example.myapplication.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A single heart-rate measurement recorded by the watch. */
@Entity(tableName = "hr_samples")
data class HrSample(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Epoch ms. */
    val timestamp: Long,
    /** Beats per minute. */
    val bpm: Int,
    /** Best-effort confidence/accuracy bucket (0–3) reported by the sensor. */
    val accuracy: Int = 0
)
