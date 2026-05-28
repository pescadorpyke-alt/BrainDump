package com.example.braindump.security

import android.content.Context
import com.example.braindump.biometric.BiometricKeyManager
import com.example.braindump.biometric.BiometricPreferencesRepository
import com.example.braindump.core.AppConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PanicManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val biometricKeyManager: BiometricKeyManager,
    private val biometricPrefs: BiometricPreferencesRepository
) {
    /**
     * Apaga tudo permanentemente:
     * 1. Banco Room (SQLCipher)
     * 2. Arquivos de áudio internos
     * 3. Backups locais
     * 4. EncryptedSharedPreferences (chave do banco + modo de auth)
     * 5. Dados biométricos e chave do Keystore
     * 6. Reinicia o app no estado de primeiro launch
     */
    suspend fun wipeAll() = withContext(Dispatchers.IO) {
        // 1. Banco de dados
        val dbFile = context.getDatabasePath(AppConstants.DATABASE_NAME)
        listOf(dbFile,
               File(dbFile.path + "-shm"),
               File(dbFile.path + "-wal")
        ).forEach { it.deleteRecursively() }

        // 2. Áudios internos
        File(context.filesDir, "recordings").deleteRecursively()

        // 3. Backups externos
        context.getExternalFilesDir(null)?.let {
            File(it, "backups").deleteRecursively()
        }

        // 4. EncryptedSharedPreferences — deleta o arquivo diretamente
        val spFile = File(context.filesDir.parent, "shared_prefs/${AppConstants.CRYPTO_PREFS_NAME}.xml")
        spFile.delete()

        // 5. Dados biométricos
        biometricKeyManager.deleteKey()
        biometricPrefs.clearBiometricData()
    }

    /** Contador de tentativas erradas de senha */
    private var wrongAttempts = 0

    fun recordWrongAttempt(limit: Int): Boolean {
        wrongAttempts++
        return wrongAttempts >= limit
    }

    fun resetAttempts() { wrongAttempts = 0 }
}
