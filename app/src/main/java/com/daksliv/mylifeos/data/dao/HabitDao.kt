package com.daksliv.mylifeos.data.dao

import androidx.room.*
import com.daksliv.mylifeos.data.entities.Habit
import com.daksliv.mylifeos.data.entities.HabitCompletion
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habit WHERE active = 1 ORDER BY createdAtMillis")
    fun observeActive(): Flow<List<Habit>>

    @Query("SELECT * FROM habit ORDER BY createdAtMillis")
    fun observeAll(): Flow<List<Habit>>

    @Query("SELECT * FROM habit WHERE id = :id")
    suspend fun getById(id: Long): Habit?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(h: Habit): Long

    @Delete
    suspend fun delete(h: Habit)

    @Query("SELECT * FROM habit_completion WHERE date BETWEEN :from AND :to")
    fun observeCompletions(from: String, to: String): Flow<List<HabitCompletion>>

    @Query("SELECT * FROM habit_completion WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun findCompletion(habitId: Long, date: String): HabitCompletion?

    @Query("SELECT * FROM habit_completion WHERE habitId = :habitId AND date BETWEEN :from AND :to ORDER BY date")
    suspend fun completionsForHabit(habitId: Long, from: String, to: String): List<HabitCompletion>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompletion(c: HabitCompletion): Long

    @Delete
    suspend fun deleteCompletion(c: HabitCompletion)
}