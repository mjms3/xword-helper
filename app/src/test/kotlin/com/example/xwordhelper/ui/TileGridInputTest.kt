package com.example.xwordhelper.ui

import com.example.xwordhelper.model.Tile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TileGridInputTest {
    // Bug 1 regression: sentinel "0" never dispatches a letter on spurious duplication
    @Test
    fun spuriousSentinelDuplicationDoesNotDispatchLetter() {
        var dispatched: Char? = null
        var backspaceDispatched = false

        // Simulate Gboard firing "00" after a buffer reset (spurious duplicate)
        val result =
            handleBufferChange(
                previous = "0",
                next = "00",
                context =
                    makeFakeContext(
                        tileCount = 4,
                        cursorIndex = 0,
                        onTypeChar = { _, ch -> dispatched = ch },
                        onBackspace = { backspaceDispatched = true },
                    ),
            )

        assertNull(dispatched)
        assertFalse(backspaceDispatched)
        assertEquals("0", result)
    }

    @Test
    fun typingRealLetterDispatchesUppercaseChar() {
        var dispatched: Char? = null

        handleBufferChange(
            previous = "0",
            next = "0c",
            context =
                makeFakeContext(
                    tileCount = 4,
                    cursorIndex = 0,
                    onTypeChar = { _, ch -> dispatched = ch },
                ),
        )

        assertEquals('C', dispatched)
    }

    @Test
    fun nonLetterInputIsSilentlyIgnored() {
        var dispatched: Char? = null

        handleBufferChange(
            previous = "0",
            next = "05",
            context =
                makeFakeContext(
                    tileCount = 4,
                    cursorIndex = 0,
                    onTypeChar = { _, ch -> dispatched = ch },
                ),
        )

        assertNull(dispatched)
    }

    @Test
    fun lengthDecreaseDispatchesBackspace() {
        var backspaceDispatched = false

        handleBufferChange(
            previous = "0",
            next = "",
            context =
                makeFakeContext(
                    tileCount = 4,
                    cursorIndex = 1,
                    onBackspace = { backspaceDispatched = true },
                ),
        )

        assertTrue(backspaceDispatched)
    }

    @Test
    fun `consecutive backspace events both dispatch`() {
        var count = 0
        val ctx = makeFakeContext(tileCount = 4, onBackspace = { count++ })

        handleBufferChange("0", "", ctx)
        handleBufferChange("0", "", ctx)

        assertEquals(2, count)
    }
}

private fun makeFakeContext(
    tileCount: Int = 4,
    cursorIndex: Int = 0,
    onTypeChar: (Int, Char) -> Unit = { _, _ -> },
    onMoveCursor: (Int) -> Unit = { _ -> },
    onBackspace: () -> Unit = {},
) = TileInputContext(
    tiles = List(tileCount) { Tile(id = it, letter = null, isFixed = false) },
    cursorIndex = cursorIndex,
    keyboardController = null,
    onTypeChar = onTypeChar,
    onMoveCursor = onMoveCursor,
    onBackspace = onBackspace,
)
