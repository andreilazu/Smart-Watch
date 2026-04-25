package com.example.myapplication.service

import android.content.Context
import android.util.Log
import com.example.myapplication.data.protocol.MessagePaths
import com.example.myapplication.data.protocol.SampleBatch
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json

/**
 * Sends a [SampleBatch] from watch to the paired phone via the Wearable MessageClient.
 * No-op when no phone node is reachable (e.g. phone is off).
 */
class PhoneUploader(context: Context) {

    private val nodeClient = Wearable.getNodeClient(context)
    private val messageClient = Wearable.getMessageClient(context)
    private val json = Json { encodeDefaults = true }

    suspend fun upload(batch: SampleBatch) {
        if (batch.isEmpty) return
        val nodes = try {
            nodeClient.connectedNodes.await()
        } catch (t: Throwable) {
            Log.w(TAG, "connectedNodes failed: ${t.message}")
            return
        }
        if (nodes.isEmpty()) {
            Log.v(TAG, "No connected nodes; dropping batch (hr=${batch.hr.size}, posture=${batch.posture.size})")
            return
        }
        val payload = json.encodeToString(batch).encodeToByteArray()
        nodes.forEach { node ->
            try {
                messageClient.sendMessage(node.id, MessagePaths.SAMPLE_BATCH, payload).await()
                Log.v(TAG, "Sent batch to ${node.displayName} (${payload.size} B)")
            } catch (t: Throwable) {
                Log.w(TAG, "send to ${node.displayName} failed: ${t.message}")
            }
        }
    }

    companion object {
        private const val TAG = "PhoneUploader"
    }
}
