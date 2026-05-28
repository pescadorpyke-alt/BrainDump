package com.example.braindump.ui.search

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.domain.model.Note

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchScreen(
    onNavigateBack: () -> Unit,
    onNoteClick: (Note) -> Unit,
    viewModel: GlobalSearchViewModel = hiltViewModel()
) {
    val query        by viewModel.query.collectAsStateWithLifecycle()
    val results      by viewModel.results.collectAsStateWithLifecycle()
    val activeFilter by viewModel.activeFilter.collectAsStateWithLifecycle()
    val isFuzzy      by viewModel.isFuzzy.collectAsStateWithLifecycle()

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    val filterOptions = listOf(
        SearchFilter.ALL        to "todas",
        SearchFilter.TEXT_ONLY  to "texto",
        SearchFilter.AUDIO_ONLY to "áudio",
        SearchFilter.PINNED     to "fixadas",
        SearchFilter.LAST_7_DAYS  to "últimos 7 dias",
        SearchFilter.LAST_30_DAYS to "último mês"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    OutlinedTextField(
                        value = query,
                        onValueChange = viewModel::onQueryChanged,
                        placeholder = { Text("Buscar em todas as notas...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        trailingIcon = {
                            AnimatedVisibility(visible = query.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                                IconButton(onClick = { viewModel.onQueryChanged("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Limpar")
                                }
                            }
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Chips de filtro ─────────────────────────────────────────────
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filterOptions) { (filter, label) ->
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick  = { viewModel.setFilter(filter) },
                        label    = { Text(label, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)

            // ── Conteúdo ────────────────────────────────────────────────────
            Box(modifier = Modifier.fillMaxSize()) {
                val isIdle = query.isBlank() && activeFilter == SearchFilter.ALL

                when {
                    isIdle -> {
                        EmptyState(
                            icon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(64.dp)) },
                            title = "Busca Global",
                            subtitle = "Digite para buscar ou escolha um filtro acima"
                        )
                    }

                    results.isEmpty() -> {
                        EmptyState(
                            icon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(64.dp)) },
                            title = "Nenhum resultado",
                            subtitle = if (query.isNotBlank())
                                "Nada encontrado para \"$query\""
                            else
                                "Nenhuma nota corresponde ao filtro selecionado"
                        )
                    }

                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                ) {
                                    Text(
                                        text = "${results.size} resultado${if (results.size != 1) "s" else ""}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (isFuzzy) {
                                        SuggestionChip(
                                            onClick = {},
                                            label  = {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.AutoFixHigh,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Text("resultados aproximados", style = MaterialTheme.typography.labelSmall)
                                                }
                                            },
                                            modifier = Modifier.height(24.dp)
                                        )
                                    }
                                }
                            }
                            items(results, key = { it.id }) { note ->
                                SearchResultCard(
                                    note    = note,
                                    query   = query,
                                    onClick = { onNoteClick(note) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Result Card ───────────────────────────────────────────────────────────────

@Composable
private fun SearchResultCard(note: Note, query: String, onClick: () -> Unit) {
    val titleLine = note.text.lines().firstOrNull { it.isNotBlank() }?.take(80) ?: "(sem título)"
    val snippet   = buildSnippet(note.text, query)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = highlightText(titleLine, query),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (snippet.isNotEmpty() && snippet != titleLine) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = highlightText(snippet, query),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (note.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    note.tags.take(3).forEach { tag ->
                        SuggestionChip(
                            onClick = {},
                            label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.height(24.dp)
                        )
                    }
                }
            }
        }
    }
}

// ── Empty State ───────────────────────────────────────────────────────────────

@Composable
private fun EmptyState(icon: @Composable () -> Unit, title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
            icon()
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ── Highlight & Snippet helpers ───────────────────────────────────────────────

@Composable
private fun highlightText(text: String, query: String) = buildAnnotatedString {
    if (query.isBlank()) { append(text); return@buildAnnotatedString }
    val lower      = text.lowercase()
    val lowerQuery = query.lowercase()
    var cursor = 0
    while (cursor < text.length) {
        val idx = lower.indexOf(lowerQuery, cursor)
        if (idx == -1) { append(text.substring(cursor)); break }
        append(text.substring(cursor, idx))
        withStyle(SpanStyle(
            background = MaterialTheme.colorScheme.primaryContainer,
            color      = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold
        )) { append(text.substring(idx, idx + query.length)) }
        cursor = idx + query.length
    }
}

private fun buildSnippet(text: String, query: String): String {
    if (query.isBlank()) return ""
    val idx = text.lowercase().indexOf(query.lowercase())
    if (idx == -1) return ""
    val start  = maxOf(0, idx - 40)
    val end    = minOf(text.length, idx + query.length + 80)
    val prefix = if (start > 0) "…" else ""
    val suffix = if (end < text.length) "…" else ""
    return prefix + text.substring(start, end) + suffix
}
