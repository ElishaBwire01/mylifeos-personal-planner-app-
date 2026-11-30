package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A scheduled reminder. Exactly one of activityId / eventId is non-null.
 * type: ALARM_START, ALARM_END, NOTIFY_ADVANCE, NAG_PENDING
 * status: SCHEDULED, FIRED, CANCELLED, SNOOZED
 */
@Entity(
    tableName = "reminder",
    indices = [Index("activityId"), Index("eventId"), Index("status")]
)
data class Reminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val activityId: Long? = null,
    val eventId: Long? = null,
    val type: String,
    val triggerAtMillis: Long,
    val status: String = "SCHEDULED",
    val snoozeUntilMillis: Long = 0L
)