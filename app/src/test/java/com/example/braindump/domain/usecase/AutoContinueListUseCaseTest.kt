package com.example.braindump.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Cobertura das regras de auto-continuação de listas markdown em
 * `NoteEditorViewModel.onTextChanged`. Antes da Fase C, essa lógica vivia
 * inline no `onTextChanged` e era impossível de testar sem instanciar o
 * Compose runtime.
 */
class AutoContinueListUseCaseTest {

    private val sut = AutoContinueListUseCase()

    @Test
    fun `checklist item unchecked propaga novo item vazio`() {
        assertEquals("- [ ] ", sut("- [ ] comprar leite"))
    }

    @Test
    fun `checklist item checked propaga unchecked`() {
        assertEquals("- [ ] ", sut("- [x] tarefa feita"))
    }

    @Test
    fun `bullet simples propaga bullet`() {
        assertEquals("- ", sut("- primeiro item"))
    }

    @Test
    fun `quote propaga quote`() {
        assertEquals("> ", sut("> citação"))
    }

    @Test
    fun `numbered list incrementa o numero`() {
        assertEquals("2. ", sut("1. primeiro"))
        assertEquals("4. ", sut("3. terceiro"))
        assertEquals("100. ", sut("99. nonagesimo nono"))
    }

    @Test
    fun `linha nao-lista retorna null`() {
        assertNull(sut("texto normal sem prefixo de lista"))
    }

    @Test
    fun `bullet vazio ou quote vazio quebra a lista (retorna null)`() {
        // Se o usuário deu Enter num "- " ou "> " sem conteúdo, queremos sair da lista.
        assertNull(sut("- "))
        assertNull(sut("> "))
    }

    @Test
    fun `checklist vazio mantem continuacao para encadear varios items`() {
        // "- [ ] " ainda tem "[ ]" como conteúdo após stripping de "-" e ">",
        // então o auto-continue propaga — permite ao usuário adicionar várias
        // checkboxes vazias em sequência. Comportamento intencional.
        assertEquals("- [ ] ", sut("- [ ] "))
    }

    @Test
    fun `numerada com numero invalido cai no else`() {
        // "0. " → o regex pega "0", incrementa pra "1. " — comportamento atual
        assertEquals("1. ", sut("0. item"))
    }
}
