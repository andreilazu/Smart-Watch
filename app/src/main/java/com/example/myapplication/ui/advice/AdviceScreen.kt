package com.example.myapplication.ui.advice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.domain.model.Advice
import com.example.myapplication.ui.components.ScreenScaffold

/** A vertical list of suggestion cards, color- and icon-coded by severity. */
@Composable
fun AdviceScreen(
    onBack: () -> Unit,
    viewModel: AdviceViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ScreenScaffold(title = "Advice", onBack = onBack) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.advice.isEmpty()) {
                Text("Nothing to suggest right now — keep the watch on.")
            } else {
                state.advice.forEach { AdviceCard(it) }
            }
        }
    }
}

@Composable
private fun AdviceCard(advice: Advice) {
    val (icon, container) = when (advice.severity) {
        Advice.Severity.INFO -> Icons.Filled.Info to MaterialTheme.colorScheme.surfaceVariant
        Advice.Severity.NUDGE -> Icons.Filled.Lightbulb to MaterialTheme.colorScheme.tertiaryContainer
        Advice.Severity.ALERT -> Icons.Filled.Warning to MaterialTheme.colorScheme.errorContainer
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null)
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(advice.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    advice.body,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
