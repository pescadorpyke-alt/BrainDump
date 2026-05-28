package com.example.braindump.ui.trash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.domain.model.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrashViewModel @Inject constructor(
    private val noteRepository: NoteRepository
) : ViewModel() {

    val deletedNotes: StateFlow<List<Note>> = noteRepository.getDeletedNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun restore(note: Note) = viewModelScope.launch {
        noteRepository.restore(note.id)
    }

    fun hardDelete(note: Note) = viewModelScope.launch {
        noteRepository.hardDelete(note.id)
    }

    fun emptyTrash() = viewModelScope.launch {
        deletedNotes.value.forEach { noteRepository.hardDelete(it.id) }
    }
}
