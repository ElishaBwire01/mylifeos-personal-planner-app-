package com.daksliv.mylifeos.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import com.daksliv.mylifeos.data.repository.MyLifeRepository
import com.daksliv.mylifeos.data.repository.PlanningRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.daksliv.mylifeos.reminders.ReminderScheduler
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val repo: MyLifeRepository,
    private val planner: PlanningRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(MyLifeRepository.todayIso())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _planResult = MutableStateFlow<String?>(null)
    val planResult: StateFlow<String?> = _planResult.asStateFlow()

    val profile = repo.profile().stateIn(viewModelScope,
        SharingStarted.WhileSubscribed(5000), null)
    val projects = repo.projects().stateIn(viewModelScope,
        SharingStarted.WhileSubscribed(5000), emptyList())
    val goals = repo.goals().stateIn(viewModelScope,
        SharingStarted.WhileSubscribed(5000), emptyList())
    val categories = repo.categories().stateIn(viewModelScope,
        SharingStarted.WhileSubscribed(5000), emptyList())

    private val _upcomingActivities = MutableStateFlow<List<ScheduledActivity>>(emptyList())
    val upcomingActivities: StateFlow<List<ScheduledActivity>> = _upcomingActivities.asStateFlow()

    val activities: StateFlow<List<ScheduledActivity>> = _selectedDate
        .flatMapLatest { repo.activitiesForDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),
            emptyList())

    fun planToday() {
        viewModelScope.launch {
            val result = planner.planToday(_selectedDate.value)
            _planResult.value = when {
                result.materialized == 0 && result.rolledOver == 0 ->
                    "Today's programme was already planned."
                else ->
                    "Loaded ${result.materialized} activities, rolled over ${result.rolledOver} from yesterday."
            }
        }
    }

    fun clearPlanResult() { _planResult.value = null }

    fun setSelectedDate(iso: String) { _selectedDate.value = iso }

    fun addActivity(a: ScheduledActivity) {
        viewModelScope.launch { repo.addActivity(a) }
    }

    fun updateActivity(a: ScheduledActivity) {
        viewModelScope.launch { repo.updateActivity(a) }
    }

    fun setStatus(id: Long, status: String) {
        viewModelScope.launch { repo.setStatus(id, status) }
    }

    fun addCategory(name: String, onDone: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repo.addCategory(name)
            onDone(id)
        }
    }

    fun delete(a: ScheduledActivity) {
        viewModelScope.launch { repo.deleteActivity(a) }
    }

    fun refreshUpcoming() {
        viewModelScope.launch {
            try {
                val iso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val today = iso.format(Date())
                val weekEnd = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 7) }
                val weekEndIso = iso.format(weekEnd.time)
                val all = repo.upcomingActivities(today, weekEndIso)
                val nowMs = System.currentTimeMillis()
                val filtered = all
                    .filter { it.status == "PENDING" }
                    .filter { ReminderScheduler.dateMinutesToMillis(it.date, it.startMinutes) > nowMs - 3600000L }
                    .sortedBy { ReminderScheduler.dateMinutesToMillis(it.date, it.startMinutes) }
                    .take(3)
                _upcomingActivities.value = filtered
            } catch (e: Exception) { }
        }
    }
}