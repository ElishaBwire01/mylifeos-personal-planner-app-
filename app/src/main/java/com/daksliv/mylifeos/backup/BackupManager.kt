package com.daksliv.mylifeos.backup

import android.content.Context
import android.net.Uri
import androidx.room.Room
import com.daksliv.mylifeos.data.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object BackupManager {

    private const val DB_NAME = "mylifeos.db"

    suspend fun export(context: Context, targetUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val dbFile = context.getDatabasePath(DB_NAME)
            if (!dbFile.exists()) return@withContext false
            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                ZipOutputStream(out).use { zip ->
                    zip.putNextEntry(ZipEntry(DB_NAME))
                    dbFile.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            } ?: return@withContext false
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun import(context: Context, sourceUri: Uri, db: AppDatabase): Boolean = withContext(Dispatchers.IO) {
        try {
            db.close()
            val dbFile = context.getDatabasePath(DB_NAME)
            // Remove existing DB + journal files
            dbFile.delete()
            File(dbFile.path + "-wal").delete()
            File(dbFile.path + "-shm").delete()

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                ZipInputStream(input).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        if (entry.name == DB_NAME) {
                            FileOutputStream(dbFile).use { out -> zip.copyTo(out) }
                            break
                        }
                        entry = zip.nextEntry
                    }
                }
            } ?: return@withContext false
            true
        } catch (e: Exception) {
            false
        }
    }

    fun suggestedFileName(): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        return "mylifeos_backup_$stamp.zip"
    }
}