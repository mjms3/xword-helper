package com.example.xwordhelper.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.example.xwordhelper.data.db.AppDatabase
import com.example.xwordhelper.data.db.SessionDao
import com.example.xwordhelper.data.db.SessionEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SessionDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: SessionDao

    @Before
    fun setUp() {
        db =
            Room
                .inMemoryDatabaseBuilder(
                    ApplicationProvider.getApplicationContext(),
                    AppDatabase::class.java,
                ).allowMainThreadQueries()
                .build()
        dao = db.sessionDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insertThenObserveAllEmitsEntity() =
        runTest {
            val entity = SessionEntity(wordLengths = "7,3", tilesJson = "[]", createdAt = 1000L)
            val insertedId = dao.insert(entity)

            dao.observeAll().test {
                val list = awaitItem()
                assertEquals(1, list.size)
                assertEquals(insertedId, list[0].id)
                assertEquals("7,3", list[0].wordLengths)
                cancel()
            }
        }

    @Test
    fun deleteRemovesEntity() =
        runTest {
            val entity = SessionEntity(wordLengths = "5", tilesJson = "[]", createdAt = 2000L)
            val id = dao.insert(entity)
            dao.delete(entity.copy(id = id))

            dao.observeAll().test {
                assertEquals(0, awaitItem().size)
                cancel()
            }
        }

    @Test
    fun getByIdReturnsCorrectEntity() =
        runTest {
            val entity = SessionEntity(wordLengths = "3,4", tilesJson = "[]", createdAt = 3000L)
            val id = dao.insert(entity)
            val found = dao.getById(id)
            assertEquals(id, found?.id)
        }

    @Test
    fun getOldestReturnsEntityWithMinCreatedAt() =
        runTest {
            dao.insert(SessionEntity(wordLengths = "5", tilesJson = "[]", createdAt = 5000L))
            dao.insert(SessionEntity(wordLengths = "3", tilesJson = "[]", createdAt = 1000L))
            dao.insert(SessionEntity(wordLengths = "7", tilesJson = "[]", createdAt = 3000L))
            val oldest = dao.getOldest()
            assertEquals(1000L, oldest?.createdAt)
        }

    @Test
    fun getByIdReturnsNullForMissingId() =
        runTest {
            assertNull(dao.getById(999L))
        }
}
