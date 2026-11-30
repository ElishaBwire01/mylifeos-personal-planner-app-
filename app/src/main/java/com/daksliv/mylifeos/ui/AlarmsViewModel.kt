package com.daksliv.mylifeos.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.Alarm
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmsViewModel(private val db: AppDatabase) : ViewModel() {
    val alarms = db.alarmDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(alarm: Alarm) = viewModelScope.launch { db.alarmDao().upsert(alarm) }
    fun delete(alarm: Alarm) = viewModelScope.launch { db.alarmDao().delete(alarm) }
}