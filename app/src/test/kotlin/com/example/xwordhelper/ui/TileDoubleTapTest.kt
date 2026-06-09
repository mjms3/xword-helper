@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.xwordhelper.intent.GridIntent
import com.example.xwordhelper.model.Tile
import com.example.xwordhelper.viewmodel.GridViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TileDoubleTapTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun doubleTapOnTileInvokesOnDoubleTap() {
        var invoked = false
        composeTestRule.setContent {
            TileCard(
                tile = Tile(id = 0, letter = 'A', isFixed = false),
                size = 48.dp,
                fontSize = 20.sp,
                onDoubleTap = { invoked = true },
            )
        }
        composeTestRule.onNodeWithTag("tile_0").performTouchInput { doubleClick() }
        assert(invoked) { "onDoubleTap was not invoked on double-tap" }
    }

    @Test
    fun singleTapDoesNotInvokeOnDoubleTap() {
        var clicks = 0
        var doubleTaps = 0
        composeTestRule.setContent {
            TileCard(
                tile = Tile(id = 0, letter = 'A', isFixed = false),
                size = 48.dp,
                fontSize = 20.sp,
                onClick = { clicks++ },
                onDoubleTap = { doubleTaps++ },
            )
        }
        composeTestRule.onNodeWithTag("tile_0").performClick()
        assertEquals(0, doubleTaps)
    }

    @Test
    fun toggleFixedOnEmptyTileIsNoOp() {
        val vm = GridViewModel()
        vm.handleIntent(GridIntent.SetWordLengths(listOf(3)))
        vm.handleIntent(GridIntent.ToggleFixed(0))
        assertFalse(
            "Empty tile must not be fixed",
            vm.uiState.value.tiles[0]
                .isFixed,
        )
    }

    @Test
    fun swapOntoFixedTileIsRejected() {
        val vm = GridViewModel()
        vm.handleIntent(GridIntent.SetWordLengths(listOf(2)))
        vm.handleIntent(GridIntent.TypeLetter(0, 'A'))
        vm.handleIntent(GridIntent.MoveCursor(1))
        vm.handleIntent(GridIntent.TypeLetter(1, 'B'))
        vm.handleIntent(GridIntent.ToggleFixed(1))
        vm.handleIntent(GridIntent.SwapTiles(0, 1))
        assertEquals(
            'A',
            vm.uiState.value.tiles[0]
                .letter,
        )
        assertEquals(
            'B',
            vm.uiState.value.tiles[1]
                .letter,
        )
    }
}
