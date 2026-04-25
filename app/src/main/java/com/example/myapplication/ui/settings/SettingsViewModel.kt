package com.example.myapplication.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.di.container
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val fakeData: Boolean = false,
    val collectionEnabled: Boolean = true
)

/**
 * Backs [SettingsScreen]. Reads/writes the DataStore-backed [SettingsRepository].
 */
class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = app.container.settingsRepository

    val state: StateFlow<SettingsUiState> = combine(
        repo.fakeData,
        repo.collectionEnabled
    ) { fake, collecting ->
        SettingsUiState(fakeData = fake, collectionEnabled = collecting)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SettingsUiState())

    fun setFakeData(enabled: Boolean) {
        viewModelScope.launch { repo.setFakeData(enabled) }
    }

    fun setCollectionEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.setCollectionEnabled(enabled) }
    }
}
