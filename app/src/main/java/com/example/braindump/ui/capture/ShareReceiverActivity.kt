package com.example.braindump.ui.capture

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.braindump.data.repository.CanvasRepository
import com.example.braindump.domain.model.CanvasItem
import com.example.braindump.domain.model.Note
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.ui.theme.BrainDumpTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject

/**
 * Recebe ACTION_SEND e ACTION_SEND_MULTIPLE de outros apps (share sheet do Android).
 *
 * - Texto (MIME `text/...`): abre o [QuickCaptureOverlay] pré-preenchido para o
 *   usuário editar/tagear e salvar como nota.
 * - Imagem (MIME `image/...`): copia para `canvas_images/` e cria um
 *   `CanvasItem.ImageItem` no canvas padrão. Fecha silenciosamente com toast.
 * - Múltiplas imagens (SEND_MULTIPLE): mesmo fluxo, um insert por imagem.
 *
 * Texto vazio ou tipo não suportado → finish imediato sem alarde.
 */
@AndroidEntryPoint
class ShareReceiverActivity : AppCompatActivity() {

    @Inject lateinit var noteRepository:   NoteRepository
    @Inject lateinit var canvasRepository: CanvasRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val action = intent?.action
        val type   = intent?.type ?: ""

        when {
            action == Intent.ACTION_SEND && type.startsWith("text/") -> handleSharedText()
            action == Intent.ACTION_SEND && type.startsWith("image/") -> handleSharedImages(single = true)
            action == Intent.ACTION_SEND_MULTIPLE && type.startsWith("image/") -> handleSharedImages(single = false)
            else -> {
                Toast.makeText(this, "tipo não suportado", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    // ── Texto ────────────────────────────────────────────────────────────────

    private fun handleSharedText() {
        val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT).orEmpty()
        val body    = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        val initial = listOf(subject, body).filter { it.isNotBlank() }.joinToString("\n\n")

        if (initial.isBlank()) {
            Toast.makeText(this, "texto vazio", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContent {
            BrainDumpTheme {
                QuickCaptureOverlay(
                    initialText = initial,
                    title       = "salvar do compartilhamento",
                    onDismiss   = { finish() },
                    onSave      = { text ->
                        val note = Note(
                            id        = UUID.randomUUID().toString(),
                            text      = text,
                            noteType  = "dump",
                            createdAt = System.currentTimeMillis()
                        )
                        lifecycleScope.launch {
                            noteRepository.insert(note)
                            Toast.makeText(this@ShareReceiverActivity,
                                "✓ nota salva", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                )
            }
        }
    }

    // ── Imagens ──────────────────────────────────────────────────────────────

    private fun handleSharedImages(single: Boolean) {
        val uris: List<Uri> = if (single) {
            val u = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_STREAM)
            }
            listOfNotNull(u)
        } else {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
            }
        }

        if (uris.isEmpty()) {
            Toast.makeText(this, "nenhuma imagem", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        lifecycleScope.launch {
            val saved = uris.mapNotNull { uri ->
                withContext(Dispatchers.IO) { copyImageToInternal(uri) }
            }
            saved.forEachIndexed { index, path ->
                canvasRepository.insert(
                    CanvasItem.ImageItem(
                        id        = UUID.randomUUID().toString(),
                        imagePath = path,
                        x         = 40f + index * 24f,  // pequeno offset entre múltiplas
                        y         = 40f + index * 24f,
                        canvasId  = "default"
                    )
                )
            }
            // OCR — extrai texto da PRIMEIRA imagem e salva como nota se tiver
            // conteúdo significativo (>20 chars). On-device, gratuito, ~1s.
            val ocrText = saved.firstOrNull()?.let { extractTextFromImage(it) }
            if (ocrText != null && ocrText.length > 20) {
                noteRepository.insert(
                    com.example.braindump.domain.model.Note(
                        id        = UUID.randomUUID().toString(),
                        text      = ocrText,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
            val baseMsg = when (saved.size) {
                0    -> "falha ao salvar imagem"
                1    -> "✓ imagem adicionada ao canvas"
                else -> "✓ ${saved.size} imagens adicionadas ao canvas"
            }
            val finalMsg = if (ocrText != null && ocrText.length > 20)
                "$baseMsg\n✓ texto extraído como nota"
            else baseMsg
            Toast.makeText(this@ShareReceiverActivity, finalMsg, Toast.LENGTH_LONG).show()
            finish()
        }
    }

    /**
     * Reconhece texto na imagem via ML Kit Text Recognition (on-device).
     * Retorna texto agregado ou null se nada foi detectado / erro.
     */
    private suspend fun extractTextFromImage(imagePath: String): String? =
        try {
            val recognizer = com.google.mlkit.vision.text.TextRecognition.getClient(
                com.google.mlkit.vision.text.latin.TextRecognizerOptions.DEFAULT_OPTIONS
            )
            val bitmap = withContext(Dispatchers.IO) {
                BitmapFactory.decodeFile(imagePath)
            } ?: return null
            val image  = com.google.mlkit.vision.common.InputImage.fromBitmap(bitmap, 0)
            val result = kotlinx.coroutines.suspendCancellableCoroutine<com.google.mlkit.vision.text.Text?> { cont ->
                recognizer.process(image)
                    .addOnSuccessListener { cont.resume(it, onCancellation = null) }
                    .addOnFailureListener { cont.resume(null, onCancellation = null) }
            }
            result?.text?.trim().takeIf { !it.isNullOrBlank() }
        } catch (_: Exception) { null }

    /** Copia URI compartilhada para `canvas_images/` da app — mesma estratégia
     *  do `CanvasViewModel.copyImageToInternal`. Escala pra max 1920px. */
    private fun copyImageToInternal(uri: Uri): String? = try {
        val dir  = File(filesDir, "canvas_images").also { it.mkdirs() }
        val dest = File(dir, "${UUID.randomUUID()}.jpg")
        contentResolver.openInputStream(uri)?.use { input ->
            val bitmap = BitmapFactory.decodeStream(input) ?: return null
            val scaled = scaleBitmapIfNeeded(bitmap, maxDimen = 1920)
            FileOutputStream(dest).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            if (scaled !== bitmap) scaled.recycle()
            bitmap.recycle()
        }
        dest.absolutePath
    } catch (_: Exception) { null }

    private fun scaleBitmapIfNeeded(bmp: Bitmap, maxDimen: Int): Bitmap {
        val max = maxOf(bmp.width, bmp.height)
        if (max <= maxDimen) return bmp
        val ratio = maxDimen.toFloat() / max
        return Bitmap.createScaledBitmap(
            bmp, (bmp.width * ratio).toInt(), (bmp.height * ratio).toInt(), true
        )
    }
}
