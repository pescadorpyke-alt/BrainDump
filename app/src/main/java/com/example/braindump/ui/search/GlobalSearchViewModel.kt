package com.example.braindump.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.domain.model.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import kotlin.math.min

enum class SearchFilter {
    ALL, TEXT_ONLY, AUDIO_ONLY, PINNED, LAST_7_DAYS, LAST_30_DAYS
}

data class SearchResult(
    val notes:   List<Note>,
    val isFuzzy: Boolean
)

@HiltViewModel
class GlobalSearchViewModel @Inject constructor(
    private val noteRepository: NoteRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _activeFilter = MutableStateFlow(SearchFilter.ALL)
    val activeFilter: StateFlow<SearchFilter> = _activeFilter

    fun onQueryChanged(q: String) { _query.value = q }
    fun setFilter(filter: SearchFilter) { _activeFilter.value = filter }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val searchResult: StateFlow<SearchResult> = combine(
        _query.debounce(200),
        _activeFilter
    ) { q, filter -> Pair(q, filter) }
        .flatMapLatest { (q, filter) ->
            when {
                q.isBlank() && filter == SearchFilter.ALL ->
                    flowOf(SearchResult(emptyList(), false))

                q.isBlank() -> noteRepository.getAllNotes().map { all ->
                    SearchResult(
                        all.filter { applyTypeFilter(it, filter) }
                            .sortedByDescending { it.createdAt },
                        false
                    )
                }

                else -> {
                    // Caminho exato → SQL (LIKE com COLLATE NOCASE).
                    // Fuzzy só dispara quando o SQL retorna 0 (raro).
                    noteRepository.search(q).map { exact ->
                        val filtered = exact.filter { applyTypeFilter(it, filter) }
                        if (filtered.isNotEmpty()) {
                            SearchResult(filtered.sortedByDescending { it.createdAt }, false)
                        } else {
                            // Fallback fuzzy: carrega base, mas só nesse caso.
                            val all = noteRepository.getAllNotesOnce()
                            val fuzzy = all
                                .filter { applyTypeFilter(it, filter) }
                                .filter { fuzzyMatch(it, q) }
                                .sortedByDescending { it.createdAt }
                            SearchResult(fuzzy, fuzzy.isNotEmpty())
                        }
                    }
                }
            }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchResult(emptyList(), false))

    val results: StateFlow<List<Note>> = searchResult.map { it.notes }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val isFuzzy: StateFlow<Boolean> = searchResult.map { it.isFuzzy }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // ── Matching helpers (fuzzy fallback) ────────────────────────────────────

    private fun noteSearchText(note: Note): String = buildString {
        append(note.text)
        if (note.noteType == "document" && note.title.isNotBlank()) {
            append(' '); append(note.title)
        }
        note.tags.forEach { append(' '); append(it) }
    }

    private fun fuzzyMatch(note: Note, query: String): Boolean {
        val text = noteSearchText(note).lowercase()
        val q    = query.lowercase().trim()

        if (text.contains(q)) return true

        val words = q.split("\\s+".toRegex()).filter { it.isNotEmpty() }
        if (words.size > 1 && words.all { text.contains(it) }) return true

        val maxDist = if (q.length <= 8) 1 else 2
        val tokens  = text.split("\\s+".toRegex()).filter { it.isNotEmpty() }
        return tokens.any { token -> levenshtein(token, q) <= maxDist }
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                dp[i][j] = if (a[i - 1] == b[j - 1]) dp[i - 1][j - 1]
                else 1 + min(dp[i - 1][j - 1], min(dp[i - 1][j], dp[i][j - 1]))
            }
        }
        return dp[a.length][b.length]
    }

    private fun applyTypeFilter(note: Note, filter: SearchFilter): Boolean = when (filter) {
        SearchFilter.ALL          -> true
        SearchFilter.TEXT_ONLY    -> !note.isAudioNote
        SearchFilter.AUDIO_ONLY   -> note.isAudioNote
        SearchFilter.PINNED       -> note.isPinned
        SearchFilter.LAST_7_DAYS  -> note.createdAt > System.currentTimeMillis() - 7L  * 24 * 60 * 60 * 1000
        SearchFilter.LAST_30_DAYS -> note.createdAt > System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
    }
}
