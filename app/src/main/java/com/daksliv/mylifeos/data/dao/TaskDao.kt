package com.daksliv.mylifeos.data.dao

import androidx.room.*
import com.daksliv.mylifeos.data.entities.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM task ORDER BY status, priority DESC, dueDate, createdAtMillis")
    fun observeAll(): Flow<List<Task>>

    @Query("SELECT * FROM task WHERE status = 'OPEN' ORDER BY priority DESC, dueDate, createdAtMillis")
    fun observeOpen(): Flow<List<Task>>

    @Query("SELECT * FROM task WHERE status = 'DONE' ORDER BY completedAtMillis DESC")
    fun observeDone(): Flow<List<Task>>

    @Query("SELECT * FROM task WHERE projectId = :projectId ORDER BY status, priority DESC")
    fun observeForProject(projectId: Long): Flow<List<Task>>

    @Query("SELECT * FROM task WHERE goalId = :goalId ORDER BY status, priority DESC")
    fun observeForGoal(goalId: Long): Flow<List<Task>>

    @Query("SELECT * FROM task WHERE id = :id")
    suspend fun getById(id: Long): Task?

    @Query("SELECT * FROM task WHERE status = 'OPEN'")
    suspend fun getOpen(): List<Task>

    @Query("SELECT * FROM task WHERE status = 'DONE'")
    suspend fun getDone(): List<Task>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: Task): Long

    @Delete
    suspend fun delete(task: Task)

    @Query("UPDATE task SET status = 'DONE', completedAtMillis = :now WHERE id = :id")
    suspend fun markDone(id: Long, now: Long = System.currentTimeMillis())

    @Query("UPDATE task SET status = 'OPEN', completedAtMillis = 0 WHERE id = :id")
    suspend fun markOpen(id: Long)
}