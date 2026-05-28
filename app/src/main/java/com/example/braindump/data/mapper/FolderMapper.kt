package com.example.braindump.data.mapper

import com.example.braindump.data.local.FolderEntity
import com.example.braindump.domain.model.Folder
import com.google.firebase.firestore.DocumentSnapshot

fun FolderEntity.toDomain(): Folder = Folder(
    id        = id,
    name      = name,
    createdAt = createdAt
)

fun Folder.toEntity(): FolderEntity = FolderEntity(
    id        = id,
    name      = name,
    createdAt = createdAt
)

fun Folder.toFirestoreMap(): Map<String, Any> = mapOf(
    "name"      to name,
    "createdAt" to createdAt
)

/** Reconstrói `Folder` a partir de DocumentSnapshot do Firestore; null se inválido. */
fun DocumentSnapshot.toFolderOrNull(): Folder? {
    val name = getString("name") ?: return null
    return Folder(
        id        = id,
        name      = name,
        createdAt = getLong("createdAt") ?: 0L
    )
}
