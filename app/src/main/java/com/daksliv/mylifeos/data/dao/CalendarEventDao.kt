package com.daksliv.mylifeos.data.dao

import androidx.room.*
import com.daksliv.mylifeos.data.entities.CalendarEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarEventDao {
    @Query("""
        SELECT * FROM calendar_event
        WHERE cancelled = 0
          AND date BETWEEN :from AND :to
          AND (daysOfWeekMask = 0 OR parentEventId IS NOT NULL)
        ORDER BY date, startMinutes
    """)
    fun observeRange(from: String, to: String): Flow<List<CalendarEvent>>

    @Query("SELECT * FROM calendar_event WHERE cancelled = 0 AND date = :date ORDER BY startMinutes")
    suspend fun getForDate(date: String): List<CalendarEvent>

    @Query("SELECT * FROM calendar_event WHERE cancelled = 0 AND date >= :from ORDER BY date, startMinutes LIMIT :limit")
    suspend fun getUpcoming(from: String, limit: Int): List<CalendarEvent>

    @Query("SELECT * FROM calendar_event WHERE id = :id")
    suspend fun getById(id: Long): CalendarEvent?

    @Query("SELECT * FROM calendar_event WHERE parentEventId = :parentId AND date = :date LIMIT 1")
    suspend fun findOccurrence(parentId: Long, date: String): CalendarEvent?

    @Query("SELECT * FROM calendar_event WHERE parentEventId IS NULL AND daysOfWeekMask != 0 AND cancelled = 0")
    suspend fun getSeriesMasters(): List<CalendarEvent>

    @Insert
    suspend fun insert(event: CalendarEvent): Long

    @Update
    suspend fun update(event: CalendarEvent)

    @Delete
    suspend fun delete(event: CalendarEvent)

    @Query("UPDATE calendar_event SET cancelled = 1 WHERE id = :id")
    suspend fun cancel(id: Long)

    @Query("UPDATE calendar_event SET cancelled = 1 WHERE parentEventId = :parentId AND date >= :fromDate")
    suspend fun cancelSeriesOccurrencesFrom(parentId: Long, fromDate: String)
}