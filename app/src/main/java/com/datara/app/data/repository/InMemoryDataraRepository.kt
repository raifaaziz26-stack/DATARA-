package com.datara.app.data.repository

import com.datara.app.data.model.DataConsent
import com.datara.app.data.model.MedicalRecord
import com.datara.app.data.model.MedicalVisit
import com.datara.app.data.model.Medication
import com.datara.app.data.model.Patient
import com.datara.app.data.model.User
import com.datara.app.data.model.VisitDetail
import com.datara.app.data.model.VisitInput
import com.datara.app.data.model.VisitSummary
import com.datara.app.data.sample.SampleData
import com.datara.app.data.validation.VisitInputValidator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.delay

class InMemoryDataraRepository(
    private val delayMillis: Long = 250L
) : DataraRepository {

    private val users = SampleData.users.toMutableList()
    private val patients = listOf(SampleData.patient).toMutableList()
    private val consents = SampleData.consents.toMutableList()
    private val visits = SampleData.visits.toMutableList()
    private val records = SampleData.records.toMutableList()
    private val medications = SampleData.medications.toMutableList()

    override suspend fun login(email: String, password: String): Result<User> {
        delay(delayMillis)
        val user = users.firstOrNull { it.email.equals(email.trim(), ignoreCase = true) }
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
        val patient = patients.firstOrNull { it.userId == user.userId }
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
        val patient = patients.firstOrNull { it.userId == user.userId }
            ?: error("Data pasien simulasi tidak ditemukan.")
        return patientVisits(patient.patientId)
    }

    override suspend fun getVisitDetail(actorUserId: String, visitId: String): VisitDetail? {
        delay(delayMillis)
        val user = user(actorUserId) ?: return null
        val visit = visits.firstOrNull { it.visitId == visitId } ?: return null
        val allowed = when (user.role) {
            "PASIEN" -> patients.any { it.userId == user.userId && it.patientId == visit.patientId }
            "NAKES" -> consents.any {
                it.nakesId == user.userId &&
                    it.patientId == visit.patientId &&
                    it.facilityId == visit.facilityId &&
                    it.granted
            }
            else -> false
        }
        if (!allowed) return null
        val facility = SampleData.facilities.firstOrNull { it.facilityId == visit.facilityId }
            ?: return null
        val patient = patients.firstOrNull { it.patientId == visit.patientId }
            ?: return null
        val visitRecords = records.filter { it.visitId == visit.visitId }
        val recordIds = visitRecords.map { it.recordId }.toSet()
        return VisitDetail(
            visit = visit,
            facility = facility,
            patient = patient,
            records = visitRecords,
            medications = medications.filter { it.recordId in recordIds },
            createdBy = visit.createdByNakesId?.let { user(it) }
        )
    }

    override suspend fun getProfile(actorUserId: String): ProfileData {
        delay(delayMillis)
        val user = requireUser(actorUserId)
        val patient = patients.firstOrNull { it.userId == user.userId }
        return ProfileData(user = user, patient = patient)
    }

    override suspend fun getNakesDashboard(actorUserId: String): NakesDashboardData {
        delay(delayMillis)
        val user = requireRole(actorUserId, "NAKES")
        val patients = consents
            .filter { it.nakesId == user.userId && it.granted }
            .sortedWith(compareBy({ it.patientId }, { it.facilityId }))
            .mapNotNull { consent ->
                val patient = patients.firstOrNull { it.patientId == consent.patientId }
                    ?: return@mapNotNull null
                val patientUser = user(patient.userId) ?: return@mapNotNull null
                val facility = SampleData.facilities.firstOrNull { it.facilityId == consent.facilityId }
                    ?: return@mapNotNull null
                val latestVisit = patientVisitsForFacility(patient.patientId, facility.facilityId)
                    .firstOrNull()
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

    override suspend fun getNakesVisitSummaries(
        actorUserId: String,
        patientId: String,
        facilityId: String
    ): List<VisitSummary> {
        delay(delayMillis)
        val user = requireRole(actorUserId, "NAKES")
        requireActiveConsent(user.userId, patientId, facilityId)
        if (SampleData.facilities.none { it.facilityId == facilityId }) {
            error("Fasilitas simulasi tidak ditemukan.")
        }
        return patientVisitsForFacility(patientId, facilityId)
    }

    override suspend fun getConsents(actorUserId: String): List<ConsentItem> {
        delay(delayMillis)
        val user = requireRole(actorUserId, "PASIEN")
        val patient = patients.firstOrNull { it.userId == user.userId }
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
        val patient = patients.firstOrNull { it.userId == user.userId } ?: return false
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

    override suspend fun addSimulatedVisit(
        actorUserId: String,
        patientId: String,
        facilityId: String,
        input: VisitInput
    ): Result<String> {
        delay(delayMillis)
        return runCatching {
            val user = requireRole(actorUserId, "NAKES")
            val (normalized, errors) = VisitInputValidator.normalizeAndValidate(input)
            errors.firstMessage()?.let { throw IllegalArgumentException(it) }
            if (patients.none { it.patientId == patientId }) {
                error("Data pasien simulasi tidak ditemukan.")
            }
            if (SampleData.facilities.none { it.facilityId == facilityId }) {
                error("Fasilitas simulasi tidak ditemukan.")
            }
            requireActiveConsent(user.userId, patientId, facilityId)

            val visitId = newId("VIS-SIM")
            val recordId = newId("REC-SIM")
            visits.add(
                MedicalVisit(
                    visitId = visitId,
                    patientId = patientId,
                    facilityId = facilityId,
                    tanggal = normalized.tanggal,
                    ringkasan = normalized.ringkasan,
                    createdByNakesId = user.userId
                )
            )
            records.add(
                MedicalRecord(
                    recordId = recordId,
                    visitId = visitId,
                    keluhan = normalized.keluhan,
                    hasilPemeriksaan = normalized.hasilPemeriksaan,
                    catatanDokter = normalized.catatanDokter
                )
            )
            normalized.obat?.let { obat ->
                medications.add(
                    Medication(
                        medicationId = newId("MED-SIM"),
                        recordId = recordId,
                        namaObat = obat.namaObat,
                        dosis = obat.dosis,
                        instruksi = obat.instruksi
                    )
                )
            }
            visitId
        }
    }

    override suspend fun updateSimulatedVisit(
        actorUserId: String,
        visitId: String,
        input: VisitInput
    ): Result<Unit> {
        delay(delayMillis)
        return runCatching {
            val user = requireRole(actorUserId, "NAKES")
            val (normalized, errors) = VisitInputValidator.normalizeAndValidate(input)
            errors.firstMessage()?.let { throw IllegalArgumentException(it) }
            val visitIndex = visits.indexOfFirst { it.visitId == visitId }
            if (visitIndex < 0) error("Kunjungan simulasi tidak ditemukan.")
            val visit = visits[visitIndex]
            requireEditableVisit(user.userId, visit)

            visits[visitIndex] = visit.copy(
                tanggal = normalized.tanggal,
                ringkasan = normalized.ringkasan
            )
            val recordIndex = records.indexOfFirst { it.visitId == visitId }
            val recordId = records.getOrNull(recordIndex)?.recordId ?: newId("REC-SIM")
            val updatedRecord = MedicalRecord(
                recordId = recordId,
                visitId = visitId,
                keluhan = normalized.keluhan,
                hasilPemeriksaan = normalized.hasilPemeriksaan,
                catatanDokter = normalized.catatanDokter
            )
            if (recordIndex >= 0) {
                records[recordIndex] = updatedRecord
            } else {
                records.add(updatedRecord)
            }
            medications.removeAll { it.recordId == recordId }
            normalized.obat?.let { obat ->
                medications.add(
                    Medication(
                        medicationId = newId("MED-SIM"),
                        recordId = recordId,
                        namaObat = obat.namaObat,
                        dosis = obat.dosis,
                        instruksi = obat.instruksi
                    )
                )
            }
        }
    }

    override suspend fun deleteSimulatedVisit(
        actorUserId: String,
        visitId: String
    ): Result<Unit> {
        delay(delayMillis)
        return runCatching {
            val user = requireRole(actorUserId, "NAKES")
            val visit = visits.firstOrNull { it.visitId == visitId }
                ?: error("Kunjungan simulasi tidak ditemukan.")
            requireEditableVisit(user.userId, visit)
            val recordIds = records.filter { it.visitId == visitId }.map { it.recordId }.toSet()
            visits.removeAll { it.visitId == visitId }
            records.removeAll { it.visitId == visitId }
            medications.removeAll { it.recordId in recordIds }
        }
    }

    override suspend fun registerPatient(
        nama: String,
        email: String,
        password: String,
        tanggalLahir: String,
        alamat: String
    ): Result<User> {
        delay(delayMillis)
        return runCatching {
            val trimmedNama = nama.trim()
            val trimmedEmail = email.trim()
            val trimmedLahir = tanggalLahir.trim()
            val trimmedAlamat = alamat.trim()
            if (trimmedNama.isEmpty() || trimmedEmail.isEmpty() ||
                trimmedLahir.isEmpty() || trimmedAlamat.isEmpty()
            ) {
                throw IllegalArgumentException("Semua field wajib diisi.")
            }
            if (!trimmedEmail.contains("@") || !trimmedEmail.substringAfter("@").contains(".")) {
                throw IllegalArgumentException("Masukkan email yang valid.")
            }
            if (password.length < 4) {
                throw IllegalArgumentException("Kata sandi minimal 4 karakter.")
            }
            if (users.any { it.email.equals(trimmedEmail, ignoreCase = true) }) {
                throw IllegalArgumentException("Email sudah terdaftar")
            }
            val newUser = User(
                userId = newId("USR-SIM"),
                nama = trimmedNama,
                email = trimmedEmail,
                role = "PASIEN"
            )
            val newPatient = Patient(
                patientId = newId("PAT-SIM"),
                userId = newUser.userId,
                tanggalLahir = trimmedLahir,
                alamat = trimmedAlamat
            )
            users.add(newUser)
            patients.add(newPatient)
            if (users.any { it.userId == "USR-SIM-02" } &&
                SampleData.facilities.any { it.facilityId == "FAC-SIM-01" }
            ) {
                consents.add(
                    DataConsent(
                        consentId = newId("CON-SIM"),
                        patientId = newPatient.patientId,
                        nakesId = "USR-SIM-02",
                        facilityId = "FAC-SIM-01",
                        granted = true,
                        updatedAt = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                    )
                )
            }
            newUser
        }
    }

    override suspend fun addMedicalRecord(
        actorUserId: String,
        patientId: String,
        facilityId: String,
        keluhan: String,
        hasilPemeriksaan: String,
        catatanDokter: String,
        namaObat: String,
        dosis: String,
        instruksi: String
    ): Result<Boolean> {
        delay(delayMillis)
        return runCatching {
            val user = requireRole(actorUserId, "NAKES")
            val allowed = consents.any {
                it.nakesId == user.userId &&
                    it.patientId == patientId &&
                    it.facilityId == facilityId &&
                    it.granted
            }
            if (!allowed) throw IllegalArgumentException("Izin akses data tidak aktif")
            val keluhanValue = keluhan.trim()
            val hasilValue = hasilPemeriksaan.trim()
            val catatanValue = catatanDokter.trim()
            if (keluhanValue.isEmpty()) throw IllegalArgumentException("Keluhan wajib diisi.")
            if (hasilValue.isEmpty()) throw IllegalArgumentException("Hasil pemeriksaan wajib diisi.")
            if (catatanValue.isEmpty()) throw IllegalArgumentException("Catatan dokter wajib diisi.")
            val obatName = namaObat.trim()
            val dosisValue = dosis.trim()
            val instruksiValue = instruksi.trim()
            val hasMedication = obatName.isNotEmpty() || dosisValue.isNotEmpty() || instruksiValue.isNotEmpty()
            if (hasMedication && (obatName.isEmpty() || dosisValue.isEmpty() || instruksiValue.isEmpty())) {
                throw IllegalArgumentException(
                    "Lengkapi nama obat, dosis, dan instruksi atau kosongkan semuanya."
                )
            }
            if (patients.none { it.patientId == patientId }) {
                error("Data pasien simulasi tidak ditemukan.")
            }
            if (SampleData.facilities.none { it.facilityId == facilityId }) {
                error("Fasilitas simulasi tidak ditemukan.")
            }
            val visitId = newId("VIS-SIM")
            val recordId = newId("REC-SIM")
            visits.add(
                MedicalVisit(
                    visitId = visitId,
                    patientId = patientId,
                    facilityId = facilityId,
                    tanggal = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
                    ringkasan = keluhanValue.take(300),
                    createdByNakesId = user.userId
                )
            )
            records.add(
                MedicalRecord(
                    recordId = recordId,
                    visitId = visitId,
                    keluhan = keluhanValue,
                    hasilPemeriksaan = hasilValue,
                    catatanDokter = catatanValue
                )
            )
            if (hasMedication) {
                medications.add(
                    Medication(
                        medicationId = newId("MED-SIM"),
                        recordId = recordId,
                        namaObat = obatName,
                        dosis = dosisValue,
                        instruksi = instruksiValue
                    )
                )
            }
            true
        }
    }

    private fun user(userId: String): User? = users.firstOrNull { it.userId == userId }

    private fun requireUser(userId: String): User =
        user(userId) ?: error("Pengguna simulasi tidak ditemukan.")

    private fun requireRole(userId: String, role: String): User =
        requireUser(userId).also { user ->
            if (user.role != role) error("Akses ditolak untuk peran ${user.role}.")
        }

    private fun requireActiveConsent(nakesId: String, patientId: String, facilityId: String) {
        val allowed = consents.any {
            it.nakesId == nakesId &&
                it.patientId == patientId &&
                it.facilityId == facilityId &&
                it.granted
        }
        if (!allowed) {
            error("Persetujuan akses data pasien tidak aktif untuk fasilitas ini.")
        }
    }

    private fun requireEditableVisit(nakesId: String, visit: MedicalVisit) {
        requireActiveConsent(
            nakesId = nakesId,
            patientId = visit.patientId,
            facilityId = visit.facilityId
        )
        if (visit.createdByNakesId != nakesId) {
            error("Kunjungan ini tidak dapat diubah karena bukan dibuat oleh tenaga kesehatan ini.")
        }
    }

    private fun patientVisits(patientId: String): List<VisitSummary> {
        val facilities = SampleData.facilities.associateBy { it.facilityId }
        return visits
            .filter { it.patientId == patientId }
            .sortedWith(compareByDescending<MedicalVisit> { it.tanggal }.thenByDescending { it.visitId })
            .mapNotNull { visit ->
                val facility = facilities[visit.facilityId] ?: return@mapNotNull null
                VisitSummary(visit = visit, facility = facility)
            }
    }

    private fun patientVisitsForFacility(patientId: String, facilityId: String): List<VisitSummary> {
        val facility = SampleData.facilities.firstOrNull { it.facilityId == facilityId }
            ?: return emptyList()
        return visits
            .filter { it.patientId == patientId && it.facilityId == facilityId }
            .sortedWith(compareByDescending<MedicalVisit> { it.tanggal }.thenByDescending { it.visitId })
            .map { VisitSummary(visit = it, facility = facility) }
    }

    private fun newId(prefix: String): String =
        "$prefix-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(8)}"
}
