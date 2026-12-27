package com.datara.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.datara.app.data.model.User
import com.datara.app.data.repository.DataraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val DEMO_EMAIL = "budi.simulasi@datara.demo"
private const val DEMO_NAKES_EMAIL = "sinta.nakes@datara.demo"
private const val DEMO_PASSWORD = "demo"

data class LoginUiState(
    val email: String = DEMO_EMAIL,
    val password: String = "",
    val error: String? = null,
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val loggedInUser: User? = null
)

class LoginViewModel(
    private val repository: DataraRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    fun submit() {
        val current = _uiState.value
        val validationError = validate(current.email, current.password)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }
        login(current.email, current.password)
    }

    fun loginAsDemo() {
        _uiState.update { it.copy(email = DEMO_EMAIL, password = DEMO_PASSWORD, error = null) }
        login(DEMO_EMAIL, DEMO_PASSWORD)
    }

    fun loginAsDemoNakes() {
        _uiState.update { it.copy(email = DEMO_NAKES_EMAIL, password = DEMO_PASSWORD, error = null) }
        login(DEMO_NAKES_EMAIL, DEMO_PASSWORD)
    }

    fun consumeSuccess() {
        _uiState.update { it.copy(isSuccess = false, loggedInUser = null) }
    }

    private fun login(email: String, password: String) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            repository.login(email.trim(), password)
                .onSuccess { user ->
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            isSuccess = true,
                            loggedInUser = user
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            error = throwable.message ?: "Gagal masuk mode demonstrasi."
                        )
                    }
                }
        }
    }

    private fun validate(email: String, password: String): String? {
        val trimmed = email.trim()
        if (!trimmed.contains("@") || !trimmed.substringAfter("@").contains(".")) {
            return "Masukkan email simulasi yang valid."
        }
        if (password.length < 4) {
            return "Kata sandi minimal 4 karakter (demonstrasi)."
        }
        return null
    }

    companion object {
        fun factory(repository: DataraRepository) = viewModelFactory {
            initializer { LoginViewModel(repository) }
        }
    }
}
