package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_category", indices = [androidx.room.Index(value = ["name"], unique = true)])
data class ActivityCategory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: String = "#3F51B5",
    val iconName: String = "Category"
)