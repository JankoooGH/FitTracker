package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completed_workouts")
data class CompletedWorkoutEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val title: String,
    val dateText: String,
    val durationMinutes: Int,
    val volumeKg: Double?,
    val distanceKm: Double?,
    val loggedSetsJson: String
)
