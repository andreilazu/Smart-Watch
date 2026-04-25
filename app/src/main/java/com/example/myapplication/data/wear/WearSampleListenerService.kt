package com.example.myapplication.data.wear

import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.WearableListenerService

/**
 * Receives sample batches sent by the watch via the Wearable Data Layer.
 * Payloads are written under `/pots/...` paths — see watch-side `PhoneUploader`.
 *
 * Wired up in Layer 4. For now the manifest registration is enough to keep the build green.
 */
class WearSampleListenerService : WearableListenerService() {
    override fun onDataChanged(dataEvents: DataEventBuffer) {
        // TODO(Layer 4): decode HrSampleBatch / PostureSampleBatch and persist via AppContainer.
        super.onDataChanged(dataEvents)
    }
}
