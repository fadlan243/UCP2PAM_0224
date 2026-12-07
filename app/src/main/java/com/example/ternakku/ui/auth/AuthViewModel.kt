package com.example.ternakku.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.util.Resource
import com.example.ternakku.util.Validators
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val errorMessage: String? = null
)

sealed interface AuthEvent {
    data object LoginSuccess : AuthEvent
    data class RegisterSuccess(val email: String) : AuthEvent
}

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun login(emailInput: String, password: String) {
        if (_uiState.value.isLoading) return

        // Backend nyimpen email yang sudah di-normalize (huruf kecil), jadi disamakan di sini
        val email = emailInput.trim().lowercase()
        val emailErr = Validators.email(email)
        val passErr = if (password.isEmpty()) "Password wajib diisi" else null

        if (emailErr != null || passErr != null) {
            _uiState.update { AuthUiState(emailError = emailErr, passwordError = passErr) }
            return
        }

        viewModelScope.launch {
            _uiState.update { AuthUiState(isLoading = true) }
            when (val result = repo.login(email, password)) {
                is Resource.Success -> {
                    _uiState.update { AuthUiState() }
                    _events.send(AuthEvent.LoginSuccess)
                }
                is Resource.Error -> _uiState.update { AuthUiState(errorMessage = result.message) }
            }
        }
    }

    fun register(usernameInput: String, emailInput: String, password: String, confirm: String) {
        if (_uiState.value.isLoading) return

        val username = usernameInput.trim()
        val email = emailInput.trim().lowercase()

        val usernameErr = Validators.username(username)
        val emailErr = Validators.email(email)
        val passErr = Validators.passwordRegister(password)
        val confirmErr = Validators.confirmPassword(password, confirm)

        if (listOf(usernameErr, emailErr, passErr, confirmErr).any { it != null }) {
            _uiState.update {
                AuthUiState(
                    usernameError = usernameErr,
                    emailError = emailErr,
                    passwordError = passErr,
                    confirmError = confirmErr
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { AuthUiState(isLoading = true) }
            when (val result = repo.register(username, email, password)) {
                is Resource.Success -> {
                    _uiState.update { AuthUiState() }
                    // pakai email dari response, karena backend bisa saja menormalisasi emailnya
                    _events.send(AuthEvent.RegisterSuccess(result.data.data?.email ?: email))
                }
                is Resource.Error -> _uiState.update { AuthUiState(errorMessage = result.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}