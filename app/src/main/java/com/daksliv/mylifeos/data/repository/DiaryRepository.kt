package com.daksliv.mylifeos.data.repository

import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.DiaryEntry
import kotlinx.coroutines.flow.Flow

/**
 * Plaintext diary for Block 4. Block 8 adds field-level encryption.
 * Privacy invariants:
 *  - Never logs field contents.
 *  - Never auto-exports.
 *  - No sharing helpers here.
 */
class DiaryRepository(private val db: AppDatabase) {

    fun observeAll(): Flow<List<DiaryEntry>> = db.diaryEntryDao().observeAll()
    fun observeImportant(): Flow<List<DiaryEntry>> = db.diaryEntryDao().observeImportant()

    suspend fun getForDate(date: String): DiaryEntry? = db.diaryEntryDao().getForDate(date)
    suspend fun getById(id: Long): DiaryEntry? = db.diaryEntryDao().getById(id)
    suspend fun search(q: String): List<DiaryEntry> =
        if (q.isBlank()) emptyList() else db.diaryEntryDao().search(q)

    suspend fun upsert(entry: DiaryEntry): Long =
        db.diaryEntryDao().upsert(entry.copy(updatedAtMillis = System.currentTimeMillis()))

    suspend fun delete(entry: DiaryEntry) = db.diaryEntryDao().delete(entry)
}