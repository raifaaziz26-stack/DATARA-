package com.datara.app.viewmodel

import com.datara.app.data.model.MedicationInput
import com.datara.app.data.model.VisitInput
import com.datara.app.data.repository.InMemoryDataraRepository
import com.datara.app.data.sample.SampleData
import com.datara.app.data.validation.VisitInputValidator
import com.datara.app.ui.state.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VisitFormViewModelTest {

    private val patientId = SampleData.user.userId
    private val nakesId = SampleData.nakesUser.userId
    private val patientRecordId = SampleData.patient.patientId

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun addFormLoadsContextAndSavesVisit() {
        val repository = InMemoryDataraRepository(delayMillis = 0)
        val viewModel = VisitFormViewModel(
            repository,
            nakesId,
            VisitFormMode.Add(patientRecordId, "FAC-SIM-01")
        )

        val initial = viewModel.successData()
        assertFalse(initial.context.isEdit)
        assertEquals("Budi Santoso (Simulasi)", initial.context.patientName)
        assertEquals("Puskesmas Harapan Simulasi", initial.context.facilityName)
        assertEquals(VisitInputValidator.todayIso(), initial.tanggal)

        fillRequiredFields(viewModel)
        viewModel.onNamaObatChange("Paracetamol")
        viewModel.onDosisChange("500 mg")
        viewModel.onInstruksiObatChange("3x sehari bila perlu")
        viewModel.submit()

        val afterSubmit = viewModel.successData()
        assertFalse(afterSubmit.isSaving)
        assertNull(afterSubmit.saveError)
        val savedVisitId = afterSubmit.savedVisitId
        assertNotNull(savedVisitId)

        val detail = runBlocking {
            repository.getVisitDetail(nakesId, savedVisitId!!)
        }
        assertNotNull(detail)
        assertEquals(nakesId, detail!!.createdBy?.userId)
        assertEquals("Paracetamol", detail.medications.single().namaObat)

        viewModel.consumeSaved()
        assertNull(viewModel.successData().savedVisitId)
    }

    @Test
    fun validatesRequiredFieldsAndPartialMedication() {
        val repository = InMemoryDataraRepository(delayMillis = 0)
        val viewModel = VisitFormViewModel(
            repository,
            nakesId,
            VisitFormMode.Add(patientRecordId, "FAC-SIM-01")
        )

        viewModel.onTanggalChange("")
        viewModel.submit()

        val emptyState = viewModel.successData()
        assertNotNull(emptyState.errors.tanggal)
        assertNotNull(emptyState.errors.ringkasan)
        assertNotNull(emptyState.errors.keluhan)
        assertNotNull(emptyState.errors.hasilPemeriksaan)
        assertNotNull(emptyState.errors.catatanDokter)
        assertNull(emptyState.savedVisitId)

        viewModel.onTanggalChange(VisitInputValidator.todayIso())
        fillRequiredFields(viewModel)
        viewModel.onNamaObatChange("Hanya nama obat")
        viewModel.submit()

        val partialMedication = viewModel.successData()
        assertNotNull(partialMedication.errors.obat)
        assertNull(partialMedication.savedVisitId)
        assertEquals(2, runBlocking { repository.getVisitSummaries(patientId) }.size)
    }

    @Test
    fun editFormPrefillsAndUpdatesVisit() {
        val repository = InMemoryDataraRepository(delayMillis = 0)
        val visitId = runBlocking {
            repository.addSimulatedVisit(
                actorUserId = nakesId,
                patientId = patientRecordId,
                facilityId = "FAC-SIM-01",
                input = VisitInput(
                    tanggal = VisitInputValidator.todayIso(),
                    ringkasan = "Ringkasan awal",
                    keluhan = "Keluhan awal",
                    hasilPemeriksaan = "Hasil awal",
                    catatanDokter = "Catatan awal",
                    obat = MedicationInput("Paracetamol", "500 mg", "3x sehari")
                )
            ).getOrThrow()
        }
        val viewModel = VisitFormViewModel(
            repository,
            nakesId,
            VisitFormMode.Edit(visitId)
        )

        val initial = viewModel.successData()
        assertTrue(initial.context.isEdit)
        assertEquals("Ringkasan awal", initial.ringkasan)
        assertEquals("Keluhan awal", initial.keluhan)
        assertEquals("Paracetamol", initial.namaObat)

        viewModel.onRingkasanChange("Ringkasan setelah edit")
        viewModel.onNamaObatChange("")
        viewModel.onDosisChange("")
        viewModel.onInstruksiObatChange("")
        viewModel.submit()

        val saved = viewModel.successData()
        assertEquals(visitId, saved.savedVisitId)
        assertNull(saved.saveError)
        val detail = runBlocking { repository.getVisitDetail(nakesId, visitId) }
        assertNotNull(detail)
        assertEquals("Ringkasan setelah edit", detail!!.visit.ringkasan)
        assertTrue(detail.medications.isEmpty())
    }

    @Test
    fun addFormRejectsFacilityWithoutConsent() {
        val viewModel = VisitFormViewModel(
            InMemoryDataraRepository(delayMillis = 0),
            nakesId,
            VisitFormMode.Add(patientRecordId, "FAC-SIM-02")
        )

        assertTrue(viewModel.uiState.value is UiState.Error)
    }

    @Test
    fun editFormRejectsSeededVisit() {
        val viewModel = VisitFormViewModel(
            InMemoryDataraRepository(delayMillis = 0),
            nakesId,
            VisitFormMode.Edit("VIS-SIM-01")
        )

        assertTrue(viewModel.uiState.value is UiState.Error)
    }

    private fun VisitFormViewModel.successData(): VisitFormState {
        val state = uiState.value
        assertTrue(state is UiState.Success)
        return (state as UiState.Success<VisitFormState>).data
    }

    private fun fillRequiredFields(viewModel: VisitFormViewModel) {
        viewModel.onTanggalChange(VisitInputValidator.todayIso())
        viewModel.onRingkasanChange("Kontrol tekanan darah simulasi")
        viewModel.onKeluhanChange("Keluhan simulasi")
        viewModel.onHasilPemeriksaanChange("Hasil pemeriksaan simulasi")
        viewModel.onCatatanDokterChange("Catatan dokter simulasi")
    }
}
