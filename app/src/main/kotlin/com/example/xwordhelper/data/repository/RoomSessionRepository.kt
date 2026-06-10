package com.example.xwordhelper.data.repository

import com.example.xwordhelper.data.db.SessionDao
import com.example.xwordhelper.data.db.SessionEntity
import kotlinx.coroutines.flow.Flow

class RoomSessionRepository(
    private val dao: SessionDao,
) : SessionRepository {
    override fun observeAllSessions(): Flow<List<SessionEntity>> = dao.observeAll()

    override suspend fun saveSession(session: SessionEntity): Long = dao.insert(session)

    override suspend fun deleteSession(id: Long) {
        val entity = dao.getById(id) ?: return
        dao.delete(entity)
    }

    override suspend fun getSession(id: Long): SessionEntity? = dao.getById(id)

    override suspend fun getOldestSession(): SessionEntity? = dao.getOldest()
}
