@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ParseSmartInputTest {
    private fun charsOf(vararg chars: Char) = chars.toList()

    // --- NumericOnlyPassthrough ---

    @Test
    fun singleNumber_producesOneWordWithNoLetters() {
        assertEquals(ParsedInput(listOf(7), emptyList()), parseSmartInput("7"))
    }

    @Test
    fun twoNumbers_produceTwoWordsWithNoLetters() {
        assertEquals(ParsedInput(listOf(7, 3), emptyList()), parseSmartInput("7,3"))
    }

    @Test
    fun numbersWithSpaces_spacesStripped_thenParsedAsNumeric() {
        assertEquals(ParsedInput(listOf(5, 2), emptyList()), parseSmartInput(" 5 , 2 "))
    }

    @Test
    fun zeroInNumericPart_filteredOut_onlyPositiveKept() {
        assertEquals(ParsedInput(listOf(3), emptyList()), parseSmartInput("0,3"))
    }

    @Test
    fun trailingCommaInNumericOnly_returnsNull() {
        assertNull(parseSmartInput("7,3,"))
    }

    // --- PureLetters ---

    @Test
    fun pureLetterString_producesWordSizedByLetterCount() {
        assertEquals(
            ParsedInput(listOf(9), charsOf('D', 'E', 'C', 'A', 'N', 'T', 'E', 'R', 'S')),
            parseSmartInput("decanters"),
        )
    }

    @Test
    fun shortWord_producesCorrectWordLength() {
        assertEquals(
            ParsedInput(listOf(4), charsOf('C', 'A', 'T', 'S')),
            parseSmartInput("cats"),
        )
    }

    @Test
    fun singleLetter_producesSingleTileWord() {
        assertEquals(
            ParsedInput(listOf(1), charsOf('A')),
            parseSmartInput("a"),
        )
    }

    // --- SpaceStripping ---

    @Test
    fun spacesBetweenLetters_areStripped_treatedAsSingleWord() {
        assertEquals(
            ParsedInput(listOf(8), charsOf('D', 'E', 'C', 'A', 'N', 'T', 'E', 'R')),
            parseSmartInput("dec anter"),
        )
    }

    @Test
    fun leadingAndTrailingSpacesOnLetters_areStripped() {
        assertEquals(
            ParsedInput(listOf(9), charsOf('D', 'E', 'C', 'A', 'N', 'T', 'E', 'R', 'S')),
            parseSmartInput(" decanters "),
        )
    }

    @Test
    fun spacesBetweenNumbers_areStripped_parsedAsNumeric() {
        assertEquals(ParsedInput(listOf(7, 3), emptyList()), parseSmartInput("7 , 3"))
    }

    // --- CaseNormalisation ---

    @Test
    fun allUppercase_remainsUppercase() {
        assertEquals(
            ParsedInput(listOf(9), charsOf('D', 'E', 'C', 'A', 'N', 'T', 'E', 'R', 'S')),
            parseSmartInput("DECANTERS"),
        )
    }

    @Test
    fun mixedCase_lettersNormalisedToUppercase() {
        assertEquals(
            ParsedInput(listOf(9), charsOf('D', 'E', 'C', 'A', 'N', 'T', 'E', 'R', 'S')),
            parseSmartInput("dEcAnTeRs"),
        )
    }

    @Test
    fun mixedCaseWithNumericSuffix_lettersNormalisedToUppercase() {
        assertEquals(
            ParsedInput(listOf(4, 3), charsOf('C', 'A', 'T', 'S')),
            parseSmartInput("Cats4,3"),
        )
    }

    // --- LettersWithNumericSuffix ---

    @Test
    fun lettersWithNumericSuffix_wordLengthsFromSuffix() {
        assertEquals(
            ParsedInput(listOf(4, 3), charsOf('D', 'E', 'C', 'A', 'N', 'T', 'E', 'R', 'S')),
            parseSmartInput("decanters4,3"),
        )
    }

    @Test
    fun shortLettersWithNumericSuffix_wordLengthsFromSuffix() {
        assertEquals(
            ParsedInput(listOf(4, 3), charsOf('C', 'A', 'T', 'S')),
            parseSmartInput("cats4,3"),
        )
    }

    @Test
    fun fewLettersWithNumericSuffix_wordLengthsFromSuffix() {
        assertEquals(
            ParsedInput(listOf(4, 3), charsOf('A', 'B')),
            parseSmartInput("ab4,3"),
        )
    }

    @Test
    fun lettersWithSingleNumericSuffix_wordLengthFromSuffix() {
        assertEquals(
            ParsedInput(listOf(7), charsOf('D', 'E', 'C', 'A', 'N', 'T', 'E', 'R', 'S')),
            parseSmartInput("decanters7"),
        )
    }

    // --- InvalidInputs ---

    @Test
    fun emptyString_returnsNull() {
        assertNull(parseSmartInput(""))
    }

    @Test
    fun onlySpaces_returnsNull() {
        assertNull(parseSmartInput("   "))
    }

    @Test
    fun commaInLettersPart_returnsNull() {
        assertNull(parseSmartInput("abc,def"))
    }

    @Test
    fun digitsBeforeLetters_returnsNull() {
        assertNull(parseSmartInput("4abc"))
    }

    @Test
    fun digitsBeforeLettersMultiWord_returnsNull() {
        assertNull(parseSmartInput("4,3decanters"))
    }

    @Test
    fun singleZero_returnsNull() {
        assertNull(parseSmartInput("0"))
    }

    @Test
    fun allZerosInNumericPart_returnsNull() {
        assertNull(parseSmartInput("0,0"))
    }

    @Test
    fun lettersAfterNumericSuffix_returnsNull() {
        assertNull(parseSmartInput("abc123def"))
    }

    @Test
    fun trailingCommaInNumericSuffix_returnsNull() {
        assertNull(parseSmartInput("7,3,"))
    }
}
