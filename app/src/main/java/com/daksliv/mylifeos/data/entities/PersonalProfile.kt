package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "personal_profile")
data class PersonalProfile(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Friend",
    val greetingPreference: String = "Good morning",
    val coachingStyle: String = "Balanced",
    val planningPreference: String = "Morning and evening",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)