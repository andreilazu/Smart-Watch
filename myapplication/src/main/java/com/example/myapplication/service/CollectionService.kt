package com.example.myapplication.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.health.services.client.HealthServices
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.PassiveListenerConfig
import com.example.myapplication.R
import com.example.myapplication.data.CollectionRepository
import com.example.myapplication.sensor.HrPassiveService
import com.example.myapplication.sensor.PostureClassifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch

/**
 * Foreground service on the watch. Owns:
 *  - the gravity-vector posture classifier (continuous)
 *  - registration of the always-on HR passive listener (Health Services)
 *  - a 60-second tick that drains the [CollectionRepository] buffer and uploads to the phone
 *
 * Start with [start], stop with [stop].
 */
class CollectionService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var uploadJob: Job? = null

    private lateinit var postureClassifier: PostureClassifier
    private lateinit var uploader: PhoneUploader

    override fun onCreate() {
        super.onCreate()
        postureClassifier = PostureClassifier(this)
        uploader = PhoneUploader(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundCompat()
        startCollecting()
        CollectionRepository.setRunning(true)
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        stopCollecting()
        CollectionRepository.setRunning(false)
        scope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // ---------------------------------------------------------------------

    private fun startCollecting() {
        postureClassifier.start()
        registerPassiveHr()
        uploadJob?.cancel()
        uploadJob = scope.launch {
            while (true) {
                delay(UPLOAD_INTERVAL_MS)
                runCatching { uploader.upload(CollectionRepository.drain()) }
                    .onFailure { Log.w(TAG, "upload tick failed: ${it.message}") }
            }
        }
    }

    private fun stopCollecting() {
        postureClassifier.stop()
        unregisterPassiveHr()
        uploadJob?.cancel()
        // Final flush before we go away.
        scope.launch { runCatching { uploader.upload(CollectionRepository.drain()) } }
    }

    private fun registerPassiveHr() {
        scope.launch {
            try {
                val client = HealthServices.getClient(this@CollectionService).passiveMonitoringClient
                val config = PassiveListenerConfig.builder()
                    .setDataTypes(setOf(DataType.HEART_RATE_BPM))
                    .build()
                client.setPassiveListenerServiceAsync(HrPassiveService::class.java, config).await()
                Log.i(TAG, "PassiveListenerService registered for HR")
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to register PassiveListenerService: ${t.message}")
            }
        }
    }

    private fun unregisterPassiveHr() {
        scope.launch {
            try {
                HealthServices.getClient(this@CollectionService)
                    .passiveMonitoringClient
                    .clearPassiveListenerServiceAsync()
                    .await()
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to clear PassiveListenerService: ${t.message}")
            }
        }
    }

    // ---------------------------------------------------------------------

    private fun startForegroundCompat() {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "POTS collection",
                NotificationManager.IMPORTANCE_LOW
            ).apply { setShowBadge(false) }
            nm.createNotificationChannel(channel)
        }
        val notif: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("POTS Companion")
            .setContentText("Tracking heart rate & posture")
            .setSmallIcon(R.drawable.splash_icon)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIF_ID,
                notif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
            )
        } else {
            startForeground(NOTIF_ID, notif)
        }
    }

    companion object {
        private const val TAG = "CollectionService"
        private const val CHANNEL_ID = "pots_collection"
        private const val NOTIF_ID = 1001
        private const val UPLOAD_INTERVAL_MS = 60_000L

        fun start(context: Context) {
            val intent = Intent(context, CollectionService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, CollectionService::class.java))
        }
    }
}
