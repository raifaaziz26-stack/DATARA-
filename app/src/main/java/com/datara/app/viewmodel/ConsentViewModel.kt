package com.datara.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.datara.app.data.repository.ConsentItem
import com.datara.app.data.repository.DataraRepository
import com.datara.app.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ConsentViewModel(
    private val repository: DataraRepository,
    private val actorUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<ConsentItem>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<ConsentItem>>> = _uiState.asStateFlow()

    private val _updatingConsentId = MutableStateFlow<String?>(null)
    val updatingConsentId: StateFlow<String?> = _updatingConsentId.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            fetchConsents()
        }
    }

    fun retry() {
        load()
    }

    fun setGranted(consentId: String, granted: Boolean) {
        if (_updatingConsentId.value != null) return
        viewModelScope.launch {
            _updatingConsentId.value = consentId
            _actionError.value = null
            val success = runCatching {
                repository.setConsent(actorUserId, consentId, granted)
            }.getOrElse { false }
            if (success) {
                fetchConsents()
            } else {
                _actionError.value = "Gagal memperbarui persetujuan akses data."
            }
            _updatingConsentId.value = null
        }
    }

    private suspend fun fetchConsents() {
        runCatching { repository.getConsents(actorUserId) }
            .onSuccess { items ->
                _uiState.value = if (items.isEmpty()) UiState.Empty else UiState.Success(items)
            }
            .onFailure {
                _uiState.value = UiState.Error("Gagal memuat persetujuan akses data simulasi.")
            }
    }

    companion object {
        fun factory(repository: DataraRepository, actorUserId: String) = viewModelFactory {
            initializer { ConsentViewModel(repository, actorUserId) }
        }
    }
}
