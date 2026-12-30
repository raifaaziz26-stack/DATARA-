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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NakesVisitsViewModelTest {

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
    fun loadsVisitsForConsentedFacilityAndRefreshes() {
        val repository = InMemoryDataraRepository(delayMillis = 0)
        val viewModel = NakesVisitsViewModel(
            repository,
            nakesId,
            "PAT-SIM-01",
            "FAC-SIM-01"
        )

        val initial = viewModel.successData()
        assertEquals("FAC-SIM-01", initial.facility.facilityId)
        assertEquals(1, initial.visits.size)

        runBlocking {
            repository.addSimulatedVisit(
                actorUserId = nakesId,
                patientId = "PAT-SIM-01",
                facilityId = "FAC-SIM-01",
                input = VisitInput(
                    tanggal = VisitInputValidator.todayIso(),
                    ringkasan = "Kunjungan tambahan simulasi",
                    keluhan = "Keluhan simulasi",
                    hasilPemeriksaan = "Hasil simulasi",
                    catatanDokter = "Catatan simulasi",
                    obat = null
                )
            ).getOrThrow()
        }
        viewModel.refresh()

        val refreshed = viewModel.successData()
        assertEquals(2, refreshed.visits.size)
        assertTrue(refreshed.visits.any { it.visit.ringkasan == "Kunjungan tambahan simulasi" })
    }

    @Test
    fun unconsentedFacilityShowsError() {
        val viewModel = NakesVisitsViewModel(
            InMemoryDataraRepository(delayMillis = 0),
            nakesId,
            "PAT-SIM-01",
            "FAC-SIM-02"
        )

        assertTrue(viewModel.uiState.value is UiState.Error)
    }

    private fun NakesVisitsViewModel.successData(): NakesVisitsData {
        val state = uiState.value
        assertTrue(state is UiState.Success)
        return (state as UiState.Success<NakesVisitsData>).data
    }
}
