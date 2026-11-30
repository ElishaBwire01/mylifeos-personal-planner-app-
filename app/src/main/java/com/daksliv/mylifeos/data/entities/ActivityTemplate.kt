package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activity_template",
    foreignKeys = [ForeignKey(
        entity = ActivityCategory::class,
        parentColumns = ["id"],
        childColumns = ["categoryId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("categoryId")]
)
data class ActivityTemplate(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val categoryId: Long,
    // Bitmask: Mon=1, Tue=2, Wed=4, Thu=8, Fri=16, Sat=32, Sun=64
    val daysOfWeekMask: Int = 127,
    val startMinutes: Int = 480,      // minutes from midnight
    val endMinutes: Int = 600,
    val priority: String = "NORMAL",
    val notes: String = "",
    val active: Boolean = true
)