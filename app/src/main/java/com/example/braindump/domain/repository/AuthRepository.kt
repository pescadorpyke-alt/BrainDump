package com.example.braindump.domain.repository

import com.example.braindump.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: User?
    val authState: Flow<User?>

    /** Snapshot síncrono: usuário autenticado? */
    val isLoggedIn: Boolean

    /** ID do usuário atual, ou null se anônimo/local. */
    val userId: String?

    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(email: String, password: String): Result<User>
    suspend fun resetPassword(email: String): Result<Unit>
    fun logout()
}
