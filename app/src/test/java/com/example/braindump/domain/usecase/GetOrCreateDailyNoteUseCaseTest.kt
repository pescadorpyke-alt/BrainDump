package com.example.braindump.domain.usecase

import com.example.braindump.domain.model.Note
import com.example.braindump.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Demonstra como testes JVM ficaram triviais depois da Fase B (interfaces de
 * repositório + use cases). Antes, este fluxo vivia no `DumpViewModel` e
 * exigiria Robolectric / instrumented test pra validar.
 */
class GetOrCreateDailyNoteUseCaseTest {

    @Test
    fun `cria nova daily note quando nao existe`() = runBlocking {
        val repo = FakeNoteRepository()
        val sut = GetOrCreateDailyNoteUseCase(repo)

        val id = sut()

        assertNotNull(id)
        assertTrue(id.isNotBlank())
        // Deve ter chamado insert exatamente uma vez
        assertEquals(1, repo.insertedNotes.size)

        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val expectedTitle = "📅 $today"
        assertEquals(expectedTitle, repo.insertedNotes.first().title)
        assertEquals("document", repo.insertedNotes.first().noteType)
    }

    @Test
    fun `reutiliza daily note existente sem inserir nova`() = runBlocking {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val existing = Note(
            id        = "existing-id",
            text      = "# 📅 $today\n\nexistente",
            title     = "📅 $today",
            noteType  = "document",
            createdAt = 0L
        )
        val repo = FakeNoteRepository(existingDocs = listOf(existing))
        val sut = GetOrCreateDailyNoteUseCase(repo)

        val id = sut()

        assertEquals("existing-id", id)
        assertTrue("não deve inserir se já existe", repo.insertedNotes.isEmpty())
    }

    /**
     * Fake mínimo de `NoteRepository`. Só implementa o que o use case usa
     * (`findDocumentByTitle` + `insert`); o resto lança para deixar claro que
     * não deveria ser tocado.
     */
    private class FakeNoteRepository(
        private val existingDocs: List<Note> = emptyList()
    ) : NoteRepository {
        val insertedNotes = mutableListOf<Note>()

        override suspend fun findDocumentByTitle(title: String): Note? =
            existingDocs.firstOrNull { it.title == title }

        override suspend fun insert(note: Note) {
            insertedNotes += note
        }

        // ─ não usados ─────────────────────────────────────────────────────────
        override fun getAllNotes(): Flow<List<Note>> = flowOf(emptyList())
        override fun getNotesByFolder(folderId: String): Flow<List<Note>> = flowOf(emptyList())
        override fun getNotesWithoutFolder(): Flow<List<Note>> = flowOf(emptyList())
        override suspend fun delete(note: Note) = unsupported()
        override suspend fun togglePin(note: Note) = unsupported()
        override suspend fun moveToFolder(noteId: String, folderId: String?) = unsupported()
        override suspend fun updateText(noteId: String, newText: String) = unsupported()
        override suspend fun updateTags(noteId: String, tags: List<String>) = unsupported()
        override suspend fun updateReminder(noteId: String, reminderAt: Long?) = unsupported()
        override suspend fun getNotesWithUpcomingReminders(now: Long): List<Note> = emptyList()
        override fun observeUpcomingReminders(now: Long): Flow<List<Note>> = flowOf(emptyList())
        override suspend fun getAllNotesOnce(): List<Note> = emptyList()
        override fun getDeletedNotes(): Flow<List<Note>> = flowOf(emptyList())
        override suspend fun softDelete(noteId: String) = unsupported()
        override suspend fun restore(noteId: String) = unsupported()
        override suspend fun hardDelete(noteId: String) = unsupported()
        override suspend fun purgeExpiredTrash() = unsupported()
        override fun getAudioNotes(): Flow<List<Note>> = flowOf(emptyList())
        override fun search(query: String): Flow<List<Note>> = flowOf(emptyList())
        override suspend fun countBacklinks(noteTitle: String, excludeNoteId: String): Int = 0

        private fun unsupported(): Nothing = throw UnsupportedOperationException(
            "GetOrCreateDailyNoteUseCase não deveria chamar este método"
        )
    }
}
