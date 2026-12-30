package com.datara.app.data.local.entity

import com.datara.app.data.model.DataConsent
import com.datara.app.data.model.Facility
import com.datara.app.data.model.MedicalRecord
import com.datara.app.data.model.MedicalVisit
import com.datara.app.data.model.Medication
import com.datara.app.data.model.Patient
import com.datara.app.data.model.User

fun UserEntity.toDomain(): User = User(
    userId = userId,
    nama = nama,
    email = email,
    role = role
)

fun PatientEntity.toDomain(): Patient = Patient(
    patientId = patientId,
    userId = userId,
    tanggalLahir = tanggalLahir,
    alamat = alamat,
    alergi = alergi,
    kondisiKhusus = kondisiKhusus
)

fun FacilityEntity.toDomain(): Facility = Facility(
    facilityId = facilityId,
    namaFasilitas = namaFasilitas,
    jenisFasilitas = jenisFasilitas,
    lokasi = lokasi
)

fun MedicalVisitEntity.toDomain(): MedicalVisit = MedicalVisit(
    visitId = visitId,
    patientId = patientId,
    facilityId = facilityId,
    tanggal = tanggal,
    ringkasan = ringkasan,
    createdByNakesId = createdByNakesId
)

fun MedicalRecordEntity.toDomain(): MedicalRecord = MedicalRecord(
    recordId = recordId,
    visitId = visitId,
    keluhan = keluhan,
    hasilPemeriksaan = hasilPemeriksaan,
    catatanDokter = catatanDokter
)

fun MedicationEntity.toDomain(): Medication = Medication(
    medicationId = medicationId,
    recordId = recordId,
    namaObat = namaObat,
    dosis = dosis,
    instruksi = instruksi
)

fun DataConsentEntity.toDomain(): DataConsent = DataConsent(
    consentId = consentId,
    patientId = patientId,
    nakesId = nakesId,
    facilityId = facilityId,
    granted = granted,
    updatedAt = updatedAt
)
