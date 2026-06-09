package com.example.xwordhelper.data

import com.example.xwordhelper.data.settings.DEFAULT_MAX_SESSIONS
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSettingsRepository {
    private val maxSessionsState = MutableStateFlow(DEFAULT_MAX_SESSIONS)
    val maxSessionsFlow: Flow<Int> = maxSessionsState

    suspend fun setMaxSessions(n: Int) {
        maxSessionsState.value = n
    }
}
