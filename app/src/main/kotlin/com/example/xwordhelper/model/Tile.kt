package com.example.xwordhelper.model

import kotlinx.serialization.Serializable

@Serializable
data class Tile(
    val id: Int,
    val letter: Char?,
    val isFixed: Boolean,
)
