package com.example.myapplication.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.CollectionRepository
import com.example.myapplication.data.protocol.HrSampleDto
import com.example.myapplication.data.protocol.PostureSampleDto
import com.example.myapplication.service.CollectionService
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeWearUiState(
    val isRunning: Boolean = false,
    val latestHr: HrSampleDto? = null,
    val latestPosture: PostureSampleDto? = null
)

class HomeWearViewModel(app: Application) : AndroidViewModel(app) {

    val state: StateFlow<HomeWearUiState> = combine(
        CollectionRepository.isRunning,
        CollectionRepository.latestHr,
        CollectionRepository.latestPosture
    ) { running, hr, posture ->
        HomeWearUiState(running, hr, posture)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, HomeWearUiState())

    fun toggle() {
        val ctx = getApplication<Application>()
        if (CollectionRepository.isRunning.value) {
            CollectionService.stop(ctx)
        } else {
            CollectionService.start(ctx)
        }
    }
}
