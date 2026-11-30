package com.daksliv.mylifeos.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A daily diary entry. Plaintext Room for Block 4; Block 8 adds field-level
 * encryption (device-bound key) and encrypted backup export.
 *
 * Privacy invariants enforced at the data layer (per Block 4a rules):
 *  - No DAO method logs field values (checked in DiaryRepository).
 *  - No automatic sharing or export helpers here.
 *  - Kept entirely separate from activity/completion tables.
 */
@Entity(
    tableName = "diary_entry",
    indices = [Index("date", unique = true), Index("isImportant")]
)
data class DiaryEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,                    // ISO yyyy-MM-dd, one entry per day

    // The seven reflection prompts from the vision doc §8
    val whatHappened: String = "",
    val whatAccomplished: String = "",
    val whatChallenged: String = "",
    val whatLearned: String = "",
    val whatGrateful: String = "",
    val disciplineNotes: String = "",
    val improveTomorrow: String = "",

    // Free-form addition on top of the prompts
    val freeText: String = "",

    val mood: String = "",               // optional: GREAT, GOOD, NEUTRAL, LOW, BAD
    val tags: String = "",               // comma-separated, optional
    val isImportant: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)