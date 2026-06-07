@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.xwordhelper.intent.GridIntent
import com.example.xwordhelper.model.GridUiState
import com.example.xwordhelper.viewmodel.GridViewModel

internal fun resolveSwap(
    from: Int?,
    to: Int?,
    onSwap: (Int, Int) -> Unit,
) {
    if (from != null && to != null && from != to) {
        onSwap(from, to)
    }
}

private val SCREEN_HORIZONTAL_PADDING = 16.dp
private val SCREEN_VERTICAL_PADDING = 32.dp
private val INPUT_BELOW_SPACING = 24.dp
private val WORD_ROW_SPACING = 24.dp
private val TILE_HORIZONTAL_GAP = 4.dp
private val TILE_MIN_SIZE = 24.dp
private val TILE_MAX_SIZE = 56.dp

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun GridScreen(viewModel: GridViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(uiState.tiles.isNotEmpty()) {
        if (uiState.tiles.isNotEmpty()) {
            focusRequester.requestFocus()
        }
    }

    GridScreenContent(
        uiState = uiState,
        onWordLengthsSubmitted = { raw ->
            val parsed = parseWordLengths(raw)
            if (parsed != null) {
                viewModel.handleIntent(GridIntent.SetWordLengths(parsed))
            }
        },
        cursorIndex = uiState.cursorIndex,
        onTileTap = { index ->
            viewModel.handleIntent(GridIntent.MoveCursor(index))
            focusRequester.requestFocus()
            keyboardController?.show()
        },
        tileInput = {
            TileGridInput(
                tiles = uiState.tiles,
                cursorIndex = uiState.cursorIndex,
                focusRequester = focusRequester,
                onTypeChar = { i, c -> viewModel.handleIntent(GridIntent.TypeLetter(i, c)) },
                onMoveCursor = { i -> viewModel.handleIntent(GridIntent.MoveCursor(i)) },
                onBackspace = { viewModel.handleIntent(GridIntent.Backspace) },
            )
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun GridScreenContent(
    uiState: GridUiState,
    onWordLengthsSubmitted: (String) -> Unit,
    cursorIndex: Int = 0,
    onTileTap: (Int) -> Unit = {},
    tileInput: @Composable () -> Unit = {},
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(
                    PaddingValues(
                        horizontal = SCREEN_HORIZONTAL_PADDING,
                        vertical = SCREEN_VERTICAL_PADDING,
                    ),
                ).pointerInput(Unit) {
                    detectTapGestures {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                    }
                },
    ) {
        tileInput()
        Column {
            WordLengthInput(onSubmit = onWordLengthsSubmitted)
            Spacer(modifier = Modifier.height(INPUT_BELOW_SPACING))
            TileGrid(uiState = uiState, cursorIndex = cursorIndex, onTileTap = onTileTap)
        }
    }
}

@Composable
private fun TileGrid(
    uiState: GridUiState,
    cursorIndex: Int,
    onTileTap: (Int) -> Unit,
) {
    if (uiState.wordRanges.isEmpty()) return
    BoxWithConstraints {
        val longestWord = uiState.wordLengths.maxOrNull() ?: 1
        val rawTileSize = (maxWidth - TILE_HORIZONTAL_GAP * (longestWord - 1)) / longestWord
        val tileSizeDp = rawTileSize.coerceIn(TILE_MIN_SIZE, TILE_MAX_SIZE)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            uiState.wordRanges.forEachIndexed { wordIndex, range ->
                if (wordIndex > 0) {
                    Spacer(modifier = Modifier.height(WORD_ROW_SPACING))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(TILE_HORIZONTAL_GAP)) {
                    range.forEach { flatIndex ->
                        val tile = uiState.tiles[flatIndex]
                        TileCard(
                            tile = tile,
                            size = tileSizeDp,
                            isActive = flatIndex == cursorIndex,
                            onClick = { onTileTap(flatIndex) },
                        )
                    }
                }
            }
        }
    }
}
