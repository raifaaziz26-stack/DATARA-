package com.datara.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.datara.app.data.local.entity.MedicalVisitEntity

@Dao
interface MedicalVisitDao {

    @Query("SELECT * FROM medical_visits ORDER BY tanggal DESC, visitId DESC")
    suspend fun getAllOrdered(): List<MedicalVisitEntity>

    @Query("SELECT * FROM medical_visits WHERE patientId = :patientId ORDER BY tanggal DESC, visitId DESC")
    suspend fun getByPatientIdOrdered(patientId: String): List<MedicalVisitEntity>

    @Query("SELECT * FROM medical_visits WHERE patientId = :patientId AND facilityId = :facilityId ORDER BY tanggal DESC, visitId DESC")
    suspend fun getByPatientIdAndFacilityOrdered(patientId: String, facilityId: String): List<MedicalVisitEntity>

    @Query("SELECT * FROM medical_visits WHERE patientId = :patientId AND facilityId = :facilityId ORDER BY tanggal DESC, visitId DESC LIMIT 1")
    suspend fun getLatestByPatientAndFacility(patientId: String, facilityId: String): MedicalVisitEntity?

    @Query("SELECT * FROM medical_visits WHERE visitId = :visitId LIMIT 1")
    suspend fun getById(visitId: String): MedicalVisitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(visit: MedicalVisitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(visits: List<MedicalVisitEntity>)

    @Update
    suspend fun update(visit: MedicalVisitEntity)

    @Query("DELETE FROM medical_visits WHERE visitId = :visitId")
    suspend fun deleteById(visitId: String): Int
}
