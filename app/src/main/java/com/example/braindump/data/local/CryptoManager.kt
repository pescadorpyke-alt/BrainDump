package com.example.braindump.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.braindump.core.AppConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.SecureRandom
import java.util.*
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CryptoManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey by lazy {
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }

    private val prefs: SharedPreferences by lazy {
        EncryptedSharedPreferences.create(
            context,
            AppConstants.CRYPTO_PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    companion object {
        private const val KEY_DB_PASSPHRASE = "db_passphrase"
        private const val KEY_AUTH_MODE     = "auth_mode"
        private const val KEY_PASSWORD_SALT = "pwd_salt"
        private const val KEY_DERIVED_KEY   = "derived_key"
        private const val KEY_FIRST_LAUNCH  = "first_launch"
    }

    fun isFirstLaunch(): Boolean = prefs.getBoolean(KEY_FIRST_LAUNCH, true)

    fun setAuthMode(mode: String) {
        prefs.edit()
            .putString(KEY_AUTH_MODE, mode)
            .putBoolean(KEY_FIRST_LAUNCH, false)
            .apply()
    }

    fun getAuthMode(): String = prefs.getString(KEY_AUTH_MODE, "none") ?: "none"

    fun hasDatabaseKey(): Boolean = prefs.contains(KEY_DB_PASSPHRASE)

    fun getDatabaseKey(): String = prefs.getString(KEY_DB_PASSPHRASE, "") ?: ""

    /**
     * Modo local: deriva a chave do banco da senha do usuário via PBKDF2.
     * A passphrase do banco é a própria chave derivada — assim o banco só
     * abre com a senha correta. Também salva o salt + chave para verificação futura.
     */
    fun setupWithPassword(password: String) {
        val salt       = ByteArray(32).apply { SecureRandom().nextBytes(this) }
        val derivedHex = deriveKey(password, salt)

        prefs.edit()
            .putString(KEY_PASSWORD_SALT, bytesToHex(salt))
            .putString(KEY_DERIVED_KEY, derivedHex)
            .putString(KEY_DB_PASSPHRASE, derivedHex)  // banco usa a chave derivada
            .putBoolean(KEY_FIRST_LAUNCH, false)
            .apply()
    }

    /**
     * Modo Firebase ou inicial: gera uma passphrase aleatória para o banco.
     * Idempotente — não sobrescreve se já existir.
     */
    fun generateRandomDatabaseKey() {
        if (!hasDatabaseKey()) {
            val key = UUID.randomUUID().toString().replace("-", "") +
                      UUID.randomUUID().toString().replace("-", "")
            prefs.edit().putString(KEY_DB_PASSPHRASE, key).commit()
        }
    }

    fun verifyPassword(password: String): Boolean {
        val saltHex  = prefs.getString(KEY_PASSWORD_SALT, null) ?: return false
        val savedKey = prefs.getString(KEY_DERIVED_KEY, null) ?: return false
        val salt     = hexToBytes(saltHex)
        return deriveKey(password, salt) == savedKey
    }

    private fun deriveKey(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, 100_000, 256)
        val f    = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return bytesToHex(f.generateSecret(spec).encoded)
    }

    private fun bytesToHex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }

    private fun hexToBytes(hex: String) = ByteArray(hex.length / 2) { i ->
        hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
    }
}
