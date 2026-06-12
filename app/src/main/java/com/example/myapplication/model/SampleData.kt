package com.example.myapplication.model

object SampleData {
    val hobbies = listOf(
        Hobby(
            id = "running",
            name = "Running",
            verificationType = VerificationType.STEPS,
            defaultTargetSteps = 10_000,
            eligibleLocationIds = listOf("l1", "l5", "l6")
        ),
        Hobby(
            id = "walking",
            name = "Walking",
            verificationType = VerificationType.STEPS,
            defaultTargetSteps = 8_000,
            eligibleLocationIds = listOf("l1", "l3", "l5")
        ),
        Hobby(
            id = "gym",
            name = "Gym",
            verificationType = VerificationType.ACTIVE_MINUTES,
            defaultTargetMinutes = 150,
            eligibleLocationIds = listOf("l2", "l7")
        ),
        Hobby(
            id = "tennis",
            name = "Tennis",
            verificationType = VerificationType.CHECK_IN,
            eligibleLocationIds = listOf("l1", "l2")
        ),
        Hobby(
            id = "chess",
            name = "Chess",
            verificationType = VerificationType.CHECK_IN,
            eligibleLocationIds = listOf("l3")
        ),
        Hobby(
            id = "coding",
            name = "Innovation Hub",
            verificationType = VerificationType.CHECK_IN,
            eligibleLocationIds = listOf("l4")
        )
    )

    val locations = listOf(
        Location("l1", "Central Park", "New York"),
        Location("l2", "City Sports Center", "New York"),
        Location("l3", "Grand Library", "New York"),
        Location("l4", "Innovation Hub", "New York"),
        Location("l5", "Golden Gate Park", "San Francisco"),
        Location("l6", "Riverside Path", "New York"),
        Location("l7", "Iron Paradise Gym", "New York")
    )
}
