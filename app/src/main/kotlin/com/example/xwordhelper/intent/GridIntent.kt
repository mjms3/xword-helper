package com.example.xwordhelper.intent

sealed class GridIntent {
    data class SetWordLengths(
        val lengths: List<Int>,
    ) : GridIntent()

    data class TypeLetter(
        val index: Int,
        val char: Char,
    ) : GridIntent()

    data class SwapTiles(
        val fromIndex: Int,
        val toIndex: Int,
    ) : GridIntent()

    data class ToggleFixed(
        val index: Int,
    ) : GridIntent()

    data class MoveCursor(
        val index: Int,
    ) : GridIntent()

    data object Backspace : GridIntent()

    data object ClearKeyboardRequested : GridIntent()
}
