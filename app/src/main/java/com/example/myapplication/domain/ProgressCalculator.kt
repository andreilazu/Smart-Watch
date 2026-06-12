package com.example.myapplication.domain

import com.example.myapplication.model.Hobby
import com.example.myapplication.model.VerificationType
import com.example.myapplication.repository.Quest

object ProgressCalculator {

    fun calculateProgress(
        quest: Quest,
        hobby: Hobby?,
        stepsSinceBaseline: Long,
        activeMinutesSinceStart: Int
    ): Double {
        return when (hobby?.verificationType) {
            VerificationType.STEPS -> {
                val target = quest.targetSteps ?: hobby.defaultTargetSteps ?: return 0.0
                if (target <= 0) 0.0 else (stepsSinceBaseline.toDouble() / target).coerceIn(0.0, 1.0)
            }
            VerificationType.ACTIVE_MINUTES -> {
                val target = quest.targetActiveMinutes ?: hobby.defaultTargetMinutes ?: return 0.0
                if (target <= 0) 0.0 else (activeMinutesSinceStart.toDouble() / target).coerceIn(0.0, 1.0)
            }
            else -> quest.progressA
        }
    }

    fun isCompleted(progress: Double): Boolean = progress >= 1.0

    fun formatLocationText(quest: Quest): String {
        val name = quest.suggestedLocationName
        return if (name != null) {
            "Suggested spot: $name — or anywhere you like"
        } else {
            "Do this anywhere in your city"
        }
    }

    fun formatTargetText(quest: Quest, hobby: Hobby?): String {
        return when (hobby?.verificationType) {
            VerificationType.STEPS -> {
                val steps = quest.targetSteps ?: hobby.defaultTargetSteps ?: 0
                "$steps steps in ${quest.durationDays} days"
            }
            VerificationType.ACTIVE_MINUTES -> {
                val minutes = quest.targetActiveMinutes ?: hobby.defaultTargetMinutes ?: 0
                "$minutes active minutes in ${quest.durationDays} days"
            }
            else -> "${quest.durationDays} day challenge"
        }
    }
}
