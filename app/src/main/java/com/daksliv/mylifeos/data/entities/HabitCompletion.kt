package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "habit_completion",
    indices = [Index(value = ["habitId", "date"], unique = true), Index("date")]
)
data class HabitCompletion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val date: String,   // ISO yyyy-MM-dd
    val done: Boolean = true,
    val notes: String = ""
)