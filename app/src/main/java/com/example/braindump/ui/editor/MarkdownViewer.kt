package com.example.braindump.ui.editor

import android.text.method.LinkMovementMethod
import android.widget.TextView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.braindump.ui.theme.*
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.Markwon
import io.noties.markwon.MarkwonConfiguration
import io.noties.markwon.ext.strikethrough.StrikethroughPlugin
import io.noties.markwon.ext.tasklist.TaskListPlugin

// ── Internal types ────────────────────────────────────────────────────────────

private sealed class Segment {
    data class ChecklistItem(val text: String, val checked: Boolean, val lineIndex: Int) : Segment()
    data class Block(val content: String) : Segment()
}

private val CHECKLIST_RE = Regex("""^- \[([ x])\] (.*)""")
val WIKILINK_RE          = Regex("""\[\[([^\]]+)]]""")

private fun parseSegments(markdown: String): List<Segment> {
    val lines   = markdown.lines()
    val result  = mutableListOf<Segment>()
    val pending = mutableListOf<String>()
    var inFence = false

    lines.forEachIndexed { idx, line ->
        if (line.trimStart().startsWith("```")) {
            inFence = !inFence
            pending += line
            return@forEachIndexed
        }
        if (inFence) { pending += line; return@forEachIndexed }

        val m = CHECKLIST_RE.find(line)
        if (m != null) {
            if (pending.isNotEmpty()) {
                result += Segment.Block(pending.joinToString("\n"))
                pending.clear()
            }
            result += Segment.ChecklistItem(
                text      = m.groupValues[2],
                checked   = m.groupValues[1] == "x",
                lineIndex = idx
            )
        } else {
            pending += line
        }
    }
    if (pending.isNotEmpty()) result += Segment.Block(pending.joinToString("\n"))
    return result
}

// ── Public composable ─────────────────────────────────────────────────────────

@Composable
fun MarkdownViewer(
    markdown:          String,
    modifier:          Modifier            = Modifier,
    onWikiLinkClick:   ((String) -> Unit)? = null,
    onChecklistToggle: ((Int)    -> Unit)? = null
) {
    val segments = remember(markdown) { parseSegments(markdown) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        segments.forEach { seg ->
            when (seg) {
                is Segment.ChecklistItem -> ChecklistRow(
                    item            = seg,
                    onToggle        = { onChecklistToggle?.invoke(seg.lineIndex) },
                    onWikiLinkClick = onWikiLinkClick
                )
                is Segment.Block -> if (seg.content.isNotBlank()) {
                    MarkdownBlock(content = seg.content, onWikiLinkClick = onWikiLinkClick)
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}

// ── Checklist row ─────────────────────────────────────────────────────────────

@Composable
private fun ChecklistRow(
    item:            Segment.ChecklistItem,
    onToggle:        () -> Unit,
    onWikiLinkClick: ((String) -> Unit)?
) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked         = item.checked,
            onCheckedChange = { onToggle() },
            colors          = CheckboxDefaults.colors(
                checkedColor   = Accent,
                uncheckedColor = TextTertiary,
                checkmarkColor = AccentContent
            ),
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(8.dp))
        WikiSpanText(
            text            = item.text,
            onWikiLinkClick = onWikiLinkClick,
            modifier        = Modifier.weight(1f)
        )
    }
}

// ── Wikilink-aware inline text ────────────────────────────────────────────────

@Composable
private fun WikiSpanText(
    text:            String,
    onWikiLinkClick: ((String) -> Unit)?,
    modifier:        Modifier = Modifier
) {
    if (onWikiLinkClick != null && WIKILINK_RE.containsMatchIn(text)) {
        val annotated = buildAnnotatedString {
            var last = 0
            WIKILINK_RE.findAll(text).forEach { m ->
                if (m.range.first > last) append(text.substring(last, m.range.first))
                pushStringAnnotation("WL", m.groupValues[1])
                withStyle(SpanStyle(color = Accent)) { append(m.groupValues[1]) }
                pop()
                last = m.range.last + 1
            }
            if (last < text.length) append(text.substring(last))
        }
        ClickableText(
            text    = annotated,
            style   = TextStyle(color = TextPrimary, fontSize = 15.sp),
            onClick = { offset ->
                annotated.getStringAnnotations("WL", offset, offset)
                    .firstOrNull()?.let { onWikiLinkClick(it.item) }
            },
            modifier = modifier
        )
    } else {
        Text(text = text, color = TextPrimary, fontSize = 15.sp, modifier = modifier)
    }
}

// ── Markwon-based block renderer ──────────────────────────────────────────────

@Composable
private fun MarkdownBlock(
    content:         String,
    onWikiLinkClick: ((String) -> Unit)?
) {
    val context    = LocalContext.current
    val accentArgb = Accent.toArgb()

    // Pre-process: [[title]] → [title](wikilink://title)
    val processed = remember(content) {
        WIKILINK_RE.replace(content) { m ->
            val title = m.groupValues[1]
            "[$title](wikilink://${title.replace(" ", "%20")})"
        }
    }

    // Use rememberUpdatedState so the link resolver always reads the latest callback
    val onWikiRef = rememberUpdatedState(onWikiLinkClick)

    val markwon = remember(context) {
        Markwon.builder(context)
            .usePlugin(StrikethroughPlugin.create())
            .usePlugin(TaskListPlugin.create(context))
            .usePlugin(object : AbstractMarkwonPlugin() {
                override fun configureConfiguration(builder: MarkwonConfiguration.Builder) {
                    builder.linkResolver { view, link ->
                        if (link.startsWith("wikilink://")) {
                            val title = link.removePrefix("wikilink://").replace("%20", " ")
                            onWikiRef.value?.invoke(title)
                        } else {
                            try {
                                val i = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(link)
                                )
                                view.context.startActivity(i)
                            } catch (_: Exception) { /* ignore */ }
                        }
                    }
                }
            })
            .build()
    }

    AndroidView(
        factory = { ctx ->
            TextView(ctx).apply {
                movementMethod = LinkMovementMethod.getInstance()
                setTextColor(android.graphics.Color.parseColor("#F0F0F0"))
                setLinkTextColor(accentArgb)
                textSize = 15f
            }
        },
        update   = { tv -> markwon.setMarkdown(tv, processed) },
        modifier = Modifier.fillMaxWidth()
    )
}
