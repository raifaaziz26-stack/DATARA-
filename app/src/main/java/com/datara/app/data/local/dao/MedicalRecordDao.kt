package com.datara.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.datara.app.data.local.entity.MedicalRecordEntity

@Dao
interface MedicalRecordDao {

    @Query("SELECT * FROM medical_records WHERE visitId = :visitId ORDER BY recordId")
    suspend fun getByVisitId(visitId: String): List<MedicalRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<MedicalRecordEntity>)
}
