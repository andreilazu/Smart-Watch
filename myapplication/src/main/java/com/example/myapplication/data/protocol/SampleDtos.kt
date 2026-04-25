package com.example.myapplication.data.protocol

import kotlinx.serialization.Serializable

/**
 * Wire format for samples sent watch -> phone over the Wearable Data Layer.
 * Kept tiny on purpose: each batch is JSON-encoded and pushed via MessageClient.
 *
 * Phone-side mirror lives at [com.example.myapplication.data.wear.SampleDtos] (Layer 4 will add it).
 * Keeping two copies (one per module) is intentional — modules don't share classpaths.
 */
@Serializable
data class HrSampleDto(
    val ts: Long,
    val bpm: Int,
    val accuracy: Int = 0
)

@Serializable
data class PostureSampleDto(
    val ts: Long,
    val posture: String,        // see [Posture]
    val tiltDegrees: Float,
    val movementMagnitude: Float
)

@Serializable
data class SampleBatch(
    val hr: List<HrSampleDto> = emptyList(),
    val posture: List<PostureSampleDto> = emptyList()
) {
    val isEmpty: Boolean get() = hr.isEmpty() && posture.isEmpty()
}

/** Coarse posture buckets — mirrors the phone-side enum, kept as String over the wire. */
enum class Posture { UPRIGHT, SITTING, LYING, MOVING, UNKNOWN }

/** Wearable Data Layer paths. Phone listens under `/pots/` wildcard. */
object MessagePaths {
    const val SAMPLE_BATCH = "/pots/samples"
    const val START_COLLECTION = "/pots/start"
    const val STOP_COLLECTION = "/pots/stop"
}
