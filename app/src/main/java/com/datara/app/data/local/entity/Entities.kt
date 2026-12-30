package com.datara.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val userId: String,
    val nama: String,
    val email: String,
    val role: String
)

@Entity(
    tableName = "patients",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class PatientEntity(
    @PrimaryKey val patientId: String,
    val userId: String,
    val tanggalLahir: String,
    val alamat: String,
    val alergi: String? = null,
    val kondisiKhusus: String? = null
)

@Entity(tableName = "facilities")
data class FacilityEntity(
    @PrimaryKey val facilityId: String,
    val namaFasilitas: String,
    val jenisFasilitas: String,
    val lokasi: String
)

@Entity(
    tableName = "medical_visits",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["patientId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FacilityEntity::class,
            parentColumns = ["facilityId"],
            childColumns = ["facilityId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("patientId"), Index("facilityId")]
)
data class MedicalVisitEntity(
    @PrimaryKey val visitId: String,
    val patientId: String,
    val facilityId: String,
    val tanggal: String,
    val ringkasan: String,
    val createdByNakesId: String?
)

@Entity(
    tableName = "medical_records",
    foreignKeys = [
        ForeignKey(
            entity = MedicalVisitEntity::class,
            parentColumns = ["visitId"],
            childColumns = ["visitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("visitId")]
)
data class MedicalRecordEntity(
    @PrimaryKey val recordId: String,
    val visitId: String,
    val keluhan: String,
    val hasilPemeriksaan: String,
    val catatanDokter: String
)

@Entity(
    tableName = "data_consents",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["patientId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["nakesId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FacilityEntity::class,
            parentColumns = ["facilityId"],
            childColumns = ["facilityId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("patientId"), Index("nakesId"), Index("facilityId")]
)
data class DataConsentEntity(
    @PrimaryKey val consentId: String,
    val patientId: String,
    val nakesId: String,
    val facilityId: String,
    val granted: Boolean,
    val updatedAt: String
)

@Entity(
    tableName = "medications",
    foreignKeys = [
        ForeignKey(
            entity = MedicalRecordEntity::class,
            parentColumns = ["recordId"],
            childColumns = ["recordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("recordId")]
)
data class MedicationEntity(
    @PrimaryKey val medicationId: String,
    val recordId: String,
    val namaObat: String,
    val dosis: String,
    val instruksi: String
)
