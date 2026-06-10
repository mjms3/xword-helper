package com.example.xwordhelper.data.repository

import com.example.xwordhelper.data.db.SessionEntity
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun observeAllSessions(): Flow<List<SessionEntity>>

    suspend fun saveSession(session: SessionEntity): Long

    suspend fun deleteSession(id: Long)

    suspend fun getSession(id: Long): SessionEntity?

    suspend fun getOldestSession(): SessionEntity?
}
