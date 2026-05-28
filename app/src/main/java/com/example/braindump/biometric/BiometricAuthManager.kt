package com.example.braindump.biometric

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import javax.crypto.Cipher

/**
 * Wrapper sobre BiometricPrompt com suporte a CryptoObject.
 */
class BiometricAuthManager(
    private val activity: FragmentActivity,
    private val context: Context
) {

    sealed class Result {
        data class Success(val cipher: Cipher) : Result()
        object Cancelled : Result()
        object TemporarilyLocked : Result()
        object PermanentlyLocked : Result()
        data class Error(val code: Int, val message: String) : Result()
    }

    enum class Availability {
        AVAILABLE,
        NO_HARDWARE,
        NOT_ENROLLED,
        UNAVAILABLE
    }

    fun checkAvailability(): Availability {
        val manager = BiometricManager.from(context)
        return when (manager.canAuthenticate(BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS          -> Availability.AVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> Availability.NOT_ENROLLED
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> Availability.NO_HARDWARE
            else                                        -> Availability.UNAVAILABLE
        }
    }

    fun promptForSetup(
        encryptCipher: Cipher,
        onResult: (Result) -> Unit
    ) {
        showPrompt(
            title = "Configurar desbloqueio biométrico",
            subtitle = "Sua impressão digital protegerá o acesso ao BrainDump",
            negativeButton = "Agora não",
            cipher = encryptCipher,
            onResult = onResult
        )
    }

    fun promptForUnlock(
        decryptCipher: Cipher,
        onResult: (Result) -> Unit
    ) {
        showPrompt(
            title = "BrainDump",
            subtitle = "Use sua impressão digital para acessar suas notas",
            negativeButton = "Usar senha",
            cipher = decryptCipher,
            onResult = onResult
        )
    }

    private fun showPrompt(
        title: String,
        subtitle: String,
        negativeButton: String,
        cipher: Cipher,
        onResult: (Result) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(context)

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(
                result: BiometricPrompt.AuthenticationResult
            ) {
                val authenticatedCipher = result.cryptoObject?.cipher
                if (authenticatedCipher != null) {
                    onResult(Result.Success(authenticatedCipher))
                } else {
                    onResult(Result.Error(-1, "CryptoObject cipher nulo após autenticação"))
                }
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                val result = when (errorCode) {
                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON -> Result.Cancelled

                    BiometricPrompt.ERROR_LOCKOUT        -> Result.TemporarilyLocked
                    BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> Result.PermanentlyLocked

                    else -> Result.Error(errorCode, errString.toString())
                }
                onResult(result)
            }

            override fun onAuthenticationFailed() {
            }
        }

        val prompt = BiometricPrompt(activity, executor, callback)

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText(negativeButton)
            .setAllowedAuthenticators(BIOMETRIC_STRONG)
            .build()

        prompt.authenticate(
            promptInfo,
            BiometricPrompt.CryptoObject(cipher)
        )
    }
}
