package com.example.myapplication.di

import android.content.Context
import com.example.myapplication.data.db.PotsDatabase
import com.example.myapplication.data.prefs.SettingsRepository

/**
 * Hand-rolled service locator. Single source of truth for repositories so each
 * ViewModel can pull what it needs without DI framework setup.
 *
 * Lives on the [com.example.myapplication.PotsApp] singleton.
 */
class AppContainer(applicationContext: Context) {

    val database: PotsDatabase = PotsDatabase.get(applicationContext)

    val settingsRepository: SettingsRepository = SettingsRepository(applicationContext)

    // Layer 4 will add: HealthConnectRepository, WearSyncRepository
    // Layer 5 will add: ClassifyMoodUseCase, GenerateAdviceUseCase, EpisodeDetector, PotsNotifier
    // Layer 6 will add: FakeSampleEmitter
}
