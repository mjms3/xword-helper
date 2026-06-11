@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class WordWrapTest {
    @Test
    fun tilesPerRowDividesWidthByTilePlusGap() {
        assertEquals(7, computeTilesPerRow(200.dp, 24.dp, 4.dp))
    }

    @Test
    fun tilesPerRowIsOneWhenOnlyOneTileFits() {
        assertEquals(1, computeTilesPerRow(56.dp, 56.dp, 4.dp))
    }

    @Test
    fun tilesPerRowClampsToOneWhenWidthTooSmall() {
        assertEquals(1, computeTilesPerRow(10.dp, 24.dp, 4.dp))
    }

    @Test
    fun tilesPerRowClampsToOneAtZeroWidth() {
        assertEquals(1, computeTilesPerRow(0.dp, 24.dp, 4.dp))
    }

    @Test
    fun chunksThirteenTilesFiveerRowIntoFiveFiveThree() {
        assertEquals(
            listOf(listOf(0, 1, 2, 3, 4), listOf(5, 6, 7, 8, 9), listOf(10, 11, 12)),
            computeRowChunks((0..12).toList(), 5),
        )
    }

    @Test
    fun shortWordStaysSingleRow() {
        assertEquals(listOf(listOf(0, 1, 2)), computeRowChunks(listOf(0, 1, 2), 5))
    }

    @Test
    fun preservesFlatIndicesForSecondWord() {
        assertEquals(
            listOf(listOf(7, 8, 9, 10, 11), listOf(12)),
            computeRowChunks(listOf(7, 8, 9, 10, 11, 12), 5),
        )
    }

    @Test
    fun emptyWordProducesEmptyList() {
        assertEquals(emptyList<List<Int>>(), computeRowChunks(emptyList(), 5))
    }

    @Test
    fun tilesPerRowOfOneGivesOneTilePerRow() {
        assertEquals(listOf(listOf(0), listOf(1), listOf(2)), computeRowChunks(listOf(0, 1, 2), 1))
    }
}
