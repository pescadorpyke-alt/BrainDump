package com.example.braindump.data.mapper

import com.example.braindump.data.local.CanvasItemEntity
import com.example.braindump.domain.model.CanvasItem
import org.json.JSONArray
import org.json.JSONObject

private const val TYPE_STICKY    = "sticky"
private const val TYPE_TEXT      = "text"
private const val TYPE_IMAGE     = "image"
private const val TYPE_CHECKLIST = "checklist"

fun CanvasItemEntity.toDomain(): CanvasItem? = when (type) {
    TYPE_STICKY -> CanvasItem.Sticky(
        id = id, text = content, x = x, y = y,
        width = width, height = height,
        zIndex = zIndex, colorHex = colorHex, createdAt = createdAt,
        canvasId = canvasId
    )
    TYPE_TEXT -> CanvasItem.TextBlock(
        id = id, text = content, x = x, y = y,
        width = width, height = height,
        zIndex = zIndex, fontSize = fontSize, createdAt = createdAt,
        canvasId = canvasId
    )
    TYPE_IMAGE -> CanvasItem.ImageItem(
        id = id, imagePath = content, x = x, y = y,
        width = width, height = height,
        zIndex = zIndex, createdAt = createdAt,
        canvasId = canvasId
    )
    TYPE_CHECKLIST -> CanvasItem.ChecklistItem(
        id = id, items = parseChecklist(content), x = x, y = y,
        width = width, height = height,
        zIndex = zIndex, createdAt = createdAt,
        canvasId = canvasId
    )
    else -> null
}

fun CanvasItem.toEntity(): CanvasItemEntity = when (this) {
    is CanvasItem.Sticky -> CanvasItemEntity(
        id = id, type = TYPE_STICKY, content = text,
        x = x, y = y, width = width, height = height,
        zIndex = zIndex, colorHex = colorHex, createdAt = createdAt,
        canvasId = canvasId
    )
    is CanvasItem.TextBlock -> CanvasItemEntity(
        id = id, type = TYPE_TEXT, content = text,
        x = x, y = y, width = width, height = height,
        zIndex = zIndex, fontSize = fontSize, createdAt = createdAt,
        canvasId = canvasId
    )
    is CanvasItem.ImageItem -> CanvasItemEntity(
        id = id, type = TYPE_IMAGE, content = imagePath,
        x = x, y = y, width = width, height = height,
        zIndex = zIndex, createdAt = createdAt,
        canvasId = canvasId
    )
    is CanvasItem.ChecklistItem -> CanvasItemEntity(
        id = id, type = TYPE_CHECKLIST,
        content = serializeChecklist(items),
        x = x, y = y, width = width, height = height,
        zIndex = zIndex, createdAt = createdAt,
        canvasId = canvasId
    )
}

private fun serializeChecklist(items: List<CanvasItem.CheckEntry>): String {
    val arr = JSONArray()
    items.forEach { entry ->
        arr.put(JSONObject().apply {
            put("text", entry.text)
            put("done", entry.done)
        })
    }
    return arr.toString()
}

private fun parseChecklist(json: String): List<CanvasItem.CheckEntry> = try {
    val arr = JSONArray(json)
    (0 until arr.length()).map {
        val obj = arr.getJSONObject(it)
        CanvasItem.CheckEntry(obj.getString("text"), obj.optBoolean("done", false))
    }
} catch (_: Exception) { emptyList() }
