package com.example.braindump.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.data.local.CryptoManager
import com.example.braindump.domain.usecase.PasswordUnlockUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

sealed class LocalAuthUiState {
    object Idle    : LocalAuthUiState()
    object Loading : LocalAuthUiState()
    object Success : LocalAuthUiState()
    data class Error(val message: String) : LocalAuthUiState()
}

@HiltViewModel
class LocalAuthViewModel @Inject constructor(
    private val cryptoManager: CryptoManager,
    private val unlock:        PasswordUnlockUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<LocalAuthUiState>(LocalAuthUiState.Idle)
    val uiState: StateFlow<LocalAuthUiState> = _uiState

    fun setupLocalPassword(password: String, confirm: String) {
        if (password.length < 6) {
            _uiState.value = LocalAuthUiState.Error("A senha deve ter no mínimo 6 caracteres")
            return
        }
        if (password != confirm) {
            _uiState.value = LocalAuthUiState.Error("As senhas não coincidem")
            return
        }
        viewModelScope.launch {
            _uiState.value = LocalAuthUiState.Loading
            try {
                withContext(Dispatchers.IO) {
                    cryptoManager.setupWithPassword(password)
                    cryptoManager.setAuthMode("local")
                }
                _uiState.value = LocalAuthUiState.Success
            } catch (e: Exception) {
                _uiState.value = LocalAuthUiState.Error("Erro ao configurar senha")
            }
        }
    }

    fun unlockWithPassword(password: String) {
        viewModelScope.launch {
            _uiState.value = LocalAuthUiState.Loading
            _uiState.value = when (unlock(password)) {
                PasswordUnlockUseCase.Result.Success -> LocalAuthUiState.Success
                PasswordUnlockUseCase.Result.Wiped -> {
                    android.os.Process.killProcess(android.os.Process.myPid())
                    LocalAuthUiState.Idle
                }
                is PasswordUnlockUseCase.Result.WrongPassword ->
                    LocalAuthUiState.Error("Senha incorreta")
            }
        }
    }

    fun clearError() { _uiState.value = LocalAuthUiState.Idle }
}
