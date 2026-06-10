package com.example.xwordhelper.data.settings

import kotlinx.coroutines.flow.Flow

interface SettingsRepositoryContract {
    val maxSessionsFlow: Flow<Int>

    suspend fun setMaxSessions(n: Int)
}
