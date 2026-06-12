package com.example.myapplication.model

data class Hobby(
    val id: String = "",
    val name: String = "",
    val verificationType: VerificationType = VerificationType.STEPS,
    val defaultTargetSteps: Long? = null,
    val defaultTargetMinutes: Int? = null,
    val eligibleLocationIds: List<String> = emptyList()
)
