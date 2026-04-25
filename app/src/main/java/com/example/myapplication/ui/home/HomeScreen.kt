package com.example.myapplication.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.AvatarView
import com.example.myapplication.ui.components.ScreenScaffold

/**
 * The landing page. Three primary navigation cards (Status, Journal, Advice),
 * a watch-connection chip, and a settings/permissions footer.
 */
@Composable
fun HomeScreen(
    onOpenStatus: () -> Unit,
    onOpenJournal: () -> Unit,
    onOpenAdvice: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPermissions: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ScreenScaffold(title = "POTS Companion") { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ConnectionChip(connected = state.watchConnected)

            if (state.needsPermissions) {
                PermissionsBanner(onOpenPermissions = onOpenPermissions)
            }

            Spacer(Modifier.height(8.dp))

            BigCard(
                title = "Status",
                subtitle = state.mood.tagline,
                onClick = onOpenStatus
            ) {
                AvatarView(mood = state.mood, size = 64)
            }

            BigCard(
                title = "Medical Journal",
                subtitle = "Daily HR, HRV, sleep & episodes",
                onClick = onOpenJournal
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.padding(16.dp)
                )
            }

            BigCard(
                title = "Advice",
                subtitle = "What to do right now",
                onClick = onOpenAdvice
            ) {
                Icon(
                    Icons.Filled.Lightbulb,
                    contentDescription = null,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onOpenSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = null)
                    Text("  Settings")
                }
            }
        }
    }
}

@Composable
private fun ConnectionChip(connected: Boolean) {
    AssistChip(
        onClick = {},
        label = { Text(if (connected) "Watch connected" else "Watch not connected") },
        leadingIcon = { Icon(Icons.Filled.Watch, contentDescription = null) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (connected)
                MaterialTheme.colorScheme.secondaryContainer
            else
                MaterialTheme.colorScheme.errorContainer
        )
    )
}

@Composable
private fun PermissionsBanner(onOpenPermissions: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Bolt, contentDescription = null)
            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f)
            ) {
                Text("Finish setup", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Connect Health Connect & enable notifications",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            TextButton(onClick = onOpenPermissions) { Text("Open") }
        }
    }
}

@Composable
private fun BigCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    leading: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leading()
            Column(modifier = Modifier.padding(start = 16.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
