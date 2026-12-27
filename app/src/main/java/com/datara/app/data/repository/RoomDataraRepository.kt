package com.datara.app.data.repository

import com.datara.app.data.local.DataraDatabase
import com.datara.app.data.local.entity.toDomain
import com.datara.app.data.model.User
import com.datara.app.data.model.VisitDetail
import com.datara.app.data.model.VisitSummary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Implementasi repository yang membaca data simulasi dari database Room lokal.
 * Hak akses berbasis peran ditegakkan di layer ini.
 */
class RoomDataraRepository(
    database: DataraDatabase
) : DataraRepository {

    private val userDao = database.userDao()
    private val patientDao = database.patientDao()
    private val facilityDao = database.facilityDao()
    private val visitDao = database.medicalVisitDao()
    private val recordDao = database.medicalRecordDao()
    private val medicationDao = database.medicationDao()
    private val consentDao = database.dataConsentDao()

    override suspend fun login(email: String, password: String): Result<User> {
        val user = userDao.findByEmail(email.trim())
        return if (user != null && password.length >= 4) {
            Result.success(user.toDomain())
        } else {
            Result.failure(IllegalArgumentException("Email atau kata sandi simulasi tidak cocok."))
        }
    }

    override suspend fun getUserById(userId: String) = userDao.getById(userId)?.toDomain()

    override suspend fun getDashboardData(actorUserId: String): DashboardData {
        val user = requireRole(actorUserId, "PASIEN")
        val patient = patientDao.getByUserId(user.userId)
            ?: error("Data pasien simulasi tidak ditemukan.")
        return DashboardData(
            user = user,
            patient = patient.toDomain(),
            visits = patientVisits(patient.patientId)
        )
    }

    override suspend fun getVisitSummaries(actorUserId: String): List<VisitSummary> {
        val user = requireRole(actorUserId, "PASIEN")
        val patient = patientDao.getByUserId(user.userId)
            ?: error("Data pasien simulasi tidak ditemukan.")
        return patientVisits(patient.patientId)
    }

    override suspend fun getVisitDetail(actorUserId: String, visitId: String): VisitDetail? {
        val user = getUserById(actorUserId) ?: return null
        val visit = visitDao.getById(visitId) ?: return null

        when (user.role) {
            "PASIEN" -> {
                val patient = patientDao.getByUserId(user.userId) ?: return null
                if (patient.patientId != visit.patientId) return null
            }
            "NAKES" -> {
                val allowed = consentDao.countActiveConsent(
                    nakesId = user.userId,
                    patientId = visit.patientId,
                    facilityId = visit.facilityId
                ) > 0
                if (!allowed) return null
            }
            else -> return null
        }

        val facility = facilityDao.getById(visit.facilityId) ?: return null
        val patient = patientDao.getById(visit.patientId) ?: return null
        val records = recordDao.getByVisitId(visit.visitId)
        val medications = if (records.isEmpty()) {
            emptyList()
        } else {
            medicationDao.getByRecordIds(records.map { it.recordId })
        }
        return VisitDetail(
            visit = visit.toDomain(),
            facility = facility.toDomain(),
            patient = patient.toDomain(),
            records = records.map { it.toDomain() },
            medications = medications.map { it.toDomain() }
        )
    }

    override suspend fun getProfile(actorUserId: String): ProfileData {
        val user = requireUser(actorUserId)
        val patient = patientDao.getByUserId(user.userId)
        return ProfileData(
            user = user,
            patient = patient?.toDomain()
        )
    }

    override suspend fun getNakesDashboard(actorUserId: String): NakesDashboardData {
        val user = requireRole(actorUserId, "NAKES")
        val facilities = facilityDao.getAll().associateBy { it.facilityId }
        val patients = consentDao.getGrantedByNakesId(user.userId).mapNotNull { consent ->
            val patient = patientDao.getById(consent.patientId) ?: return@mapNotNull null
            val patientUser = userDao.getById(patient.userId)?.toDomain() ?: return@mapNotNull null
            val facility = facilities[consent.facilityId] ?: return@mapNotNull null
            val latestVisit = visitDao.getLatestByPatientAndFacility(patient.patientId, facility.facilityId)
                ?.let { VisitSummary(it.toDomain(), facility.toDomain()) }
            ConsentedPatientSummary(
                patient = patient.toDomain(),
                patientUser = patientUser,
                facility = facility.toDomain(),
                consent = consent.toDomain(),
                latestVisit = latestVisit
            )
        }
        return NakesDashboardData(user = user, patients = patients)
    }

    override suspend fun getConsents(actorUserId: String): List<ConsentItem> {
        val user = requireRole(actorUserId, "PASIEN")
        val patient = patientDao.getByUserId(user.userId)
            ?: error("Data pasien simulasi tidak ditemukan.")
        val facilities = facilityDao.getAll().associateBy { it.facilityId }
        return consentDao.getByPatientId(patient.patientId).mapNotNull { consent ->
            val nakes = userDao.getById(consent.nakesId)?.toDomain() ?: return@mapNotNull null
            val facility = facilities[consent.facilityId] ?: return@mapNotNull null
            ConsentItem(
                consent = consent.toDomain(),
                nakes = nakes,
                facility = facility.toDomain()
            )
        }
    }

    override suspend fun setConsent(actorUserId: String, consentId: String, granted: Boolean): Boolean {
        val user = getUserById(actorUserId) ?: return false
        if (user.role != "PASIEN") return false
        val patient = patientDao.getByUserId(user.userId) ?: return false
        val consent = consentDao.getOwned(consentId, patient.patientId) ?: return false
        if (consent.granted == granted) return true
        return consentDao.updateGranted(consentId, granted, todayIso()) > 0
    }

    private suspend fun requireUser(actorUserId: String) =
        getUserById(actorUserId) ?: error("Pengguna simulasi tidak ditemukan.")

    private suspend fun requireRole(actorUserId: String, role: String) =
        requireUser(actorUserId).also { user ->
            if (user.role != role) {
                error("Akses ditolak untuk peran ${user.role}.")
            }
        }

    private suspend fun patientVisits(patientId: String): List<VisitSummary> {
        val facilities = facilityDao.getAll().associateBy { it.facilityId }
        return visitDao.getByPatientIdOrdered(patientId).mapNotNull { visit ->
            val facility = facilities[visit.facilityId] ?: return@mapNotNull null
            VisitSummary(
                visit = visit.toDomain(),
                facility = facility.toDomain()
            )
        }
    }

    private fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
