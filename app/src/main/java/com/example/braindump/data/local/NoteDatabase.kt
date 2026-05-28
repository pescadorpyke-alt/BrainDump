package com.example.braindump.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [NoteEntity::class, FolderEntity::class, CanvasItemEntity::class, NoteVersionEntity::class, CanvasEntity::class],
    version  = 15,
    exportSchema = true
)
abstract class NoteDatabase : RoomDatabase() {
    abstract val noteDao:        NoteDao
    abstract val folderDao:      FolderDao
    abstract val canvasItemDao:  CanvasItemDao
    abstract val noteVersionDao: NoteVersionDao
    abstract val canvasDao:      CanvasDao

    companion object {
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN tags TEXT NOT NULL DEFAULT '[]'")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS canvas_items (
                        id        TEXT    NOT NULL PRIMARY KEY,
                        type      TEXT    NOT NULL,
                        content   TEXT    NOT NULL,
                        x         REAL    NOT NULL,
                        y         REAL    NOT NULL,
                        width     REAL    NOT NULL,
                        height    REAL    NOT NULL,
                        zIndex    INTEGER NOT NULL DEFAULT 0,
                        colorHex  TEXT    NOT NULL DEFAULT '#FFD770',
                        fontSize  REAL    NOT NULL DEFAULT 15.0,
                        createdAt INTEGER NOT NULL
                    )
                """.trimIndent())
            }
        }

        val MIGRATION_5_7 = object : Migration(5, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try { db.execSQL("ALTER TABLE notes ADD COLUMN tags TEXT NOT NULL DEFAULT '[]'") }
                catch (_: Exception) {}
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS canvas_items (
                        id        TEXT    NOT NULL PRIMARY KEY,
                        type      TEXT    NOT NULL,
                        content   TEXT    NOT NULL,
                        x         REAL    NOT NULL,
                        y         REAL    NOT NULL,
                        width     REAL    NOT NULL,
                        height    REAL    NOT NULL,
                        zIndex    INTEGER NOT NULL DEFAULT 0,
                        colorHex  TEXT    NOT NULL DEFAULT '#FFD770',
                        fontSize  REAL    NOT NULL DEFAULT 15.0,
                        createdAt INTEGER NOT NULL
                    )
                """.trimIndent())
            }
        }

        // Batch 1: migration de compatibilidade (sem mudança de schema)
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Nenhuma alteração de schema no Batch 1
            }
        }

        // Batch 2, Feature 3: tabela de histórico de versões
        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS note_versions (
                        versionId TEXT    NOT NULL PRIMARY KEY,
                        noteId    TEXT    NOT NULL,
                        text      TEXT    NOT NULL,
                        savedAt   INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
            }
        }

        // Batch 2, Feature 5: campos de senha por nota
        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN isPasswordProtected INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE notes ADD COLUMN passwordHash TEXT")
            }
        }

        // Batch 5 Documento: tipo de nota e campo título
        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN noteType TEXT NOT NULL DEFAULT 'dump'")
                db.execSQL("ALTER TABLE notes ADD COLUMN title    TEXT NOT NULL DEFAULT ''")
            }
        }

        // Batch 8 — índice em note_versions(noteId)
        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_note_versions_noteId ON note_versions (noteId)"
                )
            }
        }

        // Batch 8 — soft delete em notes
        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE notes ADD COLUMN deletedAt INTEGER")
            }
        }

        // Batch 8 — canvas múltiplos: tabela canvases + coluna canvasId em canvas_items
        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS canvases (
                        id        TEXT    NOT NULL PRIMARY KEY,
                        name      TEXT    NOT NULL,
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
                // Canvas padrão
                db.execSQL(
                    "INSERT OR IGNORE INTO canvases (id, name, createdAt) VALUES ('default', 'Principal', ${System.currentTimeMillis()})"
                )
                db.execSQL("ALTER TABLE canvas_items ADD COLUMN canvasId TEXT NOT NULL DEFAULT 'default'")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_canvas_items_canvasId ON canvas_items (canvasId)"
                )
            }
        }

        // Performance: índices em notes (filtros e ordenações frequentes) e
        // índice composto em note_versions(noteId, savedAt) para pruneOldVersions.
        val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS index_notes_isDeleted_isPinned_createdAt ON notes (isDeleted, isPinned, createdAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_notes_folderId ON notes (folderId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_notes_reminderAt ON notes (reminderAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_notes_deletedAt ON notes (deletedAt)")
                db.execSQL("DROP INDEX IF EXISTS index_note_versions_noteId")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_note_versions_noteId_savedAt ON note_versions (noteId, savedAt)")
            }
        }
    }
}
