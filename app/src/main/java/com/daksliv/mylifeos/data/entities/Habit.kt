package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habit")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetFrequency: String = "DAILY",   // DAILY, WEEKLY
    val active: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)