package com.daksliv.mylifeos.data.repository

import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.Goal
import kotlinx.coroutines.flow.Flow

class GoalRepository(private val db: AppDatabase) {
    fun observeActive(): Flow<List<Goal>> = db.goalDao().observeActive()
    suspend fun upsert(g: Goal): Long = db.goalDao().upsert(g)
    suspend fun delete(g: Goal) = db.goalDao().delete(g)
    suspend fun setProgress(id: Long, pct: Int) = db.goalDao().setProgress(id, pct)
}