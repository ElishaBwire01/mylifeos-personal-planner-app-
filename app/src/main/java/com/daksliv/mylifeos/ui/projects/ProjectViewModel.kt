package com.daksliv.mylifeos.ui.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.data.entities.Project
import com.daksliv.mylifeos.data.repository.ProjectRepository
import com.daksliv.mylifeos.data.repository.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProjectViewModel(
    private val repo: ProjectRepository,
    private val taskRepo: TaskRepository
) : ViewModel() {

    val projects: StateFlow<List<Project>> = repo.observeActive()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(p: Project) {
        viewModelScope.launch { repo.upsert(p) }
    }

    fun delete(p: Project) {
        viewModelScope.launch { repo.delete(p) }
    }

    fun setProgress(id: Long, pct: Int) {
        viewModelScope.launch { repo.setProgress(id, pct.coerceIn(0, 100)) }
    }
}