package com.daksliv.mylifeos.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.DiaryEntry
import com.daksliv.mylifeos.data.entities.Goal
import com.daksliv.mylifeos.data.entities.Habit
import com.daksliv.mylifeos.data.entities.Project
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import com.daksliv.mylifeos.data.entities.Task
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

class ProgressViewModel(private val db: AppDatabase) : ViewModel() {

    private val iso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val _snapshot = MutableStateFlow(ProgressSnapshot())
    val snapshot: StateFlow<ProgressSnapshot> = _snapshot.asStateFlow()

    // Detail flows for the sheet popups
    private val _tasksDetail = MutableStateFlow<List<Task>>(emptyList())
    val tasksDetail: StateFlow<List<Task>> = _tasksDetail.asStateFlow()

    private val _habitsDetail = MutableStateFlow<List<Habit>>(emptyList())
    val habitsDetail: StateFlow<List<Habit>> = _habitsDetail.asStateFlow()

    private val _goalsDetail = MutableStateFlow<List<Goal>>(emptyList())
    val goalsDetail: StateFlow<List<Goal>> = _goalsDetail.asStateFlow()

    private val _projectsDetail = MutableStateFlow<List<Project>>(emptyList())
    val projectsDetail: StateFlow<List<Project>> = _projectsDetail.asStateFlow()

    private val _todayActivitiesDetail = MutableStateFlow<List<ScheduledActivity>>(emptyList())
    val todayActivitiesDetail: StateFlow<List<ScheduledActivity>> = _todayActivitiesDetail.asStateFlow()

    private val _diaryDetail = MutableStateFlow<List<DiaryEntry>>(emptyList())
    val diaryDetail: StateFlow<List<DiaryEntry>> = _diaryDetail.asStateFlow()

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
                PartialSnapshot(tasks.size, tasks.count { it.status == "DONE" },
                    tasks.count { it.status == "OPEN" },
                    habits.size, goals.size, projects.size,
                    activities.size, activities.count { it.status == "COMPLETED" })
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
        viewModelScope.launch {
            _snapshot.value = _snapshot.value.copy()
        }
    }

    fun loadTasks() {
        viewModelScope.launch {
            try { _tasksDetail.value = db.taskDao().observeAll().first() } catch (e: Exception) { }
        }
    }

    fun loadHabits() {
        viewModelScope.launch {
            try { _habitsDetail.value = db.habitDao().observeActive().first() } catch (e: Exception) { }
        }
    }

    fun loadGoals() {
        viewModelScope.launch {
            try { _goalsDetail.value = db.goalDao().observeActive().first() } catch (e: Exception) { }
        }
    }

    fun loadProjects() {
        viewModelScope.launch {
            try { _projectsDetail.value = db.projectDao().observeActive().first() } catch (e: Exception) { }
        }
    }

    fun loadTodayActivities() {
        viewModelScope.launch {
            try { _todayActivitiesDetail.value = db.scheduledActivityDao().getForDate(iso.format(Date())) } catch (e: Exception) { }
        }
    }

    fun loadRecentDiary() {
        viewModelScope.launch {
            try { _diaryDetail.value = db.diaryEntryDao().observeAll().first() } catch (e: Exception) { }
        }
    }
}

private data class PartialSnapshot(
    val tasksTotal: Int = 0, val tasksDone: Int = 0, val tasksOpen: Int = 0,
    val habitsActive: Int = 0, val goalsActive: Int = 0, val projectsActive: Int = 0,
    val activitiesToday: Int = 0, val activitiesCompletedToday: Int = 0
)