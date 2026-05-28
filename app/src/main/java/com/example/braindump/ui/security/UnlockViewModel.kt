package com.example.braindump.ui.security

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.biometric.BiometricAuthManager
import com.example.braindump.biometric.BiometricKeyManager
import com.example.braindump.biometric.BiometricPreferencesRepository
import com.example.braindump.domain.usecase.PasswordUnlockUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UnlockUiState(
    val mode: UnlockMode = UnlockMode.LOADING,
    val isLoading: Boolean = false,
    val passwordError: String? = null,
    val showPasswordFallback: Boolean = false,
    val biometricError: String? = null,
    val remainingAttempts: Int? = null
)

enum class UnlockMode {
    LOADING,
    BIOMETRIC,
    PASSWORD_ONLY,
    PASSWORD_FALLBACK,
    UNLOCKED
}

sealed class UnlockEvent {
    data class ShowBiometricPrompt(val decryptCipher: javax.crypto.Cipher) : UnlockEvent()
    object NavigateToHome : UnlockEvent()
    object WipeCompleted : UnlockEvent()
}

@HiltViewModel
class UnlockViewModel @Inject constructor(
    private val biometricKeyManager: BiometricKeyManager,
    private val biometricPrefs: BiometricPreferencesRepository,
    private val unlock: PasswordUnlockUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UnlockUiState())
    val uiState: StateFlow<UnlockUiState> = _uiState.asStateFlow()

    private val _events = MutableStateFlow<UnlockEvent?>(null)
    val events: StateFlow<UnlockEvent?> = _events.asStateFlow()

    fun initialize() {
        viewModelScope.launch {
            val biometricEnabled = biometricPrefs.isBiometricEnabledOnce()

            if (!biometricEnabled) {
                _uiState.update { it.copy(mode = UnlockMode.PASSWORD_ONLY) }
                return@launch
            }

            if (!biometricKeyManager.isKeyValid()) {
                biometricPrefs.clearBiometricData()
                biometricKeyManager.deleteKey()
                _uiState.update {
                    it.copy(
                        mode = UnlockMode.PASSWORD_ONLY,
                        biometricError = "Sua autenticação biométrica foi redefinida porque novas digitais foram adicionadas. Entre com sua senha para reativar."
                    )
                }
                return@launch
            }

            triggerBiometricPrompt()
        }
    }

    fun triggerBiometricPrompt() {
        viewModelScope.launch {
            val iv = biometricPrefs.getCipherIv() ?: run {
                _uiState.update { it.copy(mode = UnlockMode.PASSWORD_ONLY) }
                return@launch
            }
            try {
                val cipher = biometricKeyManager.getDecryptCipher(iv)
                _uiState.update { it.copy(mode = UnlockMode.BIOMETRIC) }
                _events.value = UnlockEvent.ShowBiometricPrompt(cipher)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        mode = UnlockMode.PASSWORD_ONLY,
                        biometricError = "Erro ao preparar biometria: ${e.message}"
                    )
                }
            }
        }
    }

    fun onBiometricResult(result: BiometricAuthManager.Result) {
        viewModelScope.launch {
            when (result) {
                is BiometricAuthManager.Result.Success -> {
                    val encryptedKey = biometricPrefs.getEncryptedDbKey() ?: return@launch
                    val dbKey = biometricKeyManager.decryptDbKey(result.cipher, encryptedKey)
                    // No BrainDump, a chave do banco é persistida no CryptoManager (no modo local é a senha, no firebase é UUID)
                    // Para biometria, o dbKey recuperado é o que deve ser usado.
                    // Aqui você integraria com sua lógica de abertura de banco.
                    _uiState.update { it.copy(mode = UnlockMode.UNLOCKED, isLoading = false) }
                    _events.value = UnlockEvent.NavigateToHome
                }
                is BiometricAuthManager.Result.Cancelled -> {
                    _uiState.update {
                        it.copy(
                            mode = UnlockMode.PASSWORD_FALLBACK,
                            showPasswordFallback = true

                        )
                    }
                }
                is BiometricAuthManager.Result.TemporarilyLocked -> {
                    _uiState.update {
                        it.copy(
                            showPasswordFallback = true,
                            biometricError = "Muitas tentativas. Use sua senha."
                        )
                    }
                }
                is BiometricAuthManager.Result.PermanentlyLocked -> {
                    _uiState.update {
                        it.copy(
                            mode = UnlockMode.PASSWORD_ONLY,
                            biometricError = "Biometria bloqueada. Desbloqueie o dispositivo com PIN/Padrão primeiro."
                        )
                    }
                }
                is BiometricAuthManager.Result.Error -> {
                    _uiState.update {
                        it.copy(
                            showPasswordFallback = true,
                            biometricError = result.message
                        )
                    }
                }
            }
        }
    }

    fun onPasswordSubmit(password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, passwordError = null) }

            when (val result = unlock(password)) {
                PasswordUnlockUseCase.Result.Success -> {
                    _uiState.update { it.copy(mode = UnlockMode.UNLOCKED, isLoading = false) }
                    _events.value = UnlockEvent.NavigateToHome
                }
                PasswordUnlockUseCase.Result.Wiped -> {
                    _events.value = UnlockEvent.WipeCompleted
                }
                is PasswordUnlockUseCase.Result.WrongPassword -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            passwordError = "Senha incorreta.",
                            remainingAttempts = result.remaining
                        )
                    }
                }
            }
        }
    }

    fun onEventConsumed() {
        _events.value = null
    }
}
