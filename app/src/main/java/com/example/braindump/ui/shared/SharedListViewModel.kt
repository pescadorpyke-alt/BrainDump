package com.example.braindump.ui.shared

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.data.remote.dto.SharedList
import com.example.braindump.data.repository.SharedListRepository
import com.example.braindump.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SharedListViewModel @Inject constructor(
    private val repo: SharedListRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

    val isLoggedIn get() = authRepo.isLoggedIn

    private val _currentListId = MutableStateFlow<String?>(null)

    val currentList: StateFlow<SharedList?> = _currentListId
        .flatMapLatest { id ->
            if (id == null) flowOf(null)
            else repo.observeList(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // BUG CORRIGIDO: Só observa listas se o usuário estiver logado — evita exceção no modo local
    val myLists: StateFlow<List<SharedList>> = if (isLoggedIn) {
        repo.observeMyLists()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    } else {
        MutableStateFlow(emptyList())
    }

    private val _message   = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private val _shareCode = MutableStateFlow<String?>(null)
    val shareCode: StateFlow<String?> = _shareCode

    fun openList(id: String) { _currentListId.value = id }

    fun createList(title: String) = viewModelScope.launch {
        // BUG CORRIGIDO: Guard isLoggedIn
        if (!isLoggedIn) { _message.value = "Requer conta Firebase"; return@launch }
        repo.createList(title.ifBlank { "Lista" }).fold(
            onSuccess = { code ->
                _shareCode.value = code
                _currentListId.value = code
            },
            onFailure = { _message.value = "Erro ao criar lista: ${it.message}" }
        )
    }

    fun joinList(code: String) = viewModelScope.launch {
        // BUG CORRIGIDO: Guard isLoggedIn
        if (!isLoggedIn) { _message.value = "Requer conta Firebase"; return@launch }
        repo.joinList(code).fold(
            onSuccess = { _currentListId.value = code.uppercase() },
            onFailure = { _message.value = "Código inválido ou lista não encontrada" }
        )
    }

    fun addItem(text: String) = viewModelScope.launch {
        val id = _currentListId.value ?: return@launch
        if (text.isBlank()) return@launch
        repo.addItem(id, text).onFailure { _message.value = "Erro ao adicionar item" }
    }

    fun toggleItem(itemId: String, checked: Boolean) = viewModelScope.launch {
        val id = _currentListId.value ?: return@launch
        repo.toggleItem(id, itemId, checked)
    }

    fun deleteItem(itemId: String) = viewModelScope.launch {
        val id = _currentListId.value ?: return@launch
        repo.deleteItem(id, itemId)
    }

    fun clearMessage()   { _message.value = null }
    fun clearShareCode() { _shareCode.value = null }
    fun backToLists()    { _currentListId.value = null }
}
