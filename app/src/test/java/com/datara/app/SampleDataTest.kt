package com.datara.app

import com.datara.app.data.sample.SampleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleDataTest {

    @Test
    fun visitSummariesAreSortedNewestFirst() {
        val dates = SampleData.visitSummaries.map { it.visit.tanggal }

        assertEquals(dates.sortedDescending(), dates)
    }

    @Test
    fun visitDetailCombinesRelatedData() {
        val detail = SampleData.findVisit("VIS-SIM-01")

        assertNotNull(detail)
        assertEquals("FAC-SIM-01", detail!!.facility.facilityId)
        assertEquals("REC-SIM-01", detail.records.single().recordId)
        assertEquals("MED-SIM-01", detail.medications.single().medicationId)
    }

    @Test
    fun visitWithoutPrescriptionHasNoMedications() {
        val detail = SampleData.findVisit("VIS-SIM-02")

        assertNotNull(detail)
        assertTrue(detail!!.medications.isEmpty())
    }
}
