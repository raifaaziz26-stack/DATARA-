package com.datara.app.data.sample

import com.datara.app.data.model.DataConsent
import com.datara.app.data.model.Facility
import com.datara.app.data.model.MedicalRecord
import com.datara.app.data.model.MedicalVisit
import com.datara.app.data.model.Medication
import com.datara.app.data.model.Patient
import com.datara.app.data.model.User
import com.datara.app.data.model.VisitDetail
import com.datara.app.data.model.VisitSummary

object SampleData {

    val user = User(
        userId = "USR-SIM-01",
        nama = "Budi Santoso (Simulasi)",
        email = "budi.simulasi@datara.demo",
        role = "PASIEN"
    )

    val nakesUser = User(
        userId = "USR-SIM-02",
        nama = "dr. Sinta Pratiwi (Simulasi)",
        email = "sinta.nakes@datara.demo",
        role = "NAKES"
    )

    val users: List<User> = listOf(user, nakesUser)

    val patient = Patient(
        patientId = "PAT-SIM-01",
        userId = user.userId,
        tanggalLahir = "1998-05-14",
        alamat = "Jl. Contoh Kesehatan No. 10, Kota Simulasi",
        alergi = "Alergi Obat Penisilin & Antalgin",
        kondisiKhusus = "Riwayat Hipertensi Kronis, Golongan Darah O+"
    )

    val facilities = listOf(
        Facility(
            facilityId = "FAC-SIM-01",
            namaFasilitas = "Puskesmas Harapan Simulasi",
            jenisFasilitas = "Puskesmas",
            lokasi = "Kecamatan Contoh"
        ),
        Facility(
            facilityId = "FAC-SIM-02",
            namaFasilitas = "Klinik Pratama Nusantara Demo",
            jenisFasilitas = "Klinik Pratama",
            lokasi = "Kota Simulasi"
        )
    )

    val visits = listOf(
        MedicalVisit(
            visitId = "VIS-SIM-01",
            patientId = patient.patientId,
            facilityId = "FAC-SIM-01",
            tanggal = "2026-02-10",
            ringkasan = "Pemeriksaan kontrol rutin dan keluhan flu ringan."
        ),
        MedicalVisit(
            visitId = "VIS-SIM-02",
            patientId = patient.patientId,
            facilityId = "FAC-SIM-02",
            tanggal = "2026-01-18",
            ringkasan = "Pemeriksaan tekanan darah berkala."
        )
    )

    val records = listOf(
        MedicalRecord(
            recordId = "REC-SIM-01",
            visitId = "VIS-SIM-01",
            keluhan = "Demam ringan dan batuk selama 2 hari.",
            hasilPemeriksaan = "Suhu 37,6 °C; tekanan darah 120/80 mmHg.",
            catatanDokter = "Istirahat cukup, perbanyak cairan, kembali jika keluhan berlanjut lebih dari 3 hari."
        ),
        MedicalRecord(
            recordId = "REC-SIM-02",
            visitId = "VIS-SIM-02",
            keluhan = "Tidak ada keluhan (kontrol rutin).",
            hasilPemeriksaan = "Tekanan darah 118/76 mmHg; nadi 74 bpm.",
            catatanDokter = "Pertahankan pola makan seimbang dan aktivitas fisik teratur."
        )
    )

    val medications = listOf(
        Medication(
            medicationId = "MED-SIM-01",
            recordId = "REC-SIM-01",
            namaObat = "Paracetamol",
            dosis = "500 mg",
            instruksi = "Bila demam, maksimal 3x sehari sesudah makan (Data Simulasi)."
        )
    )

    val consents: List<DataConsent> = listOf(
        DataConsent(
            consentId = "CON-SIM-01",
            patientId = patient.patientId,
            nakesId = nakesUser.userId,
            facilityId = "FAC-SIM-01",
            granted = true,
            updatedAt = "2026-02-10"
        ),
        DataConsent(
            consentId = "CON-SIM-02",
            patientId = patient.patientId,
            nakesId = nakesUser.userId,
            facilityId = "FAC-SIM-02",
            granted = false,
            updatedAt = "2026-01-18"
        )
    )

    val visitSummaries: List<VisitSummary> = visits.mapNotNull { visit ->
        val facility = facilities.firstOrNull { it.facilityId == visit.facilityId }
            ?: return@mapNotNull null
        VisitSummary(visit = visit, facility = facility)
    }.sortedByDescending { it.visit.tanggal }

    val visitDetails: List<VisitDetail> = visits.mapNotNull { visit ->
        val facility = facilities.firstOrNull { it.facilityId == visit.facilityId }
            ?: return@mapNotNull null
        val visitRecords = records.filter { it.visitId == visit.visitId }
        val recordIds = visitRecords.map { it.recordId }.toSet()
        VisitDetail(
            visit = visit,
            facility = facility,
            patient = patient,
            records = visitRecords,
            medications = medications.filter { it.recordId in recordIds },
            createdBy = null
        )
    }.sortedByDescending { it.visit.tanggal }

    fun findVisit(visitId: String): VisitDetail? =
        visitDetails.firstOrNull { it.visit.visitId == visitId }
}
