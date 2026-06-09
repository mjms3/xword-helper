package com.example.xwordhelper.data

import com.example.xwordhelper.data.db.SessionEntity
import com.example.xwordhelper.data.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeSessionRepository : SessionRepository {
    private val sessions = mutableListOf<SessionEntity>()
    private val sessionsFlow = MutableStateFlow<List<SessionEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAllSessions(): Flow<List<SessionEntity>> = sessionsFlow.asStateFlow()

    override suspend fun saveSession(session: SessionEntity): Long {
        val id = if (session.id == 0L) nextId++ else session.id
        val saved = session.copy(id = id)
        sessions.removeAll { it.id == id }
        sessions.add(saved)
        sessionsFlow.value = sessions.sortedByDescending { it.createdAt }
        return id
    }

    override suspend fun deleteSession(id: Long) {
        sessions.removeAll { it.id == id }
        sessionsFlow.value = sessions.sortedByDescending { it.createdAt }
    }

    override suspend fun getSession(id: Long): SessionEntity? = sessions.find { it.id == id }

    override suspend fun getOldestSession(): SessionEntity? = sessions.minByOrNull { it.createdAt }
}
