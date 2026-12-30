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

data class PrescriptionTemplate(
    val label: String,
    val namaObat: String,
    val dosis: String,
    val instruksi: String
)

data class ExaminationUiState(
    val patientId: String = "",
    val patientName: String = "",
    val alergi: String? = null,
    val kondisiKhusus: String? = null,
    val facilityId: String = "",
    val facilityName: String = "",
    val keluhan: String = "",
    val hasilPemeriksaan: String = "",
    val catatanDokter: String = "",
    val namaObat: String = "",
    val dosis: String = "",
    val instruksi: String = "",
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val error: String? = null,
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false
)

class ExaminationViewModel(
    private val repository: DataraRepository,
    private val actorUserId: String,
    private val patientId: String,
    private val facilityId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExaminationUiState())
    val uiState: StateFlow<ExaminationUiState> = _uiState.asStateFlow()

    init {
        loadContext()
    }

    fun loadContext() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            runCatching {
                val dashboard = repository.getNakesDashboard(actorUserId)
                val summary = dashboard.patients.firstOrNull {
                    it.patient.patientId == patientId &&
                        it.facility.facilityId == facilityId
                } ?: error("Izin akses data tidak aktif")
                summary
            }.onSuccess { summary ->
                _uiState.update {
                    it.copy(
                        patientId = summary.patient.patientId,
                        patientName = summary.patientUser.nama,
                        alergi = summary.patient.alergi,
                        kondisiKhusus = summary.patient.kondisiKhusus,
                        facilityId = summary.facility.facilityId,
                        facilityName = summary.facility.namaFasilitas,
                        isLoading = false,
                        loadError = null
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadError = throwable.message ?: "Gagal memuat data pasien."
                    )
                }
            }
        }
    }

    fun retry() = loadContext()

    fun onKeluhanChange(value: String) = _uiState.update { it.copy(keluhan = value, error = null) }

    fun onHasilPemeriksaanChange(value: String) =
        _uiState.update { it.copy(hasilPemeriksaan = value, error = null) }

    fun onCatatanDokterChange(value: String) =
        _uiState.update { it.copy(catatanDokter = value, error = null) }

    fun onNamaObatChange(value: String) = _uiState.update { it.copy(namaObat = value, error = null) }

    fun onDosisChange(value: String) = _uiState.update { it.copy(dosis = value, error = null) }

    fun onInstruksiChange(value: String) =
        _uiState.update { it.copy(instruksi = value, error = null) }

    fun applyPrescriptionTemplate(template: PrescriptionTemplate) {
        _uiState.update {
            it.copy(
                namaObat = template.namaObat,
                dosis = template.dosis,
                instruksi = template.instruksi,
                error = null
            )
        }
    }

    fun submit() {
        val current = _uiState.value
        if (current.isLoading || current.isSubmitting || current.isSuccess) return
        validate(current)?.let { message ->
            _uiState.update { it.copy(error = message) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            repository.addMedicalRecord(
                actorUserId = actorUserId,
                patientId = patientId,
                facilityId = facilityId,
                keluhan = current.keluhan.trim(),
                hasilPemeriksaan = current.hasilPemeriksaan.trim(),
                catatanDokter = current.catatanDokter.trim(),
                namaObat = current.namaObat.trim(),
                dosis = current.dosis.trim(),
                instruksi = current.instruksi.trim()
            ).onSuccess {
                _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        error = throwable.message ?: "Gagal menyimpan rekam medis."
                    )
                }
            }
        }
    }

    fun consumeSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }

    private fun validate(state: ExaminationUiState): String? {
        if (state.keluhan.isBlank()) return "Keluhan utama wajib diisi."
        if (state.hasilPemeriksaan.isBlank()) return "Hasil pemeriksaan wajib diisi."
        if (state.catatanDokter.isBlank()) return "Catatan dokter wajib diisi."
        val hasMedication = state.namaObat.isNotBlank() ||
            state.dosis.isNotBlank() ||
            state.instruksi.isNotBlank()
        if (hasMedication &&
            (state.namaObat.isBlank() || state.dosis.isBlank() || state.instruksi.isBlank())
        ) {
            return "Lengkapi nama obat, dosis, dan instruksi atau kosongkan semuanya."
        }
        return null
    }

    companion object {
        val PRESCRIPTION_TEMPLATES = listOf(
            PrescriptionTemplate(
                label = "Paket Demam/Flu",
                namaObat = "Paracetamol",
                dosis = "500 mg",
                instruksi = "3x sehari sesudah makan (Bila Demam)"
            ),
            PrescriptionTemplate(
                label = "Paket Batuk/Pilek",
                namaObat = "CTM + Clysine",
                dosis = "4 mg",
                instruksi = "3x sehari sesudah makan"
            ),
            PrescriptionTemplate(
                label = "Paket Maag/Gastritis",
                namaObat = "Antasida Doen",
                dosis = "500 mg",
                instruksi = "3x sehari 30 menit sebelum makan"
            ),
            PrescriptionTemplate(
                label = "Paket Nyeri/Sakit Kepala",
                namaObat = "Ibuprofen",
                dosis = "400 mg",
                instruksi = "2x sehari sesudah makan"
            )
        )

        fun factory(
            repository: DataraRepository,
            actorUserId: String,
            patientId: String,
            facilityId: String
        ) = viewModelFactory {
            initializer {
                ExaminationViewModel(repository, actorUserId, patientId, facilityId)
            }
        }
    }
}
