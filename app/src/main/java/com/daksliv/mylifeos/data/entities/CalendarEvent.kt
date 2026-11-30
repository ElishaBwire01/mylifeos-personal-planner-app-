package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A calendar event. Three-field recurrence model (per Block 4a design):
 *  - daysOfWeekMask == 0 && parentEventId == null  → one-off event
 *  - daysOfWeekMask != 0 && parentEventId == null  → series master (template)
 *  - daysOfWeekMask == 0 && parentEventId != null  → concrete occurrence of a series
 *
 * `date` is the ISO date of the FIRST occurrence (for a series) or the
 * only occurrence (for a one-off). Occurrences spawned from a series
 * carry their own concrete date.
 */
@Entity(
    tableName = "calendar_event",
    indices = [Index("date"), Index("parentEventId"), Index("cancelled")]
)
data class CalendarEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val date: String,                    // ISO yyyy-MM-dd
    val startMinutes: Int,               // minutes from midnight
    val endMinutes: Int,
    val location: String = "",
    val description: String = "",
    val category: String = "GENERAL",    // GENERAL, CHURCH, WORK, FAMILY, PERSONAL
    val allDay: Boolean = false,

    // Recurrence (weekly bitmask; Mon=1 .. Sun=64)
    val daysOfWeekMask: Int = 0,
    val parentEventId: Long? = null,

    // Reminder config — mirrors ScheduledActivity for consistency
    val alarmAtStart: Boolean = true,
    val alarmAtEnd: Boolean = false,
    val notifyAdvanceMinutes: Int = 10,
    val nagIfPending: Boolean = false,   // events are usually time-fixed, so nag defaults off
    val remindersMuted: Boolean = false,
    val soundUri: String = "",
    val snoozeMinutes: Int = 5,

    val cancelled: Boolean = false,
    val notes: String = ""
)