@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import com.example.xwordhelper.model.GridUiState
import com.example.xwordhelper.model.Tile
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GridScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun rendersOneTilePerSlotForGivenWordLengths() {
        val tiles =
            (0 until 10).map { Tile(id = it, letter = null, isFixed = false) }
        composeTestRule.setContent {
            GridScreenContent(
                uiState =
                    GridUiState(
                        tiles = tiles,
                        wordRanges = listOf(0 until 7, 7 until 10),
                        wordLengths = listOf(7, 3),
                    ),
                onWordLengthsSubmitted = { false },
            )
        }
        composeTestRule.onAllNodesWithTag("tile").assertCountEquals(10)
    }

    @Test
    fun rendersZeroTilesWhenStateIsEmpty() {
        composeTestRule.setContent {
            GridScreenContent(
                uiState = GridUiState(),
                onWordLengthsSubmitted = { false },
            )
        }
        composeTestRule.onAllNodesWithTag("tile").assertCountEquals(0)
    }

    @Test
    fun fixedTilesAreMarkedWithFixedContentDescription() {
        val tiles =
            listOf(
                Tile(id = 0, letter = 'A', isFixed = true),
                Tile(id = 1, letter = 'B', isFixed = false),
                Tile(id = 2, letter = 'C', isFixed = true),
            )
        composeTestRule.setContent {
            GridScreenContent(
                uiState =
                    GridUiState(
                        tiles = tiles,
                        wordRanges = listOf(0 until 3),
                        wordLengths = listOf(3),
                    ),
                onWordLengthsSubmitted = { false },
            )
        }
        composeTestRule.onAllNodesWithContentDescription("fixed").assertCountEquals(2)
        composeTestRule.onAllNodesWithContentDescription("unfixed").assertCountEquals(1)
    }

    @Test
    fun rendersLetterTextForFilledTiles() {
        val tiles =
            listOf(
                Tile(id = 0, letter = 'A', isFixed = false),
                Tile(id = 1, letter = 'B', isFixed = false),
                Tile(id = 2, letter = null, isFixed = false),
            )
        composeTestRule.setContent {
            GridScreenContent(
                uiState =
                    GridUiState(
                        tiles = tiles,
                        wordRanges = listOf(0 until 3),
                        wordLengths = listOf(3),
                    ),
                onWordLengthsSubmitted = { false },
            )
        }
        composeTestRule.onNodeWithText("A").assertExists()
        composeTestRule.onNodeWithText("B").assertExists()
    }

    @Test
    fun imeDoneOnInputDispatchesSubmittedRawText() {
        var submitted: String? = null
        composeTestRule.setContent {
            GridScreenContent(
                uiState = GridUiState(),
                onWordLengthsSubmitted = {
                    submitted = it
                    true
                },
            )
        }
        composeTestRule.onNodeWithTag("word_length_input").performTextInput("7,3")
        composeTestRule.onNodeWithTag("word_length_input").performImeAction()
        assertEquals("7,3", submitted)
    }

    @Test
    fun individualTileTagsUseTileIdSuffix() {
        val tiles =
            listOf(
                Tile(id = 0, letter = null, isFixed = false),
                Tile(id = 1, letter = null, isFixed = false),
            )
        composeTestRule.setContent {
            GridScreenContent(
                uiState =
                    GridUiState(
                        tiles = tiles,
                        wordRanges = listOf(0 until 2),
                        wordLengths = listOf(2),
                    ),
                onWordLengthsSubmitted = { false },
            )
        }
        composeTestRule.onNodeWithTag("tile_0").assertExists()
        composeTestRule.onNodeWithTag("tile_1").assertExists()
    }

    @Test
    fun activeTileCarriesActiveTileTag() {
        val tiles =
            (0 until 3).map { Tile(id = it, letter = null, isFixed = false) }
        composeTestRule.setContent {
            GridScreenContent(
                uiState =
                    GridUiState(
                        tiles = tiles,
                        wordRanges = listOf(0 until 3),
                        wordLengths = listOf(3),
                        cursorIndex = 1,
                    ),
                onWordLengthsSubmitted = { false },
                onTileTap = {},
            )
        }
        composeTestRule.onAllNodesWithTag("active_tile").assertCountEquals(1)
    }

    @Test
    fun tappingTileInvokesOnTileTapWithFlatIndex() {
        var tapped: Int? = null
        val tiles =
            (0 until 3).map { Tile(id = it, letter = null, isFixed = false) }
        composeTestRule.setContent {
            GridScreenContent(
                uiState =
                    GridUiState(
                        tiles = tiles,
                        wordRanges = listOf(0 until 3),
                        wordLengths = listOf(3),
                        cursorIndex = 0,
                    ),
                onWordLengthsSubmitted = { false },
                onTileTap = { tapped = it },
            )
        }
        composeTestRule.onNodeWithTag("tile_2").performClick()
        assertEquals(2, tapped)
    }

    @Test
    fun afterSubmittingWordLengthsCursorIsAtTileZeroWithoutTileInteraction() {
        composeTestRule.setContent {
            GridScreen()
        }
        composeTestRule.onAllNodesWithTag("active_tile").assertCountEquals(0)
        composeTestRule.onNodeWithTag("word_length_input").performTextInput("4")
        composeTestRule.onNodeWithTag("word_length_input").performImeAction()
        composeTestRule.onAllNodesWithTag("active_tile").assertCountEquals(1)
    }

    @Test
    fun backgroundTapDoesNotTriggerTileTapCallback() {
        var tileTapCount = 0
        composeTestRule.setContent {
            GridScreenContent(
                uiState = makeUiStateWithTiles(4),
                onWordLengthsSubmitted = { false },
                cursorIndex = 0,
                onTileTap = { tileTapCount++ },
            )
        }

        composeTestRule.onRoot().performClick()

        assertEquals(0, tileTapCount)
    }
}

private fun makeUiStateWithTiles(count: Int): GridUiState {
    val tiles = List(count) { Tile(id = it, letter = null, isFixed = false) }
    return GridUiState(
        tiles = tiles,
        wordLengths = listOf(count),
        wordRanges = listOf(0 until count),
        cursorIndex = 0,
    )
}
