package com.datara.app.viewmodel

import com.datara.app.data.repository.InMemoryDataraRepository
import com.datara.app.data.sample.SampleData
import com.datara.app.ui.state.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConsentViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsAndPersistsConsentToggle() {
        val repository = InMemoryDataraRepository(delayMillis = 0)
        val viewModel = ConsentViewModel(repository, SampleData.user.userId)

        val initial = viewModel.uiState.value
        assertTrue(initial is UiState.Success)
        val initialItems = (initial as UiState.Success).data
        assertEquals(2, initialItems.size)
        assertFalse(initialItems.first { it.consent.consentId == "CON-SIM-02" }.consent.granted)

        viewModel.setGranted("CON-SIM-02", true)

        val updated = viewModel.uiState.value
        assertTrue(updated is UiState.Success)
        assertTrue((updated as UiState.Success).data.first { it.consent.consentId == "CON-SIM-02" }.consent.granted)
        assertNull(viewModel.updatingConsentId.value)
        assertNull(viewModel.actionError.value)
    }

    @Test
    fun nakesCannotReadPatientConsentList() {
        val viewModel = ConsentViewModel(
            InMemoryDataraRepository(delayMillis = 0),
            SampleData.nakesUser.userId
        )

        assertTrue(viewModel.uiState.value is UiState.Error)
    }
}
