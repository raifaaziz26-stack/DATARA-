package com.datara.app.data.repository

import com.datara.app.data.model.User
import com.datara.app.data.model.VisitDetail
import com.datara.app.data.model.VisitSummary
import com.datara.app.data.sample.SampleData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

class InMemoryDataraRepository(
    private val delayMillis: Long = 250L
) : DataraRepository {

    private val consents = SampleData.consents.toMutableList()

    override suspend fun login(email: String, password: String): Result<User> {
        delay(delayMillis)
        val user = SampleData.users.firstOrNull { it.email.equals(email.trim(), ignoreCase = true) }
        return if (user != null && password.length >= 4) {
            Result.success(user)
        } else {
            Result.failure(IllegalArgumentException("Email atau kata sandi simulasi tidak cocok."))
        }
    }

    override suspend fun getUserById(userId: String): User? {
        delay(delayMillis)
        return user(userId)
    }

    override suspend fun getDashboardData(actorUserId: String): DashboardData {
        delay(delayMillis)
        val user = requireRole(actorUserId, "PASIEN")
        val patient = SampleData.patient.takeIf { it.userId == user.userId }
            ?: error("Data pasien simulasi tidak ditemukan.")
        return DashboardData(
            user = user,
            patient = patient,
            visits = patientVisits(patient.patientId)
        )
    }

    override suspend fun getVisitSummaries(actorUserId: String): List<VisitSummary> {
        delay(delayMillis)
        val user = requireRole(actorUserId, "PASIEN")
        val patient = SampleData.patient.takeIf { it.userId == user.userId }
            ?: error("Data pasien simulasi tidak ditemukan.")
        return patientVisits(patient.patientId)
    }

    override suspend fun getVisitDetail(actorUserId: String, visitId: String): VisitDetail? {
        delay(delayMillis)
        val user = user(actorUserId) ?: return null
        val detail = SampleData.findVisit(visitId) ?: return null
        val allowed = when (user.role) {
            "PASIEN" -> SampleData.patient.userId == user.userId &&
                detail.patient.patientId == SampleData.patient.patientId
            "NAKES" -> consents.any {
                it.nakesId == user.userId &&
                    it.patientId == detail.patient.patientId &&
                    it.facilityId == detail.facility.facilityId &&
                    it.granted
            }
            else -> false
        }
        return detail.takeIf { allowed }
    }

    override suspend fun getProfile(actorUserId: String): ProfileData {
        delay(delayMillis)
        val user = requireUser(actorUserId)
        val patient = SampleData.patient.takeIf { it.userId == user.userId }
        return ProfileData(user = user, patient = patient)
    }

    override suspend fun getNakesDashboard(actorUserId: String): NakesDashboardData {
        delay(delayMillis)
        val user = requireRole(actorUserId, "NAKES")
        val patients = consents
            .filter { it.nakesId == user.userId && it.granted }
            .sortedWith(compareBy({ it.patientId }, { it.facilityId }))
            .mapNotNull { consent ->
                val patient = SampleData.patient.takeIf { it.patientId == consent.patientId }
                    ?: return@mapNotNull null
                val patientUser = user(patient.userId) ?: return@mapNotNull null
                val facility = SampleData.facilities.firstOrNull { it.facilityId == consent.facilityId }
                    ?: return@mapNotNull null
                val latestVisit = SampleData.visitSummaries
                    .filter { it.visit.patientId == patient.patientId && it.facility.facilityId == facility.facilityId }
                    .maxByOrNull { it.visit.tanggal }
                ConsentedPatientSummary(
                    patient = patient,
                    patientUser = patientUser,
                    facility = facility,
                    consent = consent,
                    latestVisit = latestVisit
                )
            }
        return NakesDashboardData(user = user, patients = patients)
    }

    override suspend fun getConsents(actorUserId: String): List<ConsentItem> {
        delay(delayMillis)
        val user = requireRole(actorUserId, "PASIEN")
        val patient = SampleData.patient.takeIf { it.userId == user.userId }
            ?: error("Data pasien simulasi tidak ditemukan.")
        return consents
            .filter { it.patientId == patient.patientId }
            .sortedBy { it.facilityId }
            .mapNotNull { consent ->
                val nakes = user(consent.nakesId) ?: return@mapNotNull null
                val facility = SampleData.facilities.firstOrNull { it.facilityId == consent.facilityId }
                    ?: return@mapNotNull null
                ConsentItem(consent = consent, nakes = nakes, facility = facility)
            }
    }

    override suspend fun setConsent(actorUserId: String, consentId: String, granted: Boolean): Boolean {
        delay(delayMillis)
        val user = user(actorUserId) ?: return false
        if (user.role != "PASIEN") return false
        val patient = SampleData.patient.takeIf { it.userId == user.userId } ?: return false
        val index = consents.indexOfFirst { it.consentId == consentId && it.patientId == patient.patientId }
        if (index < 0) return false
        val current = consents[index]
        if (current.granted != granted) {
            consents[index] = current.copy(
                granted = granted,
                updatedAt = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            )
        }
        return true
    }

    private fun user(userId: String): User? = SampleData.users.firstOrNull { it.userId == userId }

    private fun requireUser(userId: String): User =
        user(userId) ?: error("Pengguna simulasi tidak ditemukan.")

    private fun requireRole(userId: String, role: String): User =
        requireUser(userId).also { user ->
            if (user.role != role) error("Akses ditolak untuk peran ${user.role}.")
        }

    private fun patientVisits(patientId: String): List<VisitSummary> =
        SampleData.visitSummaries.filter { it.visit.patientId == patientId }
}
