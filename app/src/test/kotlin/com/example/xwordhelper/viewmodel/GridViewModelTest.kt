package com.example.xwordhelper.viewmodel

import app.cash.turbine.test
import com.example.xwordhelper.intent.GridIntent
import com.example.xwordhelper.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@Suppress("MagicNumber")
class GridViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: GridViewModel

    @Before
    fun setUp() {
        viewModel = GridViewModel()
    }

    @Test
    fun setWordLengthsBuildsFlatTileListWithSequentialIds() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(7, 3)))
            val state = viewModel.uiState.value
            assertEquals(10, state.tiles.size)
            assertEquals(listOf(0..6, 7..9).map { it.first to it.last }, state.wordRanges.map { it.first to it.last })
            assertEquals(listOf(7, 3), state.wordLengths)
            state.tiles.forEachIndexed { index, tile ->
                assertEquals(index, tile.id)
                assertNull(tile.letter)
                assertFalse(tile.isFixed)
            }
        }

    @Test
    fun setWordLengthsResetsIdsOnRebuild() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(5)))
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            val state = viewModel.uiState.value
            assertEquals(listOf(0, 1, 2), state.tiles.map { it.id })
        }

    @Test
    fun typeLetterSetsLetterAtIndex() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            viewModel.handleIntent(GridIntent.TypeLetter(1, 'A'))
            val state = viewModel.uiState.value
            assertNull(state.tiles[0].letter)
            assertEquals('A', state.tiles[1].letter)
            assertNull(state.tiles[2].letter)
        }

    @Test
    fun swapTilesExchangesLettersAtIndices() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'A'))
            viewModel.handleIntent(GridIntent.TypeLetter(2, 'B'))
            viewModel.handleIntent(GridIntent.SwapTiles(0, 2))
            val state = viewModel.uiState.value
            assertEquals('B', state.tiles[0].letter)
            assertEquals('A', state.tiles[2].letter)
        }

    @Test
    fun swapTilesProducesNewListInstance() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'A'))
            viewModel.handleIntent(GridIntent.TypeLetter(1, 'B'))
            viewModel.uiState.test {
                val before = awaitItem().tiles
                viewModel.handleIntent(GridIntent.SwapTiles(0, 1))
                val after = awaitItem().tiles
                assertNotSame(before, after)
                cancel()
            }
        }

    @Test
    fun swapTilesIsNoOpWhenSourceIsFixed() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(2)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'A'))
            viewModel.handleIntent(GridIntent.TypeLetter(1, 'B'))
            viewModel.handleIntent(GridIntent.ToggleFixed(0))
            val before = viewModel.uiState.value.tiles
            viewModel.handleIntent(GridIntent.SwapTiles(0, 1))
            val after = viewModel.uiState.value.tiles
            assertEquals('A', after[0].letter)
            assertEquals('B', after[1].letter)
            assertTrue(after[0].isFixed)
            assertEquals(before, after)
        }

    @Test
    fun swapTilesIsNoOpWhenTargetIsFixed() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(2)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'A'))
            viewModel.handleIntent(GridIntent.TypeLetter(1, 'B'))
            viewModel.handleIntent(GridIntent.ToggleFixed(1))
            viewModel.handleIntent(GridIntent.SwapTiles(0, 1))
            val state = viewModel.uiState.value
            assertEquals('A', state.tiles[0].letter)
            assertEquals('B', state.tiles[1].letter)
            assertTrue(state.tiles[1].isFixed)
        }

    @Test
    fun toggleFixedFlipsIsFixedWhenLetterPresent() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(1)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'A'))
            viewModel.handleIntent(GridIntent.ToggleFixed(0))
            assertTrue(
                viewModel.uiState.value.tiles[0]
                    .isFixed,
            )
            viewModel.handleIntent(GridIntent.ToggleFixed(0))
            assertFalse(
                viewModel.uiState.value.tiles[0]
                    .isFixed,
            )
        }

    @Test
    fun toggleFixedIsNoOpOnEmptySlot() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(1)))
            viewModel.handleIntent(GridIntent.ToggleFixed(0))
            assertFalse(
                viewModel.uiState.value.tiles[0]
                    .isFixed,
            )
            assertNull(
                viewModel.uiState.value.tiles[0]
                    .letter,
            )
        }

    @Test
    fun moveCursorSetsCursorIndex() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(5)))
            viewModel.handleIntent(GridIntent.MoveCursor(3))
            assertEquals(3, viewModel.uiState.value.cursorIndex)
        }

    @Test
    fun backspaceClearsLetterAtCursorAndRetreatsCursor() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            viewModel.handleIntent(GridIntent.MoveCursor(1))
            viewModel.handleIntent(GridIntent.TypeLetter(1, 'A'))
            viewModel.handleIntent(GridIntent.Backspace)
            val state = viewModel.uiState.value
            assertNull(state.tiles[1].letter)
            assertEquals(0, state.cursorIndex)
        }

    @Test
    fun backspaceOnEmptyTileRetreatsCursorAndLeavesAdjacentTileUntouched() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'A'))
            viewModel.handleIntent(GridIntent.MoveCursor(1))
            viewModel.handleIntent(GridIntent.Backspace)
            val state = viewModel.uiState.value
            assertNull(state.tiles[1].letter)
            assertEquals('A', state.tiles[0].letter)
            assertEquals(0, state.cursorIndex)
        }

    @Test
    fun backspaceAtIndexZeroWithEmptyTileIsNoOp() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            val before = viewModel.uiState.value
            viewModel.handleIntent(GridIntent.Backspace)
            val after = viewModel.uiState.value
            assertEquals(0, after.cursorIndex)
            assertEquals(before.tiles, after.tiles)
        }

    // Bug 2 regression: backspace clears current tile AND retreats cursor
    @Test
    fun backspaceClearsCurrentTileAndRetreatsCursor() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(4)))
            viewModel.handleIntent(GridIntent.MoveCursor(2))
            viewModel.handleIntent(GridIntent.TypeLetter(2, 'C'))

            viewModel.handleIntent(GridIntent.Backspace)

            val state = viewModel.uiState.value
            assertNull(state.tiles[2].letter)
            assertEquals(1, state.cursorIndex)
        }

    @Test
    fun backspaceAtIndexZeroClearsTileAndStaysAtZero() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(4)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'X'))

            viewModel.handleIntent(GridIntent.Backspace)

            val state = viewModel.uiState.value
            assertNull(state.tiles[0].letter)
            assertEquals(0, state.cursorIndex)
        }

    @Test
    fun multipleBackspaceRetreatCursorSequentially() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(4)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'A'))
            viewModel.handleIntent(GridIntent.TypeLetter(1, 'B'))
            viewModel.handleIntent(GridIntent.TypeLetter(2, 'C'))
            viewModel.handleIntent(GridIntent.MoveCursor(2))

            viewModel.handleIntent(GridIntent.Backspace) // cursor: 2→1, tile 2 cleared
            viewModel.handleIntent(GridIntent.Backspace) // cursor: 1→0, tile 1 cleared

            val state = viewModel.uiState.value
            assertEquals(0, state.cursorIndex)
            assertNull(state.tiles[1].letter)
            assertNull(state.tiles[2].letter)
            assertEquals('A', state.tiles[0].letter)
        }

    @Test
    fun setWordLengthsResetsCursorIndexToZero() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(5)))
            viewModel.handleIntent(GridIntent.MoveCursor(4))
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            assertEquals(0, viewModel.uiState.value.cursorIndex)
        }

    @Test
    fun prefillFillsTilesLeftToRight() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(4, 3), "DECANTERS".toList()))
            val state = viewModel.uiState.value
            assertEquals(7, state.tiles.size)
            assertEquals(listOf('D', 'E', 'C', 'A', 'N', 'T', 'E'), state.tiles.map { it.letter })
        }

    @Test
    fun prefillSurplusLettersDiscarded() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3), "ABCDE".toList()))
            val state = viewModel.uiState.value
            assertEquals(3, state.tiles.size)
            assertEquals(listOf('A', 'B', 'C'), state.tiles.map { it.letter })
        }

    @Test
    fun prefillDeficitLeavesTrailingTilesNull() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(5), "AB".toList()))
            val state = viewModel.uiState.value
            assertEquals(listOf('A', 'B', null, null, null), state.tiles.map { it.letter })
        }

    @Test
    fun prefillTilesAreUnfixed() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3), "ABC".toList()))
            val state = viewModel.uiState.value
            assertTrue(state.tiles.all { !it.isFixed })
        }

    @Test
    fun prefillSuppressesKeyboard() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3), "ABC".toList()))
            assertFalse(viewModel.uiState.value.keyboardRequested)
        }

    @Test
    fun numericOnlyStillRequestsKeyboard() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(7, 3)))
            val state = viewModel.uiState.value
            assertTrue(state.keyboardRequested)
            assertTrue(state.tiles.all { it.letter == null })
        }

    @Test
    fun prefillCursorAtFirstEmptyTile() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(5), "AB".toList()))
            assertEquals(2, viewModel.uiState.value.cursorIndex)

            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3), "ABC".toList()))
            assertEquals(2, viewModel.uiState.value.cursorIndex)
        }

    @Test
    fun prefillSetsFocusTileRequested() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3), "ABC".toList()))
            assertTrue(viewModel.uiState.value.focusTileRequested)
        }

    @Test
    fun numericOnlySetsFocusTileRequested() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(7, 3)))
            assertTrue(viewModel.uiState.value.focusTileRequested)
        }

    @Test
    fun clearKeyboardRequestedClearsFocusTileRequested() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3), "ABC".toList()))
            assertTrue(viewModel.uiState.value.focusTileRequested)
            viewModel.handleIntent(GridIntent.ClearKeyboardRequested)
            assertFalse(viewModel.uiState.value.focusTileRequested)
        }

    @Test
    fun typeLetterDoesNotOverwriteFixedTile() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(2)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'A'))
            viewModel.handleIntent(GridIntent.ToggleFixed(0))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'B'))
            val state = viewModel.uiState.value
            assertEquals('A', state.tiles[0].letter)
            assertTrue(state.tiles[0].isFixed)
        }

    @Test
    fun typeLetterStillWritesUnfixedTile() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(2)))
            viewModel.handleIntent(GridIntent.TypeLetter(0, 'A'))
            viewModel.handleIntent(GridIntent.ToggleFixed(0))
            viewModel.handleIntent(GridIntent.TypeLetter(1, 'B'))
            assertEquals(
                'B',
                viewModel.uiState.value.tiles[1]
                    .letter,
            )
        }

    @Test
    fun backspaceDoesNotClearFixedTileButRetreatsCursor() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
            viewModel.handleIntent(GridIntent.TypeLetter(1, 'A'))
            viewModel.handleIntent(GridIntent.ToggleFixed(1))
            viewModel.handleIntent(GridIntent.MoveCursor(1))
            viewModel.handleIntent(GridIntent.Backspace)
            val state = viewModel.uiState.value
            assertEquals('A', state.tiles[1].letter)
            assertTrue(state.tiles[1].isFixed)
            assertEquals(0, state.cursorIndex)
        }

    @Test
    fun backspaceStillClearsUnfixedTile() =
        runTest {
            viewModel.handleIntent(GridIntent.SetWordLengths(listOf(2)))
            viewModel.handleIntent(GridIntent.TypeLetter(1, 'A'))
            viewModel.handleIntent(GridIntent.MoveCursor(1))
            viewModel.handleIntent(GridIntent.Backspace)
            val state = viewModel.uiState.value
            assertNull(state.tiles[1].letter)
            assertEquals(0, state.cursorIndex)
        }
}
