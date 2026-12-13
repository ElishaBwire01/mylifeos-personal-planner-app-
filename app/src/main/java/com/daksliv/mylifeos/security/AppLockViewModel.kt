package com.daksliv.mylifeos.security

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppLockViewModel : ViewModel() {

    private val _locked = MutableStateFlow(true)
    val locked: StateFlow<Boolean> = _locked.asStateFlow()

    private val _enabled = MutableStateFlow(true)
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    fun unlock() { _locked.value = false }
    fun lock() { if (_enabled.value) _locked.value = true }

    fun setEnabled(enabled: Boolean) {
        _enabled.value = enabled
        if (!enabled) _locked.value = false else _locked.value = true
    }
}