package com.example.myapplication.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutPlanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: WorkoutPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<WorkoutPlanEntity>): List<Long>

    @Query("DELETE FROM workout_plans WHERE id = :id AND userId = :userId")
    suspend fun deletePlanById(id: String, userId: String): Int

    @Query("SELECT * FROM workout_plans WHERE userId = :userId")
    fun getAllPlans(userId: String): Flow<List<WorkoutPlanEntity>>
}
