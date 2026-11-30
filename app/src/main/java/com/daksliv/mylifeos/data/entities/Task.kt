package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * An unscheduled task. Unlike ScheduledActivity, tasks have no fixed start/end
 * time and no alarm — they remain open until marked done. Optional dueDate for
 * display; optional projectId/goalId links.
 */
@Entity(tableName = "task", indices = [Index("status"), Index("projectId"), Index("goalId")])
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val priority: String = "NORMAL",     // CRITICAL, HIGH, NORMAL, LOW
    val dueDate: String = "",            // ISO yyyy-MM-dd, optional
    val status: String = "OPEN",         // OPEN, DONE
    val projectId: Long? = null,
    val goalId: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val completedAtMillis: Long = 0L
)