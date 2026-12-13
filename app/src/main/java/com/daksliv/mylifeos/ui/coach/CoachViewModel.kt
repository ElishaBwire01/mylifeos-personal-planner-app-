package com.daksliv.mylifeos.ui.coach

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.coach.CoachEngine
import com.daksliv.mylifeos.coach.CoachMessage
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.repository.AnalyticsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CoachViewModel(
    private val db: AppDatabase,
    private val analyticsRepo: AnalyticsRepository
) : ViewModel() {

    private val iso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val _messages = MutableStateFlow<List<CoachMessage>>(emptyList())
    val messages: StateFlow<List<CoachMessage>> = _messages.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _loading.value = true
            try {
                val today = iso.format(Date())
                val daily = analyticsRepo.snapshotForDate(today)
                val last7 = analyticsRepo.last7Days()

                val tasks = db.taskDao().observeAll().first()
                val tasksOpen = tasks.count { it.status == "OPEN" }
                val tasksTotal = tasks.size

                val habits = db.habitDao().observeActive().first()
                val habitsActive = habits.size

                val goals = db.goalDao().observeActive().first()
                val idleGoals = goals.count { it.progressPercent == 0 }

                val projects = db.projectDao().observeActive().first()
                val stalledProjects = projects.count { it.progressPercent == 0 }

                // Repeated postponements: count activity titles that were
                // SKIPPED or PENDING across 3+ distinct days in the last 7
                val weekStart = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -6) }
                val weekStartIso = iso.format(weekStart.time)
                val weekActivities = db.scheduledActivityDao().getForDate(today).toMutableList()
                // Simplified: use current day pending/skipped as the signal for now
                val repeated = weekActivities
                    .filter { it.status == "PENDING" || it.status == "SKIPPED" }
                    .groupBy { it.title }
                    .count { it.value.size >= 2 }

                _messages.value = CoachEngine.generate(
                    today = daily,
                    last7 = last7,
                    tasksOpen = tasksOpen,
                    tasksTotal = tasksTotal,
                    habitsActive = habitsActive,
                    goalsIdleCount = idleGoals,
                    projectsStalledCount = stalledProjects,
                    repeatedPostponements = repeated
                )
            } catch (_: Exception) { }
            _loading.value = false
        }
    }
}