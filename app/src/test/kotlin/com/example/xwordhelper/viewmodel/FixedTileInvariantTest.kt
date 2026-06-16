package com.example.xwordhelper.viewmodel

import com.example.xwordhelper.intent.GridIntent
import com.example.xwordhelper.model.Tile
import com.example.xwordhelper.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@Suppress("MagicNumber")
class FixedTileInvariantTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: GridViewModel

    @Before
    fun setUp() {
        viewModel = GridViewModel()
    }

    @Test
    fun fixedTileLetterChangedDetected() {
        val oldTiles = listOf(Tile(id = 0, letter = 'A', isFixed = true))
        val newTiles = listOf(Tile(id = 0, letter = 'B', isFixed = true))
        val violator = findMutatedFixedTile(oldTiles, newTiles)
        assertEquals(0, violator?.id)
    }

    @Test
    fun fixedTileUnchangedReturnsNull() {
        val oldTiles = listOf(Tile(id = 0, letter = 'A', isFixed = true))
        val newTiles = listOf(Tile(id = 0, letter = 'A', isFixed = true))
        assertNull(findMutatedFixedTile(oldTiles, newTiles))
    }

    @Test
    fun fixedTileSwappedToNewIndexByIdReturnsNull() {
        val tileA = Tile(id = 0, letter = 'A', isFixed = true)
        val tileB = Tile(id = 1, letter = 'B', isFixed = false)
        val oldTiles = listOf(tileA, tileB)
        val newTiles = listOf(tileB, tileA)
        assertNull(findMutatedFixedTile(oldTiles, newTiles))
    }

    @Test
    fun unfixedTileLetterChangedReturnsNull() {
        val oldTiles = listOf(Tile(id = 0, letter = 'A', isFixed = false))
        val newTiles = listOf(Tile(id = 0, letter = 'B', isFixed = false))
        assertNull(findMutatedFixedTile(oldTiles, newTiles))
    }

    @Test
    fun fixedTileAbsentInNewListReturnsNull() {
        val oldTiles =
            listOf(
                Tile(id = 0, letter = 'A', isFixed = true),
                Tile(id = 1, letter = 'B', isFixed = false),
            )
        val newTiles = listOf(Tile(id = 2, letter = 'C', isFixed = false))
        assertNull(findMutatedFixedTile(oldTiles, newTiles))
    }

    @Test
    fun newSessionReplacesFixedTileWithUnfixedSameIdReturnsNull() {
        val oldTiles =
            listOf(
                Tile(id = 0, letter = 'A', isFixed = true),
                Tile(id = 1, letter = 'B', isFixed = false),
            )
        val newTiles =
            listOf(
                Tile(id = 0, letter = null, isFixed = false),
                Tile(id = 1, letter = null, isFixed = false),
            )
        assertNull(findMutatedFixedTile(oldTiles, newTiles))
    }

    @Test
    fun legitimateTransitionSequenceDoesNotThrow() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'A'))
            viewModel.handleIntent(GridIntent.ToggleFixed(0))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'B'))
            viewModel.handleIntent(GridIntent.TypeLetter(1, 'C'))
            viewModel.handleIntent(GridIntent.SwapTiles(1, 2))
        }

    @Test
    fun newSessionAfterFixedTilesDoesNotCrash() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'A'))
            viewModel.handleIntent(GridIntent.ToggleFixed(0))
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            val state = viewModel.uiState.value
            assertEquals(3, state.tiles.size)
            state.tiles.forEach { tile ->
                assertNull(tile.letter)
                assertFalse(tile.isFixed)
            }
        }
}
