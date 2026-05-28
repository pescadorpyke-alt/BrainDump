package com.example.braindump.ui.capture

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.braindump.domain.model.Note
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.ui.theme.BrainDumpTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@AndroidEntryPoint
class ShakeCaptureActivity : AppCompatActivity() {

    @Inject lateinit var noteRepository: NoteRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BrainDumpTheme {
                QuickCaptureOverlay(
                    onDismiss = { finish() },
                    onSave    = { text ->
                        val note = Note(
                            id        = UUID.randomUUID().toString(),
                            text      = text,
                            noteType  = "dump",
                            title     = "",
                            createdAt = System.currentTimeMillis()
                        )
                        lifecycleScope.launch {
                            noteRepository.insert(note)
                            finish()
                        }
                    }
                )
            }
        }
    }
}
