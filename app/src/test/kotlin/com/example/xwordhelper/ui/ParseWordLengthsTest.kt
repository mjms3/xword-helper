@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ParseWordLengthsTest {
    @Test
    fun parsesSingleNumberToSingleElementList() {
        assertEquals(listOf(7), parseWordLengths("7"))
    }

    @Test
    fun parsesCommaSeparatedNumbersToList() {
        assertEquals(listOf(7, 3), parseWordLengths("7,3"))
    }

    @Test
    fun trimsWhitespaceAroundNumbers() {
        assertEquals(listOf(5, 2), parseWordLengths("  5 , 2 "))
    }

    @Test
    fun dropsZeroLengthEntriesAndKeepsPositiveOnes() {
        assertEquals(listOf(3), parseWordLengths("0,3"))
    }

    @Test
    fun returnsNullForBlankInput() {
        assertNull(parseWordLengths(""))
    }

    @Test
    fun returnsNullForWhitespaceOnlyInput() {
        assertNull(parseWordLengths("   "))
    }

    @Test
    fun returnsNullForNonNumericInput() {
        assertNull(parseWordLengths("abc"))
    }

    @Test
    fun returnsNullForMixedInvalidInput() {
        assertNull(parseWordLengths("foo, bar"))
    }

    @Test
    fun returnsNullWhenAllEntriesAreZeroOrNegative() {
        assertNull(parseWordLengths("0,0,-1"))
    }

    @Test
    fun handlesTrailingCommaByIgnoringEmptyToken() {
        assertEquals(listOf(7, 3), parseWordLengths("7,3,"))
    }
}
