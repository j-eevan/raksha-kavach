package com.example.rk.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NearMissDao {
    @Query("SELECT * FROM near_miss_reports ORDER BY timestamp DESC")
    fun getAll(): Flow<List<NearMissReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: NearMissReport)

    @Delete
    suspend fun delete(report: NearMissReport)

    @Query("SELECT COUNT(*) FROM near_miss_reports")
    suspend fun getCount(): Int
}
