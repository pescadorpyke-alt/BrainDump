package com.example.braindump.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CanvasItemDao {

    @Query("SELECT * FROM canvas_items ORDER BY zIndex ASC, createdAt ASC")
    fun getAllItems(): Flow<List<CanvasItemEntity>>

    @Query("SELECT * FROM canvas_items WHERE canvasId = :canvasId ORDER BY zIndex ASC, createdAt ASC")
    fun getItemsByCanvas(canvasId: String): Flow<List<CanvasItemEntity>>

    @Query("DELETE FROM canvas_items WHERE canvasId = :canvasId")
    suspend fun deleteItemsByCanvas(canvasId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CanvasItemEntity)

    @Delete
    suspend fun delete(item: CanvasItemEntity)

    @Query("UPDATE canvas_items SET x = :x, y = :y WHERE id = :id")
    suspend fun updatePosition(id: String, x: Float, y: Float)

    @Query("UPDATE canvas_items SET width = :w, height = :h WHERE id = :id")
    suspend fun updateSize(id: String, w: Float, h: Float)

    @Query("UPDATE canvas_items SET content = :content WHERE id = :id")
    suspend fun updateContent(id: String, content: String)

    @Query("UPDATE canvas_items SET colorHex = :color WHERE id = :id")
    suspend fun updateColor(id: String, color: String)

    @Query("UPDATE canvas_items SET zIndex = :z WHERE id = :id")
    suspend fun updateZIndex(id: String, z: Int)

    @Query("SELECT COALESCE(MAX(zIndex), 0) FROM canvas_items")
    suspend fun getMaxZIndex(): Int

    @Query("DELETE FROM canvas_items")
    suspend fun clearAll()
}
