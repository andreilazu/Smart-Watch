package com.example.myapplication.ui.advice

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.myapplication.di.container
import com.example.myapplication.domain.model.Advice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class AdviceUiState(
    val advice: List<Advice> = emptyList()
)

/**
 * Backs [AdviceScreen]. Static placeholder list for now — Layer 5 will replace
 * this with rule-driven output from [com.example.myapplication.domain.usecase.GenerateAdviceUseCase].
 */
class AdviceViewModel(app: Application) : AndroidViewModel(app) {

    @Suppress("unused")
    private val container = app.container

    private val _state = MutableStateFlow(
        AdviceUiState(
            advice = listOf(
                Advice(
                    id = "hydrate",
                    title = "Hydrate with electrolytes",
                    body = "Aim for 2–3 L of fluids and ~3–10 g of salt per day (per your clinician's guidance).",
                    severity = Advice.Severity.INFO
                ),
                Advice(
                    id = "stand-slow",
                    title = "Rise gradually",
                    body = "Sit up first, wait ~30 seconds, then stand. Pump calves while standing.",
                    severity = Advice.Severity.NUDGE
                ),
                Advice(
                    id = "compression",
                    title = "Compression garments",
                    body = "Knee-high or waist-high compression can blunt orthostatic HR spikes.",
                    severity = Advice.Severity.INFO
                )
            )
        )
    )
    val state: StateFlow<AdviceUiState> = _state
}
