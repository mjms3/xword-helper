package com.example.xwordhelper.data

import com.example.xwordhelper.data.settings.DEFAULT_MAX_SESSIONS
import com.example.xwordhelper.data.settings.SettingsRepositoryContract
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSettingsRepository : SettingsRepositoryContract {
    private val maxSessionsState = MutableStateFlow(DEFAULT_MAX_SESSIONS)
    override val maxSessionsFlow: Flow<Int> = maxSessionsState

    override suspend fun setMaxSessions(n: Int) {
        maxSessionsState.value = n
    }
}
