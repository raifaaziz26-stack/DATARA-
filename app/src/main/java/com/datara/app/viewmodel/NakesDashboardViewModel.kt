package com.datara.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.datara.app.data.repository.DataraRepository
import com.datara.app.data.repository.NakesDashboardData
import com.datara.app.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NakesDashboardViewModel(
    private val repository: DataraRepository,
    private val actorUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<NakesDashboardData>>(UiState.Loading)
    val uiState: StateFlow<UiState<NakesDashboardData>> = _uiState.asStateFlow()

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

    private suspend fun fetch() {
        try {
            val data = repository.getNakesDashboard(actorUserId)
            _uiState.value = if (data.patients.isEmpty()) {
                UiState.Empty
            } else {
                UiState.Success(data)
            }
        } catch (error: Exception) {
            _uiState.value = UiState.Error("Gagal memuat daftar pasien berizin. Silakan coba lagi.")
        }
    }

    companion object {
        fun factory(repository: DataraRepository, actorUserId: String) = viewModelFactory {
            initializer { NakesDashboardViewModel(repository, actorUserId) }
        }
    }
}
