package com.datara.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.datara.app.data.model.VisitDetail
import com.datara.app.data.repository.DataraRepository
import com.datara.app.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VisitDetailViewModel(
    private val repository: DataraRepository,
    private val actorUserId: String,
    private val visitId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<VisitDetail>>(UiState.Loading)
    val uiState: StateFlow<UiState<VisitDetail>> = _uiState.asStateFlow()

    private val _canManage = MutableStateFlow(false)
    val canManage: StateFlow<Boolean> = _canManage.asStateFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _deleted = MutableStateFlow(false)
    val deleted: StateFlow<Boolean> = _deleted.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            fetch()
        }
    }

    fun refresh() {
        if (_uiState.value is UiState.Loading) return
        viewModelScope.launch { fetch() }
    }

    fun retry() {
        load()
    }

    fun deleteVisit() {
        if (_isDeleting.value || !_canManage.value) return
        viewModelScope.launch {
            _isDeleting.value = true
            _actionError.value = null
            val result = try {
                repository.deleteSimulatedVisit(actorUserId, visitId)
            } catch (error: Exception) {
                Result.failure(error)
            }
            result.onSuccess {
                _canManage.value = false
                _deleted.value = true
            }.onFailure { error ->
                _actionError.value = error.message
                    ?: "Gagal menghapus kunjungan simulasi. Silakan coba lagi."
            }
            _isDeleting.value = false
        }
    }

    fun consumeDeleted() {
        _deleted.value = false
    }

    private suspend fun fetch() {
        try {
            val detail = repository.getVisitDetail(actorUserId, visitId)
            if (detail == null) {
                _canManage.value = false
                _uiState.value = UiState.Empty
                return
            }
            val actor = repository.getUserById(actorUserId)
            _canManage.value = actor?.role == "NAKES" &&
                detail.visit.createdByNakesId == actorUserId
            _uiState.value = UiState.Success(detail)
        } catch (error: Exception) {
            _canManage.value = false
            _uiState.value = UiState.Error(
                "Gagal memuat detail kunjungan simulasi. Silakan coba lagi."
            )
        }
    }

    companion object {
        fun factory(
            repository: DataraRepository,
            actorUserId: String,
            visitId: String
        ) = viewModelFactory {
            initializer { VisitDetailViewModel(repository, actorUserId, visitId) }
        }
    }
}
