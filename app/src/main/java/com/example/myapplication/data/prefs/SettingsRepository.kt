package com.example.myapplication.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "pots_settings")

/**
 * App-wide user settings. Currently:
 *  - fake data toggle (developer mode)
 *  - "watch collection enabled" flag (single source of truth, mirrored to the watch via DataLayer)
 */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val FakeData = booleanPreferencesKey("fake_data")
        val CollectionEnabled = booleanPreferencesKey("collection_enabled")
    }

    val fakeData: Flow<Boolean> = context.dataStore.data.map { it[Keys.FakeData] ?: false }
    val collectionEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.CollectionEnabled] ?: true }

    suspend fun setFakeData(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FakeData] = enabled }
    }

    suspend fun setCollectionEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CollectionEnabled] = enabled }
    }
}
