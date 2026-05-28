package com.example.braindump.ui.canvas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.data.local.CanvasEntity
import com.example.braindump.data.repository.CanvasRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CanvasListViewModel @Inject constructor(
    private val repo: CanvasRepository
) : ViewModel() {

    val canvases: StateFlow<List<CanvasEntity>> = repo.getAllCanvases()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createCanvas(name: String) = viewModelScope.launch {
        repo.insertCanvas(CanvasEntity(
            id        = UUID.randomUUID().toString(),
            name      = name.ifBlank { "Canvas" },
            createdAt = System.currentTimeMillis()
        ))
    }

    fun deleteCanvas(canvas: CanvasEntity) = viewModelScope.launch {
        repo.deleteCanvas(canvas)
    }
}
