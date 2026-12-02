package com.pixelproof.app.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class AppSettings(
    val loggedIn: Boolean = false,
    val userName: String = "",
    val email: String = "",
    val saveHistory: Boolean = true,
    val deleteUploads: Boolean = true,
    val notifications: Boolean = false,
    val sensitivity: String = "Balanced"
)

// Small settings are saved with SharedPreferences (section 6 of the course).
@Singleton
class SettingsStore @Inject constructor(@ApplicationContext context: Context) {

    private val prefs = context.getSharedPreferences("pixelproof_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<AppSettings> = _state.asStateFlow()

    val current: AppSettings get() = _state.value

    private fun load() = AppSettings(
        loggedIn = prefs.getBoolean("logged_in", false),
        userName = prefs.getString("user_name", "") ?: "",
        email = prefs.getString("email", "") ?: "",
        saveHistory = prefs.getBoolean("save_history", true),
        deleteUploads = prefs.getBoolean("delete_uploads", true),
        notifications = prefs.getBoolean("notifications", false),
        sensitivity = prefs.getString("sensitivity", "Balanced") ?: "Balanced"
    )

    fun update(change: (AppSettings) -> AppSettings) {
        val new = change(_state.value)
        _state.value = new
        prefs.edit()
            .putBoolean("logged_in", new.loggedIn)
            .putString("user_name", new.userName)
            .putString("email", new.email)
            .putBoolean("save_history", new.saveHistory)
            .putBoolean("delete_uploads", new.deleteUploads)
            .putBoolean("notifications", new.notifications)
            .putString("sensitivity", new.sensitivity)
            .apply()
    }
}
