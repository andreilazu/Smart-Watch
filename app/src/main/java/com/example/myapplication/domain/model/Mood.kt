package com.example.myapplication.domain.model

/**
 * Avatar mood buckets. Drives the emoji + label on Status / Home screens.
 * Layer 5 will compute this from vitals + episodes; Layer 2 just renders it.
 */
enum class Mood(
    val emoji: String,
    val label: String,
    val tagline: String
) {
    BEACH_COOL(
        emoji = "🏖️",                 // 🏖️
        label = "Cruising",
        tagline = "Heart rate steady, sleep was solid. Ride the wave."
    ),
    TIRED_ZOMBIE(
        emoji = "😴",                       // 😴
        label = "Running on fumes",
        tagline = "Sleep was light. Pace yourself today."
    ),
    GRUMPY(
        emoji = "😠",                       // 😠
        label = "Cranky",
        tagline = "An orthostatic spike happened. Hydrate and rest."
    ),
    ANXIOUS(
        emoji = "😰",                       // 😰
        label = "Edgy",
        tagline = "HRV is low, baseline HR is up. Slow breathing helps."
    ),
    WOBBLY(
        emoji = "🥵",                       // 🥵
        label = "Wobbly right now",
        tagline = "HR is high while standing — sit or lie down."
    ),
    UNKNOWN(
        emoji = "😶",                       // 😶
        label = "Calibrating",
        tagline = "Not enough data yet — keep the watch on."
    )
}
