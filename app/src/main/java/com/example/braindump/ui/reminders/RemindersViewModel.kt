package com.example.braindump.ui.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.domain.model.Note
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.reminder.ReminderManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Agrupa lembretes por janela temporal — visão de dashboard pra ver o que vem
 * vindo. Backing query é `NoteDao.observeUpcomingReminders` (SQL puro,
 * ordenado por proximidade).
 */
data class RemindersGrouped(
    val today:     List<Note>,
    val tomorrow:  List<Note>,
    val thisWeek:  List<Note>,
    val later:     List<Note>
) {
    val isEmpty: Boolean get() =
        today.isEmpty() && tomorrow.isEmpty() && thisWeek.isEmpty() && later.isEmpty()

    val total: Int get() = today.size + tomorrow.size + thisWeek.size + later.size
}

@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val noteRepository: NoteRepository,
    private val reminderManager: ReminderManager
) : ViewModel() {

    val grouped: StateFlow<RemindersGrouped> = noteRepository
        .observeUpcomingReminders(System.currentTimeMillis())
        .map { notes -> group(notes) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            RemindersGrouped(emptyList(), emptyList(), emptyList(), emptyList())
        )

    fun clearReminder(note: Note) = viewModelScope.launch {
        noteRepository.updateReminder(note.id, null)
        reminderManager.cancelReminder(note.id)
    }

    private fun group(notes: List<Note>): RemindersGrouped {
        val now      = System.currentTimeMillis()
        val day      = 24L * 60 * 60 * 1000
        val todayEnd = startOfDayPlus(now, days = 1)
        val tmrEnd   = startOfDayPlus(now, days = 2)
        val weekEnd  = startOfDayPlus(now, days = 7)

        val today    = mutableListOf<Note>()
        val tomorrow = mutableListOf<Note>()
        val thisWeek = mutableListOf<Note>()
        val later    = mutableListOf<Note>()

        notes.forEach { n ->
            val t = n.reminderAt ?: return@forEach
            when {
                t < todayEnd -> today += n
                t < tmrEnd   -> tomorrow += n
                t < weekEnd  -> thisWeek += n
                else         -> later += n
            }
        }
        return RemindersGrouped(today, tomorrow, thisWeek, later)
    }

    private fun startOfDayPlus(nowMs: Long, days: Int): Long {
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
            add(java.util.Calendar.DAY_OF_YEAR, days)
        }
        return cal.timeInMillis
    }
}
