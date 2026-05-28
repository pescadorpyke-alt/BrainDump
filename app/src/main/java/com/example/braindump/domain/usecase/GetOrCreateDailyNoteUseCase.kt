package com.example.braindump.domain.usecase

import com.example.braindump.domain.model.Note
import com.example.braindump.domain.repository.NoteRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

/**
 * Busca a nota-diária do dia (documento com título `📅 yyyy-MM-dd`) e cria
 * uma nova se não existir. O lookup acontece via SQL
 * (`NoteRepository.findDocumentByTitle`), sem carregar toda a base.
 *
 * @return id da nota.
 */
class GetOrCreateDailyNoteUseCase @Inject constructor(
    private val noteRepository: NoteRepository
) {
    suspend operator fun invoke(): String {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val title = "📅 $today"
        noteRepository.findDocumentByTitle(title)?.let { return it.id }

        val newId = UUID.randomUUID().toString()
        noteRepository.insert(
            Note(
                id        = newId,
                text      = "# $title\n\n",
                title     = title,
                noteType  = "document",
                createdAt = System.currentTimeMillis()
            )
        )
        return newId
    }
}
