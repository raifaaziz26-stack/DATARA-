package com.datara.app.data.repository

import com.datara.app.data.model.MedicationInput
import com.datara.app.data.model.VisitInput
import com.datara.app.data.sample.SampleData
import com.datara.app.data.validation.VisitInputValidator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class InMemoryDataraRepositoryTest {

    private lateinit var repository: InMemoryDataraRepository

    private val patientId = SampleData.user.userId
    private val nakesId = SampleData.nakesUser.userId

    @Before
    fun setUp() {
        repository = InMemoryDataraRepository(delayMillis = 0)
    }

    @Test
    fun accountsCanLoginWithAnyPasswordOfDemoLength() = runBlocking {
        val patient = repository.login("budi.simulasi@datara.demo", "demo")
        val nakes = repository.login("sinta.nakes@datara.demo", "demo")
        val invalid = repository.login("tidak.ada@datara.demo", "demo")

        assertEquals("PASIEN", patient.getOrNull()?.role)
        assertEquals("NAKES", nakes.getOrNull()?.role)
        assertTrue(invalid.isFailure)
    }

    @Test
    fun patientSeesOnlyOwnData() = runBlocking {
        val dashboard = repository.getDashboardData(patientId)
        val profile = repository.getProfile(patientId)

        assertEquals("PAT-SIM-01", dashboard.patient.patientId)
        assertEquals(2, dashboard.visits.size)
        assertNotNull(profile.patient)
        assertTrue(runCatching { repository.getNakesDashboard(patientId) }.isFailure)
    }

    @Test
    fun nakesAccessFollowsConsent() = runBlocking {
        assertEquals(1, repository.getNakesDashboard(nakesId).patients.size)
        assertNotNull(repository.getVisitDetail(nakesId, "VIS-SIM-01"))
        assertNull(repository.getVisitDetail(nakesId, "VIS-SIM-02"))

        assertTrue(repository.setConsent(patientId, "CON-SIM-02", true))
        assertEquals(2, repository.getNakesDashboard(nakesId).patients.size)
        assertNotNull(repository.getVisitDetail(nakesId, "VIS-SIM-02"))

        assertTrue(repository.setConsent(patientId, "CON-SIM-01", false))
        assertNull(repository.getVisitDetail(nakesId, "VIS-SIM-01"))
        assertEquals(
            listOf("FAC-SIM-02"),
            repository.getNakesDashboard(nakesId).patients.map { it.facility.facilityId }
        )
    }

    @Test
    fun nakesCannotChangeConsent() = runBlocking {
        assertFalse(repository.setConsent(nakesId, "CON-SIM-01", false))
        assertTrue(runCatching { repository.getConsents(nakesId) }.isFailure)
    }

    @Test
    fun nakesCanAddEditAndDeleteSimulatedVisit() = runBlocking {
        val input = validInput().copy(
            obat = MedicationInput(
                namaObat = "Paracetamol",
                dosis = "500 mg",
                instruksi = "3x sehari bila perlu"
            )
        )

        val visitId = repository.addSimulatedVisit(
            actorUserId = nakesId,
            patientId = "PAT-SIM-01",
            facilityId = "FAC-SIM-01",
            input = input
        ).getOrThrow()

        val created = repository.getVisitDetail(patientId, visitId)
        assertNotNull(created)
        assertEquals(nakesId, created!!.visit.createdByNakesId)
        assertEquals(nakesId, created.createdBy?.userId)
        assertEquals("Keluhan simulasi", created.records.single().keluhan)
        assertEquals("Paracetamol", created.medications.single().namaObat)
        assertEquals(3, repository.getVisitSummaries(patientId).size)
        assertTrue(
            repository.getNakesVisitSummaries(nakesId, "PAT-SIM-01", "FAC-SIM-01")
                .any { it.visit.visitId == visitId }
        )

        val updated = input.copy(
            ringkasan = "Ringkasan diperbarui",
            hasilPemeriksaan = "Hasil pemeriksaan diperbarui",
            obat = null
        )
        assertTrue(repository.updateSimulatedVisit(nakesId, visitId, updated).isSuccess)
        val edited = repository.getVisitDetail(nakesId, visitId)
        assertNotNull(edited)
        assertEquals("Ringkasan diperbarui", edited!!.visit.ringkasan)
        assertEquals("Hasil pemeriksaan diperbarui", edited.records.single().hasilPemeriksaan)
        assertTrue(edited.medications.isEmpty())

        assertTrue(repository.deleteSimulatedVisit(nakesId, visitId).isSuccess)
        assertNull(repository.getVisitDetail(patientId, visitId))
        assertEquals(2, repository.getVisitSummaries(patientId).size)
    }

    @Test
    fun visitCrudRequiresRoleConsentAndOwnership() = runBlocking {
        val input = validInput()

        assertTrue(repository.addSimulatedVisit(patientId, "PAT-SIM-01", "FAC-SIM-01", input).isFailure)
        assertTrue(repository.addSimulatedVisit("USR-TIDAK-ADA", "PAT-SIM-01", "FAC-SIM-01", input).isFailure)
        assertTrue(repository.addSimulatedVisit(nakesId, "PAT-SIM-01", "FAC-SIM-02", input).isFailure)
        assertTrue(repository.updateSimulatedVisit(nakesId, "VIS-SIM-01", input).isFailure)
        assertTrue(repository.deleteSimulatedVisit(nakesId, "VIS-SIM-01").isFailure)
        assertTrue(
            runCatching {
                repository.getNakesVisitSummaries(nakesId, "PAT-SIM-01", "FAC-SIM-02")
            }.isFailure
        )

        val visitId = repository.addSimulatedVisit(nakesId, "PAT-SIM-01", "FAC-SIM-01", input).getOrThrow()
        assertTrue(repository.setConsent(patientId, "CON-SIM-01", false))
        assertTrue(repository.updateSimulatedVisit(nakesId, visitId, input.copy(ringkasan = "Ubah")).isFailure)
        assertTrue(repository.deleteSimulatedVisit(nakesId, visitId).isFailure)
        assertTrue(
            runCatching {
                repository.getNakesVisitSummaries(nakesId, "PAT-SIM-01", "FAC-SIM-01")
            }.isFailure
        )
    }

    @Test
    fun visitInputValidationRejectsInvalidFields() = runBlocking {
        val blank = VisitInput(
            tanggal = "",
            ringkasan = "",
            keluhan = "",
            hasilPemeriksaan = "",
            catatanDokter = "",
            obat = null
        )
        val blankResult = repository.addSimulatedVisit(nakesId, "PAT-SIM-01", "FAC-SIM-01", blank)
        assertTrue(blankResult.isFailure)
        assertTrue(blankResult.exceptionOrNull()?.message.orEmpty().contains("Tanggal"))

        val futureResult = repository.addSimulatedVisit(
            nakesId,
            "PAT-SIM-01",
            "FAC-SIM-01",
            validInput(tanggal = tomorrowIso())
        )
        assertTrue(futureResult.isFailure)

        val partialMedication = validInput().copy(
            obat = MedicationInput(namaObat = "Obat tanpa dosis", dosis = "", instruksi = "")
        )
        assertTrue(
            repository.addSimulatedVisit(nakesId, "PAT-SIM-01", "FAC-SIM-01", partialMedication).isFailure
        )
        assertEquals(2, repository.getVisitSummaries(patientId).size)
    }

    private fun validInput(tanggal: String = VisitInputValidator.todayIso()) = VisitInput(
        tanggal = tanggal,
        ringkasan = "Kontrol tekanan darah simulasi",
        keluhan = "Keluhan simulasi",
        hasilPemeriksaan = "Hasil pemeriksaan simulasi",
        catatanDokter = "Catatan dokter simulasi",
        obat = null
    )

    private fun tomorrowIso(): String {
        val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        return SimpleDateFormat(VisitInputValidator.DATE_PATTERN, Locale.US).format(tomorrow.time)
    }
}
