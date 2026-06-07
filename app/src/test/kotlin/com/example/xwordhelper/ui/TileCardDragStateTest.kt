// RED: isDragging/isDropTarget params added in plan 05-02
@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.example.xwordhelper.model.Tile
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TileCardDragStateTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun draggingTileShowsNoLetter() {
        composeTestRule.setContent {
            TileCard(
                tile = Tile(id = 0, letter = 'A', isFixed = false),
                size = 48.dp,
                isDragging = true,
            )
        }
        composeTestRule.onNodeWithText("A").assertDoesNotExist()
    }

    @Test
    fun nonDraggingTileShowsLetter() {
        composeTestRule.setContent {
            TileCard(
                tile = Tile(id = 0, letter = 'A', isFixed = false),
                size = 48.dp,
                isDragging = false,
            )
        }
        composeTestRule.onNodeWithText("A").assertExists()
    }

    @Test
    fun dropTargetTileCarriesDropTargetTag() {
        composeTestRule.setContent {
            TileCard(
                tile = Tile(id = 0, letter = 'A', isFixed = false),
                size = 48.dp,
                isDropTarget = true,
            )
        }
        composeTestRule.onAllNodesWithTag("drop_target").assertCountEquals(1)
    }

    @Test
    fun normalTileHasNoDropTargetTag() {
        composeTestRule.setContent {
            TileCard(
                tile = Tile(id = 0, letter = 'A', isFixed = false),
                size = 48.dp,
                isDropTarget = false,
            )
        }
        composeTestRule.onAllNodesWithTag("drop_target").assertCountEquals(0)
    }
}
