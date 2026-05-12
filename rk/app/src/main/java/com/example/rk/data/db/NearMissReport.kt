package com.example.rk.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "near_miss_reports")
data class NearMissReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val task: String,
    val location: String,
    val date: String,
    val hazardType: String,
    val description: String,
    val severity: String,
    val timestamp: Long = System.currentTimeMillis()
)
