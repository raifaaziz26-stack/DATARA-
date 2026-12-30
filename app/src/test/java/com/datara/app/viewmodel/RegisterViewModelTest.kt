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
class RegisterViewModelTest {

    private lateinit var repository: InMemoryDataraRepository
    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = InMemoryDataraRepository(delayMillis = 0)
        viewModel = RegisterViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun fillForm(
        nama: String = "Ani Simulasi",
        email: String = "ani.simulasi@datara.demo",
        password: String = "demo",
        tanggalLahir: String = "2000-01-01",
        alamat: String = "Jl. Simulasi No. 1"
    ) {
        viewModel.onNamaChange(nama)
        viewModel.onEmailChange(email)
        viewModel.onPasswordChange(password)
        viewModel.onTanggalLahirChange(tanggalLahir)
        viewModel.onAlamatChange(alamat)
    }

    @Test
    fun invalidEmailIsRejected() {
        fillForm(email = "email-tidak-valid")
        viewModel.submit()

        assertEquals("Masukkan email yang valid.", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun shortPasswordIsRejected() {
        fillForm(password = "123")
        viewModel.submit()

        assertEquals("Kata sandi minimal 4 karakter.", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun blankFieldIsRejected() {
        fillForm(nama = " ")
        viewModel.submit()

        assertEquals("Semua field wajib diisi.", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun validRegistrationSucceedsAndCanLogin() {
        fillForm()
        viewModel.submit()

        assertTrue(viewModel.uiState.value.isSuccess)
        assertFalse(viewModel.uiState.value.isSubmitting)

        val loginResult = kotlinx.coroutines.runBlocking {
            repository.login("ani.simulasi@datara.demo", "demo")
        }
        assertTrue(loginResult.isSuccess)
        assertEquals("PASIEN", loginResult.getOrNull()?.role)
    }

    @Test
    fun duplicateEmailShowsRepositoryError() {
        fillForm(email = "budi.simulasi@datara.demo")
        viewModel.submit()

        assertEquals("Email sudah terdaftar", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isSuccess)
    }
}
