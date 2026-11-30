package com.daksliv.mylifeos.data.dao

import androidx.room.*
import com.daksliv.mylifeos.data.entities.ActivityCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM activity_category ORDER BY name")
    fun observeAll(): Flow<List<ActivityCategory>>

    @Query("SELECT * FROM activity_category ORDER BY name")
    suspend fun getAllOnce(): List<ActivityCategory>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<ActivityCategory>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: ActivityCategory): Long

    @Query("DELETE FROM activity_category WHERE id NOT IN (SELECT MIN(id) FROM activity_category GROUP BY name)")
    suspend fun cleanupDuplicates()
}