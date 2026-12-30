package com.datara.app.data.model

data class MedicationInput(
    val namaObat: String,
    val dosis: String,
    val instruksi: String
)

data class VisitInput(
    val tanggal: String,
    val ringkasan: String,
    val keluhan: String,
    val hasilPemeriksaan: String,
    val catatanDokter: String,
    val obat: MedicationInput? = null
) {
    fun normalized(): VisitInput {
        val normalizedObat = obat?.let { medication ->
            MedicationInput(
                namaObat = medication.namaObat.trim(),
                dosis = medication.dosis.trim(),
                instruksi = medication.instruksi.trim()
            )
        }?.takeUnless { medication ->
            medication.namaObat.isEmpty() &&
                medication.dosis.isEmpty() &&
                medication.instruksi.isEmpty()
        }
        return VisitInput(
            tanggal = tanggal.trim(),
            ringkasan = ringkasan.trim(),
            keluhan = keluhan.trim(),
            hasilPemeriksaan = hasilPemeriksaan.trim(),
            catatanDokter = catatanDokter.trim(),
            obat = normalizedObat
        )
    }
}
