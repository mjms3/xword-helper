package com.example.xwordhelper.data.db

import androidx.room.TypeConverter
import com.example.xwordhelper.model.Tile
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class TileListConverter {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromTileList(tiles: List<Tile>): String = json.encodeToString(tiles)

    @TypeConverter
    fun toTileList(value: String): List<Tile> = json.decodeFromString(value)
}
