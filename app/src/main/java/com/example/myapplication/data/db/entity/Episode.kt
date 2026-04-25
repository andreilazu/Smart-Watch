package com.example.myapplication.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A detected POTS-relevant event, e.g. an orthostatic HR spike on standing.
 */
@Entity(tableName = "episodes")
data class Episode(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAt: Long,
    val endedAt: Long,
    /** [EpisodeKind]. */
    val kind: String,
    /** Resting HR just before the event (bpm). */
    val restingBpm: Int,
    /** Peak HR reached during the event (bpm). */
    val peakBpm: Int,
    /** peakBpm - restingBpm. POTS criterion: ≥30 bpm in adults / ≥40 in adolescents within 10 min of standing. */
    val deltaBpm: Int,
    val notes: String? = null
)

enum class EpisodeKind { ORTHOSTATIC_SPIKE, TACHYCARDIA, BRADYCARDIA, OTHER;

    companion object {
        fun fromName(name: String?): EpisodeKind =
            entries.firstOrNull { it.name == name } ?: OTHER
    }
}
