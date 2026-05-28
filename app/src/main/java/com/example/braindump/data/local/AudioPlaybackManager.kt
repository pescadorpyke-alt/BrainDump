package com.example.braindump.data.local

import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gerencia um único MediaPlayer compartilhado entre todas as audio notes.
 *
 * Antes: cada Composable `AudioNotePlayer` no LazyColumn instanciava um
 * `MediaPlayer` próprio — em scroll rápido isso vazava memória e drenava
 * bateria. Agora há **uma** instância de MediaPlayer no app inteiro;
 * Composables observam `currentNoteId/position/isPlaying` e renderizam de
 * acordo.
 */
@Singleton
class AudioPlaybackManager @Inject constructor() {

    private var player: MediaPlayer? = null
    private var progressJob: Job? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _currentNoteId = MutableStateFlow<String?>(null)
    val currentNoteId: StateFlow<String?> = _currentNoteId.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    /**
     * Inicia/retoma a reprodução de uma nota. Se outra nota estava tocando,
     * libera a instância anterior e cria nova. Se a mesma nota estava pausada,
     * retoma.
     */
    fun play(noteId: String, audioPath: String) {
        val same = _currentNoteId.value == noteId && player != null
        if (same) {
            player?.start()
            _isPlaying.value = true
            startProgressLoop()
            return
        }
        releaseInternal()
        try {
            player = MediaPlayer().apply {
                setDataSource(audioPath)
                prepare()
                setOnCompletionListener {
                    _isPlaying.value = false
                    _positionMs.value = 0L
                    progressJob?.cancel()
                }
                start()
            }
            _currentNoteId.value = noteId
            _durationMs.value    = player?.duration?.toLong() ?: 0L
            _positionMs.value    = 0L
            _isPlaying.value     = true
            startProgressLoop()
        } catch (_: Exception) {
            releaseInternal()
        }
    }

    fun pause() {
        try { player?.pause() } catch (_: Exception) {}
        _isPlaying.value = false
        progressJob?.cancel()
    }

    fun stop() = releaseInternal()

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val p = player ?: break
                try {
                    if (!p.isPlaying) break
                    _positionMs.value = p.currentPosition.toLong()
                } catch (_: Exception) { break }
                delay(200)
            }
        }
    }

    private fun releaseInternal() {
        progressJob?.cancel()
        progressJob = null
        try { player?.release() } catch (_: Exception) {}
        player = null
        _currentNoteId.value = null
        _isPlaying.value     = false
        _positionMs.value    = 0L
        _durationMs.value    = 0L
    }
}
