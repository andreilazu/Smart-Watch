package com.example.myapplication.presentation

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import com.example.myapplication.presentation.theme.MyApplicationTheme

/**
 * Wear OS launcher activity. On first start it asks for BODY_SENSORS / ACTIVITY_RECOGNITION /
 * POST_NOTIFICATIONS, then hands the screen off to [HomeWearScreen].
 *
 * [HomeWearScreen] owns the Start/Stop button which kicks off
 * [com.example.myapplication.service.CollectionService].
 */
class MainActivity : ComponentActivity() {

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* result map ignored — buttons are always enabled, service handles failures */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNeededPermissions()
        setContent {
            WearApp()
        }
    }

    private fun requestNeededPermissions() {
        val perms = mutableListOf(
            Manifest.permission.BODY_SENSORS,
            Manifest.permission.ACTIVITY_RECOGNITION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms += Manifest.permission.POST_NOTIFICATIONS
        }
        // BODY_SENSORS_BACKGROUND must be requested separately from BODY_SENSORS
        // and only after BODY_SENSORS is granted; we request it lazily — for the MVP
        // foreground-only collection still works without it.
        permissionLauncher.launch(perms.toTypedArray())
    }
}

@Composable
fun WearApp() {
    MyApplicationTheme {
        HomeWearScreen()
    }
}
