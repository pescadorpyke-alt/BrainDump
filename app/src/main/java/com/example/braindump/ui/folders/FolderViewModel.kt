package com.example.braindump.ui.folders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.data.repository.CollabRepository
import com.example.braindump.domain.repository.FolderRepository
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.domain.model.Folder
import com.example.braindump.domain.model.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FolderViewModel @Inject constructor(
    private val folderRepository: FolderRepository,
    private val noteRepository:   NoteRepository,
    private val collabRepository: CollabRepository
) : ViewModel() {

    val folders: StateFlow<List<Folder>> = folderRepository.getAllFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedFolderId = MutableStateFlow<String?>(null)
    val selectedFolderId: StateFlow<String?> = _selectedFolderId.asStateFlow()

    val notesForSelectedFolder: StateFlow<List<Note>> = _selectedFolderId
        .flatMapLatest { id ->
            if (id == null) noteRepository.getAllNotes()
            else noteRepository.getNotesByFolder(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectFolder(id: String?) {
        _selectedFolderId.value = id
    }

    fun createFolder(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            folderRepository.insert(Folder(id = UUID.randomUUID().toString(), name = name))
        }
    }

    // ADICIONADO: Renomear pasta (com sync cloud via repo)
    fun renameFolder(folder: Folder, newName: String) {
        if (newName.isBlank() || newName == folder.name) return
        viewModelScope.launch {
            folderRepository.rename(folder, newName)
        }
    }

    fun deleteFolder(folder: Folder) {
        viewModelScope.launch {
            folderRepository.delete(folder)
        }
    }

    fun moveNote(note: Note, folderId: String?) {
        viewModelScope.launch {
            noteRepository.moveToFolder(note.id, folderId)
        }
    }

    // ── Colaboração lite (Pro) ─────────────────────────────────────────────────

    private val _collabCode    = MutableStateFlow<String?>(null)
    val collabCode: StateFlow<String?> = _collabCode

    private val _collabLoading = MutableStateFlow(false)
    val collabLoading: StateFlow<Boolean> = _collabLoading

    private val _collabError   = MutableStateFlow<String?>(null)
    val collabError: StateFlow<String?> = _collabError

    private val _joinResult    = MutableStateFlow<String?>(null)  // nome da pasta importada
    val joinResult: StateFlow<String?> = _joinResult

    fun shareFolder(folder: Folder) {
        viewModelScope.launch {
            _collabLoading.value = true
            _collabError.value   = null
            try {
                val notes = noteRepository.getNotesByFolder(folder.id).first()
                _collabCode.value = collabRepository.generateCollabCode(folder, notes)
            } catch (e: Exception) {
                _collabError.value = "Erro ao compartilhar: ${e.message}"
            } finally {
                _collabLoading.value = false
            }
        }
    }

    fun joinFolder(code: String) {
        viewModelScope.launch {
            _collabLoading.value = true
            _collabError.value   = null
            try {
                val result = collabRepository.joinByCode(code.trim())
                if (result == null) {
                    _collabError.value = "Código inválido ou pasta não encontrada"
                } else {
                    val (folderName, notes) = result
                    val newFolder = Folder(id = UUID.randomUUID().toString(), name = folderName)
                    folderRepository.insert(newFolder)
                    notes.forEach { note ->
                        noteRepository.insert(note.copy(
                            id       = UUID.randomUUID().toString(),
                            folderId = newFolder.id
                        ))
                    }
                    _joinResult.value = folderName
                }
            } catch (e: Exception) {
                _collabError.value = "Erro ao entrar: ${e.message}"
            } finally {
                _collabLoading.value = false
            }
        }
    }

    fun clearCollabCode() {
        _collabCode.value   = null
        _collabError.value  = null
        _joinResult.value   = null
    }
}
