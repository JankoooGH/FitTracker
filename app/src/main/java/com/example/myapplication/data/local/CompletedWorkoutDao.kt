package com.example.myapplication.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletedWorkoutDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletedWorkout(workout: CompletedWorkoutEntity): Long

    @Query("DELETE FROM completed_workouts WHERE id = :id AND userId = :userId")
    suspend fun deleteWorkoutById(id: String, userId: String): Int

    @Query("DELETE FROM completed_workouts WHERE userId = :userId")
    suspend fun deleteAllHistory(userId: String): Int

    @Query("SELECT * FROM completed_workouts WHERE userId = :userId")
    fun getAllHistory(userId: String): Flow<List<CompletedWorkoutEntity>>
}
