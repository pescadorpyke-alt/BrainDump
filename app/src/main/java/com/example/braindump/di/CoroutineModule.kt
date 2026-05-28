package com.example.braindump.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Qualifier
import javax.inject.Singleton

/**
 * Escopo de processo (`SupervisorJob` + `Dispatchers.Default`) usado por
 * operações fire-and-forget que vivem além do ciclo de uma Activity/ViewModel
 * (sync de pasta com Firestore, por exemplo). Injetar via qualifier evita que
 * repositórios criem scopes próprios em campos privados.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
object CoroutineModule {

    @Provides @Singleton @ApplicationScope
    fun provideApplicationScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Default)
}
