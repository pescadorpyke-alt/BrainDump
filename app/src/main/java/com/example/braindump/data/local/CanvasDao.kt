package com.example.braindump.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CanvasDao {

    @Query("SELECT * FROM canvases ORDER BY createdAt ASC")
    fun getAllCanvases(): Flow<List<CanvasEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(canvas: CanvasEntity)

    @Delete
    suspend fun delete(canvas: CanvasEntity)

    @Query("SELECT * FROM canvases WHERE id = :id")
    suspend fun getById(id: String): CanvasEntity?
}
