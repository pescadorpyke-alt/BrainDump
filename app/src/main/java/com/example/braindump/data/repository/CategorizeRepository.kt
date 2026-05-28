package com.example.braindump.data.repository

import com.example.braindump.data.remote.CategorizeApiService
import com.example.braindump.data.remote.dto.CategorizeRequest
import com.example.braindump.data.remote.dto.NoteDto
import com.example.braindump.domain.model.Category
import com.example.braindump.domain.model.Note
import javax.inject.Inject

class CategorizeRepository @Inject constructor(
    private val api: CategorizeApiService
) {
    suspend fun categorize(notes: List<Note>): Result<List<Category>> {
        return try {
            val request = CategorizeRequest(
                notes = notes.map { NoteDto(id = it.id, text = it.text) }
            )
            val response = api.categorize(request)
            val categories = response.categories.map { categoryDto ->
                Category(
                    name = categoryDto.name,
                    notes = categoryDto.notes.map { noteDto ->
                        Note(id = noteDto.id, text = noteDto.text)
                    }
                )
            }
            Result.success(categories)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Categorização offline por palavras-chave.
     * Usado quando a API está indisponível ou o usuário não tem conexão.
     */
    fun categorizeLocally(notes: List<Note>): List<Category> {
        val keywords = mapOf(
            "trabalho"  to listOf("reunião", "projeto", "prazo", "cliente", "relatório", "tarefa", "sprint", "work", "meeting", "deadline"),
            "ideias"    to listOf("ideia", "conceito", "pensamento", "brainstorm", "hipótese", "e se", "poderia", "idea", "maybe"),
            "pessoal"   to listOf("família", "amigo", "sentimento", "sonho", "diário", "eu", "minha", "meu", "personal"),
            "estudo"    to listOf("estudar", "aprender", "livro", "curso", "anotação", "resumo", "prova", "faculdade", "study", "learn"),
            "saúde"     to listOf("exercício", "saúde", "médico", "dieta", "remédio", "academia", "sono", "health", "gym"),
            "finanças"  to listOf("dinheiro", "gasto", "conta", "orçamento", "investimento", "salário", "pagar", "money", "budget")
        )

        val assigned = mutableMapOf<String, MutableList<Note>>()
        keywords.keys.forEach { assigned[it] = mutableListOf() }
        val outros = mutableListOf<Note>()

        notes.forEach { note ->
            val lower = note.text.lowercase()
            var found = false
            for ((cat, words) in keywords) {
                if (words.any { lower.contains(it) }) {
                    assigned[cat]!!.add(note)
                    found = true
                    break
                }
            }
            if (!found) outros.add(note)
        }

        val result = assigned
            .filter { it.value.isNotEmpty() }
            .map { (name, list) -> Category(name = name, notes = list) }
            .toMutableList()

        if (outros.isNotEmpty()) result.add(Category(name = "outros", notes = outros))
        return result
    }
}
