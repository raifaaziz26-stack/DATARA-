package com.datara.app.viewmodel

import com.datara.app.data.repository.InMemoryDataraRepository
import com.datara.app.data.repository.NakesDashboardData
import com.datara.app.data.sample.SampleData
import com.datara.app.ui.state.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NakesDashboardViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun showsOnlyInitiallyConsentedPatient() {
        val viewModel = NakesDashboardViewModel(
            InMemoryDataraRepository(delayMillis = 0),
            SampleData.nakesUser.userId
        )

        val state = viewModel.uiState.value
        assertTrue(state is UiState.Success)
        val data = (state as UiState.Success).data as NakesDashboardData
        assertEquals(1, data.patients.size)
        assertEquals("FAC-SIM-01", data.patients.single().facility.facilityId)
    }

    @Test
    fun patientCannotAccessNakesDashboard() {
        val viewModel = NakesDashboardViewModel(
            InMemoryDataraRepository(delayMillis = 0),
            SampleData.user.userId
        )

        assertTrue(viewModel.uiState.value is UiState.Error)
    }
}
