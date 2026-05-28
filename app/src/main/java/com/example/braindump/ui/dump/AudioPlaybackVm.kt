package com.example.braindump.ui.dump

import androidx.lifecycle.ViewModel
import com.example.braindump.data.local.AudioPlaybackManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * ViewModel fino que expõe os flows do [AudioPlaybackManager] singleton.
 * Necessário porque o `AudioNotePlayer` é um Composable e não pode injetar
 * managers `@Singleton` diretamente; o ViewModel age como bridge.
 *
 * Como o manager é Singleton, todos os `hiltViewModel<AudioPlaybackVm>()`
 * em diferentes pontos da composição compartilham o mesmo player.
 */
@HiltViewModel
class AudioPlaybackVm @Inject constructor(
    private val manager: AudioPlaybackManager
) : ViewModel() {
    val currentNoteId = manager.currentNoteId
    val isPlaying     = manager.isPlaying
    val positionMs    = manager.positionMs
    val durationMs    = manager.durationMs

    fun play(noteId: String, audioPath: String) = manager.play(noteId, audioPath)
    fun pause() = manager.pause()
}
