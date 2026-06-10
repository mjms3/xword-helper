package com.example.xwordhelper.ui

internal fun parseWordLengths(input: String): List<Int>? {
    val lengths =
        input
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it > 0 }
    return lengths.ifEmpty { null }
}
