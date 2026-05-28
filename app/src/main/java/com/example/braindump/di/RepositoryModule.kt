package com.example.braindump.di

import com.example.braindump.data.repository.AuthRepositoryImpl
import com.example.braindump.data.repository.FolderRepositoryImpl
import com.example.braindump.data.repository.NoteRepositoryImpl
import com.example.braindump.data.repository.ShareLinkRepositoryImpl
import com.example.braindump.data.repository.TranscribeRepositoryImpl
import com.example.braindump.domain.repository.AuthRepository
import com.example.braindump.domain.repository.FolderRepository
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.domain.repository.ShareLinkRepository
import com.example.braindump.domain.repository.TranscribeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindNoteRepository(impl: NoteRepositoryImpl): NoteRepository

    @Binds @Singleton
    abstract fun bindFolderRepository(impl: FolderRepositoryImpl): FolderRepository

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindTranscribeRepository(impl: TranscribeRepositoryImpl): TranscribeRepository

    @Binds @Singleton
    abstract fun bindShareLinkRepository(impl: ShareLinkRepositoryImpl): ShareLinkRepository
}
