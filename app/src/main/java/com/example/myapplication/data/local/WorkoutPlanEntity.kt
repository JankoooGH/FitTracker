package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_plans")
data class WorkoutPlanEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val title: String,
    val dayOfWeek: String,
    val time: String,
    val isAiGenerated: Boolean,
    val aiDescription: String?,
    val estimatedTimeMinutes: Int,
    val exercisesJson: String
)
