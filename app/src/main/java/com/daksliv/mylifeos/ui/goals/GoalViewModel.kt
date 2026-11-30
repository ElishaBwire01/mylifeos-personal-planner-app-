package com.daksliv.mylifeos.ui.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.data.entities.Goal
import com.daksliv.mylifeos.data.repository.GoalRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GoalViewModel(private val repo: GoalRepository) : ViewModel() {

    val goals: StateFlow<List<Goal>> = repo.observeActive()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(g: Goal) {
        viewModelScope.launch { repo.upsert(g) }
    }

    fun delete(g: Goal) {
        viewModelScope.launch { repo.delete(g) }
    }

    fun setProgress(id: Long, pct: Int) {
        viewModelScope.launch { repo.setProgress(id, pct.coerceIn(0, 100)) }
    }
}