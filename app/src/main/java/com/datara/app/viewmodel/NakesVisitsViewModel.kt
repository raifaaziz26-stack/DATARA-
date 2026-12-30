package com.datara.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.datara.app.data.model.Facility
import com.datara.app.data.model.Patient
import com.datara.app.data.model.User
import com.datara.app.data.model.VisitSummary
import com.datara.app.data.repository.DataraRepository
import com.datara.app.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NakesVisitsData(
    val patient: Patient,
    val patientUser: User,
    val facility: Facility,
    val visits: List<VisitSummary>
)

class NakesVisitsViewModel(
    private val repository: DataraRepository,
    private val actorUserId: String,
    private val patientId: String,
    private val facilityId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<NakesVisitsData>>(UiState.Loading)
    val uiState: StateFlow<UiState<NakesVisitsData>> = _uiState.asStateFlow()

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
            val dashboard = repository.getNakesDashboard(actorUserId)
            val summary = dashboard.patients.firstOrNull {
                it.patient.patientId == patientId &&
                    it.facility.facilityId == facilityId
            } ?: error("Persetujuan akses data pasien tidak aktif untuk fasilitas ini.")
            val visits = repository.getNakesVisitSummaries(
                actorUserId = actorUserId,
                patientId = patientId,
                facilityId = facilityId
            )
            _uiState.value = UiState.Success(
                NakesVisitsData(
                    patient = summary.patient,
                    patientUser = summary.patientUser,
                    facility = summary.facility,
                    visits = visits
                )
            )
        } catch (error: Exception) {
            _uiState.value = UiState.Error(
                error.message ?: "Gagal memuat daftar kunjungan simulasi."
            )
        }
    }

    companion object {
        fun factory(
            repository: DataraRepository,
            actorUserId: String,
            patientId: String,
            facilityId: String
        ) = viewModelFactory {
            initializer {
                NakesVisitsViewModel(
                    repository = repository,
                    actorUserId = actorUserId,
                    patientId = patientId,
                    facilityId = facilityId
                )
            }
        }
    }
}
