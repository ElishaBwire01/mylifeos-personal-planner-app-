package com.daksliv.mylifeos.data.repository

import android.content.Context
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.DiaryEntry
import com.daksliv.mylifeos.security.CryptoHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class DiaryRepository(private val db: AppDatabase, private val appContext: Context) {

    fun observeAll(): Flow<List<DiaryEntry>> =
        db.diaryEntryDao().observeAll().map { list -> list.map { decryptEntry(it) } }

    fun observeImportant(): Flow<List<DiaryEntry>> =
        db.diaryEntryDao().observeImportant().map { list -> list.map { decryptEntry(it) } }

    suspend fun getForDate(date: String): DiaryEntry? {
        val e = db.diaryEntryDao().getForDate(date) ?: return null
        return decryptEntry(e)
    }

    suspend fun getById(id: Long): DiaryEntry? {
        val e = db.diaryEntryDao().getById(id) ?: return null
        return decryptEntry(e)
    }

    suspend fun search(q: String): List<DiaryEntry> {
        if (q.isBlank()) return emptyList()
        val all = db.diaryEntryDao().observeAll().first()
        return all.map { decryptEntry(it) }.filter { e ->
            e.whatHappened.contains(q, ignoreCase = true) ||
            e.whatAccomplished.contains(q, ignoreCase = true) ||
            e.whatChallenged.contains(q, ignoreCase = true) ||
            e.whatLearned.contains(q, ignoreCase = true) ||
            e.whatGrateful.contains(q, ignoreCase = true) ||
            e.disciplineNotes.contains(q, ignoreCase = true) ||
            e.improveTomorrow.contains(q, ignoreCase = true) ||
            e.freeText.contains(q, ignoreCase = true) ||
            e.tags.contains(q, ignoreCase = true)
        }
    }

    suspend fun upsert(entry: DiaryEntry): Long {
        val encrypted = encryptEntry(entry)
            .copy(updatedAtMillis = System.currentTimeMillis())
        return db.diaryEntryDao().upsert(encrypted)
    }

    suspend fun delete(entry: DiaryEntry) = db.diaryEntryDao().delete(encryptEntry(entry))

    private fun encryptEntry(e: DiaryEntry): DiaryEntry = e.copy(
        whatHappened = CryptoHelper.encrypt(appContext, e.whatHappened),
        whatAccomplished = CryptoHelper.encrypt(appContext, e.whatAccomplished),
        whatChallenged = CryptoHelper.encrypt(appContext, e.whatChallenged),
        whatLearned = CryptoHelper.encrypt(appContext, e.whatLearned),
        whatGrateful = CryptoHelper.encrypt(appContext, e.whatGrateful),
        disciplineNotes = CryptoHelper.encrypt(appContext, e.disciplineNotes),
        improveTomorrow = CryptoHelper.encrypt(appContext, e.improveTomorrow),
        freeText = CryptoHelper.encrypt(appContext, e.freeText)
    )

    private fun decryptEntry(e: DiaryEntry): DiaryEntry = e.copy(
        whatHappened = CryptoHelper.decrypt(appContext, e.whatHappened),
        whatAccomplished = CryptoHelper.decrypt(appContext, e.whatAccomplished),
        whatChallenged = CryptoHelper.decrypt(appContext, e.whatChallenged),
        whatLearned = CryptoHelper.decrypt(appContext, e.whatLearned),
        whatGrateful = CryptoHelper.decrypt(appContext, e.whatGrateful),
        disciplineNotes = CryptoHelper.decrypt(appContext, e.disciplineNotes),
        improveTomorrow = CryptoHelper.decrypt(appContext, e.improveTomorrow),
        freeText = CryptoHelper.decrypt(appContext, e.freeText)
    )
}