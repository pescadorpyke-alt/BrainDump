package com.example.braindump.ui.recordings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.data.local.AudioSaver
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.domain.model.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecordingsViewModel @Inject constructor(
    private val noteRepository: NoteRepository,
    private val audioSaver: AudioSaver
) : ViewModel() {

    // Filtragem agora é SQL (`isAudioNote = 1`), não in-memory.
    val audioNotes: StateFlow<List<Note>> = noteRepository.getAudioNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteAudioNote(note: Note) {
        viewModelScope.launch {
            note.audioPath?.let { audioSaver.deleteAudio(it) }
            noteRepository.delete(note)
        }
    }
}
