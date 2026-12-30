package com.datara.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.datara.app.data.model.MedicationInput
import com.datara.app.data.model.VisitInput
import com.datara.app.data.repository.DataraRepository
import com.datara.app.data.validation.VisitInputErrors
import com.datara.app.data.validation.VisitInputValidator
import com.datara.app.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface VisitFormMode {
    data class Add(val patientId: String, val facilityId: String) : VisitFormMode
    data class Edit(val visitId: String) : VisitFormMode
}

data class VisitFormContext(
    val patientId: String,
    val patientName: String,
    val facilityId: String,
    val facilityName: String,
    val isEdit: Boolean
)

data class VisitFormState(
    val context: VisitFormContext,
    val tanggal: String = "",
    val ringkasan: String = "",
    val keluhan: String = "",
    val hasilPemeriksaan: String = "",
    val catatanDokter: String = "",
    val namaObat: String = "",
    val dosis: String = "",
    val instruksiObat: String = "",
    val errors: VisitInputErrors = VisitInputErrors(),
    val isSaving: Boolean = false,
    val saveError: String? = null,
    val savedVisitId: String? = null
)

class VisitFormViewModel(
    private val repository: DataraRepository,
    private val actorUserId: String,
    private val mode: VisitFormMode
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<VisitFormState>>(UiState.Loading)
    val uiState: StateFlow<UiState<VisitFormState>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching { prepareForm() }
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onFailure { error ->
                    _uiState.value = UiState.Error(
                        error.message ?: "Gagal memuat form kunjungan simulasi."
                    )
                }
        }
    }

    fun retry() {
        load()
    }

    fun onTanggalChange(value: String) = updateForm { state ->
        state.copy(
            tanggal = value,
            errors = state.errors.copy(tanggal = null),
            saveError = null
        )
    }

    fun onRingkasanChange(value: String) = updateForm { state ->
        state.copy(
            ringkasan = value,
            errors = state.errors.copy(ringkasan = null),
            saveError = null
        )
    }

    fun onKeluhanChange(value: String) = updateForm { state ->
        state.copy(
            keluhan = value,
            errors = state.errors.copy(keluhan = null),
            saveError = null
        )
    }

    fun onHasilPemeriksaanChange(value: String) = updateForm { state ->
        state.copy(
            hasilPemeriksaan = value,
            errors = state.errors.copy(hasilPemeriksaan = null),
            saveError = null
        )
    }

    fun onCatatanDokterChange(value: String) = updateForm { state ->
        state.copy(
            catatanDokter = value,
            errors = state.errors.copy(catatanDokter = null),
            saveError = null
        )
    }

    fun onNamaObatChange(value: String) = updateForm { state ->
        state.copy(
            namaObat = value,
            errors = state.errors.copy(obat = null),
            saveError = null
        )
    }

    fun onDosisChange(value: String) = updateForm { state ->
        state.copy(
            dosis = value,
            errors = state.errors.copy(obat = null),
            saveError = null
        )
    }

    fun onInstruksiObatChange(value: String) = updateForm { state ->
        state.copy(
            instruksiObat = value,
            errors = state.errors.copy(obat = null),
            saveError = null
        )
    }

    fun submit() {
        val current = (_uiState.value as? UiState.Success)?.data ?: return
        if (current.isSaving || current.savedVisitId != null) return

        val input = buildInput(current)
        val (normalized, errors) = VisitInputValidator.normalizeAndValidate(input)
        if (errors.hasErrors) {
            _uiState.value = UiState.Success(
                current.copy(
                    tanggal = normalized.tanggal,
                    ringkasan = normalized.ringkasan,
                    keluhan = normalized.keluhan,
                    hasilPemeriksaan = normalized.hasilPemeriksaan,
                    catatanDokter = normalized.catatanDokter,
                    namaObat = normalized.obat?.namaObat.orEmpty(),
                    dosis = normalized.obat?.dosis.orEmpty(),
                    instruksiObat = normalized.obat?.instruksi.orEmpty(),
                    errors = errors,
                    saveError = null
                )
            )
            return
        }

        _uiState.value = UiState.Success(
            current.copy(
                tanggal = normalized.tanggal,
                ringkasan = normalized.ringkasan,
                keluhan = normalized.keluhan,
                hasilPemeriksaan = normalized.hasilPemeriksaan,
                catatanDokter = normalized.catatanDokter,
                namaObat = normalized.obat?.namaObat.orEmpty(),
                dosis = normalized.obat?.dosis.orEmpty(),
                instruksiObat = normalized.obat?.instruksi.orEmpty(),
                errors = VisitInputErrors(),
                isSaving = true,
                saveError = null
            )
        )

        viewModelScope.launch {
            val result = try {
                when (mode) {
                    is VisitFormMode.Add -> repository.addSimulatedVisit(
                        actorUserId = actorUserId,
                        patientId = mode.patientId,
                        facilityId = mode.facilityId,
                        input = normalized
                    )
                    is VisitFormMode.Edit -> repository.updateSimulatedVisit(
                        actorUserId = actorUserId,
                        visitId = mode.visitId,
                        input = normalized
                    ).map { mode.visitId }
                }
            } catch (error: Exception) {
                Result.failure(error)
            }
            result.onSuccess { savedVisitId ->
                updateForm { state ->
                    state.copy(
                        isSaving = false,
                        savedVisitId = savedVisitId,
                        saveError = null
                    )
                }
            }.onFailure { error ->
                updateForm { state ->
                    state.copy(
                        isSaving = false,
                        saveError = error.message
                            ?: "Gagal menyimpan kunjungan simulasi. Silakan coba lagi."
                    )
                }
            }
        }
    }

    fun consumeSaved() = updateForm { state ->
        state.copy(savedVisitId = null)
    }

    private fun updateForm(transform: (VisitFormState) -> VisitFormState) {
        val current = _uiState.value
        if (current is UiState.Success) {
            _uiState.value = UiState.Success(transform(current.data))
        }
    }

    private fun buildInput(state: VisitFormState): VisitInput {
        val hasMedication = state.namaObat.isNotBlank() ||
            state.dosis.isNotBlank() ||
            state.instruksiObat.isNotBlank()
        return VisitInput(
            tanggal = state.tanggal,
            ringkasan = state.ringkasan,
            keluhan = state.keluhan,
            hasilPemeriksaan = state.hasilPemeriksaan,
            catatanDokter = state.catatanDokter,
            obat = if (hasMedication) {
                MedicationInput(
                    namaObat = state.namaObat,
                    dosis = state.dosis,
                    instruksi = state.instruksiObat
                )
            } else {
                null
            }
        )
    }

    private suspend fun prepareForm(): VisitFormState = when (mode) {
        is VisitFormMode.Add -> prepareAddForm(mode)
        is VisitFormMode.Edit -> prepareEditForm(mode)
    }

    private suspend fun prepareAddForm(mode: VisitFormMode.Add): VisitFormState {
        val dashboard = repository.getNakesDashboard(actorUserId)
        val summary = dashboard.patients.firstOrNull {
            it.patient.patientId == mode.patientId &&
                it.facility.facilityId == mode.facilityId
        } ?: error("Persetujuan akses data pasien tidak aktif untuk fasilitas ini.")
        return VisitFormState(
            context = VisitFormContext(
                patientId = summary.patient.patientId,
                patientName = summary.patientUser.nama,
                facilityId = summary.facility.facilityId,
                facilityName = summary.facility.namaFasilitas,
                isEdit = false
            ),
            tanggal = VisitInputValidator.todayIso()
        )
    }

    private suspend fun prepareEditForm(mode: VisitFormMode.Edit): VisitFormState {
        val detail = repository.getVisitDetail(actorUserId, mode.visitId)
            ?: error("Kunjungan simulasi tidak ditemukan atau akses tidak aktif.")
        val actor = repository.getUserById(actorUserId)
            ?: error("Pengguna simulasi tidak ditemukan.")
        if (actor.role != "NAKES") {
            error("Akses ditolak untuk peran ${actor.role}.")
        }
        if (detail.visit.createdByNakesId != actorUserId) {
            error("Kunjungan ini tidak dapat diubah karena bukan dibuat oleh tenaga kesehatan ini.")
        }
        val patientUser = repository.getUserById(detail.patient.userId)
        val record = detail.records.firstOrNull()
        val medication = detail.medications.firstOrNull()
        return VisitFormState(
            context = VisitFormContext(
                patientId = detail.patient.patientId,
                patientName = patientUser?.nama ?: detail.patient.patientId,
                facilityId = detail.facility.facilityId,
                facilityName = detail.facility.namaFasilitas,
                isEdit = true
            ),
            tanggal = detail.visit.tanggal,
            ringkasan = detail.visit.ringkasan,
            keluhan = record?.keluhan.orEmpty(),
            hasilPemeriksaan = record?.hasilPemeriksaan.orEmpty(),
            catatanDokter = record?.catatanDokter.orEmpty(),
            namaObat = medication?.namaObat.orEmpty(),
            dosis = medication?.dosis.orEmpty(),
            instruksiObat = medication?.instruksi.orEmpty()
        )
    }

    companion object {
        fun factory(
            repository: DataraRepository,
            actorUserId: String,
            mode: VisitFormMode
        ) = viewModelFactory {
            initializer { VisitFormViewModel(repository, actorUserId, mode) }
        }
    }
}
