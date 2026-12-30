package com.datara.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.datara.app.data.local.entity.DataConsentEntity

@Dao
interface DataConsentDao {

    @Query("SELECT * FROM data_consents ORDER BY facilityId")
    suspend fun getAll(): List<DataConsentEntity>

    @Query("SELECT * FROM data_consents WHERE patientId = :patientId ORDER BY facilityId")
    suspend fun getByPatientId(patientId: String): List<DataConsentEntity>

    @Query("SELECT * FROM data_consents WHERE nakesId = :nakesId AND granted = 1 ORDER BY patientId, facilityId")
    suspend fun getGrantedByNakesId(nakesId: String): List<DataConsentEntity>

    @Query("SELECT * FROM data_consents WHERE consentId = :consentId AND patientId = :patientId LIMIT 1")
    suspend fun getOwned(consentId: String, patientId: String): DataConsentEntity?

    @Query("SELECT COUNT(*) FROM data_consents WHERE nakesId = :nakesId AND patientId = :patientId AND facilityId = :facilityId AND granted = 1")
    suspend fun countActiveConsent(nakesId: String, patientId: String, facilityId: String): Int

    @Query("UPDATE data_consents SET granted = :granted, updatedAt = :updatedAt WHERE consentId = :consentId")
    suspend fun updateGranted(consentId: String, granted: Boolean, updatedAt: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(consent: DataConsentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(consents: List<DataConsentEntity>)
}
