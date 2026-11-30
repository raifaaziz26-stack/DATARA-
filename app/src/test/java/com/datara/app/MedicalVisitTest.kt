package com.datara.app

import org.junit.Assert.assertEquals
import org.junit.Test

class MedicalVisitTest {

    @Test
    fun medicalVisitStoresFields() {
        val visit = MedicalVisit(
            date = "12 November 2026",
            facility = "Klinik Sehat Sentosa",
            doctor = "dr. Andi Pratama",
            summary = "Konsultasi kesehatan umum",
            category = "Pemeriksaan"
        )

        assertEquals("12 November 2026", visit.date)
        assertEquals("Klinik Sehat Sentosa", visit.facility)
        assertEquals("dr. Andi Pratama", visit.doctor)
        assertEquals("Konsultasi kesehatan umum", visit.summary)
        assertEquals("Pemeriksaan", visit.category)
    }
}
