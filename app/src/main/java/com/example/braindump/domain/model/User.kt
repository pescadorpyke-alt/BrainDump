package com.example.braindump.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class User(
    val uid: String,
    val email: String?,
    val displayName: String?
)