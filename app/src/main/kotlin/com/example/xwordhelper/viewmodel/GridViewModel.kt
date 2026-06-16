package com.example.xwordhelper.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.xwordhelper.BuildConfig
import com.example.xwordhelper.data.db.SessionEntity
import com.example.xwordhelper.data.db.TileListConverter
import com.example.xwordhelper.data.repository.SessionRepository
import com.example.xwordhelper.data.settings.DEFAULT_MAX_SESSIONS
import com.example.xwordhelper.data.settings.SettingsRepositoryContract
import com.example.xwordhelper.intent.GridIntent
import com.example.xwordhelper.model.GridUiState
import com.example.xwordhelper.model.Tile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal fun findMutatedFixedTile(
    old: List<Tile>,
    new: List<Tile>,
): Tile? {
    val newById = new.associateBy { it.id }
    return old.firstOrNull { previous ->
        previous.isFixed &&
            newById[previous.id]?.let { it.isFixed && it.letter != previous.letter } == true
    }
}

@Suppress("TooManyFunctions")
class GridViewModel(
    private val sessionRepo: SessionRepository,
    private val settingsRepo: SettingsRepositoryContract,
) : ViewModel() {
    constructor() : this(NoOpSessionRepository(), NoOpSettingsRepository())

    private val mutableUiState = MutableStateFlow(GridUiState())
    val uiState: StateFlow<GridUiState> = mutableUiState.asStateFlow()

    val sessionsFlow: StateFlow<List<SessionEntity>> =
        sessionRepo
            .observeAllSessions()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    var activeSessionId: Long = 0L
        private set
    private var activeSessionCreatedAt: Long = 0L

    private val maxSessionsState = MutableStateFlow(DEFAULT_MAX_SESSIONS)
    val maxSessionsFlow: StateFlow<Int> = maxSessionsState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepo.maxSessionsFlow.collect { maxSessionsState.value = it }
        }

        viewModelScope.launch {
            val existingSessions = sessionRepo.observeAllSessions().first()
            if (existingSessions.isNotEmpty()) {
                val latest = existingSessions.maxBy { it.createdAt }
                activeSessionId = latest.id
                activeSessionCreatedAt = latest.createdAt
                val lengths = latest.wordLengths.split(",").mapNotNull { it.trim().toIntOrNull() }
                if (lengths.isNotEmpty()) {
                    val ranges = computeWordRanges(lengths)
                    val savedTiles = TileListConverter().toTileList(latest.tilesJson)
                    val tiles = savedTiles.ifEmpty { buildEmptyTiles(lengths, ranges) }
                    mutableUiState.value =
                        GridUiState(
                            tiles = tiles,
                            wordRanges = ranges,
                            wordLengths = lengths,
                            cursorIndex = 0,
                            keyboardRequested = false,
                        )
                }
            }
        }
    }

    fun setMaxSessions(n: Int) {
        maxSessionsState.value = n
        viewModelScope.launch {
            settingsRepo.setMaxSessions(n)
            evictToLimit()
        }
    }

    fun handleIntent(intent: GridIntent) {
        when (intent) {
            is GridIntent.SwitchSession -> handleSwitchSession(intent.id)
            is GridIntent.DeleteSession -> handleDeleteSession(intent.id)
            else -> {
                val previousTiles = mutableUiState.value.tiles
                val newState = reduce(mutableUiState.value, intent)
                assertFixedLettersUnchanged(previousTiles, newState.tiles)
                mutableUiState.value = newState
                if (isTileModifyingIntent(intent)) saveCurrentSession()
            }
        }
    }

    private fun assertFixedLettersUnchanged(
        old: List<Tile>,
        new: List<Tile>,
    ) {
        if (BuildConfig.DEBUG) {
            val violator = findMutatedFixedTile(old, new)
            check(violator == null) {
                "Fixed tile invariant violated: tile id=${violator?.id} letter changed while isFixed=true"
            }
        }
    }

    private fun isTileModifyingIntent(intent: GridIntent): Boolean =
        intent is GridIntent.TypeLetter ||
            intent is GridIntent.Backspace ||
            intent is GridIntent.SwapTiles ||
            intent is GridIntent.ToggleFixed

    private fun saveCurrentSession() {
        val state = mutableUiState.value
        val id = activeSessionId
        if (id == 0L || state.wordLengths.isEmpty()) return
        val tileConverter = TileListConverter()
        val createdAt = activeSessionCreatedAt
        viewModelScope.launch {
            sessionRepo.saveSession(
                SessionEntity(
                    id = id,
                    wordLengths = state.wordLengths.joinToString(","),
                    tilesJson = tileConverter.fromTileList(state.tiles),
                    createdAt = createdAt,
                ),
            )
        }
    }

    private fun reduce(
        state: GridUiState,
        intent: GridIntent,
    ): GridUiState =
        when (intent) {
            is GridIntent.SetWordLengths -> handleSetWordLengths(intent.lengths, intent.initialLetters)
            is GridIntent.TypeLetter -> handleTypeLetter(state, intent.index, intent.char)
            is GridIntent.SwapTiles -> handleSwapTiles(state, intent.fromIndex, intent.toIndex)
            is GridIntent.ToggleFixed -> handleToggleFixed(state, intent.index)
            is GridIntent.MoveCursor -> handleMoveCursor(state, intent.index)
            is GridIntent.Backspace -> handleBackspace(state)
            is GridIntent.ClearKeyboardRequested -> state.copy(keyboardRequested = false, focusTileRequested = false)
            is GridIntent.SwitchSession -> state
            is GridIntent.DeleteSession -> state
        }

    private fun handleSetWordLengths(
        lengths: List<Int>,
        initialLetters: List<Char> = emptyList(),
    ): GridUiState {
        val currentState = mutableUiState.value
        val currentActiveId = activeSessionId
        val tileConverter = TileListConverter()
        val ranges = computeWordRanges(lengths)
        val tiles =
            lengths.flatMapIndexed { wordIndex, length ->
                val rangeStart = ranges[wordIndex].first
                List(length) { slotIndex ->
                    Tile(
                        id = rangeStart + slotIndex,
                        letter = initialLetters.getOrNull(rangeStart + slotIndex),
                        isFixed = false,
                    )
                }
            }
        viewModelScope.launch {
            if (currentActiveId != 0L) {
                sessionRepo.saveSession(
                    SessionEntity(
                        id = currentActiveId,
                        wordLengths = currentState.wordLengths.joinToString(","),
                        tilesJson = tileConverter.fromTileList(currentState.tiles),
                        createdAt = activeSessionCreatedAt,
                    ),
                )
            }
            val newCreatedAt = System.currentTimeMillis()
            val newId =
                sessionRepo.saveSession(
                    SessionEntity(
                        id = 0L,
                        wordLengths = lengths.joinToString(","),
                        tilesJson = tileConverter.fromTileList(tiles),
                        createdAt = newCreatedAt,
                    ),
                )
            activeSessionId = newId
            activeSessionCreatedAt = newCreatedAt
            evictToLimit()
        }
        return GridUiState(
            tiles = tiles,
            wordRanges = ranges,
            wordLengths = lengths,
            cursorIndex = if (tiles.isEmpty()) 0 else minOf(initialLetters.size, tiles.size - 1),
            keyboardRequested = initialLetters.isEmpty(),
            focusTileRequested = true,
        )
    }

    private fun handleSwitchSession(id: Long) {
        viewModelScope.launch {
            val entity = sessionRepo.getSession(id) ?: return@launch
            val lengths = entity.wordLengths.split(",").mapNotNull { it.trim().toIntOrNull() }
            val ranges = computeWordRanges(lengths)
            val savedTiles = TileListConverter().toTileList(entity.tilesJson)
            val tiles = savedTiles.ifEmpty { buildEmptyTiles(lengths, ranges) }
            activeSessionId = id
            activeSessionCreatedAt = entity.createdAt
            mutableUiState.value =
                GridUiState(
                    tiles = tiles,
                    wordRanges = ranges,
                    wordLengths = lengths,
                    cursorIndex = 0,
                    keyboardRequested = false,
                )
        }
    }

    private fun handleDeleteSession(id: Long) {
        viewModelScope.launch {
            sessionRepo.deleteSession(id)
        }
    }

    private suspend fun evictToLimit() {
        val maxSessions = maxSessionsState.value
        val allSessions = sessionRepo.observeAllSessions().first()
        val excess = allSessions.size - maxSessions
        if (excess > 0) {
            allSessions
                .sortedBy { it.createdAt }
                .take(excess)
                .filter { it.id != activeSessionId }
                .forEach { sessionRepo.deleteSession(it.id) }
        }
    }

    private fun handleTypeLetter(
        state: GridUiState,
        index: Int,
        char: Char,
    ): GridUiState {
        val target = state.tiles.getOrNull(index)?.takeIf { !it.isFixed } ?: return state
        val updatedTiles =
            state.tiles
                .toMutableList()
                .also {
                    it[index] = target.copy(letter = char)
                }.toList()
        return state.copy(tiles = updatedTiles)
    }

    private fun handleSwapTiles(
        state: GridUiState,
        fromIndex: Int,
        toIndex: Int,
    ): GridUiState {
        val swapBlocked =
            fromIndex == toIndex ||
                fromIndex !in state.tiles.indices ||
                toIndex !in state.tiles.indices ||
                state.tiles[fromIndex].isFixed ||
                state.tiles[toIndex].isFixed
        if (swapBlocked) return state
        val source = state.tiles[fromIndex]
        val target = state.tiles[toIndex]
        val newTiles =
            state.tiles
                .toMutableList()
                .also {
                    it[fromIndex] = target
                    it[toIndex] = source
                }.toList()
        return state.copy(tiles = newTiles)
    }

    private fun handleToggleFixed(
        state: GridUiState,
        index: Int,
    ): GridUiState {
        val target = state.tiles.getOrNull(index)
        if (target?.letter == null) return state
        val updatedTiles =
            state.tiles
                .toMutableList()
                .also {
                    it[index] = target.copy(isFixed = !target.isFixed)
                }.toList()
        return state.copy(tiles = updatedTiles)
    }

    private fun handleMoveCursor(
        state: GridUiState,
        index: Int,
    ): GridUiState =
        if (index in state.tiles.indices) {
            state.copy(cursorIndex = index)
        } else {
            state
        }

    private fun handleBackspace(state: GridUiState): GridUiState {
        val cursor = state.cursorIndex
        val currentTile = state.tiles.getOrNull(cursor) ?: return state
        val newCursor = maxOf(0, cursor - 1)
        return if (currentTile.isFixed) {
            state.copy(cursorIndex = newCursor)
        } else {
            val updatedTiles =
                state.tiles
                    .toMutableList()
                    .also { it[cursor] = currentTile.copy(letter = null) }
                    .toList()
            state.copy(tiles = updatedTiles, cursorIndex = newCursor)
        }
    }

    private fun buildEmptyTiles(
        lengths: List<Int>,
        ranges: List<IntRange>,
    ): List<Tile> =
        lengths.flatMapIndexed { wordIndex, length ->
            val start = ranges[wordIndex].first
            List(length) { slotIndex -> Tile(id = start + slotIndex, letter = null, isFixed = false) }
        }

    private fun computeWordRanges(lengths: List<Int>): List<IntRange> {
        var offset = 0
        return lengths.map { length ->
            (offset until offset + length).also { offset += length }
        }
    }

    private class NoOpSessionRepository : SessionRepository {
        override fun observeAllSessions(): Flow<List<SessionEntity>> = flowOf(emptyList())

        override suspend fun saveSession(session: SessionEntity): Long = 0L

        override suspend fun deleteSession(id: Long) = Unit

        override suspend fun getSession(id: Long): SessionEntity? = null

        override suspend fun getOldestSession(): SessionEntity? = null
    }

    private class NoOpSettingsRepository : SettingsRepositoryContract {
        override val maxSessionsFlow: Flow<Int> = flowOf(DEFAULT_MAX_SESSIONS)

        override suspend fun setMaxSessions(n: Int) = Unit
    }
}
