package com.datara.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DataraMigrations {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `data_consents` (
                    `consentId` TEXT NOT NULL,
                    `patientId` TEXT NOT NULL,
                    `nakesId` TEXT NOT NULL,
                    `facilityId` TEXT NOT NULL,
                    `granted` INTEGER NOT NULL,
                    `updatedAt` TEXT NOT NULL,
                    PRIMARY KEY(`consentId`),
                    FOREIGN KEY(`patientId`) REFERENCES `patients`(`patientId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`nakesId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`facilityId`) REFERENCES `facilities`(`facilityId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_data_consents_patientId` ON `data_consents` (`patientId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_data_consents_nakesId` ON `data_consents` (`nakesId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_data_consents_facilityId` ON `data_consents` (`facilityId`)")

            db.execSQL(
                """
                INSERT OR IGNORE INTO `users` (`userId`, `nama`, `email`, `role`)
                VALUES ('USR-SIM-02', 'dr. Sinta Pratiwi (Simulasi)', 'sinta.nakes@datara.demo', 'NAKES')
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT OR IGNORE INTO `data_consents` (`consentId`, `patientId`, `nakesId`, `facilityId`, `granted`, `updatedAt`)
                VALUES ('CON-SIM-01', 'PAT-SIM-01', 'USR-SIM-02', 'FAC-SIM-01', 1, '2026-02-10')
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT OR IGNORE INTO `data_consents` (`consentId`, `patientId`, `nakesId`, `facilityId`, `granted`, `updatedAt`)
                VALUES ('CON-SIM-02', 'PAT-SIM-01', 'USR-SIM-02', 'FAC-SIM-02', 0, '2026-01-18')
                """.trimIndent()
            )
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `medical_visits` ADD COLUMN `createdByNakesId` TEXT")
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `patients` ADD COLUMN `alergi` TEXT")
            db.execSQL("ALTER TABLE `patients` ADD COLUMN `kondisiKhusus` TEXT")
        }
    }
}
