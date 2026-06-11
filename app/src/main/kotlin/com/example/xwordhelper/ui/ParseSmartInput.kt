@file:Suppress("MatchingDeclarationName")

package com.example.xwordhelper.ui

private val SMART_INPUT_REGEX = Regex("""^([A-Za-z]*)(\d+(?:,\d+)*)?$""")

data class ParsedInput(
    val wordLengths: List<Int>,
    val letters: List<Char>,
)

internal fun parseSmartInput(input: String): ParsedInput? {
    val stripped = input.replace(" ", "")
    val match = SMART_INPUT_REGEX.matchEntire(stripped) ?: return null
    val lettersGroup = match.groupValues[1]
    val numericGroup = match.groupValues[2]
    return when {
        lettersGroup.isEmpty() && numericGroup.isEmpty() -> null
        numericGroup.isEmpty() -> parsePureLetters(lettersGroup)
        else -> parseLettersWithNumeric(lettersGroup, numericGroup)
    }
}

private fun parsePureLetters(lettersGroup: String): ParsedInput? {
    val letters = lettersGroup.uppercase().map { it }
    return if (letters.isEmpty()) null else ParsedInput(listOf(letters.size), letters)
}

private fun parseLettersWithNumeric(
    lettersGroup: String,
    numericGroup: String,
): ParsedInput? {
    val wordLengths =
        numericGroup
            .split(",")
            .mapNotNull { it.toIntOrNull() }
            .filter { it > 0 }
    if (wordLengths.isEmpty()) return null
    val letters = lettersGroup.uppercase().map { it }
    return ParsedInput(wordLengths, letters)
}
