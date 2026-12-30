package com.datara.app.data.repository

import com.datara.app.data.model.DataConsent
import com.datara.app.data.model.Facility
import com.datara.app.data.model.Patient
import com.datara.app.data.model.User
import com.datara.app.data.model.VisitDetail
import com.datara.app.data.model.VisitInput
import com.datara.app.data.model.VisitSummary

data class DashboardData(
    val user: User,
    val patient: Patient,
    val visits: List<VisitSummary>
)

data class ProfileData(
    val user: User,
    val patient: Patient?
)

data class ConsentItem(
    val consent: DataConsent,
    val nakes: User,
    val facility: Facility
)

data class ConsentedPatientSummary(
    val patient: Patient,
    val patientUser: User,
    val facility: Facility,
    val consent: DataConsent,
    val latestVisit: VisitSummary?
)

data class NakesDashboardData(
    val user: User,
    val patients: List<ConsentedPatientSummary>
)

interface DataraRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun getUserById(userId: String): User?
    suspend fun getDashboardData(actorUserId: String): DashboardData
    suspend fun getVisitSummaries(actorUserId: String): List<VisitSummary>
    suspend fun getVisitDetail(actorUserId: String, visitId: String): VisitDetail?
    suspend fun getProfile(actorUserId: String): ProfileData
    suspend fun getNakesDashboard(actorUserId: String): NakesDashboardData
    suspend fun getNakesVisitSummaries(
        actorUserId: String,
        patientId: String,
        facilityId: String
    ): List<VisitSummary>
    suspend fun getConsents(actorUserId: String): List<ConsentItem>
    suspend fun setConsent(actorUserId: String, consentId: String, granted: Boolean): Boolean
    suspend fun addSimulatedVisit(
        actorUserId: String,
        patientId: String,
        facilityId: String,
        input: VisitInput
    ): Result<String>
    suspend fun updateSimulatedVisit(
        actorUserId: String,
        visitId: String,
        input: VisitInput
    ): Result<Unit>
    suspend fun deleteSimulatedVisit(
        actorUserId: String,
        visitId: String
    ): Result<Unit>
    suspend fun registerPatient(
        nama: String,
        email: String,
        password: String,
        tanggalLahir: String,
        alamat: String
    ): Result<User>
    suspend fun addMedicalRecord(
        actorUserId: String,
        patientId: String,
        facilityId: String,
        keluhan: String,
        hasilPemeriksaan: String,
        catatanDokter: String,
        namaObat: String,
        dosis: String,
        instruksi: String
    ): Result<Boolean>
}
