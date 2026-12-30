package com.datara.app.data.model

data class User(
    val userId: String,
    val nama: String,
    val email: String,
    val role: String
)

data class Patient(
    val patientId: String,
    val userId: String,
    val tanggalLahir: String,
    val alamat: String,
    val alergi: String? = null,
    val kondisiKhusus: String? = null
)

data class Facility(
    val facilityId: String,
    val namaFasilitas: String,
    val jenisFasilitas: String,
    val lokasi: String
)

data class MedicalVisit(
    val visitId: String,
    val patientId: String,
    val facilityId: String,
    val tanggal: String,
    val ringkasan: String,
    val createdByNakesId: String? = null
)

data class MedicalRecord(
    val recordId: String,
    val visitId: String,
    val keluhan: String,
    val hasilPemeriksaan: String,
    val catatanDokter: String
)

data class Medication(
    val medicationId: String,
    val recordId: String,
    val namaObat: String,
    val dosis: String,
    val instruksi: String
)

data class DataConsent(
    val consentId: String,
    val patientId: String,
    val nakesId: String,
    val facilityId: String,
    val granted: Boolean,
    val updatedAt: String
)

data class VisitSummary(
    val visit: MedicalVisit,
    val facility: Facility
)

data class VisitDetail(
    val visit: MedicalVisit,
    val facility: Facility,
    val patient: Patient,
    val records: List<MedicalRecord>,
    val medications: List<Medication>,
    val createdBy: User? = null
)
