package com.example.braindump.di

import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.example.braindump.biometric.BiometricAuthManager
import com.example.braindump.biometric.BiometricKeyManager
import com.example.braindump.biometric.BiometricPreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object BiometricModule {

    @Provides
    @Singleton
    fun provideBiometricKeyManager(): BiometricKeyManager = BiometricKeyManager()

    @Provides
    @Singleton
    fun provideBiometricPrefs(@ApplicationContext ctx: Context): BiometricPreferencesRepository =
        BiometricPreferencesRepository(ctx)
    }
