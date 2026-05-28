package com.example.braindump.data.repository

import com.example.braindump.data.remote.dto.SharedList
import com.example.braindump.data.remote.dto.SharedListItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedListRepository @Inject constructor(
    private val auth:     FirebaseAuth,
    private val database: FirebaseDatabase
) {
    private val db  get() = database.reference
    private val uid get() = auth.currentUser?.uid ?: throw IllegalStateException("Não autenticado")

    /** Cria uma lista compartilhada e retorna o código de convite (= id da lista) */
    suspend fun createList(title: String): Result<String> = try {
        val listId = UUID.randomUUID().toString().take(8).uppercase()
        val list   = SharedList(
            id        = listId,
            title     = title,
            ownerId   = uid,
            members   = mapOf(uid to true),
            createdAt = System.currentTimeMillis()
        )
        db.child("shared_lists").child(listId).setValue(list).await()
        Result.success(listId)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /** Entra em uma lista existente pelo código */
    suspend fun joinList(code: String): Result<Unit> = try {
        val ref  = db.child("shared_lists").child(code.uppercase())
        val snap = ref.get().await()
        if (!snap.exists()) {
            Result.failure(Exception("Lista não encontrada"))
        } else {
            ref.child("members").child(uid).setValue(true).await()
            Result.success(Unit)
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    /** Observa uma lista em tempo real */
    fun observeList(listId: String): Flow<SharedList?> = callbackFlow {
        val ref = db.child("shared_lists").child(listId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                trySend(snap.getValue(SharedList::class.java))
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    /** Observa todas as listas do usuário atual */
    fun observeMyLists(): Flow<List<SharedList>> = callbackFlow {
        val ref = db.child("shared_lists")
            .orderByChild("members/$uid")
            .equalTo(true)
        val listener = object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                val lists = snap.children.mapNotNull { it.getValue(SharedList::class.java) }
                trySend(lists)
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    suspend fun addItem(listId: String, text: String): Result<Unit> = try {
        val itemId = UUID.randomUUID().toString()
        val item   = SharedListItem(
            id        = itemId,
            text      = text,
            checked   = false,
            createdAt = System.currentTimeMillis(),
            createdBy = uid
        )
        db.child("shared_lists").child(listId)
            .child("items").child(itemId).setValue(item).await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun toggleItem(listId: String, itemId: String, checked: Boolean): Result<Unit> = try {
        db.child("shared_lists").child(listId)
            .child("items").child(itemId).child("checked").setValue(checked).await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun deleteItem(listId: String, itemId: String): Result<Unit> = try {
        db.child("shared_lists").child(listId)
            .child("items").child(itemId).removeValue().await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun deleteList(listId: String): Result<Unit> = try {
        db.child("shared_lists").child(listId).removeValue().await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }
}