package com.pixelproof.app.ui.navigation

import androidx.lifecycle.ViewModel
import com.pixelproof.app.data.local.AppSettings
import com.pixelproof.app.data.local.SettingsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(private val settingsStore: SettingsStore) : ViewModel() {
    val settings: StateFlow<AppSettings> = settingsStore.state
    fun isLoggedIn(): Boolean = settingsStore.current.loggedIn
}
