package com.example.braindump.data.repository

import com.example.braindump.data.local.CanvasDao
import com.example.braindump.data.local.CanvasEntity
import com.example.braindump.data.local.CanvasItemDao
import com.example.braindump.data.mapper.toDomain
import com.example.braindump.data.mapper.toEntity
import com.example.braindump.domain.model.CanvasItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CanvasRepository @Inject constructor(
    private val dao:       CanvasItemDao,
    private val canvasDao: CanvasDao
) {

    fun getAllItems(): Flow<List<CanvasItem>> =
        dao.getAllItems().map { list -> list.mapNotNull { it.toDomain() } }

    fun getItemsByCanvas(canvasId: String): Flow<List<CanvasItem>> =
        dao.getItemsByCanvas(canvasId).map { list -> list.mapNotNull { it.toDomain() } }

    // ── Canvases ──────────────────────────────────────────────────────────

    fun getAllCanvases(): Flow<List<CanvasEntity>> = canvasDao.getAllCanvases()

    suspend fun insertCanvas(canvas: CanvasEntity) = canvasDao.insert(canvas)

    suspend fun deleteCanvas(canvas: CanvasEntity) {
        canvasDao.delete(canvas)
        dao.deleteItemsByCanvas(canvas.id)
    }

    suspend fun insert(item: CanvasItem) = dao.insert(item.toEntity())
    suspend fun delete(item: CanvasItem) = dao.delete(item.toEntity())

    suspend fun updatePosition(id: String, x: Float, y: Float) = dao.updatePosition(id, x, y)
    suspend fun updateSize(id: String, w: Float, h: Float)     = dao.updateSize(id, w, h)
    suspend fun updateContent(id: String, content: String)     = dao.updateContent(id, content)
    suspend fun updateColor(id: String, color: String)         = dao.updateColor(id, color)

    suspend fun bringToFront(id: String) {
        val maxZ = dao.getMaxZIndex()
        dao.updateZIndex(id, maxZ + 1)
    }
}
