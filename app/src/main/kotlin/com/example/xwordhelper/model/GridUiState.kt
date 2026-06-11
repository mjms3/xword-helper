package com.example.xwordhelper.model

data class GridUiState(
    val tiles: List<Tile> = emptyList(),
    val wordRanges: List<IntRange> = emptyList(),
    val wordLengths: List<Int> = emptyList(),
    val cursorIndex: Int = 0,
    val keyboardRequested: Boolean = false,
    val focusTileRequested: Boolean = false,
)
