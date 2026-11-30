package com.daksliv.mylifeos.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.data.entities.Task
import com.daksliv.mylifeos.data.repository.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(private val repo: TaskRepository) : ViewModel() {

    private val _filter = MutableStateFlow("OPEN")   // ALL, OPEN, DONE
    val filter: StateFlow<String> = _filter.asStateFlow()

    val tasks: StateFlow<List<Task>> = _filter
        .flatMapLatest { f ->
            when (f) {
                "OPEN" -> repo.observeOpen()
                "DONE" -> repo.observeDone()
                else -> repo.observeAll()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(f: String) { _filter.value = f }

    fun save(task: Task) {
        viewModelScope.launch { repo.upsert(task) }
    }

    fun toggle(id: Long, currentlyDone: Boolean) {
        viewModelScope.launch { repo.setDone(id, !currentlyDone) }
    }

    fun delete(task: Task) {
        viewModelScope.launch { repo.delete(task) }
    }
}