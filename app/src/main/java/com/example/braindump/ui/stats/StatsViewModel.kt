package com.example.braindump.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.billing.BillingManager
import com.example.braindump.domain.repository.FolderRepository
import com.example.braindump.domain.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class AppStats(
    val totalNotes:      Int                     = 0,
    val audioNotes:      Int                     = 0,
    val transcribed:     Int                     = 0,
    val pinned:          Int                     = 0,
    val folders:         Int                     = 0,
    val todayNotes:      Int                     = 0,
    val weeklyActivity:  List<Pair<String, Int>> = emptyList(),
    val topTags:         List<Pair<String, Int>> = emptyList(),
    val notesByFolder:   List<Pair<String, Int>> = emptyList(),
    // Batch 3 – streak & advanced
    val currentStreak:   Int                     = 0,
    val longestNote:     Int                     = 0,
    val avgWords:        Double                  = 0.0,
    val monthlyActivity: List<Pair<String, Int>> = emptyList()
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val noteRepository:   NoteRepository,
    private val folderRepository: FolderRepository,
    private val billingManager:   BillingManager
) : ViewModel() {

    val isPro: StateFlow<Boolean> = billingManager.isPro

    @OptIn(FlowPreview::class)
    val stats: StateFlow<AppStats> = combine(
        noteRepository.getAllNotes(),
        folderRepository.getAllFolders()
    ) { notes, folders ->
        val sdf  = SimpleDateFormat("EEE", Locale("pt", "BR"))
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0);      set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        // ── Últimos 7 dias ────────────────────────────────────────────────────
        val weekly = (6 downTo 0).map { daysAgo ->
            val cal = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -daysAgo)
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0);      set(Calendar.MILLISECOND, 0)
            }
            val start = cal.timeInMillis
            val end   = start + 24 * 60 * 60 * 1000L
            val label = sdf.format(cal.time).lowercase()
            val count = notes.count { it.createdAt in start until end }
            label to count
        }

        // ── Tags ──────────────────────────────────────────────────────────────
        val tagCount = notes.flatMap { it.tags }
            .groupingBy { it }.eachCount()
            .entries.sortedByDescending { it.value }
            .map { it.key to it.value }

        // ── Por pasta ─────────────────────────────────────────────────────────
        val folderMap = folders.associateBy { it.id }
        val byFolder  = notes.filter { it.folderId != null }
            .groupBy { it.folderId!! }
            .entries.sortedByDescending { it.value.size }
            .map { (id, list) -> (folderMap[id]?.name ?: "?") to list.size }

        // ── Streak ────────────────────────────────────────────────────────────
        val dayMs = 24 * 60 * 60 * 1000L
        fun Long.toMidnight(): Long = Calendar.getInstance().apply {
            timeInMillis = this@toMidnight
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0);      set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val daysWithNotes = notes.map { it.createdAt.toMidnight() }.toSet()
        var streak = 0
        var checkDay = today
        while (daysWithNotes.contains(checkDay)) { streak++; checkDay -= dayMs }

        // ── Nota mais longa / média de palavras ───────────────────────────────
        val wordCounts = notes.map { it.text.trim().split(Regex("\\s+")).count { w -> w.isNotEmpty() } }
        val longestNote = wordCounts.maxOrNull() ?: 0
        val avgWords    = if (wordCounts.isEmpty()) 0.0 else wordCounts.average()

        // ── Atividade mensal (últimos 6 meses) ────────────────────────────────
        val sdfMonth = SimpleDateFormat("MMM", Locale("pt", "BR"))
        val monthly  = (5 downTo 0).map { monthsAgo ->
            val cal = Calendar.getInstance().apply {
                add(Calendar.MONTH, -monthsAgo)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0);      set(Calendar.MILLISECOND, 0)
            }
            val start = cal.timeInMillis
            cal.add(Calendar.MONTH, 1)
            val end   = cal.timeInMillis
            val label = sdfMonth.format(Date(start))
            val count = notes.count { it.createdAt in start until end }
            label to count
        }

        AppStats(
            totalNotes      = notes.size,
            audioNotes      = notes.count { it.isAudioNote },
            transcribed     = notes.count { it.isTranscribed },
            pinned          = notes.count { it.isPinned },
            folders         = folders.size,
            todayNotes      = notes.count { it.createdAt >= today },
            weeklyActivity  = weekly,
            topTags         = tagCount,
            notesByFolder   = byFolder,
            currentStreak   = streak,
            longestNote     = longestNote,
            avgWords        = avgWords,
            monthlyActivity = monthly
        )
    }
    .debounce(500)
    .flowOn(Dispatchers.Default)
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppStats())
}
