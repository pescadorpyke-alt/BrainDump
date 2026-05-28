package com.example.braindump.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * Use case puro — sem mocks, sem coroutines, sem Robolectric. Possível porque
 * a Fase B extraiu o hash SHA-256 inline do `NoteEditorViewModel` para um use
 * case injetável.
 */
class HashNotePasswordUseCaseTest {

    private val sut = HashNotePasswordUseCase()

    @Test
    fun `hash of empty string is sha256 of empty`() {
        // SHA-256 do vazio é um valor conhecido
        assertEquals(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            sut("")
        )
    }

    @Test
    fun `hash is deterministic for same input`() {
        assertEquals(sut("hunter2"), sut("hunter2"))
    }

    @Test
    fun `hash differs for different inputs`() {
        assertNotEquals(sut("hunter2"), sut("hunter3"))
    }

    @Test
    fun `hash is 64 hex chars (256 bits)`() {
        assertEquals(64, sut("anything").length)
        assert(sut("anything").all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun `hash handles unicode`() {
        val result = sut("café com leite ☕")
        assertEquals(64, result.length)
    }
}
