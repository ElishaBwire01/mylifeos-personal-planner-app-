package com.daksliv.mylifeos.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.backup.BackupManager
import com.daksliv.mylifeos.backup.DataWipeHelper
import com.daksliv.mylifeos.data.database.AppDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val context: Context,
    private val db: AppDatabase
) : ViewModel() {

    private val _status = MutableStateFlow<String?>(null)
    val status: StateFlow<String?> = _status.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    fun export(uri: Uri) {
        viewModelScope.launch {
            _busy.value = true
            val ok = BackupManager.export(context, uri)
            _status.value = if (ok) "Backup saved successfully." else "Backup failed."
            _busy.value = false
        }
    }

    fun import(uri: Uri, onComplete: () -> Unit) {
        viewModelScope.launch {
            _busy.value = true
            val ok = BackupManager.import(context, uri, db)
            _status.value = if (ok) "Restored. Restarting app required." else "Restore failed."
            _busy.value = false
            if (ok) onComplete()
        }
    }

    fun wipeAll(onComplete: () -> Unit) {
        viewModelScope.launch {
            _busy.value = true
            val ok = DataWipeHelper.wipeAll(db)
            _status.value = if (ok) "All data deleted. Restarting app." else "Wipe failed."
            _busy.value = false
            if (ok) onComplete()
        }
    }

    fun clearStatus() { _status.value = null }
}