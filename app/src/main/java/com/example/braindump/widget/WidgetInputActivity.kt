package com.example.braindump.widget

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.braindump.domain.model.Note
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.ui.capture.QuickCaptureOverlay
import com.example.braindump.ui.theme.BrainDumpTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/**
 * Activity disparada pelo widget (e por intents diretos com `widget_text`).
 * Reusa o [QuickCaptureOverlay] pra ter o mesmo visual/UX que o shake e o
 * share target — usuário cai numa folha inferior com input expandido.
 */
@AndroidEntryPoint
class WidgetInputActivity : AppCompatActivity() {
    @Inject lateinit var noteRepository: NoteRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Atalho: se vier com texto pronto, salva e fecha sem mostrar UI.
        val directText = intent.getStringExtra("widget_text")
        if (!directText.isNullOrBlank()) {
            saveAndFinish(directText)
            return
        }

        setContent {
            BrainDumpTheme {
                QuickCaptureOverlay(
                    title     = "novo dump",
                    onDismiss = { finish() },
                    onSave    = ::saveAndFinish
                )
            }
        }
    }

    private fun saveAndFinish(text: String) {
        lifecycleScope.launch {
            noteRepository.insert(
                Note(
                    id        = UUID.randomUUID().toString(),
                    text      = text.trim(),
                    createdAt = System.currentTimeMillis()
                )
            )
            finish()
        }
    }
}
