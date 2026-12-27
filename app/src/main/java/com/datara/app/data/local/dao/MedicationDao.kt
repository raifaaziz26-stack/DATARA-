package com.datara.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.datara.app.data.local.entity.MedicationEntity

@Dao
interface MedicationDao {

    @Query("SELECT * FROM medications WHERE recordId IN (:recordIds) ORDER BY medicationId")
    suspend fun getByRecordIds(recordIds: List<String>): List<MedicationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(medications: List<MedicationEntity>)
}
