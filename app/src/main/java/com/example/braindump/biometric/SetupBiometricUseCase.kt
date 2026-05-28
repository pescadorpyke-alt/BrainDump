package com.example.braindump.biometric

import com.example.braindump.biometric.BiometricAuthManager.Result
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

/**
 * Use case que orquestra o setup biométrico completo.
 */
class SetupBiometricUseCase @Inject constructor(
    private val keyManager: BiometricKeyManager,
    private val prefsRepo: BiometricPreferencesRepository
) {
    sealed class SetupResult {
        object Success : SetupResult()
        object Cancelled : SetupResult()
        data class Error(val message: String) : SetupResult()
    }

    /**
     * Executa o setup completo em uma coroutine.
     * Suspende enquanto o BiometricPrompt está visível.
     *
     * @param rawDbKey Bytes da chave atual do banco (obtida após login com senha)
     * @param authManager Gerenciador biométrico (passado pela View/ViewModel)
     */
    suspend fun execute(
        rawDbKey: ByteArray,
        authManager: BiometricAuthManager
    ): SetupResult {
        return try {
            // 1. Gera nova chave no Keystore (substitui se existia)
            keyManager.generateKey()

            // 2. Prepara o cipher de cifragem
            val encryptCipher = keyManager.getEncryptCipher()

            // 3. Mostra o prompt e aguarda (suspend)
            val biometricResult = suspendCancellableCoroutine<BiometricAuthManager.Result> { continuation ->
                authManager.promptForSetup(encryptCipher) { result ->
                    if (continuation.isActive) {
                        continuation.resume(result)
                    }
                }
            }

            // 4. Processa o resultado
            when (biometricResult) {
                is Result.Success -> {
                    val cipher = biometricResult.cipher ?: throw IllegalStateException("Cipher null on success")
                    val (encryptedKey, iv) = keyManager.encryptDbKey(
                        cipher,
                        rawDbKey
                    )
                    prefsRepo.saveBiometricSetup(encryptedKey, iv)
                    SetupResult.Success
                }
                is Result.Cancelled -> SetupResult.Cancelled
                else -> SetupResult.Error("Falha na configuração biométrica")
            }

        } catch (e: Exception) {
            SetupResult.Error(e.message ?: "Erro desconhecido")
        }
    }
}
