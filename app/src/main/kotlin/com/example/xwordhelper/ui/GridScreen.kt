@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.foundation.background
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.xwordhelper.intent.GridIntent
import com.example.xwordhelper.model.GridUiState
import com.example.xwordhelper.viewmodel.GridViewModel

private val SCREEN_HORIZONTAL_PADDING = 16.dp
private val SCREEN_VERTICAL_PADDING = 32.dp
private val INPUT_BELOW_SPACING = 24.dp
private val WORD_ROW_SPACING = 24.dp
private val TILE_HORIZONTAL_GAP = 4.dp
private val TILE_MIN_SIZE = 24.dp
private val TILE_MAX_SIZE = 56.dp

@Composable
fun GridScreen(viewModel: GridViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    GridScreenContent(
        uiState = uiState,
        onWordLengthsSubmitted = { raw ->
            val parsed = parseWordLengths(raw)
            if (parsed != null) {
                viewModel.handleIntent(GridIntent.SetWordLengths(parsed))
            }
        },
    )
}

@Composable
internal fun GridScreenContent(
    uiState: GridUiState,
    onWordLengthsSubmitted: (String) -> Unit,
) {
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
                ),
    ) {
        Column {
            WordLengthInput(onSubmit = onWordLengthsSubmitted)
            Spacer(modifier = Modifier.height(INPUT_BELOW_SPACING))
            TileGrid(uiState = uiState)
        }
    }
}

@Composable
private fun TileGrid(uiState: GridUiState) {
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
                    uiState.tiles.slice(range).forEach { tile ->
                        TileCard(tile = tile, size = tileSizeDp)
                    }
                }
            }
        }
    }
}
