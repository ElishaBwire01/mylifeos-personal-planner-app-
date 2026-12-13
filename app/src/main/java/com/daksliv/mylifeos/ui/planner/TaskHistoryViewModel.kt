package com.daksliv.mylifeos.ui.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.ActivityLog
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskHistoryViewModel(
    private val db: AppDatabase,
    private val activityId: Long
) : ViewModel() {

    private val _activity = MutableStateFlow<ScheduledActivity?>(null)
    val activity: StateFlow<ScheduledActivity?> = _activity.asStateFlow()

    val logs: StateFlow<List<ActivityLog>> = db.activityLogDao()
        .observeForActivity(activityId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            _activity.value = db.scheduledActivityDao().getByIdOnce(activityId)
        }
    }
}