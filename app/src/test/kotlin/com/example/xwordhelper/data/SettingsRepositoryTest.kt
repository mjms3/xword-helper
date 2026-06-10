@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.example.xwordhelper.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.xwordhelper.data.settings.DEFAULT_MAX_SESSIONS
import com.example.xwordhelper.data.settings.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsRepositoryTest {
    @get:Rule
    val tmpFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private fun createRepository(): SettingsRepository {
        val dataStore =
            PreferenceDataStoreFactory.create(
                scope = testScope,
                produceFile = { tmpFolder.newFile("test_prefs.preferences_pb") },
            )
        return SettingsRepository(dataStore)
    }

    @Test
    fun defaultMaxSessionsIsTen() =
        runTest {
            val repo = createRepository()
            val emitted = repo.maxSessionsFlow.first()
            assertEquals(DEFAULT_MAX_SESSIONS, emitted)
        }

    @Test
    fun setMaxSessionsPersistsValue() =
        runTest {
            val repo = createRepository()
            repo.setMaxSessions(15)
            val emitted = repo.maxSessionsFlow.first()
            assertEquals(15, emitted)
        }
}
