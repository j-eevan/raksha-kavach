package com.example.rk.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [NearMissReport::class, QuizResult::class], version = 1, exportSchema = false)
abstract class RakshaKavachDatabase : RoomDatabase() {
    abstract fun nearMissDao(): NearMissDao
    abstract fun quizResultDao(): QuizResultDao

    companion object {
        @Volatile private var INSTANCE: RakshaKavachDatabase? = null
        fun getDatabase(context: Context): RakshaKavachDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RakshaKavachDatabase::class.java,
                    "raksha_kavach_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
