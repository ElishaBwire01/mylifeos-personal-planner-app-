package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarm")
data class Alarm(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hour: Int,
    val minute: Int,
    // Mon=1, Tue=2, Wed=4, Thu=8, Fri=16, Sat=32, Sun=64
    val daysOfWeekMask: Int = 127,
    val label: String = "Wake up",
    val enabled: Boolean = true,
    val soundUri: String = "",
    val vibrate: Boolean = true,
    val volumeRampSeconds: Int = 30,
    val snoozeMinutes: Int = 10
)