package com.example.braindump.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class Folder(
    val id: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)
