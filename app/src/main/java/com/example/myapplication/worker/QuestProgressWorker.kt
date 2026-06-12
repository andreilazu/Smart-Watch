package com.example.myapplication.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.myapplication.domain.ProgressCalculator
import com.example.myapplication.health.HealthConnectManager
import com.example.myapplication.model.Hobby
import com.example.myapplication.model.QuestStatus
import com.example.myapplication.model.VerificationType
import com.example.myapplication.repository.FirebaseRepository
import com.example.myapplication.repository.Quest

class QuestProgressWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val userId = inputData.getString(KEY_USER_ID) ?: return Result.failure()
        val repository = FirebaseRepository()
        val healthManager = HealthConnectManager(applicationContext)

        if (!healthManager.isAvailable() || !healthManager.hasAllPermissions()) {
            return Result.success()
        }

        val hobbies = repository.getHobbies().associateBy { it.id }
        val activeQuests = repository.getActiveQuestsForUser(userId)

        for (quest in activeQuests) {
            val hobby = hobbies[quest.hobbyId]
            val startMillis = quest.startDateMillis ?: continue
            val updated = syncQuestProgress(quest, hobby, healthManager, startMillis)
            if (updated != quest) {
                repository.updateQuest(updated)
            }
        }

        return Result.success()
    }

    private suspend fun syncQuestProgress(
        quest: Quest,
        hobby: Hobby?,
        healthManager: HealthConnectManager,
        startMillis: Long
    ): Quest {
        val stepsBaseline = quest.stepsBaseline ?: 0L
        val totalSteps = healthManager.getTotalSteps(startMillis)
        val stepsSinceBaseline = (totalSteps - stepsBaseline).coerceAtLeast(0)
        val activeMinutes = healthManager.getActiveMinutes(startMillis)

        val progress = when (hobby?.verificationType) {
            VerificationType.STEPS -> ProgressCalculator.calculateProgress(
                quest, hobby, stepsSinceBaseline, activeMinutes
            )
            VerificationType.ACTIVE_MINUTES -> ProgressCalculator.calculateProgress(
                quest, hobby, stepsSinceBaseline, activeMinutes
            )
            else -> quest.progressA
        }

        val status = if (ProgressCalculator.isCompleted(progress)) {
            QuestStatus.COMPLETED
        } else {
            quest.status
        }

        return quest.copy(progressA = progress, status = status)
    }

    companion object {
        const val KEY_USER_ID = "user_id"
        const val WORK_NAME = "quest_progress_sync"
    }
}
