package com.example.myapplication.ui.journal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.db.entity.Episode
import com.example.myapplication.data.db.entity.EpisodeKind
import com.example.myapplication.ui.components.ScreenScaffold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Daily roll-up + episode list. */
@Composable
fun JournalScreen(
    onBack: () -> Unit,
    viewModel: JournalViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ScreenScaffold(title = "Medical Journal", onBack = onBack) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TodayCard(state.today)
            EpisodesCard(state.recentEpisodes)
        }
    }
}

@Composable
private fun TodayCard(summary: DailySummary) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Today", style = MaterialTheme.typography.titleMedium)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            StatLine("Average HR", summary.avgHr?.let { "$it bpm" } ?: "—")
            StatLine("Peak HR", summary.maxHr?.let { "$it bpm" } ?: "—")
            StatLine("HRV (overnight)", summary.hrvMs?.let { "%.0f ms".format(it) } ?: "—")
            StatLine(
                "Sleep last night",
                summary.sleepMinutes?.let { "%dh %02dm".format(it / 60, it % 60) } ?: "—"
            )
            StatLine("Episodes today", summary.episodeCount.toString())
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun EpisodesCard(episodes: List<Episode>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Recent episodes", style = MaterialTheme.typography.titleMedium)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            if (episodes.isEmpty()) {
                Text(
                    "No episodes recorded yet.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                episodes.forEach { ep ->
                    EpisodeRow(ep)
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun EpisodeRow(ep: Episode) {
    val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = EpisodeKind.fromName(ep.kind).label(),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = fmt.format(Date(ep.startedAt)),
                style = MaterialTheme.typography.bodySmall
            )
        }
        Text(
            text = "+${ep.deltaBpm} bpm",
            style = MaterialTheme.typography.titleMedium
        )
    }
}

private fun EpisodeKind.label(): String = when (this) {
    EpisodeKind.ORTHOSTATIC_SPIKE -> "Orthostatic spike"
    EpisodeKind.TACHYCARDIA -> "Tachycardia"
    EpisodeKind.BRADYCARDIA -> "Bradycardia"
    EpisodeKind.OTHER -> "Other"
}
