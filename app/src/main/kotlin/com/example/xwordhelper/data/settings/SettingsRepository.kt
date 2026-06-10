package com.example.xwordhelper.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepositoryContract {
    override val maxSessionsFlow: Flow<Int> =
        dataStore.data.map {
            it[MAX_SESSIONS_KEY] ?: DEFAULT_MAX_SESSIONS
        }

    override suspend fun setMaxSessions(n: Int) {
        dataStore.edit { it[MAX_SESSIONS_KEY] = n }
    }
}
