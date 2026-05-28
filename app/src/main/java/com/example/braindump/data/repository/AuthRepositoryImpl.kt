package com.example.braindump.data.repository

import com.example.braindump.domain.model.User
import com.example.braindump.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth
) : AuthRepository {
    override val currentUser: User?
        get() = auth.currentUser?.toDomain()

    override val isLoggedIn: Boolean
        get() = auth.currentUser != null

    override val userId: String?
        get() = auth.currentUser?.uid

    override val authState: Flow<User?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.toDomain())
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun login(email: String, password: String): Result<User> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await().user!!.toDomain()
    }

    override suspend fun register(email: String, password: String): Result<User> = runCatching {
        auth.createUserWithEmailAndPassword(email, password).await().user!!.toDomain()
    }

    override suspend fun resetPassword(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email).await()
    }

    override fun logout() { auth.signOut() }
}

private fun FirebaseUser.toDomain(): User =
    User(uid = uid, email = email, displayName = displayName)
