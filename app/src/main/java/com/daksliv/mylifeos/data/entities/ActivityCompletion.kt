package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activity_completion",
    foreignKeys = [ForeignKey(
        entity = ScheduledActivity::class,
        parentColumns = ["id"],
        childColumns = ["scheduledActivityId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["scheduledActivityId"], unique = true)]
)
data class ActivityCompletion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scheduledActivityId: Long,
    val completedAt: Long = System.currentTimeMillis(),
    val actualDurationMinutes: Int = 0,
    val note: String = ""
)