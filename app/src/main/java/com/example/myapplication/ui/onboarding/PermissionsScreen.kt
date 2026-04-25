package com.example.myapplication.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.ScreenScaffold

/**
 * Two permission rows: Health Connect (HRV, sleep, skin temp, baseline HR)
 * and POST_NOTIFICATIONS (alerts). Buttons are placeholders — Layer 4 wires them
 * to the real Health Connect permission contract and `requestPermissions()`.
 */
@Composable
fun PermissionsScreen(
    onBack: () -> Unit,
    viewModel: PermissionsViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ScreenScaffold(title = "Permissions", onBack = onBack) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Two short setup steps so the watch and phone can talk.",
                style = MaterialTheme.typography.bodyMedium
            )

            PermissionCard(
                title = "Health Connect",
                explainer = "HRV, sleep and skin temperature flow from your Pixel Watch into Health Connect on the phone. We read those records — we never write.",
                granted = state.healthConnectGranted,
                buttonText = "Open Health Connect",
                onClick = {
                    // Layer 4: launch HealthConnectClient.permissionController.createRequestPermissionResultContract().
                    viewModel.setHealthConnectGranted(true)
                }
            )
            PermissionCard(
                title = "Notifications",
                explainer = "We'll alert you when an orthostatic spike is detected so you can sit/lie down quickly.",
                granted = state.notificationsGranted,
                buttonText = "Allow notifications",
                onClick = {
                    // Layer 4: requestPermissions(POST_NOTIFICATIONS) on Android 13+.
                    viewModel.setNotificationsGranted(true)
                }
            )
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    explainer: String,
    granted: Boolean,
    buttonText: String,
    onClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (granted) Icons.Filled.CheckCircle
                    else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = null
                )
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Text(
                explainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Button(onClick = onClick, enabled = !granted) {
                    Text(if (granted) "Granted" else buttonText)
                }
            }
        }
    }
}
