@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.ui.unit.Dp

internal fun computeTilesPerRow(
    availableWidth: Dp,
    tileSizeDp: Dp,
    gap: Dp,
): Int {
    val perRow = ((availableWidth.value + gap.value) / (tileSizeDp.value + gap.value)).toInt()
    return perRow.coerceAtLeast(1)
}

internal fun computeRowChunks(
    wordTileIndices: List<Int>,
    tilesPerRow: Int,
): List<List<Int>> = wordTileIndices.chunked(tilesPerRow.coerceAtLeast(1))
