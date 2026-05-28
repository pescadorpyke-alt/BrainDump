package com.example.braindump.domain.usecase

import com.example.braindump.data.local.CryptoManager
import com.example.braindump.data.local.PreferencesDataStore
import com.example.braindump.security.PanicManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Lógica única de verificação de senha + panic wipe — consumida tanto por
 * `LocalAuthViewModel` (modo local) quanto por `UnlockViewModel` (modo Firebase
 * com fallback de senha).
 *
 * Antes da consolidação, ambos VMs duplicavam o fluxo e o `UnlockViewModel`
 * hardcodava `limit = 5` ignorando `prefs.panicAttemptsLimit` — corrigido aqui.
 */
class PasswordUnlockUseCase @Inject constructor(
    private val cryptoManager: CryptoManager,
    private val panicManager:  PanicManager,
    private val prefs:         PreferencesDataStore
) {
    sealed interface Result {
        data object Success                  : Result
        data class  WrongPassword(val remaining: Int?) : Result
        data object Wiped                    : Result
    }

    suspend operator fun invoke(password: String): Result =
        withContext(Dispatchers.IO) {
            if (cryptoManager.verifyPassword(password)) {
                panicManager.resetAttempts()
                return@withContext Result.Success
            }

            val panicOn    = prefs.panicEnabled.first()
            val attemptsOn = prefs.panicAttempts.first()
            val limit      = prefs.panicAttemptsLimit.first().toIntOrNull() ?: 5

            if (panicOn && attemptsOn) {
                if (panicManager.recordWrongAttempt(limit)) {
                    panicManager.wipeAll()
                    return@withContext Result.Wiped
                }
            }
            Result.WrongPassword(remaining = if (panicOn && attemptsOn) limit else null)
        }
}
