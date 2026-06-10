package com.example.xwordhelper.viewmodel

import app.cash.turbine.test
import com.example.xwordhelper.data.FakeSessionRepository
import com.example.xwordhelper.data.FakeSettingsRepository
import com.example.xwordhelper.data.db.SessionEntity
import com.example.xwordhelper.intent.GridIntent
import com.example.xwordhelper.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@Suppress("MagicNumber")
class SessionIntentsTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var sessionRepo: FakeSessionRepository
    private lateinit var settingsRepo: FakeSettingsRepository
    private lateinit var viewModel: GridViewModel

    @Before
    fun setUp() {
        sessionRepo = FakeSessionRepository()
        settingsRepo = FakeSettingsRepository()
        viewModel = GridViewModel(sessionRepo = sessionRepo, settingsRepo = settingsRepo)
    }

    @Test
    fun setWordLengthsAutoSavesPreviousSessionAndCreatesNew() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(5)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'A'))
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            viewModel.sessionsFlow.test {
                val sessions = awaitItem()
                assertEquals(2, sessions.size)
                cancel()
            }
        }

    @Test
    fun switchSessionRestoresTileState() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(5)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'A'))
            val savedId = viewModel.activeSessionId
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            viewModel.handleIntent(GridIntent.SwitchSession(savedId))
            val state = viewModel.uiState.value
            assertEquals(5, state.tiles.size)
            assertEquals('A', state.tiles[0].letter)
        }

    @Test
    fun deleteSessionRemovesFromList() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(5)))
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            val sessions = viewModel.sessionsFlow.value
            val toDelete = sessions.first { it.id != viewModel.activeSessionId }
            viewModel.handleIntent(GridIntent.DeleteSession(toDelete.id))
            viewModel.sessionsFlow.test {
                val updated = awaitItem()
                assertTrue(updated.none { it.id == toDelete.id })
                cancel()
            }
        }

    @Test
    fun oldestSessionDroppedWhenMaxSessionsExceeded() =
        runTest {
            settingsRepo.setMaxSessions(2)
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(5))) // session 1
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3))) // session 2 — limit reached
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(7))) // session 3 — oldest (session 1) dropped
            viewModel.sessionsFlow.test {
                val sessions = awaitItem()
                assertEquals(2, sessions.size)
                cancel()
            }
        }

    @Test
    fun viewModelInitWithPreexistingSessionsRestoresMostRecentOne() =
        runTest {
            // Seed the repository with two sessions before constructing ViewModel
            sessionRepo.saveSession(
                SessionEntity(
                    wordLengths = "5",
                    tilesJson = "[]",
                    createdAt = 1000L,
                ),
            )
            val newerSessionId =
                sessionRepo.saveSession(
                    SessionEntity(
                        wordLengths = "7,3",
                        tilesJson = "[]",
                        createdAt = 2000L,
                    ),
                )
            // Construct fresh ViewModel with pre-seeded repo
            val freshVm = GridViewModel(sessionRepo = sessionRepo, settingsRepo = settingsRepo)
            assertEquals(newerSessionId, freshVm.activeSessionId)
        }
}
