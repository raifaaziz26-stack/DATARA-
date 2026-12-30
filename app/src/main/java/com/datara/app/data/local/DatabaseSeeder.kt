package com.datara.app.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.datara.app.data.sample.SampleData

/**
 * Mengisi database Room dengan data simulasi fiktif saat database pertama kali dibuat.
 * Data berasal dari SampleData agar isi prototipe tetap konsisten.
 */
object DatabaseSeeder {

    fun seed(db: SupportSQLiteDatabase) {
        SampleData.users.forEach { user ->
            insert(
                db = db,
                table = "users",
                values = ContentValues().apply {
                    put("userId", user.userId)
                    put("nama", user.nama)
                    put("email", user.email)
                    put("role", user.role)
                }
            )
        }

        val patient = SampleData.patient
        insert(
            db = db,
            table = "patients",
            values = ContentValues().apply {
                put("patientId", patient.patientId)
                put("userId", patient.userId)
                    put("tanggalLahir", patient.tanggalLahir)
                    put("alamat", patient.alamat)
                    put("alergi", patient.alergi)
                    put("kondisiKhusus", patient.kondisiKhusus)
                }
        )

        SampleData.facilities.forEach { facility ->
            insert(
                db = db,
                table = "facilities",
                values = ContentValues().apply {
                    put("facilityId", facility.facilityId)
                    put("namaFasilitas", facility.namaFasilitas)
                    put("jenisFasilitas", facility.jenisFasilitas)
                    put("lokasi", facility.lokasi)
                }
            )
        }

        SampleData.visits.forEach { visit ->
            insert(
                db = db,
                table = "medical_visits",
                values = ContentValues().apply {
                    put("visitId", visit.visitId)
                    put("patientId", visit.patientId)
                    put("facilityId", visit.facilityId)
                    put("tanggal", visit.tanggal)
                    put("ringkasan", visit.ringkasan)
                    val createdBy = visit.createdByNakesId
                    if (createdBy == null) {
                        putNull("createdByNakesId")
                    } else {
                        put("createdByNakesId", createdBy)
                    }
                }
            )
        }

        SampleData.records.forEach { record ->
            insert(
                db = db,
                table = "medical_records",
                values = ContentValues().apply {
                    put("recordId", record.recordId)
                    put("visitId", record.visitId)
                    put("keluhan", record.keluhan)
                    put("hasilPemeriksaan", record.hasilPemeriksaan)
                    put("catatanDokter", record.catatanDokter)
                }
            )
        }

        SampleData.medications.forEach { medication ->
            insert(
                db = db,
                table = "medications",
                values = ContentValues().apply {
                    put("medicationId", medication.medicationId)
                    put("recordId", medication.recordId)
                    put("namaObat", medication.namaObat)
                    put("dosis", medication.dosis)
                    put("instruksi", medication.instruksi)
                }
            )
        }

        SampleData.consents.forEach { consent ->
            insert(
                db = db,
                table = "data_consents",
                values = ContentValues().apply {
                    put("consentId", consent.consentId)
                    put("patientId", consent.patientId)
                    put("nakesId", consent.nakesId)
                    put("facilityId", consent.facilityId)
                    put("granted", if (consent.granted) 1 else 0)
                    put("updatedAt", consent.updatedAt)
                }
            )
        }
    }

    private fun insert(db: SupportSQLiteDatabase, table: String, values: ContentValues) {
        check(db.insert(table, SQLiteDatabase.CONFLICT_ABORT, values) != -1L) {
            "Gagal mengisi data simulasi ke tabel $table."
        }
    }
}
