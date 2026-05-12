package com.example.rk.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizResultDao {
    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC")
    fun getAll(): Flow<List<QuizResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(result: QuizResult)

    @Query("SELECT COUNT(*) FROM quiz_results")
    suspend fun getCount(): Int

    @Query("SELECT AVG(CAST(score AS FLOAT)/totalQuestions) FROM quiz_results")
    suspend fun getAverageScore(): Float
}
