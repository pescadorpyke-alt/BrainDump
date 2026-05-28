package com.example.braindump.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.domain.repository.AuthRepository
import com.example.braindump.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val user: User) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState

    val currentUser: StateFlow<User?> = authRepository.authState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), authRepository.currentUser)

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Preencha todos os campos")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.login(email, password)
            _uiState.value = result.fold(
                onSuccess = { AuthUiState.Success(it) },
                onFailure = { AuthUiState.Error(friendlyError(it.message)) }
            )
        }
    }

    fun register(email: String, password: String, confirm: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Preencha todos os campos")
            return
        }
        if (password != confirm) {
            _uiState.value = AuthUiState.Error("As senhas não coincidem")
            return
        }
        if (password.length < 6) {
            _uiState.value = AuthUiState.Error("Senha deve ter pelo menos 6 caracteres")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.register(email, password)
            _uiState.value = result.fold(
                onSuccess = { AuthUiState.Success(it) },
                onFailure = { AuthUiState.Error(friendlyError(it.message)) }
            )
        }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _uiState.value = AuthUiState.Error("Digite seu email")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.resetPassword(email)
            _uiState.value = result.fold(
                onSuccess = { AuthUiState.Idle },
                onFailure = { AuthUiState.Error(friendlyError(it.message)) }
            )
        }
    }

    fun logout() = authRepository.logout()

    fun clearError() { _uiState.value = AuthUiState.Idle }

    private fun friendlyError(message: String?): String = when {
        message == null -> "Erro desconhecido"
        "no user record" in message ||
                "USER_NOT_FOUND" in message -> "Email não cadastrado"
        "password is invalid" in message ||
                "INVALID_LOGIN_CREDENTIALS" in message ||
                "INVALID_PASSWORD" in message -> "Senha incorreta"
        "email address is already" in message ||
                "EMAIL_EXISTS" in message -> "Email já cadastrado"
        "badly formatted" in message ||
                "INVALID_EMAIL" in message -> "Email inválido"
        "network error" in message ||
                "NETWORK_ERROR" in message -> "Sem conexão com a internet"
        "too many requests" in message ||
                "TOO_MANY_ATTEMPTS_TRY_LATER" in message -> "Muitas tentativas. Tente mais tarde"
        else -> "Erro ao autenticar"
    }
}