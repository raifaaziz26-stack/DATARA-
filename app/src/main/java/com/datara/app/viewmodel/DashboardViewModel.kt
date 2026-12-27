package com.datara.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.datara.app.data.repository.DashboardData
import com.datara.app.data.repository.DataraRepository
import com.datara.app.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: DataraRepository,
    private val actorUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<DashboardData>>(UiState.Loading)
    val uiState: StateFlow<UiState<DashboardData>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching { repository.getDashboardData(actorUserId) }
                .onSuccess { data -> _uiState.value = UiState.Success(data) }
                .onFailure {
                    _uiState.value = UiState.Error("Gagal memuat ringkasan simulasi. Silakan coba lagi.")
                }
        }
    }

    fun retry() {
        load()
    }

    companion object {
        fun factory(repository: DataraRepository, actorUserId: String) = viewModelFactory {
            initializer { DashboardViewModel(repository, actorUserId) }
        }
    }
}
