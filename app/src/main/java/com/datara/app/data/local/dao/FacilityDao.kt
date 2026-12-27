package com.datara.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.datara.app.data.local.entity.FacilityEntity

@Dao
interface FacilityDao {

    @Query("SELECT * FROM facilities ORDER BY namaFasilitas")
    suspend fun getAll(): List<FacilityEntity>

    @Query("SELECT * FROM facilities WHERE facilityId = :facilityId LIMIT 1")
    suspend fun getById(facilityId: String): FacilityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(facilities: List<FacilityEntity>)
}
