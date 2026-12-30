package com.datara.app.data.repository

import com.datara.app.data.local.DataraDatabase
import com.datara.app.data.local.entity.DataConsentEntity
import com.datara.app.data.local.entity.MedicalRecordEntity
import com.datara.app.data.local.entity.MedicalVisitEntity
import com.datara.app.data.local.entity.MedicationEntity
import com.datara.app.data.local.entity.PatientEntity
import com.datara.app.data.local.entity.UserEntity
import com.datara.app.data.local.entity.toDomain
import com.datara.app.data.model.User
import com.datara.app.data.model.VisitDetail
import com.datara.app.data.model.VisitInput
import com.datara.app.data.model.VisitSummary
import com.datara.app.data.validation.VisitInputValidator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import androidx.room.withTransaction

/**
 * Implementasi repository yang membaca dan menyimpan data simulasi di database Room lokal.
 * Hak akses berbasis peran ditegakkan di layer ini.
 */
class RoomDataraRepository(
    private val database: DataraDatabase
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
        val createdBy = visit.createdByNakesId?.let { userDao.getById(it)?.toDomain() }
        return VisitDetail(
            visit = visit.toDomain(),
            facility = facility.toDomain(),
            patient = patient.toDomain(),
            records = records.map { it.toDomain() },
            medications = medications.map { it.toDomain() },
            createdBy = createdBy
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

    override suspend fun getNakesVisitSummaries(
        actorUserId: String,
        patientId: String,
        facilityId: String
    ): List<VisitSummary> {
        val user = requireRole(actorUserId, "NAKES")
        requireActiveConsent(user.userId, patientId, facilityId)
        val facility = facilityDao.getById(facilityId)
            ?: error("Fasilitas simulasi tidak ditemukan.")
        return visitDao.getByPatientIdAndFacilityOrdered(patientId, facilityId).map { visit ->
            VisitSummary(
                visit = visit.toDomain(),
                facility = facility.toDomain()
            )
        }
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

    override suspend fun addSimulatedVisit(
        actorUserId: String,
        patientId: String,
        facilityId: String,
        input: VisitInput
    ): Result<String> = runCatching {
        val user = requireRole(actorUserId, "NAKES")
        val (normalized, errors) = VisitInputValidator.normalizeAndValidate(input)
        errors.firstMessage()?.let { throw IllegalArgumentException(it) }
        patientDao.getById(patientId) ?: error("Data pasien simulasi tidak ditemukan.")
        facilityDao.getById(facilityId) ?: error("Fasilitas simulasi tidak ditemukan.")
        requireActiveConsent(user.userId, patientId, facilityId)

        val visitId = newId("VIS-SIM")
        val recordId = newId("REC-SIM")
        val medicationId = normalized.obat?.let { newId("MED-SIM") }

        database.withTransaction {
            visitDao.insertAll(
                listOf(
                    MedicalVisitEntity(
                        visitId = visitId,
                        patientId = patientId,
                        facilityId = facilityId,
                        tanggal = normalized.tanggal,
                        ringkasan = normalized.ringkasan,
                        createdByNakesId = user.userId
                    )
                )
            )
            recordDao.insertAll(
                listOf(
                    MedicalRecordEntity(
                        recordId = recordId,
                        visitId = visitId,
                        keluhan = normalized.keluhan,
                        hasilPemeriksaan = normalized.hasilPemeriksaan,
                        catatanDokter = normalized.catatanDokter
                    )
                )
            )
            normalized.obat?.let { obat ->
                medicationDao.insertAll(
                    listOf(
                        MedicationEntity(
                            medicationId = medicationId!!,
                            recordId = recordId,
                            namaObat = obat.namaObat,
                            dosis = obat.dosis,
                            instruksi = obat.instruksi
                        )
                    )
                )
            }
        }
        visitId
    }

    override suspend fun updateSimulatedVisit(
        actorUserId: String,
        visitId: String,
        input: VisitInput
    ): Result<Unit> = runCatching {
        val user = requireRole(actorUserId, "NAKES")
        val (normalized, errors) = VisitInputValidator.normalizeAndValidate(input)
        errors.firstMessage()?.let { throw IllegalArgumentException(it) }
        val visit = visitDao.getById(visitId)
            ?: error("Kunjungan simulasi tidak ditemukan.")
        requireEditableVisit(user.userId, visit)

        database.withTransaction {
            visitDao.update(
                visit.copy(
                    tanggal = normalized.tanggal,
                    ringkasan = normalized.ringkasan
                )
            )
            val existingRecord = recordDao.getByVisitId(visitId).firstOrNull()
            val recordId = existingRecord?.recordId ?: newId("REC-SIM")
            val updatedRecord = MedicalRecordEntity(
                recordId = recordId,
                visitId = visitId,
                keluhan = normalized.keluhan,
                hasilPemeriksaan = normalized.hasilPemeriksaan,
                catatanDokter = normalized.catatanDokter
            )
            if (existingRecord != null) {
                recordDao.update(updatedRecord)
            } else {
                recordDao.insertAll(listOf(updatedRecord))
            }
            medicationDao.deleteByRecordId(recordId)
            normalized.obat?.let { obat ->
                medicationDao.insertAll(
                    listOf(
                        MedicationEntity(
                            medicationId = newId("MED-SIM"),
                            recordId = recordId,
                            namaObat = obat.namaObat,
                            dosis = obat.dosis,
                            instruksi = obat.instruksi
                        )
                    )
                )
            }
        }
    }

    override suspend fun deleteSimulatedVisit(
        actorUserId: String,
        visitId: String
    ): Result<Unit> = runCatching {
        val user = requireRole(actorUserId, "NAKES")
        val visit = visitDao.getById(visitId)
            ?: error("Kunjungan simulasi tidak ditemukan.")
        requireEditableVisit(user.userId, visit)
        database.withTransaction {
            val deleted = visitDao.deleteById(visitId)
            if (deleted == 0) error("Gagal menghapus kunjungan simulasi.")
        }
    }

    override suspend fun registerPatient(
        nama: String,
        email: String,
        password: String,
        tanggalLahir: String,
        alamat: String
    ): Result<User> = runCatching {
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
        if (userDao.findByEmail(trimmedEmail) != null) {
            throw IllegalArgumentException("Email sudah terdaftar")
        }
        val userId = newId("USR-SIM")
        val patientId = newId("PAT-SIM")
        val consentId = newId("CON-SIM")
        val defaultNakes = userDao.getById("USR-SIM-02")
        val defaultFacility = facilityDao.getById("FAC-SIM-01")
        database.withTransaction {
            userDao.insert(
                UserEntity(
                    userId = userId,
                    nama = trimmedNama,
                    email = trimmedEmail,
                    role = "PASIEN"
                )
            )
            patientDao.insert(
                PatientEntity(
                    patientId = patientId,
                    userId = userId,
                    tanggalLahir = trimmedLahir,
                    alamat = trimmedAlamat
                )
            )
            if (defaultNakes != null && defaultFacility != null) {
                consentDao.insert(
                    DataConsentEntity(
                        consentId = consentId,
                        patientId = patientId,
                        nakesId = defaultNakes.userId,
                        facilityId = defaultFacility.facilityId,
                        granted = true,
                        updatedAt = todayIso()
                    )
                )
            }
        }
        User(userId = userId, nama = trimmedNama, email = trimmedEmail, role = "PASIEN")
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
    ): Result<Boolean> = runCatching {
        val user = requireRole(actorUserId, "NAKES")
        val allowed = consentDao.countActiveConsent(
            nakesId = user.userId,
            patientId = patientId,
            facilityId = facilityId
        ) > 0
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
        patientDao.getById(patientId) ?: error("Data pasien simulasi tidak ditemukan.")
        facilityDao.getById(facilityId) ?: error("Fasilitas simulasi tidak ditemukan.")

        val visitId = newId("VIS-SIM")
        val recordId = newId("REC-SIM")
        database.withTransaction {
            visitDao.insert(
                MedicalVisitEntity(
                    visitId = visitId,
                    patientId = patientId,
                    facilityId = facilityId,
                    tanggal = todayIso(),
                    ringkasan = keluhanValue.take(300),
                    createdByNakesId = user.userId
                )
            )
            recordDao.insert(
                MedicalRecordEntity(
                    recordId = recordId,
                    visitId = visitId,
                    keluhan = keluhanValue,
                    hasilPemeriksaan = hasilValue,
                    catatanDokter = catatanValue
                )
            )
            if (hasMedication) {
                medicationDao.insert(
                    MedicationEntity(
                        medicationId = newId("MED-SIM"),
                        recordId = recordId,
                        namaObat = obatName,
                        dosis = dosisValue,
                        instruksi = instruksiValue
                    )
                )
            }
        }
        true
    }

    private suspend fun requireUser(actorUserId: String) =
        getUserById(actorUserId) ?: error("Pengguna simulasi tidak ditemukan.")

    private suspend fun requireRole(actorUserId: String, role: String) =
        requireUser(actorUserId).also { user ->
            if (user.role != role) {
                error("Akses ditolak untuk peran ${user.role}.")
            }
        }

    private suspend fun requireActiveConsent(
        nakesId: String,
        patientId: String,
        facilityId: String
    ) {
        val allowed = consentDao.countActiveConsent(
            nakesId = nakesId,
            patientId = patientId,
            facilityId = facilityId
        ) > 0
        if (!allowed) {
            error("Persetujuan akses data pasien tidak aktif untuk fasilitas ini.")
        }
    }

    private suspend fun requireEditableVisit(nakesId: String, visit: MedicalVisitEntity) {
        requireActiveConsent(
            nakesId = nakesId,
            patientId = visit.patientId,
            facilityId = visit.facilityId
        )
        if (visit.createdByNakesId != nakesId) {
            error("Kunjungan ini tidak dapat diubah karena bukan dibuat oleh tenaga kesehatan ini.")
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

    private fun newId(prefix: String): String =
        "$prefix-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(8)}"

    private fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
