package com.example.braindump.ui.dump

sealed class VoiceRecorderState {
    object Idle : VoiceRecorderState()
    object Recording : VoiceRecorderState()
    object Transcribing : VoiceRecorderState()
    // NOVO: aguardando usuário escolher o que fazer com o áudio
    data class AwaitingAction(val durationMs: Long) : VoiceRecorderState()
    data class Error(val message: String) : VoiceRecorderState()
}