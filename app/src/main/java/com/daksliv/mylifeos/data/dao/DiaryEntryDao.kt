package com.daksliv.mylifeos.data.dao

import androidx.room.*
import com.daksliv.mylifeos.data.entities.DiaryEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryEntryDao {
    @Query("SELECT * FROM diary_entry ORDER BY date DESC")
    fun observeAll(): Flow<List<DiaryEntry>>

    @Query("SELECT * FROM diary_entry WHERE isImportant = 1 ORDER BY date DESC")
    fun observeImportant(): Flow<List<DiaryEntry>>

    @Query("SELECT * FROM diary_entry WHERE date = :date LIMIT 1")
    suspend fun getForDate(date: String): DiaryEntry?

    @Query("SELECT * FROM diary_entry WHERE id = :id")
    suspend fun getById(id: Long): DiaryEntry?

    @Query("""
        SELECT * FROM diary_entry
        WHERE whatHappened LIKE '%' || :q || '%'
           OR whatAccomplished LIKE '%' || :q || '%'
           OR whatChallenged LIKE '%' || :q || '%'
           OR whatLearned LIKE '%' || :q || '%'
           OR whatGrateful LIKE '%' || :q || '%'
           OR disciplineNotes LIKE '%' || :q || '%'
           OR improveTomorrow LIKE '%' || :q || '%'
           OR freeText LIKE '%' || :q || '%'
           OR tags LIKE '%' || :q || '%'
        ORDER BY date DESC
    """)
    suspend fun search(q: String): List<DiaryEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: DiaryEntry): Long

    @Delete
    suspend fun delete(entry: DiaryEntry)
}