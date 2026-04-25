package com.example.myapplication.ui.onboarding

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.myapplication.di.container
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class PermissionsUiState(
    val healthConnectGranted: Boolean = false,
    val notificationsGranted: Boolean = false
)

/**
 * Backs [PermissionsScreen]. Layer 4 will plug in real Health Connect + POST_NOTIFICATIONS
 * permission checks; for now it just exposes the toggles as state.
 */
class PermissionsViewModel(app: Application) : AndroidViewModel(app) {

    @Suppress("unused")
    private val container = app.container

    private val _state = MutableStateFlow(PermissionsUiState())
    val state: StateFlow<PermissionsUiState> = _state

    fun setHealthConnectGranted(granted: Boolean) {
        _state.value = _state.value.copy(healthConnectGranted = granted)
    }

    fun setNotificationsGranted(granted: Boolean) {
        _state.value = _state.value.copy(notificationsGranted = granted)
    }
}
