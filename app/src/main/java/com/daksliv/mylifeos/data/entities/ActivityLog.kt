package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activity_log",
    foreignKeys = [ForeignKey(
        entity = ScheduledActivity::class,
        parentColumns = ["id"],
        childColumns = ["activityId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("activityId"), Index("atMillis")]
)
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val activityId: Long,
    val fromStatus: String = "",
    val toStatus: String,
    val atMillis: Long = System.currentTimeMillis(),
    val note: String = ""
)