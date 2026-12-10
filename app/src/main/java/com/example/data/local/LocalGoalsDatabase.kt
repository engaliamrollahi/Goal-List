package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [LocalGoalEntity::class], version = 2, exportSchema = false)
abstract class LocalGoalsDatabase : RoomDatabase() {
    abstract fun localGoalDao(): LocalGoalDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE local_goals ADD COLUMN customTagsJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE local_goals ADD COLUMN colorHex TEXT NOT NULL DEFAULT ''")
            }
        }

        @Volatile
        private var instance: LocalGoalsDatabase? = null

        fun getInstance(context: Context): LocalGoalsDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalGoalsDatabase::class.java,
                    "goals_local_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
