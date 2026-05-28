package com.example.braindump.ui.organized

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.data.repository.CategorizeRepository
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.domain.model.Category
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class OrganizedUiState {
    object Idle : OrganizedUiState()
    object Loading : OrganizedUiState()
    data class Success(val categories: List<Category>) : OrganizedUiState()
    data class Error(val message: String) : OrganizedUiState()
}

@HiltViewModel
class OrganizedViewModel @Inject constructor(
    private val noteRepository: NoteRepository,
    private val categorizeRepository: CategorizeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<OrganizedUiState>(OrganizedUiState.Idle)
    val uiState: StateFlow<OrganizedUiState> = _uiState

    fun categorizeNotes() {
        viewModelScope.launch {
            _uiState.value = OrganizedUiState.Loading
            val notes = noteRepository.getAllNotes().first()
            
            // BUG 1 FIX: If notes are empty, show Success with empty list instead of Error
            if (notes.isEmpty()) {
                _uiState.value = OrganizedUiState.Success(emptyList())
                return@launch
            }

            val result = categorizeRepository.categorize(notes)
            _uiState.value = result.fold(
                onSuccess = { OrganizedUiState.Success(it) },
                onFailure = { OrganizedUiState.Error(it.message ?: "Erro desconhecido") }
            )
        }
    }
}
