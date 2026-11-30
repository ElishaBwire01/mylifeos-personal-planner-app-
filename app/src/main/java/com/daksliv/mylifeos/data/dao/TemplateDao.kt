package com.daksliv.mylifeos.data.dao

import androidx.room.*
import com.daksliv.mylifeos.data.entities.ActivityTemplate
import kotlinx.coroutines.flow.Flow

@Dao
interface TemplateDao {
    @Query("SELECT * FROM activity_template WHERE active = 1 ORDER BY startMinutes")
    fun observeAll(): Flow<List<ActivityTemplate>>

    @Query("SELECT * FROM activity_template WHERE active = 1")
    suspend fun getAllOnce(): List<ActivityTemplate>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<ActivityTemplate>)

    @Insert
    suspend fun insert(template: ActivityTemplate): Long
}