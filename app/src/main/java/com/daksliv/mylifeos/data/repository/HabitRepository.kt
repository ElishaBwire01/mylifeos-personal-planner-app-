package com.daksliv.mylifeos.data.repository

import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.Habit
import com.daksliv.mylifeos.data.entities.HabitCompletion
import kotlinx.coroutines.flow.Flow

class HabitRepository(private val db: AppDatabase) {
    fun observeActive(): Flow<List<Habit>> = db.habitDao().observeActive()
    fun observeAll(): Flow<List<Habit>> = db.habitDao().observeAll()
    fun observeCompletions(from: String, to: String): Flow<List<HabitCompletion>> =
        db.habitDao().observeCompletions(from, to)
    suspend fun upsert(h: Habit): Long = db.habitDao().upsert(h)
    suspend fun delete(h: Habit) = db.habitDao().delete(h)
    suspend fun toggle(habitId: Long, date: String) {
        val existing = db.habitDao().findCompletion(habitId, date)
        if (existing != null && existing.done) {
            db.habitDao().deleteCompletion(existing)
        } else {
            db.habitDao().upsertCompletion(HabitCompletion(habitId = habitId, date = date, done = true))
        }
    }
    suspend fun completionsForHabit(habitId: Long, from: String, to: String): List<HabitCompletion> =
        db.habitDao().completionsForHabit(habitId, from, to)
}