package com.pixelproof.app.ui.login

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.pixelproof.app.data.local.SettingsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class LoginUiState(
    val isRegister: Boolean = false,
    val email: String = "",
    val password: String = "",
    val message: String? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val settingsStore: SettingsStore
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmailChange(value: String) = _state.update { it.copy(email = value, message = null) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, message = null) }
    fun onModeChange(register: Boolean) = _state.update { it.copy(isRegister = register, message = null) }

    fun onComingSoon() = _state.update { it.copy(message = "This option is coming soon") }

    // Login is saved on the phone only for now. A real backend can come later.
    // Returns true when the login worked.
    fun submit(): Boolean {
        val s = _state.value
        val email = s.email.trim()

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _state.update { it.copy(message = "Please enter a valid email") }
            return false
        }
        if (s.password.length < 6) {
            _state.update { it.copy(message = "Password must be at least 6 characters") }
            return false
        }

        val name = email.substringBefore("@").replaceFirstChar { c -> c.uppercase() }
        settingsStore.update { it.copy(loggedIn = true, email = email, userName = name) }
        return true
    }
}
