package com.daksliv.mylifeos.data.repository

import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.Project
import kotlinx.coroutines.flow.Flow

class ProjectRepository(private val db: AppDatabase) {
    fun observeActive(): Flow<List<Project>> = db.projectDao().observeActive()
    suspend fun upsert(p: Project): Long = db.projectDao().upsert(p)
    suspend fun delete(p: Project) = db.projectDao().delete(p)
    suspend fun setProgress(id: Long, pct: Int) = db.projectDao().setProgress(id, pct)
}