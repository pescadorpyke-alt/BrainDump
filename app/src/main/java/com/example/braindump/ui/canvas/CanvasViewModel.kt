package com.example.braindump.ui.canvas

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.data.repository.CanvasRepository
import com.example.braindump.domain.model.CanvasItem
import com.example.braindump.domain.model.stickyPalette
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject

data class CanvasViewport(
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val scale: Float   = 1f
)

data class CanvasUiState(
    val viewport: CanvasViewport = CanvasViewport(),
    val selectedItemId: String?  = null,
    val isAddMenuOpen: Boolean   = false
)

@HiltViewModel
class CanvasViewModel @Inject constructor(
    private val repo:              CanvasRepository,
    private val savedStateHandle:  SavedStateHandle
) : ViewModel() {

    val canvasId: String = savedStateHandle["canvasId"] ?: "default"

    val items: StateFlow<List<CanvasItem>> = repo.getItemsByCanvas(canvasId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(CanvasUiState())
    val uiState: StateFlow<CanvasUiState> = _uiState.asStateFlow()

    fun onPanZoom(panDelta: Offset, zoomDelta: Float, centroid: Offset) {
        _uiState.update { state ->
            val vp      = state.viewport
            val newScale = (vp.scale * zoomDelta).coerceIn(0.15f, 4f)
            val scaleRatio = newScale / vp.scale
            val newOffX = centroid.x - scaleRatio * (centroid.x - vp.offsetX) + panDelta.x
            val newOffY = centroid.y - scaleRatio * (centroid.y - vp.offsetY) + panDelta.y
            state.copy(viewport = vp.copy(offsetX = newOffX, offsetY = newOffY, scale = newScale))
        }
    }

    fun resetViewport() {
        _uiState.update { it.copy(viewport = CanvasViewport()) }
    }

    fun selectItem(id: String?) {
        _uiState.update { it.copy(selectedItemId = id) }
        if (id != null) viewModelScope.launch { repo.bringToFront(id) }
    }

    fun toggleAddMenu() {
        _uiState.update { it.copy(isAddMenuOpen = !it.isAddMenuOpen) }
    }

    fun closeAddMenu() {
        _uiState.update { it.copy(isAddMenuOpen = false) }
    }

    fun addSticky(centerScreen: Offset) {
        val vp = _uiState.value.viewport
        val cx = (centerScreen.x - vp.offsetX) / vp.scale - 110f
        val cy = (centerScreen.y - vp.offsetY) / vp.scale - 110f
        viewModelScope.launch {
            repo.insert(
                CanvasItem.Sticky(
                    id       = UUID.randomUUID().toString(),
                    text     = "",
                    x        = cx, y = cy,
                    colorHex = stickyPalette.random(),
                    canvasId = canvasId
                )
            )
        }
        closeAddMenu()
    }

    fun addTextBlock(centerScreen: Offset) {
        val vp = _uiState.value.viewport
        val cx = (centerScreen.x - vp.offsetX) / vp.scale - 130f
        val cy = (centerScreen.y - vp.offsetY) / vp.scale - 60f
        viewModelScope.launch {
            repo.insert(
                CanvasItem.TextBlock(
                    id       = UUID.randomUUID().toString(),
                    text     = "",
                    x        = cx, y = cy,
                    canvasId = canvasId
                )
            )
        }
        closeAddMenu()
    }

    fun addChecklist(centerScreen: Offset) {
        val vp = _uiState.value.viewport
        val cx = (centerScreen.x - vp.offsetX) / vp.scale - 130f
        val cy = (centerScreen.y - vp.offsetY) / vp.scale - 80f
        viewModelScope.launch {
            repo.insert(
                CanvasItem.ChecklistItem(
                    id       = UUID.randomUUID().toString(),
                    items    = listOf(CanvasItem.CheckEntry("", false)),
                    x        = cx, y = cy,
                    canvasId = canvasId
                )
            )
        }
        closeAddMenu()
    }

    fun addImageFromUri(context: Context, uri: Uri, centerScreen: Offset) {
        val vp = _uiState.value.viewport
        val cx = (centerScreen.x - vp.offsetX) / vp.scale - 160f
        val cy = (centerScreen.y - vp.offsetY) / vp.scale - 120f
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) { copyImageToInternal(context, uri) }
            if (path != null) {
                repo.insert(
                    CanvasItem.ImageItem(
                        id       = UUID.randomUUID().toString(),
                        imagePath = path,
                        x        = cx, y = cy,
                        canvasId = canvasId
                    )
                )
            }
        }
        closeAddMenu()
    }

    fun moveItem(id: String, dragDelta: Offset) {
        val item = items.value.find { it.id == id } ?: return
        viewModelScope.launch {
            val scale = _uiState.value.viewport.scale
            repo.updatePosition(
                id,
                item.x + dragDelta.x / scale,
                item.y + dragDelta.y / scale
            )
        }
    }

    fun updateContent(id: String, content: String) {
        viewModelScope.launch { repo.updateContent(id, content) }
    }

    fun updateColor(id: String, colorHex: String) {
        viewModelScope.launch { repo.updateColor(id, colorHex) }
    }

    fun updateSize(id: String, w: Float, h: Float) {
        viewModelScope.launch { repo.updateSize(id, w.coerceAtLeast(120f), h.coerceAtLeast(80f)) }
    }

    fun deleteItem(item: CanvasItem) {
        viewModelScope.launch {
            if (item is CanvasItem.ImageItem) {
                withContext(Dispatchers.IO) { File(item.imagePath).delete() }
            }
            repo.delete(item)
            if (_uiState.value.selectedItemId == item.id) selectItem(null)
        }
    }

    private fun copyImageToInternal(context: Context, uri: Uri): String? {
        return try {
            val dir = File(context.filesDir, "canvas_images").also { it.mkdirs() }
            val dest = File(dir, "${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                val bitmap = android.graphics.BitmapFactory.decodeStream(input)
                val scaled = scaleBitmapIfNeeded(bitmap, maxDimen = 1920)
                FileOutputStream(dest).use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                if (scaled !== bitmap) scaled.recycle()
                bitmap.recycle()
            }
            dest.absolutePath
        } catch (e: Exception) { null }
    }

    private fun scaleBitmapIfNeeded(bmp: Bitmap, maxDimen: Int): Bitmap {
        val max = maxOf(bmp.width, bmp.height)
        if (max <= maxDimen) return bmp
        val ratio = maxDimen.toFloat() / max
        return Bitmap.createScaledBitmap(bmp, (bmp.width * ratio).toInt(), (bmp.height * ratio).toInt(), true)
    }
}
