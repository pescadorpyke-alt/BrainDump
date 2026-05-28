package com.example.braindump.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "canvases")
data class CanvasEntity(
    @PrimaryKey val id:        String,
    val name:      String,
    val createdAt: Long = System.currentTimeMillis()
)
