package com.example.braindump.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "canvas_items", indices = [Index(value = ["canvasId"])])
data class CanvasItemEntity(
    @PrimaryKey val id: String,
    val type:       String,          // "sticky" | "text" | "image" | "checklist"
    val content:    String,          // texto, path de imagem, ou JSON de checklist
    val x:          Float,
    val y:          Float,
    val width:      Float,
    val height:     Float,
    val zIndex:     Int    = 0,
    val colorHex:   String = "#FFD770",
    val fontSize:   Float  = 15f,
    val createdAt:  Long   = System.currentTimeMillis(),
    val canvasId:   String = "default"
)
