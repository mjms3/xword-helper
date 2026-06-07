package com.example.xwordhelper.viewmodel

import androidx.lifecycle.ViewModel
import com.example.xwordhelper.intent.GridIntent
import com.example.xwordhelper.model.GridUiState
import com.example.xwordhelper.model.Tile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GridViewModel : ViewModel() {
    private val mutableUiState = MutableStateFlow(GridUiState())
    val uiState: StateFlow<GridUiState> = mutableUiState.asStateFlow()

    fun handleIntent(intent: GridIntent) {
        mutableUiState.value = reduce(mutableUiState.value, intent)
    }

    private fun reduce(
        state: GridUiState,
        intent: GridIntent,
    ): GridUiState =
        when (intent) {
            is GridIntent.SetWordLengths -> handleSetWordLengths(intent.lengths)
            is GridIntent.TypeLetter -> handleTypeLetter(state, intent.index, intent.char)
            is GridIntent.SwapTiles -> handleSwapTiles(state, intent.fromIndex, intent.toIndex)
            is GridIntent.ToggleFixed -> handleToggleFixed(state, intent.index)
            is GridIntent.MoveCursor -> handleMoveCursor(state, intent.index)
            is GridIntent.Backspace -> handleBackspace(state)
        }

    private fun handleSetWordLengths(lengths: List<Int>): GridUiState {
        val ranges = computeWordRanges(lengths)
        val tiles =
            lengths.flatMapIndexed { wordIndex, length ->
                val rangeStart = ranges[wordIndex].first
                List(length) { slotIndex ->
                    Tile(
                        id = rangeStart + slotIndex,
                        letter = null,
                        isFixed = false,
                    )
                }
            }
        return GridUiState(
            tiles = tiles,
            wordRanges = ranges,
            wordLengths = lengths,
            cursorIndex = 0,
        )
    }

    private fun handleTypeLetter(
        state: GridUiState,
        index: Int,
        char: Char,
    ): GridUiState {
        if (index !in state.tiles.indices) return state
        val updatedTiles =
            state.tiles
                .toMutableList()
                .also {
                    it[index] = it[index].copy(letter = char)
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
        return when {
            currentTile.letter != null -> {
                val updatedTiles =
                    state.tiles
                        .toMutableList()
                        .also { it[cursor] = currentTile.copy(letter = null) }
                        .toList()
                state.copy(tiles = updatedTiles)
            }
            cursor > 0 -> {
                val prevIndex = cursor - 1
                val updatedTiles =
                    state.tiles
                        .toMutableList()
                        .also { it[prevIndex] = it[prevIndex].copy(letter = null) }
                        .toList()
                state.copy(tiles = updatedTiles, cursorIndex = prevIndex)
            }
            else -> state
        }
    }

    private fun computeWordRanges(lengths: List<Int>): List<IntRange> {
        var offset = 0
        return lengths.map { length ->
            (offset until offset + length).also { offset += length }
        }
    }
}
