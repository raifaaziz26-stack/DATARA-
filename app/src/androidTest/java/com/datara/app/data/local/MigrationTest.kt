package com.datara.app.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        DataraDatabase::class.java
    )

    @Test
    fun migrate1To2CreatesConsentTableAndSeedsNakesAndConsents() {
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                "INSERT INTO users (userId, nama, email, role) VALUES ('USR-SIM-01', 'Budi Santoso (Simulasi)', 'budi.simulasi@datara.demo', 'PASIEN')"
            )
            execSQL(
                "INSERT INTO patients (patientId, userId, tanggalLahir, alamat) VALUES ('PAT-SIM-01', 'USR-SIM-01', '1998-05-14', 'Alamat Simulasi')"
            )
            execSQL(
                "INSERT INTO facilities (facilityId, namaFasilitas, jenisFasilitas, lokasi) VALUES ('FAC-SIM-01', 'Puskesmas Simulasi', 'Puskesmas', 'Kota Simulasi')"
            )
            execSQL(
                "INSERT INTO facilities (facilityId, namaFasilitas, jenisFasilitas, lokasi) VALUES ('FAC-SIM-02', 'Klinik Simulasi', 'Klinik Pratama', 'Kota Simulasi')"
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(
            TEST_DB,
            2,
            true,
            DataraMigrations.MIGRATION_1_2
        )

        migrated.query("SELECT COUNT(*) FROM users WHERE userId = 'USR-SIM-02' AND role = 'NAKES'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
        }
        migrated.query("SELECT consentId, granted FROM data_consents ORDER BY consentId").use { cursor ->
            assertEquals(2, cursor.count)
            assertTrue(cursor.moveToFirst())
            assertEquals("CON-SIM-01", cursor.getString(0))
            assertEquals(1, cursor.getInt(1))
            assertTrue(cursor.moveToNext())
            assertEquals("CON-SIM-02", cursor.getString(0))
            assertEquals(0, cursor.getInt(1))
        }
        migrated.close()
    }

    @Test
    fun migrate2To3AddsNullableCreatedByNakesIdAndPreservesVisits() {
        helper.createDatabase(TEST_DB_2_3, 2).apply {
            execSQL(
                "INSERT INTO users (userId, nama, email, role) VALUES ('USR-SIM-01', 'Budi Santoso (Simulasi)', 'budi.simulasi@datara.demo', 'PASIEN')"
            )
            execSQL(
                "INSERT INTO patients (patientId, userId, tanggalLahir, alamat) VALUES ('PAT-SIM-01', 'USR-SIM-01', '1998-05-14', 'Alamat Simulasi')"
            )
            execSQL(
                "INSERT INTO facilities (facilityId, namaFasilitas, jenisFasilitas, lokasi) VALUES ('FAC-SIM-01', 'Puskesmas Simulasi', 'Puskesmas', 'Kota Simulasi')"
            )
            execSQL(
                "INSERT INTO medical_visits (visitId, patientId, facilityId, tanggal, ringkasan) VALUES ('VIS-LAMA', 'PAT-SIM-01', 'FAC-SIM-01', '2026-01-01', 'Kunjungan lama')"
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(
            TEST_DB_2_3,
            3,
            true,
            DataraMigrations.MIGRATION_2_3
        )

        migrated.query("SELECT COUNT(*) FROM medical_visits").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
        }
        migrated.query("SELECT createdByNakesId FROM medical_visits WHERE visitId = 'VIS-LAMA'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertTrue(cursor.isNull(0))
        }
        migrated.execSQL(
            "UPDATE medical_visits SET createdByNakesId = 'USR-SIM-02' WHERE visitId = 'VIS-LAMA'"
        )
        migrated.query("SELECT createdByNakesId FROM medical_visits WHERE visitId = 'VIS-LAMA'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("USR-SIM-02", cursor.getString(0))
        }
        migrated.close()
    }

    @Test
    fun migrate3To4AddsPatientAlertColumns() {
        helper.createDatabase(TEST_DB_3_4, 3).apply {
            execSQL(
                "INSERT INTO users (userId, nama, email, role) VALUES ('USR-SIM-01', 'Budi Santoso (Simulasi)', 'budi.simulasi@datara.demo', 'PASIEN')"
            )
            execSQL(
                "INSERT INTO patients (patientId, userId, tanggalLahir, alamat) VALUES ('PAT-SIM-01', 'USR-SIM-01', '1998-05-14', 'Alamat Simulasi')"
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(
            TEST_DB_3_4,
            4,
            true,
            DataraMigrations.MIGRATION_3_4
        )

        migrated.query("SELECT alergi, kondisiKhusus FROM patients WHERE patientId = 'PAT-SIM-01'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertTrue(cursor.isNull(0))
            assertTrue(cursor.isNull(1))
        }
        migrated.execSQL(
            "UPDATE patients SET alergi = 'Alergi Uji', kondisiKhusus = 'Kondisi Uji' WHERE patientId = 'PAT-SIM-01'"
        )
        migrated.query("SELECT alergi, kondisiKhusus FROM patients WHERE patientId = 'PAT-SIM-01'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Alergi Uji", cursor.getString(0))
            assertEquals("Kondisi Uji", cursor.getString(1))
        }
        migrated.close()
    }

    private companion object {
        const val TEST_DB = "migration-test"
        const val TEST_DB_2_3 = "migration-test-2-3"
        const val TEST_DB_3_4 = "migration-test-3-4"
    }
}
