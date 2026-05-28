package com.example.braindump.domain.usecase

import java.security.MessageDigest
import javax.inject.Inject

/**
 * Hash SHA-256 (hex) de uma senha de nota. Extraído de `NoteEditorViewModel`
 * onde aparecia inline em `setNotePassword`/`checkNotePassword`.
 */
class HashNotePasswordUseCase @Inject constructor() {
    operator fun invoke(password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray())
            .joinToString("") { "%02x".format(it) }
}
