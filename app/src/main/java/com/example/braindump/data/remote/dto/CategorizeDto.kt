package com.example.braindump.data.remote.dto

data class NoteDto(
    val id: String,
    val text: String
)

data class CategoryDto(
    val name: String,
    val notes: List<NoteDto>
)

data class CategorizeRequest(
    val notes: List<NoteDto>
)

data class CategorizeResponse(
    val categories: List<CategoryDto>
)
