package com.example.braindump.biometric

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.byteArrayPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.biometricDataStore: DataStore<Preferences> by preferencesDataStore(name = "braindump_biometric_prefs")

@Singleton
class BiometricPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private val KEY_BIOMETRIC_ENABLED  = booleanPreferencesKey("biometric_enabled")
        private val KEY_ENCRYPTED_DB_KEY   = byteArrayPreferencesKey("encrypted_db_key")
        private val KEY_CIPHER_IV          = byteArrayPreferencesKey("cipher_iv")
    }

    val isBiometricEnabled: Flow<Boolean> = context.biometricDataStore.data
        .map { prefs -> prefs[KEY_BIOMETRIC_ENABLED] ?: false }

    suspend fun isBiometricEnabledOnce(): Boolean =
        isBiometricEnabled.first()

    suspend fun getEncryptedDbKey(): ByteArray? =
        context.biometricDataStore.data.first()[KEY_ENCRYPTED_DB_KEY]

    suspend fun getCipherIv(): ByteArray? =
        context.biometricDataStore.data.first()[KEY_CIPHER_IV]

    suspend fun saveBiometricSetup(encryptedDbKey: ByteArray, iv: ByteArray) {
        context.biometricDataStore.edit { prefs ->
            prefs[KEY_ENCRYPTED_DB_KEY]  = encryptedDbKey
            prefs[KEY_CIPHER_IV]         = iv
            prefs[KEY_BIOMETRIC_ENABLED] = true
        }
    }

    suspend fun clearBiometricData() {
        context.biometricDataStore.edit { prefs ->
            prefs.remove(KEY_ENCRYPTED_DB_KEY)
            prefs.remove(KEY_CIPHER_IV)
            prefs[KEY_BIOMETRIC_ENABLED] = false
        }
    }
}
