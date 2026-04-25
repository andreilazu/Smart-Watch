package com.example.myapplication.ui.status

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.myapplication.di.container
import com.example.myapplication.domain.model.Mood
import com.example.myapplication.domain.model.VitalsSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class StatusUiState(
    val mood: Mood = Mood.UNKNOWN,
    val vitals: VitalsSnapshot = VitalsSnapshot(),
    val explanation: List<String> = emptyList()
)

/**
 * Backs [StatusScreen]. Static placeholder for now — Layer 5 wires it to the
 * mood classifier + repositories.
 */
class StatusViewModel(app: Application) : AndroidViewModel(app) {

    @Suppress("unused")
    private val container = app.container

    private val _state = MutableStateFlow(
        StatusUiState(
            mood = Mood.UNKNOWN,
            explanation = listOf("Waiting for samples from your watch.")
        )
    )
    val state: StateFlow<StatusUiState> = _state
}
