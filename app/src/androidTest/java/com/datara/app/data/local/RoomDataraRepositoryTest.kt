package com.datara.app.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.datara.app.data.local.entity.UserEntity
import com.datara.app.data.repository.RoomDataraRepository
import com.datara.app.data.sample.SampleData
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomDataraRepositoryTest {

    private lateinit var database: DataraDatabase
    private lateinit var repository: RoomDataraRepository

    private val patientId = SampleData.user.userId
    private val nakesId = SampleData.nakesUser.userId

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, DataraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        DatabaseSeeder.seed(database.openHelper.writableDatabase)
        repository = RoomDataraRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun demoAccountsCanLogin() = runBlocking {
        val patientResult = repository.login("budi.simulasi@datara.demo", "demo")
        val nakesResult = repository.login("sinta.nakes@datara.demo", "demo")

        assertTrue(patientResult.isSuccess)
        assertEquals("PASIEN", patientResult.getOrNull()?.role)
        assertTrue(nakesResult.isSuccess)
        assertEquals("NAKES", nakesResult.getOrNull()?.role)
    }

    @Test
    fun unknownAccountCannotLogin() = runBlocking {
        val result = repository.login("tidak.ada@datara.demo", "demo")

        assertTrue(result.isFailure)
    }

    @Test
    fun dashboardAndProfileExposeSeededData() = runBlocking {
        val dashboard = repository.getDashboardData(patientId)
        val profile = repository.getProfile(patientId)

        assertEquals("PAT-SIM-01", dashboard.patient.patientId)
        assertEquals(2, dashboard.visits.size)
        assertEquals("budi.simulasi@datara.demo", profile.user.email)
        assertNotNull(profile.patient)
    }

    @Test
    fun nakesProfileHasNoPatientRecord() = runBlocking {
        val profile = repository.getProfile(nakesId)

        assertEquals("NAKES", profile.user.role)
        assertNull(profile.patient)
    }

    @Test
    fun visitSummariesAreSortedNewestFirst() = runBlocking {
        val dates = repository.getVisitSummaries(patientId).map { it.visit.tanggal }

        assertEquals(listOf("2026-02-10", "2026-01-18"), dates)
    }

    @Test
    fun visitDetailCombinesRecordsAndMedications() = runBlocking {
        val detail = repository.getVisitDetail(patientId, "VIS-SIM-01")

        assertNotNull(detail)
        assertEquals("FAC-SIM-01", detail!!.facility.facilityId)
        assertEquals("REC-SIM-01", detail.records.single().recordId)
        assertEquals("MED-SIM-01", detail.medications.single().medicationId)
    }

    @Test
    fun visitWithoutPrescriptionHasNoMedications() = runBlocking {
        val detail = repository.getVisitDetail(patientId, "VIS-SIM-02")

        assertNotNull(detail)
        assertTrue(detail!!.medications.isEmpty())
    }

    @Test
    fun unknownVisitReturnsNull() = runBlocking {
        assertNull(repository.getVisitDetail(patientId, "VIS-TIDAK-ADA"))
    }

    @Test
    fun nakesOnlySeesConsentedFacility() = runBlocking {
        val dashboard = repository.getNakesDashboard(nakesId)

        assertEquals(1, dashboard.patients.size)
        assertEquals("FAC-SIM-01", dashboard.patients.single().facility.facilityId)
        assertEquals("VIS-SIM-01", dashboard.patients.single().latestVisit?.visit?.visitId)
        assertNotNull(repository.getVisitDetail(nakesId, "VIS-SIM-01"))
        assertNull(repository.getVisitDetail(nakesId, "VIS-SIM-02"))
    }

    @Test
    fun consentToggleControlsNakesAccess() = runBlocking {
        val consents = repository.getConsents(patientId)
        assertEquals(2, consents.size)

        assertTrue(repository.setConsent(patientId, "CON-SIM-02", true))
        assertNotNull(repository.getVisitDetail(nakesId, "VIS-SIM-02"))
        assertEquals(2, repository.getNakesDashboard(nakesId).patients.size)

        assertTrue(repository.setConsent(patientId, "CON-SIM-01", false))
        assertNull(repository.getVisitDetail(nakesId, "VIS-SIM-01"))
        assertEquals(
            listOf("FAC-SIM-02"),
            repository.getNakesDashboard(nakesId).patients.map { it.facility.facilityId }
        )
    }

    @Test
    fun roleRestrictionsAreEnforced() = runBlocking {
        database.userDao().insert(
            UserEntity("USR-ADMIN", "Admin Simulasi", "admin@datara.demo", "ADMIN")
        )

        assertFalse(repository.setConsent(nakesId, "CON-SIM-01", false))
        assertNull(repository.getVisitDetail("USR-ADMIN", "VIS-SIM-01"))
        assertTrue(runCatching { repository.getDashboardData("USR-ADMIN") }.isFailure)
        assertTrue(runCatching { repository.getNakesDashboard(patientId) }.isFailure)
    }

    @Test
    fun userCrudWorks() = runBlocking {
        val user = UserEntity("USR-TEST", "Pengguna Uji", "crud@datara.demo", "PASIEN")
        database.userDao().insert(user)

        assertEquals("Pengguna Uji", database.userDao().findByEmail("crud@datara.demo")?.nama)

        database.userDao().update(user.copy(nama = "Pengguna Uji Diubah"))
        assertEquals(
            "Pengguna Uji Diubah",
            database.userDao().findByEmail("crud@datara.demo")?.nama
        )

        database.userDao().delete(user.copy(nama = "Pengguna Uji Diubah"))
        assertNull(database.userDao().findByEmail("crud@datara.demo"))
    }
}
