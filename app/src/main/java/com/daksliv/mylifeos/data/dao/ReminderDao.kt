package com.daksliv.mylifeos.data.dao

import androidx.room.*
import com.daksliv.mylifeos.data.entities.Reminder

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminder WHERE activityId = :activityId")
    suspend fun forActivity(activityId: Long): List<Reminder>

    @Query("SELECT * FROM reminder WHERE eventId = :eventId")
    suspend fun forEvent(eventId: Long): List<Reminder>

    @Query("SELECT * FROM reminder WHERE activityId = :activityId AND type = :type AND status = 'SCHEDULED'")
    suspend fun findScheduledForActivity(activityId: Long, type: String): Reminder?

    @Query("SELECT * FROM reminder WHERE eventId = :eventId AND type = :type AND status = 'SCHEDULED'")
    suspend fun findScheduledForEvent(eventId: Long, type: String): Reminder?

    @Query("SELECT * FROM reminder WHERE status = 'SCHEDULED' AND triggerAtMillis <= :now")
    suspend fun dueBefore(now: Long): List<Reminder>

    @Query("SELECT * FROM reminder WHERE status = 'SCHEDULED'")
    suspend fun allScheduled(): List<Reminder>

    @Insert
    suspend fun insert(r: Reminder): Long

    @Update
    suspend fun update(r: Reminder)

    @Query("DELETE FROM reminder WHERE activityId = :activityId")
    suspend fun deleteForActivity(activityId: Long)

    @Query("DELETE FROM reminder WHERE eventId = :eventId")
    suspend fun deleteForEvent(eventId: Long)

    @Query("UPDATE reminder SET status = 'CANCELLED' WHERE activityId = :activityId")
    suspend fun cancelForActivity(activityId: Long)

    @Query("UPDATE reminder SET status = 'CANCELLED' WHERE eventId = :eventId")
    suspend fun cancelForEvent(eventId: Long)
}