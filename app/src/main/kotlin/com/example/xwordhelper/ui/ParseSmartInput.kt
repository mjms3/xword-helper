@file:Suppress("MatchingDeclarationName")

package com.example.xwordhelper.ui

private val SMART_INPUT_REGEX = Regex("""^([A-Za-z]*)(\d+(?:,\d+)*)?$""")

data class ParsedInput(
    val wordLengths: List<Int>,
    val letters: List<Char>,
)

internal fun parseSmartInput(input: String): ParsedInput? = TODO("Phase 9 — implement in Task 3")
