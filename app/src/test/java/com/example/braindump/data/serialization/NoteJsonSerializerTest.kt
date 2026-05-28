package com.example.braindump.data.serialization

import com.example.braindump.domain.model.Note
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Cobre o ciclo Note → JSON → Note e garante que campos críticos sobrevivem.
 * Antes da Fase B, 3 lugares montavam JSON à mão com chaves divergentes;
 * agora há um serializer canônico testável aqui.
 */
class NoteJsonSerializerTest {

    private val sut = NoteJsonSerializer()

    private fun sampleNote(id: String = "n1") = Note(
        id = id,
        text = "linha 1\nlinha 2",
        title = "Doc",
        noteType = "document",
        isPinned = true,
        folderId = "f1",
        audioName = "rec.m4a",
        isAudioNote = false,
        createdAt = 1_000L,
        reminderAt = 2_000L,
        tags = listOf("trabalho", "ideia"),
        isDeleted = false,
        deletedAt = null
    )

    @Test
    fun `roundtrip preserva campos`() {
        val original = sampleNote()
        val json = sut.toJson(listOf(original))
        val parsed = sut.fromJson(json).single()

        assertEquals(original.id,         parsed.id)
        assertEquals(original.text,       parsed.text)
        assertEquals(original.title,      parsed.title)
        assertEquals(original.noteType,   parsed.noteType)
        assertEquals(original.isPinned,   parsed.isPinned)
        assertEquals(original.folderId,   parsed.folderId)
        assertEquals(original.audioName,  parsed.audioName)
        assertEquals(original.createdAt,  parsed.createdAt)
        assertEquals(original.reminderAt, parsed.reminderAt)
        assertEquals(original.tags,       parsed.tags)
    }

    @Test
    fun `regenerateIds gera ids unicos diferentes do original`() {
        val original = sampleNote(id = "preserved-id")
        val json     = sut.toJson(listOf(original))
        val parsed   = sut.fromJson(json, regenerateIds = true).single()
        assertNotEquals(original.id, parsed.id)
        assertTrue(parsed.id.isNotBlank())
    }

    @Test
    fun `nulls em folderId, audioName e reminderAt round-trip corretamente`() {
        val n = sampleNote().copy(folderId = null, audioName = null, reminderAt = null)
        val parsed = sut.fromJson(sut.toJson(listOf(n))).single()
        assertEquals(null, parsed.folderId)
        assertEquals(null, parsed.audioName)
        assertEquals(null, parsed.reminderAt)
    }

    @Test
    fun `lista vazia produz array vazio e roundtrip OK`() {
        val json = sut.toJson(emptyList())
        val parsed = sut.fromJson(json)
        assertTrue(parsed.isEmpty())
    }

    @Test
    fun `multiplas notas mantem ordem`() {
        val notes = (1..5).map { sampleNote(id = "n$it").copy(createdAt = it.toLong()) }
        val parsed = sut.fromJson(sut.toJson(notes))
        assertEquals(notes.map { it.id }, parsed.map { it.id })
    }

    @Test
    fun `tags com caracteres especiais preservadas`() {
        val n = sampleNote().copy(tags = listOf("café", "🏷", "tag with spaces", "símbolos!@#"))
        val parsed = sut.fromJson(sut.toJson(listOf(n))).single()
        assertEquals(n.tags, parsed.tags)
    }
}
