package com.example.braindump.billing

enum class ProFeature(val displayName: String) {
    VERSION_HISTORY("histórico de versões"),
    EXPORT_PDF("exportar como PDF"),
    NESTED_FOLDERS("subpastas"),
    NOTE_PASSWORD("senha por nota"),
    AUTO_TRANSCRIPTION("transcrição automática"),
    ADVANCED_STATS("estatísticas avançadas"),
    OCR("OCR em imagens"),
    SELECTIVE_SYNC("sincronização seletiva")
}
