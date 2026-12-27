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

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching { repository.getVisitDetail(actorUserId, visitId) }
                .onSuccess { detail ->
                    _uiState.value = if (detail == null) UiState.Empty else UiState.Success(detail)
                }
                .onFailure {
                    _uiState.value = UiState.Error("Gagal memuat detail kunjungan simulasi. Silakan coba lagi.")
                }
        }
    }

    fun retry() {
        load()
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
