package com.daksliv.mylifeos.backup

import com.daksliv.mylifeos.data.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DataWipeHelper {

    suspend fun wipeAll(db: AppDatabase): Boolean = withContext(Dispatchers.IO) {
        try {
            db.clearAllTables()
            true
        } catch (e: Exception) {
            false
        }
    }
}