@file:OptIn(androidx.core.os.BuildCompat.PrereleaseSdkCheck::class)

package com.example.myapplication.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import com.example.myapplication.model.QuestStatus
import com.example.myapplication.model.User
import com.example.myapplication.model.VerificationType
import com.example.myapplication.repository.Quest
import com.example.myapplication.viewmodel.MainViewModel

@Composable
fun ChallengeScreen(vm: MainViewModel) {
    val challenge = vm.activeChallenge
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { _ ->
        vm.refreshHealthPermissionState()
    }

    LaunchedEffect(challenge?.quest?.id) {
        vm.refreshActiveChallengeProgress()
    }

    if (challenge == null) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "No active challenge",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.outline
            )
            Text(
                text = "Accept a quest from Home or pick one from Accepted.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val quest = challenge.quest
    val userA = challenge.userA
    val userB = challenge.userB
    val hobby = challenge.hobby

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = if (quest?.status == QuestStatus.COMPLETED) "Challenge Complete!" else "Challenge in Progress",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (quest != null) {
            QuestInfoSection(
                quest = quest,
                locationText = challenge.location,
                targetText = challenge.targetText,
                currentProgress = challenge.progressA.toFloat(),
                hobby = hobby?.verificationType,
                currentSteps = vm.currentSteps,
                currentActiveMinutes = vm.currentActiveMinutes
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            !vm.healthConnectAvailable -> {
                Text(
                    text = "Install Health Connect to track your progress automatically.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        context.startActivity(vm.getHealthConnectInstallIntent())
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Install Health Connect")
                }
            }
            !vm.healthPermissionsGranted -> {
                Text(
                    text = "Grant Health Connect permissions to verify your steps and workouts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { permissionLauncher.launch(vm.healthPermissions) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Grant Health Permissions")
                }
            }
            else -> {
                OutlinedButton(
                    onClick = { vm.refreshActiveChallengeProgress() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Refresh Progress")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Participants",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (userA != null) {
            UserInfoCard(title = "You", user = userA)
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (userB != null) {
            UserInfoCard(title = "Partner", user = userB)
        }
    }
}

@Composable
fun QuestInfoSection(
    quest: Quest,
    locationText: String,
    targetText: String,
    currentProgress: Float,
    hobby: VerificationType?,
    currentSteps: Long,
    currentActiveMinutes: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Quest Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Goal: $targetText", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Duration: ${quest.durationDays} days", style = MaterialTheme.typography.bodyMedium)

            when (hobby) {
                VerificationType.STEPS -> {
                    val target = quest.targetSteps ?: 0
                    Text(
                        text = "Your steps: $currentSteps / $target",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                VerificationType.ACTIVE_MINUTES -> {
                    val target = quest.targetActiveMinutes ?: 0
                    Text(
                        text = "Active minutes: $currentActiveMinutes / $target",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                else -> {}
            }

            LinearProgressIndicator(
                progress = { currentProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.primary,
            )

            Text(
                text = "${(currentProgress * 100).toInt()}% complete",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(text = locationText, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun UserInfoCard(title: String, user: User) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = user.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = "City: ${user.city}", style = MaterialTheme.typography.bodyMedium)
            if (user.age > 0) {
                Text(text = "Age: ${user.age}", style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Interests:", style = MaterialTheme.typography.labelMedium)
            Text(text = user.hobbyIds.joinToString(", "), style = MaterialTheme.typography.bodySmall)
        }
    }
}
