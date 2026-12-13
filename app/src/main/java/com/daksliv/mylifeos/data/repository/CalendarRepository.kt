package com.daksliv.mylifeos.data.repository

import android.content.Context
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.CalendarEvent
import com.daksliv.mylifeos.reminders.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CalendarRepository(private val db: AppDatabase, private val appContext: Context) {

    fun observeRange(from: String, to: String): Flow<List<CalendarEvent>> =
        db.calendarEventDao().observeRange(from, to)

    fun observeScheduledRange(from: String, to: String): Flow<List<com.daksliv.mylifeos.data.entities.ScheduledActivity>> =
        db.scheduledActivityDao().observeScheduledRange(from, to)

    suspend fun getForDate(date: String): List<CalendarEvent> =
        db.calendarEventDao().getForDate(date)

    suspend fun getUpcoming(from: String, limit: Int = 50): List<CalendarEvent> =
        db.calendarEventDao().getUpcoming(from, limit)

    suspend fun getSeriesMasters(): List<CalendarEvent> =
        db.calendarEventDao().getSeriesMasters()

    suspend fun add(event: CalendarEvent): Long {
        val id = db.calendarEventDao().insert(event)
        val stored = event.copy(id = id)
        ReminderScheduler.syncEvent(appContext, db, stored)
        return id
    }

    suspend fun update(event: CalendarEvent) {
        db.calendarEventDao().update(event)
        ReminderScheduler.syncEvent(appContext, db, event)
    }

    suspend fun cancel(event: CalendarEvent) {
        db.calendarEventDao().cancel(event.id)
        ReminderScheduler.syncEvent(appContext, db, event.copy(cancelled = true))
    }

    suspend fun delete(event: CalendarEvent) {
        ReminderScheduler.cancelSystemEventReminders(appContext, event.id)
        db.reminderDao().cancelForEvent(event.id)
        db.calendarEventDao().delete(event)
    }

    /**
     * Spawn occurrence rows for a weekly-recurring series master over the
     * given date range. Idempotent: skips dates that already have an
     * occurrence for this parent. Per the Block 4a rule, this preserves
     * historical rows \u2014 past occurrences are never rewritten.
     */
    suspend fun materializeSeries(series: CalendarEvent, fromDate: String, toDate: String): Int {
        if (series.daysOfWeekMask == 0 || series.parentEventId != null) return 0
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val start = sdf.parse(fromDate) ?: return 0
        val end = sdf.parse(toDate) ?: return 0

        var added = 0
        val cal = Calendar.getInstance().apply { time = start }
        while (cal.time <= end) {
            val dayIndex = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
            val bit = 1 shl dayIndex
            if ((series.daysOfWeekMask and bit) != 0) {
                val iso = sdf.format(cal.time)
                if (db.calendarEventDao().findOccurrence(series.id, iso) == null) {
                    val occ = series.copy(
                        id = 0,
                        date = iso,
                        daysOfWeekMask = 0,
                        parentEventId = series.id
                    )
                    val id = db.calendarEventDao().insert(occ)
                    ReminderScheduler.syncEvent(appContext, db, occ.copy(id = id))
                    added++
                }
            }
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return added
    }
}