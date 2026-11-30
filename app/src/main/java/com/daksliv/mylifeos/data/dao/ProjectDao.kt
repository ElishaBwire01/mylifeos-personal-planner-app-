package com.daksliv.mylifeos.data.dao

import androidx.room.*
import com.daksliv.mylifeos.data.entities.Project
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM project ORDER BY priority DESC, name")
    fun observeActive(): Flow<List<Project>>

    @Query("SELECT * FROM project WHERE id = :id")
    suspend fun getById(id: Long): Project?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(p: Project): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<Project>)

    @Delete
    suspend fun delete(p: Project)

    @Query("UPDATE project SET progressPercent = :pct WHERE id = :id")
    suspend fun setProgress(id: Long, pct: Int)
}