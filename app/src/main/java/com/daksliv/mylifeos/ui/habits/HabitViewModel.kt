package com.daksliv.mylifeos.ui.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.data.entities.Habit
import com.daksliv.mylifeos.data.entities.HabitCompletion
import com.daksliv.mylifeos.data.repository.HabitRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.Locale

class HabitViewModel(private val repo: HabitRepository) : ViewModel() {

    private val iso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val habits: StateFlow<List<Habit>> = repo.observeActive()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 7-day window starting from today-6 through today
    private val window = (0..6).map { offset ->
        val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
        iso.format(c.time)
    }.reversed()   // oldest .. today

    val windowDates: List<String> = window

    val completions: StateFlow<List<HabitCompletion>> = repo.observeCompletions(window.first(), window.last())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun isDone(habitId: Long, date: String): Boolean =
        completions.value.any { it.habitId == habitId && it.date == date && it.done }

    fun toggle(habitId: Long, date: String) {
        viewModelScope.launch { repo.toggle(habitId, date) }
    }

    fun save(habit: Habit) {
        viewModelScope.launch { repo.upsert(habit) }
    }

    fun delete(habit: Habit) {
        viewModelScope.launch { repo.delete(habit) }
    }

    /**
     * Count consecutive days ending today (or yesterday if today not done).
     * Missing day breaks the streak.
     */
    fun streak(habitId: Long): Int {
        val doneDates = completions.value
            .filter { it.habitId == habitId && it.done }
            .map { it.date }
            .toSet()
        var count = 0
        for (date in window.reversed()) {   // today backwards
            if (doneDates.contains(date)) count++
            else break
        }
        return count
    }
}