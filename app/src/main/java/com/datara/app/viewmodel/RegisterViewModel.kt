package com.datara.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.datara.app.data.repository.DataraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val tanggalLahir: String = "",
    val alamat: String = "",
    val error: String? = null,
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false
)

class RegisterViewModel(
    private val repository: DataraRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNamaChange(value: String) = _uiState.update { it.copy(nama = value, error = null) }

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    fun onTanggalLahirChange(value: String) =
        _uiState.update { it.copy(tanggalLahir = value, error = null) }

    fun onAlamatChange(value: String) = _uiState.update { it.copy(alamat = value, error = null) }

    fun submit() {
        val current = _uiState.value
        if (current.isSubmitting || current.isSuccess) return
        validate(current)?.let { message ->
            _uiState.update { it.copy(error = message) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            repository.registerPatient(
                nama = current.nama.trim(),
                email = current.email.trim(),
                password = current.password,
                tanggalLahir = current.tanggalLahir.trim(),
                alamat = current.alamat.trim()
            ).onSuccess {
                _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        error = throwable.message ?: "Gagal mendaftarkan akun pasien."
                    )
                }
            }
        }
    }

    fun consumeSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }

    private fun validate(state: RegisterUiState): String? {
        if (state.nama.isBlank() || state.email.isBlank() || state.password.isBlank() ||
            state.tanggalLahir.isBlank() || state.alamat.isBlank()
        ) {
            return "Semua field wajib diisi."
        }
        val email = state.email.trim()
        if (!email.contains("@") || !email.substringAfter("@").contains(".")) {
            return "Masukkan email yang valid."
        }
        if (state.password.length < 4) {
            return "Kata sandi minimal 4 karakter."
        }
        return null
    }

    companion object {
        fun factory(repository: DataraRepository) = viewModelFactory {
            initializer { RegisterViewModel(repository) }
        }
    }
}
