package com.datara.app.data.validation

import com.datara.app.data.model.VisitInput
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VisitInputErrors(
    val tanggal: String? = null,
    val ringkasan: String? = null,
    val keluhan: String? = null,
    val hasilPemeriksaan: String? = null,
    val catatanDokter: String? = null,
    val obat: String? = null
) {
    val hasErrors: Boolean
        get() = tanggal != null ||
            ringkasan != null ||
            keluhan != null ||
            hasilPemeriksaan != null ||
            catatanDokter != null ||
            obat != null

    fun firstMessage(): String? =
        tanggal ?: ringkasan ?: keluhan ?: hasilPemeriksaan ?: catatanDokter ?: obat
}

object VisitInputValidator {

    const val DATE_PATTERN = "yyyy-MM-dd"
    private const val MAX_SUMMARY_LENGTH = 300
    private const val MAX_TEXT_LENGTH = 1000
    private const val MAX_MEDICATION_NAME_LENGTH = 120
    private const val MAX_DOSAGE_LENGTH = 80
    private const val MAX_INSTRUCTION_LENGTH = 500

    fun normalizeAndValidate(input: VisitInput): Pair<VisitInput, VisitInputErrors> {
        val normalized = input.normalized()
        return normalized to validate(normalized)
    }

    fun validate(input: VisitInput): VisitInputErrors {
        val tanggalError = validateTanggal(input.tanggal)
        val ringkasanError = validateRequiredText(
            value = input.ringkasan,
            label = "Ringkasan kunjungan",
            maxLength = MAX_SUMMARY_LENGTH
        )
        val keluhanError = validateRequiredText(
            value = input.keluhan,
            label = "Keluhan",
            maxLength = MAX_TEXT_LENGTH
        )
        val hasilError = validateRequiredText(
            value = input.hasilPemeriksaan,
            label = "Hasil pemeriksaan",
            maxLength = MAX_TEXT_LENGTH
        )
        val catatanError = validateRequiredText(
            value = input.catatanDokter,
            label = "Catatan dokter",
            maxLength = MAX_TEXT_LENGTH
        )
        val obatError = validateMedication(input)
        return VisitInputErrors(
            tanggal = tanggalError,
            ringkasan = ringkasanError,
            keluhan = keluhanError,
            hasilPemeriksaan = hasilError,
            catatanDokter = catatanError,
            obat = obatError
        )
    }

    fun validateTanggal(tanggal: String): String? {
        val value = tanggal.trim()
        if (value.isEmpty()) return "Tanggal kunjungan wajib diisi."
        val parsed = parseIsoDate(value)
            ?: return "Tanggal harus valid dengan format YYYY-MM-DD."
        val today = parseIsoDate(todayIso())
        if (today != null && parsed.after(today)) {
            return "Tanggal kunjungan tidak boleh di masa depan."
        }
        return null
    }

    fun parseIsoDate(value: String): Date? {
        val format = SimpleDateFormat(DATE_PATTERN, Locale.US).apply { isLenient = false }
        val position = ParsePosition(0)
        val date = format.parse(value, position) ?: return null
        if (position.index != value.length || format.format(date) != value) return null
        return date
    }

    fun todayIso(): String =
        SimpleDateFormat(DATE_PATTERN, Locale.US).format(Date())

    private fun validateRequiredText(
        value: String,
        label: String,
        maxLength: Int
    ): String? {
        if (value.isBlank()) return "$label wajib diisi."
        if (value.length > maxLength) return "$label maksimal $maxLength karakter."
        return null
    }

    private fun validateMedication(input: VisitInput): String? {
        val obat = input.obat ?: return null
        if (obat.namaObat.isBlank() || obat.dosis.isBlank() || obat.instruksi.isBlank()) {
            return "Lengkapi nama obat, dosis, dan instruksi atau kosongkan semuanya."
        }
        if (obat.namaObat.length > MAX_MEDICATION_NAME_LENGTH) {
            return "Nama obat maksimal $MAX_MEDICATION_NAME_LENGTH karakter."
        }
        if (obat.dosis.length > MAX_DOSAGE_LENGTH) {
            return "Dosis maksimal $MAX_DOSAGE_LENGTH karakter."
        }
        if (obat.instruksi.length > MAX_INSTRUCTION_LENGTH) {
            return "Instruksi obat maksimal $MAX_INSTRUCTION_LENGTH karakter."
        }
        return null
    }
}
