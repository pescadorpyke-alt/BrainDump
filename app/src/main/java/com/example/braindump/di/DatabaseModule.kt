package com.example.braindump.di

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.example.braindump.core.AppConstants
import com.example.braindump.data.local.CanvasDao
import com.example.braindump.data.local.CanvasItemDao
import com.example.braindump.data.local.CryptoManager
import com.example.braindump.data.local.FolderDao
import com.example.braindump.data.local.NoteDao
import com.example.braindump.data.local.NoteDatabase
import com.example.braindump.data.local.NoteVersionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.sqlcipher.database.SupportFactory
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        cryptoManager: CryptoManager
    ): NoteDatabase = buildDatabase(context, cryptoManager)

    /**
     * Constrói o banco com tratamento de dois cenários de falha:
     *
     * 1. Migração impossível (versão < 5 sem caminho de migração):
     *    `fallbackToDestructiveMigrationFrom(1,2,3,4)` garante que versões
     *    muito antigas recriam o banco em vez de travar o app.
     *
     * 2. Chave SQLCipher errada (banco criado com outra chave — ex.: troca
     *    de modo Firebase → Local ou corrupção do Keystore):
     *    O catch apaga os arquivos do banco e recria com a chave atual,
     *    evitando que o app fique em loop de crash.
     */
    private fun buildDatabase(
        context: Context,
        cryptoManager: CryptoManager,
        isRetry: Boolean = false
    ): NoteDatabase {
        cryptoManager.generateRandomDatabaseKey()

        val passphrase = cryptoManager.getDatabaseKey().toByteArray(Charsets.UTF_8)
        val factory    = SupportFactory(passphrase)

        return try {
            Room.databaseBuilder(
                context,
                NoteDatabase::class.java,
                AppConstants.DATABASE_NAME
            )
            .openHelperFactory(factory)
            .addMigrations(
                NoteDatabase.MIGRATION_5_6,
                NoteDatabase.MIGRATION_6_7,
                NoteDatabase.MIGRATION_5_7,
                NoteDatabase.MIGRATION_7_8,
                NoteDatabase.MIGRATION_8_9,
                NoteDatabase.MIGRATION_9_10,
                NoteDatabase.MIGRATION_10_11,
                NoteDatabase.MIGRATION_11_12,
                NoteDatabase.MIGRATION_12_13,
                NoteDatabase.MIGRATION_13_14,
                NoteDatabase.MIGRATION_14_15
            )
            // Versões pré-cadeia (1-4): sem caminho de migração → recria
            .fallbackToDestructiveMigrationFrom(1, 2, 3, 4)
            .build()
            .also { db ->
                // Força abertura imediata para detectar erro de chave AGORA,
                // enquanto ainda podemos tratar, em vez de crashar mais tarde
                db.openHelper.readableDatabase
            }
        } catch (e: Exception) {
            if (isRetry) throw e  // evita loop infinito
            Log.w("DatabaseModule", "Falha ao abrir banco (${e.message}). Recriando…")
            // Apaga arquivos corrompidos/inacessíveis e recria com chave atual
            listOf(
                AppConstants.DATABASE_NAME,
                "${AppConstants.DATABASE_NAME}-shm",
                "${AppConstants.DATABASE_NAME}-wal"
            ).forEach { name ->
                File(context.getDatabasePath(AppConstants.DATABASE_NAME).parent, name).delete()
            }
            buildDatabase(context, cryptoManager, isRetry = true)
        }
    }

    @Provides @Singleton
    fun provideNoteDao(db: NoteDatabase): NoteDao = db.noteDao

    @Provides @Singleton
    fun provideFolderDao(db: NoteDatabase): FolderDao = db.folderDao

    @Provides @Singleton
    fun provideNoteVersionDao(db: NoteDatabase): NoteVersionDao = db.noteVersionDao

    @Provides @Singleton
    fun provideCanvasItemDao(db: NoteDatabase): CanvasItemDao = db.canvasItemDao

    @Provides @Singleton
    fun provideCanvasDao(db: NoteDatabase): CanvasDao = db.canvasDao

    // PreferencesDataStore, AudioSaver e CryptoManager têm @Inject constructor +
    // @Singleton, então o Hilt os fornece automaticamente. Não precisam de @Provides.
}
