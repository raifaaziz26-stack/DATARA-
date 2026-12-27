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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun quickPatientLoginSucceeds() {
        val viewModel = LoginViewModel(InMemoryDataraRepository(delayMillis = 0))

        viewModel.loginAsDemo()

        val state = viewModel.uiState.value
        assertTrue(state.isSuccess)
        assertEquals("PASIEN", state.loggedInUser?.role)
    }

    @Test
    fun quickNakesLoginSucceeds() {
        val viewModel = LoginViewModel(InMemoryDataraRepository(delayMillis = 0))

        viewModel.loginAsDemoNakes()

        val state = viewModel.uiState.value
        assertTrue(state.isSuccess)
        assertEquals("NAKES", state.loggedInUser?.role)
    }

    @Test
    fun shortPasswordIsRejectedBeforeRepositoryCall() {
        val viewModel = LoginViewModel(InMemoryDataraRepository(delayMillis = 0))

        viewModel.onPasswordChange("123")
        viewModel.submit()

        assertEquals("Kata sandi minimal 4 karakter (demonstrasi).", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isSuccess)
        assertNull(viewModel.uiState.value.loggedInUser)
    }

    @Test
    fun unknownEmailShowsRepositoryError() {
        val viewModel = LoginViewModel(InMemoryDataraRepository(delayMillis = 0))

        viewModel.onEmailChange("tidak.ada@datara.demo")
        viewModel.onPasswordChange("demo")
        viewModel.submit()

        assertEquals("Email atau kata sandi simulasi tidak cocok.", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isSuccess)
    }
}
