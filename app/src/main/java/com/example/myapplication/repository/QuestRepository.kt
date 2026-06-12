package com.example.myapplication.repository

import com.example.myapplication.model.QuestStatus

data class Quest(
    val id: String,
    val userAId: String,
    val userBId: String,
    val hobbyId: String,
    val locationId: String? = null,
    val suggestedLocationName: String? = null,
    val city: String,
    val targetDistanceKm: Double,
    val targetSteps: Long? = null,
    val targetActiveMinutes: Int? = null,
    val durationDays: Int,
    val startDateMillis: Long? = null,
    val stepsBaseline: Long? = null,
    val progressA: Double = 0.0,
    val progressB: Double = 0.0,
    val status: QuestStatus = QuestStatus.PENDING
)
