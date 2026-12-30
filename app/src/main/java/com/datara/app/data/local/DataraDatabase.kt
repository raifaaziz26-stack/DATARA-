package com.datara.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.datara.app.data.local.dao.DataConsentDao
import com.datara.app.data.local.dao.FacilityDao
import com.datara.app.data.local.dao.MedicalRecordDao
import com.datara.app.data.local.dao.MedicalVisitDao
import com.datara.app.data.local.dao.MedicationDao
import com.datara.app.data.local.dao.PatientDao
import com.datara.app.data.local.dao.UserDao
import com.datara.app.data.local.entity.DataConsentEntity
import com.datara.app.data.local.entity.FacilityEntity
import com.datara.app.data.local.entity.MedicalRecordEntity
import com.datara.app.data.local.entity.MedicalVisitEntity
import com.datara.app.data.local.entity.MedicationEntity
import com.datara.app.data.local.entity.PatientEntity
import com.datara.app.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        PatientEntity::class,
        FacilityEntity::class,
        MedicalVisitEntity::class,
        MedicalRecordEntity::class,
        MedicationEntity::class,
        DataConsentEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class DataraDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun patientDao(): PatientDao
    abstract fun facilityDao(): FacilityDao
    abstract fun medicalVisitDao(): MedicalVisitDao
    abstract fun medicalRecordDao(): MedicalRecordDao
    abstract fun medicationDao(): MedicationDao
    abstract fun dataConsentDao(): DataConsentDao

    companion object {
        private const val DATABASE_NAME = "datara.db"

        @Volatile
        private var instance: DataraDatabase? = null

        fun getInstance(context: Context): DataraDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DataraDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(
                        DataraMigrations.MIGRATION_1_2,
                        DataraMigrations.MIGRATION_2_3,
                        DataraMigrations.MIGRATION_3_4
                    )
                    .addCallback(SeederCallback)
                    .build()
                    .also { instance = it }
            }

        private object SeederCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                DatabaseSeeder.seed(db)
            }
        }
    }
}
