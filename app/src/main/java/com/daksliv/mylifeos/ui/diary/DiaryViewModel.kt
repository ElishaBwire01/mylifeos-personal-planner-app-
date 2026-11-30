package com.daksliv.mylifeos.ui.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.data.entities.DiaryEntry
import com.daksliv.mylifeos.data.repository.DiaryRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DiaryViewModel(private val repo: DiaryRepository) : ViewModel() {

    private val iso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // Search results when query is non-blank, otherwise observeAll
    val entries: StateFlow<List<DiaryEntry>> = _query
        .flatMapLatest { q ->
            if (q.isBlank()) repo.observeAll()
            else flow {
                emit(repo.search(q))
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setQuery(q: String) { _query.value = q }

    fun todayIso(): String = iso.format(Date())

    fun save(entry: DiaryEntry) {
        viewModelScope.launch { repo.upsert(entry) }
    }

    fun delete(entry: DiaryEntry) {
        viewModelScope.launch { repo.delete(entry) }
    }
}