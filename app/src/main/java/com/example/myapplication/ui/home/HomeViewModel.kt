package com.example.myapplication.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.myapplication.di.container
import com.example.myapplication.domain.model.Mood
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class HomeUiState(
    val watchConnected: Boolean = false,
    val mood: Mood = Mood.UNKNOWN,
    val needsPermissions: Boolean = true
)

/**
 * Backs [HomeScreen]. Currently emits a static placeholder state — Layer 4
 * will wire this to the watch connection status, and Layer 5 will wire mood.
 */
class HomeViewModel(app: Application) : AndroidViewModel(app) {

    @Suppress("unused")
    private val container = app.container

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state
}
