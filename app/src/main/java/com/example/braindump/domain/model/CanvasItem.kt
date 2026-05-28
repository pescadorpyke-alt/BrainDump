package com.example.braindump.domain.model

/**
 * Modelo de domínio de um item no canvas infinito.
 */
sealed class CanvasItem {
    abstract val id: String
    abstract val x: Float
    abstract val y: Float
    abstract val width: Float
    abstract val height: Float
    abstract val zIndex: Int
    abstract val createdAt: Long
    abstract val canvasId: String

    data class Sticky(
        override val id: String,
        val text: String,
        override val x: Float,
        override val y: Float,
        override val width: Float    = 220f,
        override val height: Float   = 220f,
        override val zIndex: Int     = 0,
        val colorHex: String         = "#FFD770",
        override val createdAt: Long = System.currentTimeMillis(),
        override val canvasId: String = "default"
    ) : CanvasItem()

    data class TextBlock(
        override val id: String,
        val text: String,
        override val x: Float,
        override val y: Float,
        override val width: Float    = 260f,
        override val height: Float   = 120f,
        override val zIndex: Int     = 0,
        val fontSize: Float          = 15f,
        override val createdAt: Long = System.currentTimeMillis(),
        override val canvasId: String = "default"
    ) : CanvasItem()

    data class ImageItem(
        override val id: String,
        val imagePath: String,
        override val x: Float,
        override val y: Float,
        override val width: Float    = 320f,
        override val height: Float   = 240f,
        override val zIndex: Int     = 0,
        override val createdAt: Long = System.currentTimeMillis(),
        override val canvasId: String = "default"
    ) : CanvasItem()

    data class ChecklistItem(
        override val id: String,
        val items: List<CheckEntry>,
        override val x: Float,
        override val y: Float,
        override val width: Float    = 260f,
        override val height: Float   = 160f,
        override val zIndex: Int     = 0,
        override val createdAt: Long = System.currentTimeMillis(),
        override val canvasId: String = "default"
    ) : CanvasItem()

    data class CheckEntry(val text: String, val done: Boolean)
}

val stickyPalette = listOf(
    "#FFD770", "#FF8C69", "#7EC8A4", "#79B4F5",
    "#C59BF5", "#F5A7D0", "#F5C97E", "#B5E0D0"
)
