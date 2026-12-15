package com.daksliv.mylifeos.data.dao

import androidx.room.*
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduledActivityDao {
    @Query("SELECT * FROM scheduled_activity WHERE date = :date ORDER BY startMinutes")
    fun observeForDate(date: String): Flow<List<ScheduledActivity>>

    @Query("SELECT * FROM scheduled_activity WHERE date BETWEEN :from AND :to ORDER BY date, startMinutes")
    fun observeScheduledRange(from: String, to: String): Flow<List<ScheduledActivity>>

    @Query("SELECT * FROM scheduled_activity WHERE date = :date ORDER BY startMinutes")
    suspend fun getForDate(date: String): List<ScheduledActivity>

    @Query("SELECT * FROM scheduled_activity WHERE id = :id")
    suspend fun getByIdOnce(id: Long): ScheduledActivity?

    @Query("SELECT * FROM scheduled_activity WHERE status IN ('PENDING','PARTIAL') ORDER BY date, startMinutes")
    suspend fun getOutstanding(): List<ScheduledActivity>

    @Query("SELECT * FROM scheduled_activity WHERE status IN ('PENDING','PARTIAL') AND date >= :fromDate ORDER BY date, startMinutes")
    suspend fun getOutstandingFrom(fromDate: String): List<ScheduledActivity>

    @Insert
    suspend fun insert(activity: ScheduledActivity): Long

    @Insert
    suspend fun insertAll(items: List<ScheduledActivity>)

    @Update
    suspend fun update(activity: ScheduledActivity)

    @Delete
    suspend fun delete(activity: ScheduledActivity)

    @Query("UPDATE scheduled_activity SET status = :status WHERE id = :id")
    suspend fun setStatus(id: Long, status: String)
    @Query("SELECT * FROM scheduled_activity WHERE date BETWEEN :from AND :to ORDER BY date, startMinutes")
    suspend fun getForDateRange(from: String, to: String): List<ScheduledActivity>
}