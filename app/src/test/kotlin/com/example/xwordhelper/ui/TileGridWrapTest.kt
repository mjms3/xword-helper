@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import com.example.xwordhelper.model.GridUiState
import com.example.xwordhelper.model.Tile
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TileGridWrapTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun allTilesOfLongWordRenderEvenWhenWrapped() {
        val tiles = (0 until 15).map { Tile(id = it, letter = ('A' + it % 26), isFixed = false) }
        composeTestRule.setContent {
            GridScreenContent(
                uiState =
                    GridUiState(
                        tiles = tiles,
                        wordRanges = listOf(0 until 15),
                        wordLengths = listOf(15),
                    ),
                onWordLengthsSubmitted = { false },
            )
        }
        composeTestRule.onAllNodesWithTag("tile").assertCountEquals(15)
    }

    @Test
    fun wrappedTilesKeepFlatIdTags() {
        val tiles = (0 until 15).map { Tile(id = it, letter = ('A' + it % 26), isFixed = false) }
        composeTestRule.setContent {
            GridScreenContent(
                uiState =
                    GridUiState(
                        tiles = tiles,
                        wordRanges = listOf(0 until 15),
                        wordLengths = listOf(15),
                    ),
                onWordLengthsSubmitted = { false },
            )
        }
        composeTestRule.onNodeWithTag("tile_0").assertExists()
        composeTestRule.onNodeWithTag("tile_14").assertExists()
    }

    @Test
    fun multiWordSessionRendersAllTilesAcrossWords() {
        val tiles = (0 until 26).map { Tile(id = it, letter = null, isFixed = false) }
        composeTestRule.setContent {
            GridScreenContent(
                uiState =
                    GridUiState(
                        tiles = tiles,
                        wordRanges = listOf(0 until 20, 20 until 26),
                        wordLengths = listOf(20, 6),
                    ),
                onWordLengthsSubmitted = { false },
            )
        }
        composeTestRule.onAllNodesWithTag("tile").assertCountEquals(26)
    }
}
