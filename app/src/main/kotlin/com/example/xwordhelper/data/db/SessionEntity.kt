package com.example.xwordhelper.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val wordLengths: String,
    val tilesJson: String,
    val createdAt: Long,
)
