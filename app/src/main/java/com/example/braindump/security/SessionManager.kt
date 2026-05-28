package com.example.braindump.security

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

enum class DatabaseContext {
    PRIMARY,
    DECOY
}

data class SessionState(
    val context: DatabaseContext = DatabaseContext.PRIMARY,
    val hasPassword: Boolean = false
)

/**
 * Estado da sessão em curso (banco aberto: Principal/Isca).
 *
 * Antes era um Singleton com `var` mutáveis (`currentPassword: String?`,
 * `databaseContext: DatabaseContext`) sem sincronização — race condition em
 * potencial entre o panicScope IO da `MainActivity` e leituras nos VMs.
 *
 * Agora a senha **não é exposta** (apenas mantida em campo privado para
 * derivação de chave futura, se necessário); o resto é observável via [state].
 */
@Singleton
class SessionManager @Inject constructor() {

    @Volatile private var currentPassword: String? = null

    private val _state = MutableStateFlow(SessionState())
    val state: StateFlow<SessionState> = _state.asStateFlow()

    val isPrimary: Boolean get() = _state.value.context == DatabaseContext.PRIMARY
    val isDecoy:   Boolean get() = _state.value.context == DatabaseContext.DECOY

    @Synchronized
    fun startSession(password: String, context: DatabaseContext) {
        currentPassword = password
        _state.update { it.copy(context = context, hasPassword = true) }
    }

    @Synchronized
    fun clearSession() {
        currentPassword = null
        _state.update { SessionState() }
    }
}
