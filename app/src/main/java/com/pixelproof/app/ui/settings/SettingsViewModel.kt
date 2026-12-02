package com.pixelproof.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelproof.app.data.local.AppSettings
import com.pixelproof.app.data.local.SettingsStore
import com.pixelproof.app.domain.repository.ScanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val store: SettingsStore,
    private val repository: ScanRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = store.state

    fun setSaveHistory(on: Boolean) = store.update { it.copy(saveHistory = on) }
    fun setDeleteUploads(on: Boolean) = store.update { it.copy(deleteUploads = on) }
    fun setNotifications(on: Boolean) = store.update { it.copy(notifications = on) }

    // Each tap moves to the next sensitivity level.
    fun nextSensitivity() {
        val levels = listOf("Balanced", "High", "Conservative")
        val next = levels[(levels.indexOf(store.current.sensitivity) + 1) % levels.size]
        store.update { it.copy(sensitivity = next) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    fun logout() = store.update { it.copy(loggedIn = false) }
}
