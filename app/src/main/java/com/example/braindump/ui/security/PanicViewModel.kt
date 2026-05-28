package com.example.braindump.ui.security

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.data.local.PreferencesDataStore
import com.example.braindump.security.PanicManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PanicViewModel @Inject constructor(
    application: Application,
    private val prefs: PreferencesDataStore,
    private val panicManager: PanicManager
) : AndroidViewModel(application) {

    val panicEnabled: StateFlow<Boolean> = prefs.panicEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val panicShake: StateFlow<Boolean> = prefs.panicShake
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val panicAttempts: StateFlow<Boolean> = prefs.panicAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val attemptsLimit: StateFlow<String> = prefs.panicAttemptsLimit
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "5")

    fun togglePanic()    = viewModelScope.launch { prefs.setPanicEnabled(!panicEnabled.value) }
    fun toggleShake()    = viewModelScope.launch { prefs.setPanicShake(!panicShake.value) }
    fun toggleAttempts() = viewModelScope.launch { prefs.setPanicAttempts(!panicAttempts.value) }
    fun setAttemptsLimit(v: String) = viewModelScope.launch { prefs.setPanicAttemptsLimit(v) }

    fun wipeAll() = viewModelScope.launch {
        panicManager.wipeAll()
        // Força o encerramento do processo — o sistema reinicia a MainActivity
        // que encontrará isFirstLaunch() = true (prefs limpas)
        android.os.Process.killProcess(android.os.Process.myPid())
    }
}