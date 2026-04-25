package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.db.entity.Posture
import com.example.myapplication.domain.model.VitalsSnapshot

/** A 3-column vitals strip: HR, posture, HRV. */
@Composable
fun VitalsRow(snapshot: VitalsSnapshot, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Stat(label = "HR", value = snapshot.heartRateBpm?.let { "$it bpm" } ?: "—")
            Stat(label = "Posture", value = snapshot.posture.label())
            Stat(label = "HRV", value = snapshot.hrvRmssdMs?.let { "%.0f ms".format(it) } ?: "—")
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium)
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

private fun Posture.label(): String = when (this) {
    Posture.UPRIGHT -> "Standing"
    Posture.SITTING -> "Sitting"
    Posture.LYING -> "Lying"
    Posture.MOVING -> "Moving"
    Posture.UNKNOWN -> "—"
}
