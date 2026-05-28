package com.example.braindump.domain.usecase

import javax.inject.Inject

/**
 * Calcula o prefixo de continuação de lista quando o usuário pressiona Enter
 * dentro de uma linha de lista markdown (`-`, `- [ ]`, `>`, `1.`).
 *
 * Lógica pura, sem dependência de Compose — facilita teste JVM. Antes vivia
 * misturado em `NoteEditorViewModel.onTextChanged`.
 *
 * @return prefixo a inserir, ou `null` se a linha atual não é lista ou está vazia.
 */
class AutoContinueListUseCase @Inject constructor() {

    operator fun invoke(currentLine: String): String? {
        val lineContent = currentLine.trim().removePrefix("-").removePrefix(">").trim()
        if (lineContent.isEmpty()) return null

        val numbered = Regex("^(\\d+)\\. ").find(currentLine)
        return when {
            currentLine.startsWith("- [ ] ") -> "- [ ] "
            currentLine.startsWith("- [x] ") -> "- [ ] "
            currentLine.startsWith("- ")      -> "- "
            currentLine.startsWith("> ")      -> "> "
            numbered != null                  -> {
                val next = (numbered.groupValues[1].toIntOrNull() ?: 0) + 1
                "$next. "
            }
            else -> null
        }
    }
}
