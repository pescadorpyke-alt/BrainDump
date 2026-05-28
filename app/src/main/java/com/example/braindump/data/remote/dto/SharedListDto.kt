package com.example.braindump.data.remote.dto

data class SharedListItem(
    val id:        String  = "",
    val text:      String  = "",
    val checked:   Boolean = false,
    val createdAt: Long    = System.currentTimeMillis(),
    val createdBy: String  = ""  // uid do usuário
)

data class SharedList(
    val id:        String              = "",
    val title:     String              = "",
    val ownerId:   String              = "",
    val members:   Map<String, Boolean> = emptyMap(),  // uids: true
    val items:     Map<String, SharedListItem> = emptyMap(),
    val createdAt: Long                = System.currentTimeMillis()
)