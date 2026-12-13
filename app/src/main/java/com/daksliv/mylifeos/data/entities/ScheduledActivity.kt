package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scheduled_activity",
    foreignKeys = [
        ForeignKey(
            entity = ActivityCategory::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ActivityTemplate::class,
            parentColumns = ["id"],
            childColumns = ["templateId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("categoryId"), Index("templateId"), Index("date")]
)
data class ScheduledActivity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val categoryId: Long,
    val templateId: Long? = null,
    val date: String,
    val startMinutes: Int,
    val endMinutes: Int,
    val priority: String = "NORMAL",
    val description: String = "",
    val status: String = "PENDING",

    // Block 3.5 reminders & alarms
    val alarmAtStart: Boolean = true,
    val alarmAtEnd: Boolean = true,
    val notifyAdvanceMinutes: Int = 10,
    val nagIfPending: Boolean = true,
    val remindersMuted: Boolean = false,
    val soundUri: String = "",
    val snoozeMinutes: Int = 5,

    // Phase B: response tracking + reschedule history
    val startedAtMillis: Long = 0L,
    val completedAtMillis: Long = 0L,
    val originalDate: String = "",
    val originalStartMinutes: Int = -1,
    val originalEndMinutes: Int = -1
)