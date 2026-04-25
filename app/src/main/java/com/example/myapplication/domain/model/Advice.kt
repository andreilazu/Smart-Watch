package com.example.myapplication.domain.model

/** A single actionable suggestion shown on the Advice screen. */
data class Advice(
    val id: String,
    val title: String,
    val body: String,
    val severity: Severity = Severity.INFO
) {
    enum class Severity { INFO, NUDGE, ALERT }
}
