package com.example.myapplication.ui.journal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.myapplication.data.db.entity.Episode
import com.example.myapplication.di.container
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class DailySummary(
    val avgHr: Int? = null,
    val maxHr: Int? = null,
    val hrvMs: Float? = null,
    val sleepMinutes: Int? = null,
    val episodeCount: Int = 0
)

data class JournalUiState(
    val today: DailySummary = DailySummary(),
    val recentEpisodes: List<Episode> = emptyList()
)

/**
 * Backs [JournalScreen]. Currently empty placeholder — Layer 4 will populate
 * stats from Room + Health Connect.
 */
class JournalViewModel(app: Application) : AndroidViewModel(app) {

    @Suppress("unused")
    private val container = app.container

    private val _state = MutableStateFlow(JournalUiState())
    val state: StateFlow<JournalUiState> = _state
}
