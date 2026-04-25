package com.example.myapplication.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.example.myapplication.data.protocol.Posture
import com.example.myapplication.presentation.theme.MyApplicationTheme

/**
 * Wear OS home screen. Shows the latest HR + posture and a single Start/Stop toggle for the
 * [com.example.myapplication.service.CollectionService].
 */
@Composable
fun HomeWearScreen(viewModel: HomeWearViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    MyApplicationTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = state.latestHr?.bpm?.toString() ?: "—",
                style = MaterialTheme.typography.displayMedium
            )
            Text(
                text = "bpm",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = state.latestPosture?.posture?.let { Posture.valueOf(it).label() }
                    ?: "no posture yet",
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { viewModel.toggle() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isRunning) "Stop" else "Start")
            }
        }
    }
}

private fun Posture.label(): String = when (this) {
    Posture.UPRIGHT -> "Standing"
    Posture.SITTING -> "Sitting"
    Posture.LYING -> "Lying"
    Posture.MOVING -> "Moving"
    Posture.UNKNOWN -> "—"
}
