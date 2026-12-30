package com.datara.app.viewmodel

import com.datara.app.data.repository.InMemoryDataraRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExaminationViewModelTest {

    private lateinit var repository: InMemoryDataraRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = InMemoryDataraRepository(delayMillis = 0)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(facilityId: String = "FAC-SIM-01") = ExaminationViewModel(
        repository = repository,
        actorUserId = "USR-SIM-02",
        patientId = "PAT-SIM-01",
        facilityId = facilityId
    )

    private fun fillRequired(vm: ExaminationViewModel) {
        vm.onKeluhanChange("Demam dan batuk")
        vm.onHasilPemeriksaanChange("Suhu 38,0 °C; tensi 120/80 mmHg")
        vm.onCatatanDokterChange("Istirahat cukup dan perbanyak cairan")
    }

    @Test
    fun loadsPatientAndFacilityContext() {
        val state = viewModel().uiState.value

        assertFalse(state.isLoading)
        assertEquals("PAT-SIM-01", state.patientId)
        assertEquals("FAC-SIM-01", state.facilityId)
        assertTrue(state.patientName.isNotBlank())
        assertTrue(state.facilityName.isNotBlank())
    }

    @Test
    fun loadsPatientAllergyAndSpecialCondition() {
        val state = viewModel().uiState.value

        assertEquals("Alergi Obat Penisilin & Antalgin", state.alergi)
        assertEquals("Riwayat Hipertensi Kronis, Golongan Darah O+", state.kondisiKhusus)
    }

    @Test
    fun applyingPrescriptionTemplateFillsMedicationFields() {
        val vm = viewModel()
        val template = ExaminationViewModel.PRESCRIPTION_TEMPLATES.first {
            it.label == "Paket Demam/Flu"
        }

        vm.applyPrescriptionTemplate(template)

        val state = vm.uiState.value
        assertEquals("Paracetamol", state.namaObat)
        assertEquals("500 mg", state.dosis)
        assertEquals("3x sehari sesudah makan (Bila Demam)", state.instruksi)

        vm.onDosisChange("250 mg")
        assertEquals("250 mg", vm.uiState.value.dosis)
    }

    @Test
    fun blankRequiredFieldsAreRejected() {
        val vm = viewModel()
        vm.submit()

        assertEquals("Keluhan utama wajib diisi.", vm.uiState.value.error)
        assertFalse(vm.uiState.value.isSuccess)
    }

    @Test
    fun incompleteMedicationIsRejected() {
        val vm = viewModel()
        fillRequired(vm)
        vm.onNamaObatChange("Paracetamol")
        vm.submit()

        assertEquals(
            "Lengkapi nama obat, dosis, dan instruksi atau kosongkan semuanya.",
            vm.uiState.value.error
        )
        assertFalse(vm.uiState.value.isSuccess)
    }

    @Test
    fun validExaminationSavesRecord() {
        val vm = viewModel()
        fillRequired(vm)
        vm.onNamaObatChange("Paracetamol")
        vm.onDosisChange("500 mg")
        vm.onInstruksiChange("3x sehari sesudah makan")
        vm.submit()

        assertTrue(vm.uiState.value.isSuccess)
        assertFalse(vm.uiState.value.isSubmitting)

        val summaries = vm.runBlockingSummaries()
        assertTrue(summaries.isNotEmpty())
        assertTrue(summaries.first().visit.ringkasan.contains("Demam dan batuk"))
    }

    @Test
    fun inactiveConsentShowsError() {
        val vm = viewModel(facilityId = "FAC-SIM-02")
        assertFalse(vm.uiState.value.isLoading)
        assertEquals("Izin akses data tidak aktif", vm.uiState.value.loadError)
    }

    private fun ExaminationViewModel.runBlockingSummaries() =
        kotlinx.coroutines.runBlocking {
            repository.getNakesVisitSummaries("USR-SIM-02", "PAT-SIM-01", "FAC-SIM-01")
        }
}
