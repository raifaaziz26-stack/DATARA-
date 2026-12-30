package com.datara.app.data.local

import com.datara.app.data.local.entity.DataConsentEntity
import com.datara.app.data.local.entity.FacilityEntity
import com.datara.app.data.local.entity.MedicalRecordEntity
import com.datara.app.data.local.entity.MedicalVisitEntity
import com.datara.app.data.local.entity.MedicationEntity
import com.datara.app.data.local.entity.PatientEntity
import com.datara.app.data.local.entity.UserEntity
import com.datara.app.data.local.entity.toDomain
import org.junit.Assert.assertEquals
import org.junit.Test

class EntityMappersTest {

    @Test
    fun userEntityMapsToDomain() {
        val entity = UserEntity("USR-1", "Pasien Uji", "uji@datara.demo", "PASIEN")

        val domain = entity.toDomain()

        assertEquals("USR-1", domain.userId)
        assertEquals("Pasien Uji", domain.nama)
        assertEquals("uji@datara.demo", domain.email)
        assertEquals("PASIEN", domain.role)
    }

    @Test
    fun relatedEntitiesMapToDomain() {
        val patient = PatientEntity(
            "PAT-1",
            "USR-1",
            "2000-01-01",
            "Alamat Uji",
            alergi = "Alergi Uji",
            kondisiKhusus = "Kondisi Uji"
        ).toDomain()
        val facility = FacilityEntity("FAC-1", "Klinik Uji", "Klinik", "Kota Uji").toDomain()
        val visit = MedicalVisitEntity(
            visitId = "VIS-1",
            patientId = "PAT-1",
            facilityId = "FAC-1",
            tanggal = "2026-01-01",
            ringkasan = "Kontrol",
            createdByNakesId = "USR-1"
        ).toDomain()
        val record = MedicalRecordEntity("REC-1", "VIS-1", "Keluhan", "Hasil", "Catatan").toDomain()
        val medication = MedicationEntity("MED-1", "REC-1", "Obat", "500 mg", "3x sehari").toDomain()

        assertEquals("USR-1", patient.userId)
        assertEquals("Alergi Uji", patient.alergi)
        assertEquals("Kondisi Uji", patient.kondisiKhusus)
        assertEquals("FAC-1", visit.facilityId)
        assertEquals("USR-1", visit.createdByNakesId)
        assertEquals("VIS-1", record.visitId)
        assertEquals("REC-1", medication.recordId)
        assertEquals("Klinik Uji", facility.namaFasilitas)
    }

    @Test
    fun consentEntityMapsToDomain() {
        val consent = DataConsentEntity(
            consentId = "CON-1",
            patientId = "PAT-1",
            nakesId = "USR-1",
            facilityId = "FAC-1",
            granted = true,
            updatedAt = "2026-01-02"
        ).toDomain()

        assertEquals("CON-1", consent.consentId)
        assertEquals("PAT-1", consent.patientId)
        assertEquals("USR-1", consent.nakesId)
        assertEquals("FAC-1", consent.facilityId)
        assertEquals(true, consent.granted)
        assertEquals("2026-01-02", consent.updatedAt)
    }
}
