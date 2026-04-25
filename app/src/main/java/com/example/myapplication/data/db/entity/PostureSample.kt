package com.example.myapplication.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Body posture inferred on the watch via gravity-vector sensor fusion.
 * Stored as a 1Hz-ish stream so we can correlate posture transitions with HR changes.
 */
@Entity(tableName = "posture_samples")
data class PostureSample(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Epoch ms. */
    val timestamp: Long,
    /** Posture bucket. See [Posture]. */
    val posture: String,
    /** Tilt of the wrist relative to gravity, in degrees (0 = wrist parallel to ground). */
    val tiltDegrees: Float,
    /** Magnitude of linear (gravity-removed) acceleration; high = movement. */
    val movementMagnitude: Float
)

/** Coarse posture buckets we classify into. */
enum class Posture { UPRIGHT, SITTING, LYING, MOVING, UNKNOWN;

    companion object {
        fun fromName(name: String?): Posture =
            entries.firstOrNull { it.name == name } ?: UNKNOWN
    }
}
