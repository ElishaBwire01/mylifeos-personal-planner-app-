package com.daksliv.mylifeos.data.repository

import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.Task
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val db: AppDatabase) {
    fun observeAll(): Flow<List<Task>> = db.taskDao().observeAll()
    fun observeOpen(): Flow<List<Task>> = db.taskDao().observeOpen()
    fun observeDone(): Flow<List<Task>> = db.taskDao().observeDone()
    fun observeForProject(id: Long): Flow<List<Task>> = db.taskDao().observeForProject(id)
    fun observeForGoal(id: Long): Flow<List<Task>> = db.taskDao().observeForGoal(id)
    suspend fun upsert(t: Task): Long = db.taskDao().upsert(t)
    suspend fun delete(t: Task) = db.taskDao().delete(t)
    suspend fun setDone(id: Long, done: Boolean) {
        if (done) db.taskDao().markDone(id) else db.taskDao().markOpen(id)
    }
}