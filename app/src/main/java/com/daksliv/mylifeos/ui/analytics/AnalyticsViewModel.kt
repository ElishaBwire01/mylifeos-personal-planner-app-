package com.daksliv.mylifeos.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.data.repository.AnalyticsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AnalyticsViewModel(private val repo: AnalyticsRepository) : ViewModel() {

    private val iso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val _daily = MutableStateFlow(DailySnapshot())
    val daily: StateFlow<DailySnapshot> = _daily.asStateFlow()

    private val _weekly = MutableStateFlow<List<DailySnapshot>>(emptyList())
    val weekly: StateFlow<List<DailySnapshot>> = _weekly.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryStat>>(emptyList())
    val categories: StateFlow<List<CategoryStat>> = _categories.asStateFlow()

    private val _stats = MutableStateFlow(DisciplineStats())
    val stats: StateFlow<DisciplineStats> = _stats.asStateFlow()
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _loading.value = true
            try {
                val today = iso.format(Date())
                _daily.value = repo.snapshotForDate(today)
                _weekly.value = repo.last7Days()
                _categories.value = repo.topCategories(today, today)
                _stats.value = repo.disciplineStats()
            } catch (_: Exception) { }
            _loading.value = false
        }
    }
}