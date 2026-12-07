package com.example.ucp2pam.ui.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.model.Resource
import com.example.ucp2pam.data.remote.ServiceLocator
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel : ViewModel() {
    private val repo = ServiceLocator.repository

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        val mail = email.trim()
        if (mail.isEmpty() || password.isEmpty()) {
            uiState = AuthUiState(error = "Email dan password wajib diisi")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(mail).matches()) {
            uiState = AuthUiState(error = "Format email tidak valid")
            return
        }
        viewModelScope.launch {
            uiState = AuthUiState(isLoading = true)
            when (val result = repo.login(mail, password)) {
                is Resource.Success -> {
                    uiState = AuthUiState()
                    onSuccess()
                }
                is Resource.Error -> uiState = AuthUiState(error = result.message)
            }
        }
    }

    fun register(username: String, email: String, password: String, onSuccess: () -> Unit) {
        val name = username.trim()
        val mail = email.trim()
        val error = when {
            name.length < 3 -> "Username minimal 3 karakter"
            name.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            !Patterns.EMAIL_ADDRESS.matcher(mail).matches() -> "Format email tidak valid"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
        if (error != null) {
            uiState = AuthUiState(error = error)
            return
        }
        viewModelScope.launch {
            uiState = AuthUiState(isLoading = true)
            when (val result = repo.register(name, mail, password)) {
                is Resource.Success -> {
                    uiState = AuthUiState()
                    onSuccess()
                }
                is Resource.Error -> uiState = AuthUiState(error = result.message)
            }
        }
    }

    fun clearError() {
        uiState = uiState.copy(error = null)
    }
}