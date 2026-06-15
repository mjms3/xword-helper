package com.example.xwordhelper.ui

import com.example.xwordhelper.model.Tile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

private val FULL_SENTINEL = "0".repeat(28)

class TileGridInputTest {
    // Bug 1 regression: sentinel never dispatches a letter on spurious duplication
    @Test
    fun spuriousSentinelDuplicationDoesNotDispatchLetter() {
        var dispatched: Char? = null
        var backspaceDispatched = false

        // Simulate Gboard firing a 29-char buffer after a reset (spurious duplicate)
        val result =
            handleBufferChange(
                previous = FULL_SENTINEL,
                next = FULL_SENTINEL + "0",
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
        assertEquals(FULL_SENTINEL, result)
    }

    @Test
    fun typingRealLetterDispatchesUppercaseChar() {
        var dispatched: Char? = null

        handleBufferChange(
            previous = FULL_SENTINEL,
            next = FULL_SENTINEL + "c",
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
            previous = FULL_SENTINEL,
            next = FULL_SENTINEL + "5",
            context =
                makeFakeContext(
                    tileCount = 4,
                    cursorIndex = 0,
                    onTypeChar = { _, ch -> dispatched = ch },
                ),
        )

        assertNull(dispatched)
    }

    // Draining sentinel: single deletion
    @Test
    fun singleDeletionDispatchesOneBackspaceAndReturnsDrainedBuffer() {
        var backspaceCount = 0
        val previous = FULL_SENTINEL // 28 chars
        val next = "0".repeat(27) // 27 chars

        val result =
            handleBufferChange(
                previous = previous,
                next = next,
                context = makeFakeContext(tileCount = 4, onBackspace = { backspaceCount++ }),
            )

        assertEquals(1, backspaceCount)
        assertEquals(next, result)
    }

    // Draining sentinel: triple deletion (GBoard word-delete can remove 3+ chars at once)
    @Test
    fun tripleDeletionDispatchesThreeBackspacesAndReturnsDrainedBuffer() {
        var backspaceCount = 0
        val previous = FULL_SENTINEL // 28 chars
        val next = "0".repeat(25) // 25 chars

        val result =
            handleBufferChange(
                previous = previous,
                next = next,
                context = makeFakeContext(tileCount = 4, onBackspace = { backspaceCount++ }),
            )

        assertEquals(3, backspaceCount)
        assertEquals(next, result)
    }

    // Draining sentinel: near-empty reset — next.length == 1 triggers full SENTINEL reset
    @Test
    fun drainToOneChatResetsToFullSentinel() {
        var backspaceCount = 0
        val previous = "00" // 2 chars
        val next = "0" // 1 char — triggers reset condition (next.length <= 1)

        val result =
            handleBufferChange(
                previous = previous,
                next = next,
                context = makeFakeContext(tileCount = 4, onBackspace = { backspaceCount++ }),
            )

        assertEquals(1, backspaceCount)
        assertEquals(FULL_SENTINEL, result)
    }

    // Draining sentinel: completely empty buffer also resets to full SENTINEL
    @Test
    fun drainToEmptyResetsToFullSentinel() {
        var backspaceCount = 0
        val previous = "0" // 1 char
        val next = "" // 0 chars — next.length <= 1 so reset

        val result =
            handleBufferChange(
                previous = previous,
                next = next,
                context = makeFakeContext(tileCount = 4, onBackspace = { backspaceCount++ }),
            )

        assertEquals(1, backspaceCount)
        assertEquals(FULL_SENTINEL, result)
    }

    // Draining sentinel: buffer with more than 1 char remaining is NOT reset
    @Test
    fun drainAboveOneCharReturnsDrainedBufferWithoutReset() {
        var backspaceCount = 0
        val previous = "000" // 3 chars
        val next = "00" // 2 chars — next.length > 1, so return next (not reset)

        val result =
            handleBufferChange(
                previous = previous,
                next = next,
                context = makeFakeContext(tileCount = 4, onBackspace = { backspaceCount++ }),
            )

        assertEquals(1, backspaceCount)
        assertEquals("00", result)
    }

    @Test
    fun `consecutive backspace events both dispatch`() {
        var count = 0
        val ctx = makeFakeContext(tileCount = 4, onBackspace = { count++ })

        handleBufferChange(FULL_SENTINEL, "0".repeat(27), ctx)
        handleBufferChange(FULL_SENTINEL, "0".repeat(27), ctx)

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
