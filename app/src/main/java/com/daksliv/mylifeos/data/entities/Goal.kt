package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goal")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val targetDate: String = "",
    val priority: String = "NORMAL",
    val progressPercent: Int = 0,
    val archived: Boolean = false
)