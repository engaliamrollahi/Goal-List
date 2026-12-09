package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [LocalGoalEntity::class], version = 1, exportSchema = false)
abstract class LocalGoalsDatabase : RoomDatabase() {
    abstract fun localGoalDao(): LocalGoalDao

    companion object {
        @Volatile
        private var instance: LocalGoalsDatabase? = null

        fun getInstance(context: Context): LocalGoalsDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalGoalsDatabase::class.java,
                    "goals_local_db"
                ).build().also { instance = it }
            }
        }
    }
}
