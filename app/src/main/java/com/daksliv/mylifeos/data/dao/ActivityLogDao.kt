package com.daksliv.mylifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.daksliv.mylifeos.data.entities.ActivityLog
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityLogDao {

    @Query("SELECT * FROM activity_log WHERE activityId = :activityId ORDER BY atMillis ASC")
    fun observeForActivity(activityId: Long): Flow<List<ActivityLog>>

    @Query("SELECT * FROM activity_log WHERE activityId = :activityId ORDER BY atMillis ASC")
    suspend fun getForActivity(activityId: Long): List<ActivityLog>

    @Query("SELECT * FROM activity_log WHERE atMillis BETWEEN :from AND :to ORDER BY atMillis DESC")
    suspend fun getBetween(from: Long, to: Long): List<ActivityLog>

    @Insert
    suspend fun insert(log: ActivityLog): Long

    @Query("DELETE FROM activity_log WHERE activityId = :activityId")
    suspend fun deleteForActivity(activityId: Long)
}