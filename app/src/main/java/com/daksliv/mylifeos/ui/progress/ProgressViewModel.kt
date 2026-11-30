package com.daksliv.mylifeos.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.data.database.AppDatabase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class ProgressSnapshot(
    val tasksTotal: Int = 0,
    val tasksDone: Int = 0,
    val tasksOpen: Int = 0,
    val habitsActive: Int = 0,
    val goalsActive: Int = 0,
    val projectsActive: Int = 0,
    val activitiesToday: Int = 0,
    val activitiesCompletedToday: Int = 0,
    val diaryEntriesThisWeek: Int = 0
)

private data class PartialSnapshot(
    val tasksTotal: Int = 0, val tasksDone: Int = 0, val tasksOpen: Int = 0,
    val habitsActive: Int = 0, val goalsActive: Int = 0, val projectsActive: Int = 0,
    val activitiesToday: Int = 0, val activitiesCompletedToday: Int = 0
)

class ProgressViewModel(private val db: AppDatabase) : ViewModel() {

    private val iso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val _snapshot = MutableStateFlow(ProgressSnapshot())
    val snapshot: StateFlow<ProgressSnapshot> = _snapshot.asStateFlow()

    init {
        viewModelScope.launch {
            val today = iso.format(Date())
            val weekStart = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -6) }.time
            val weekStartIso = iso.format(weekStart)

            combine(
                db.taskDao().observeAll(),
                db.habitDao().observeActive(),
                db.goalDao().observeActive(),
                db.projectDao().observeActive(),
                db.scheduledActivityDao().observeForDate(today)
            ) { tasks, habits, goals, projects, activities ->
                PartialSnapshot(
                    tasks.size, tasks.count { it.status == "DONE" },
                    tasks.count { it.status == "OPEN" },
                    habits.size, goals.size, projects.size,
                    activities.size, activities.count { it.status == "COMPLETED" }
                )
            }.catch { emit(PartialSnapshot()) }.collect { p ->
                val diaryCount = try {
                    db.diaryEntryDao().observeAll().first().count { it.date >= weekStartIso && it.date <= today }
                } catch (e: Exception) { 0 }
                _snapshot.value = ProgressSnapshot(
                    tasksTotal = p.tasksTotal, tasksDone = p.tasksDone, tasksOpen = p.tasksOpen,
                    habitsActive = p.habitsActive, goalsActive = p.goalsActive,
                    projectsActive = p.projectsActive,
                    activitiesToday = p.activitiesToday,
                    activitiesCompletedToday = p.activitiesCompletedToday,
                    diaryEntriesThisWeek = diaryCount
                )
            }
        }
    }

    fun refresh() {
        viewModelScope.launch { _snapshot.value = _snapshot.value.copy() }
    }
}