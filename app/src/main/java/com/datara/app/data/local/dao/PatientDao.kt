package com.datara.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.datara.app.data.local.entity.PatientEntity

@Dao
interface PatientDao {

    @Query("SELECT * FROM patients WHERE patientId = :patientId LIMIT 1")
    suspend fun getById(patientId: String): PatientEntity?

    @Query("SELECT * FROM patients WHERE userId = :userId LIMIT 1")
    suspend fun getByUserId(userId: String): PatientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(patient: PatientEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(patients: List<PatientEntity>)
}
