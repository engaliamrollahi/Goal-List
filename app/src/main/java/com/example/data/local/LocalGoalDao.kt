package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalGoalDao {
    @Query("SELECT * FROM local_goals ORDER BY createdAtMillis DESC")
    fun observeGoals(): Flow<List<LocalGoalEntity>>

    @Query("SELECT * FROM local_goals")
    suspend fun getAllOnce(): List<LocalGoalEntity>

    @Query("SELECT * FROM local_goals WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): LocalGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: LocalGoalEntity)

    @Query("DELETE FROM local_goals WHERE id = :id")
    suspend fun deleteById(id: String)
}
