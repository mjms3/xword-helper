// RED: resolveSwap() implemented in plan 05-02 GridScreen.kt
@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class TileGridDragTest {
    @Test
    fun dropDispatchesSwapTilesWithSourceAndTargetIndices() {
        var swapped: Pair<Int, Int>? = null
        var swapCount = 0
        val onSwap: (Int, Int) -> Unit = { from, to ->
            swapped = Pair(from, to)
            swapCount++
        }

        resolveSwap(from = 2, to = 5, onSwap = onSwap)

        assertEquals(Pair(2, 5), swapped)
        assertEquals(1, swapCount)
    }

    @Test
    fun dropOutsideAnyTileDoesNotDispatch() {
        var swapCount = 0
        val onSwap: (Int, Int) -> Unit = { _, _ -> swapCount++ }

        resolveSwap(from = 2, to = null, onSwap = onSwap)

        assertEquals(0, swapCount)
    }

    @Test
    fun dropOnSelfDoesNotDispatch() {
        var swapCount = 0
        val onSwap: (Int, Int) -> Unit = { _, _ -> swapCount++ }

        resolveSwap(from = 3, to = 3, onSwap = onSwap)

        assertEquals(0, swapCount)
    }
}
