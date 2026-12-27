package com.datara.app.data.repository

import com.datara.app.data.sample.SampleData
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
}
