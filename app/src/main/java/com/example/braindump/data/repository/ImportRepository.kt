package com.example.braindump.data.repository

import android.content.Context
import android.net.Uri
import com.example.braindump.domain.model.Note
import dagger.hilt.android.qualifiers.ApplicationContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImportRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    // ── Evernote .enex ────────────────────────────────────────────────────────

    fun parseEnex(uri: Uri): Result<List<Note>> = runCatching {
        val stream = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Não foi possível abrir o arquivo")

        stream.use { input ->
            val notes   = mutableListOf<Note>()
            val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
            val parser  = factory.newPullParser()
            parser.setInput(input, "UTF-8")

            var inNote    = false
            var inTitle   = false
            var inContent = false
            var inCreated = false
            var title     = ""
            var content   = ""
            var created   = System.currentTimeMillis()

            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                when (event) {
                    XmlPullParser.START_TAG -> when (parser.name.lowercase()) {
                        "note"    -> { inNote = true; title = ""; content = ""; created = System.currentTimeMillis() }
                        "title"   -> if (inNote) inTitle = true
                        "content" -> if (inNote) inContent = true
                        "created" -> if (inNote) inCreated = true
                    }
                    XmlPullParser.TEXT -> when {
                        inTitle   -> title   = parser.text.trim()
                        inContent -> content = stripEnml(parser.text)
                        inCreated -> created = parseEnexDate(parser.text) ?: System.currentTimeMillis()
                    }
                    XmlPullParser.END_TAG -> when (parser.name.lowercase()) {
                        "title"   -> inTitle = false
                        "content" -> inContent = false
                        "created" -> inCreated = false
                        "note"    -> {
                            if (inNote) {
                                val noteText = buildNoteText(title, content)
                                if (noteText.isNotBlank()) {
                                    notes += Note(
                                        id        = UUID.randomUUID().toString(),
                                        text      = noteText,
                                        createdAt = created
                                    )
                                }
                                inNote = false
                            }
                        }
                    }
                }
                event = parser.next()
            }
            notes
        }
    }

    // ── Notion markdown ZIP ───────────────────────────────────────────────────

    fun parseNotionZip(uri: Uri): Result<List<Note>> = runCatching {
        val stream = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Não foi possível abrir o arquivo")

        stream.use { input ->
            val notes = mutableListOf<Note>()
            ZipInputStream(input.buffered()).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory && entry.name.endsWith(".md", ignoreCase = true)) {
                        // Lê sem fechar o ZipInputStream — InputStreamReader sem close()
                        val content = zip.bufferedReader(Charsets.UTF_8).readText()
                        if (content.isNotBlank()) {
                            val rawName   = entry.name.substringAfterLast("/").removeSuffix(".md")
                            // Notion appends a UUID to file names; strip it
                            val cleanName = rawName.substringBeforeLast(" ").trim().ifEmpty { rawName }
                            val noteText  = buildNoteText(cleanName, content)
                            notes += Note(
                                id        = UUID.randomUUID().toString(),
                                text      = noteText,
                                createdAt = System.currentTimeMillis()
                            )
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
            notes
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun buildNoteText(title: String, body: String): String {
        val hasTitle = title.isNotBlank()
        val hasBody  = body.isNotBlank()
        return when {
            hasTitle && hasBody -> "# $title\n\n$body"
            hasTitle            -> "# $title"
            else                -> body
        }.trim()
    }

    /** Strip ENML/HTML tags and decode basic entities. */
    private fun stripEnml(raw: String): String {
        return raw
            .replace(Regex("<br[^>]*>"), "\n")
            .replace(Regex("<p[^>]*>"),  "\n")
            .replace(Regex("<div[^>]*>"), "\n")
            .replace(Regex("<[^>]+>"), "")
            .replace("&nbsp;", " ")
            .replace("&amp;",  "&")
            .replace("&lt;",   "<")
            .replace("&gt;",   ">")
            .replace("&quot;", "\"")
            .lines()
            .joinToString("\n") { it.trim() }
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    /** Parse Evernote timestamp "20230101T120000Z" → epoch ms. */
    private fun parseEnexDate(raw: String): Long? = runCatching {
        SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US).parse(raw.trim())?.time
    }.getOrNull()
}
