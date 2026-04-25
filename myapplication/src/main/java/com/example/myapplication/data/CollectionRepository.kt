package com.example.myapplication.data

import com.example.myapplication.data.protocol.HrSampleDto
import com.example.myapplication.data.protocol.Posture
import com.example.myapplication.data.protocol.PostureSampleDto
import com.example.myapplication.data.protocol.SampleBatch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * Singleton on the watch process. Sensors and Health Services push samples in;
 * the [CollectionService] periodically drains a [SampleBatch] and ships it to the phone.
 *
 * Also exposes "latest known" snapshots so the wear UI can render the current HR & posture
 * without waiting for the next batch flush.
 */
object CollectionRepository {

    // ---- live state for the wear UI ----
    private val _latestHr = MutableStateFlow<HrSampleDto?>(null)
    val latestHr: StateFlow<HrSampleDto?> = _latestHr

    private val _latestPosture = MutableStateFlow<PostureSampleDto?>(null)
    val latestPosture: StateFlow<PostureSampleDto?> = _latestPosture

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning

    fun setRunning(running: Boolean) {
        _isRunning.value = running
    }

    // ---- batching buffers (drained by CollectionService.upload tick) ----
    private val hrBuffer = ConcurrentLinkedQueue<HrSampleDto>()
    private val postureBuffer = ConcurrentLinkedQueue<PostureSampleDto>()

    fun pushHr(sample: HrSampleDto) {
        hrBuffer.add(sample)
        _latestHr.update { sample }
    }

    fun pushPosture(sample: PostureSampleDto) {
        postureBuffer.add(sample)
        _latestPosture.update { sample }
    }

    /** Atomically drain everything into a single batch. Called every 60s by the service. */
    fun drain(): SampleBatch {
        val hr = mutableListOf<HrSampleDto>()
        val posture = mutableListOf<PostureSampleDto>()
        while (true) hr.add(hrBuffer.poll() ?: break)
        while (true) posture.add(postureBuffer.poll() ?: break)
        return SampleBatch(hr = hr, posture = posture)
    }

    /** Convenience for the wear UI when no samples have arrived yet. */
    fun latestPostureLabel(): String =
        (_latestPosture.value?.let { Posture.valueOf(it.posture) } ?: Posture.UNKNOWN).name
}
