package com.datara.app.viewmodel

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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VisitDetailViewModelTest {

    private val patientId = SampleData.user.userId
    private val nakesId = SampleData.nakesUser.userId

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun nakesCanDeleteOwnCreatedVisit() {
        val repository = InMemoryDataraRepository(delayMillis = 0)
        val visitId = runBlocking {
            repository.addSimulatedVisit(
                actorUserId = nakesId,
                patientId = "PAT-SIM-01",
                facilityId = "FAC-SIM-01",
                input = VisitInput(
                    tanggal = VisitInputValidator.todayIso(),
                    ringkasan = "Kunjungan baru simulasi",
                    keluhan = "Keluhan simulasi",
                    hasilPemeriksaan = "Hasil simulasi",
                    catatanDokter = "Catatan simulasi",
                    obat = null
                )
            ).getOrThrow()
        }
        val viewModel = VisitDetailViewModel(repository, nakesId, visitId)

        assertTrue(viewModel.uiState.value is UiState.Success)
        assertTrue(viewModel.canManage.value)

        viewModel.deleteVisit()

        assertTrue(viewModel.deleted.value)
        assertFalse(viewModel.canManage.value)
        assertNull(viewModel.actionError.value)
        assertNull(runBlocking { repository.getVisitDetail(nakesId, visitId) })

        viewModel.consumeDeleted()
        assertFalse(viewModel.deleted.value)
    }

    @Test
    fun seededVisitIsReadOnlyForNakesAndPatient() {
        val repository = InMemoryDataraRepository(delayMillis = 0)
        val nakesViewModel = VisitDetailViewModel(repository, nakesId, "VIS-SIM-01")
        assertTrue(nakesViewModel.uiState.value is UiState.Success)
        assertFalse(nakesViewModel.canManage.value)

        nakesViewModel.deleteVisit()
        assertFalse(nakesViewModel.deleted.value)
        assertNotNull(runBlocking { repository.getVisitDetail(nakesId, "VIS-SIM-01") })

        val patientViewModel = VisitDetailViewModel(repository, patientId, "VIS-SIM-01")
        assertTrue(patientViewModel.uiState.value is UiState.Success)
        assertFalse(patientViewModel.canManage.value)
    }

    @Test
    fun nakesWithoutConsentSeesEmptyDetail() {
        val viewModel = VisitDetailViewModel(
            InMemoryDataraRepository(delayMillis = 0),
            nakesId,
            "VIS-SIM-02"
        )

        assertTrue(viewModel.uiState.value is UiState.Empty)
        assertFalse(viewModel.canManage.value)
    }
}
