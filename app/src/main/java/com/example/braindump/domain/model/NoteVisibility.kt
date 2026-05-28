package com.example.braindump.domain.model

/**
 * Visibilidade de uma nota nos modos duais "Principal" + "Isca".
 *
 * - [GENERAL]: aparece em ambos os bancos.
 * - [PRIVATE]: aparece apenas no banco Principal.
 */
enum class NoteVisibility {
    GENERAL,
    PRIVATE
}
