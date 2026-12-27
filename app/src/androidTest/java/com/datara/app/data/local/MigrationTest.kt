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

    private companion object {
        const val TEST_DB = "migration-test"
    }
}
