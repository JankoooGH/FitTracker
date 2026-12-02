package com.example.myapplication.data.local

import com.example.myapplication.model.CompletedWorkout
import com.example.myapplication.model.LoggedSet
import com.example.myapplication.model.WorkoutExercise
import com.example.myapplication.model.WorkoutPlan
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

private val gson = Gson()

fun WorkoutPlanEntity.toModel(): WorkoutPlan {
    val exercisesType = object : TypeToken<List<WorkoutExercise>>() {}.type
    val exercisesList: List<WorkoutExercise> = try {
        gson.fromJson(exercisesJson, exercisesType) ?: emptyList()
    } catch (e: Exception) {
        emptyList()
    }

    return WorkoutPlan(
        id = id,
        title = title,
        dayOfWeek = dayOfWeek,
        time = time,
        exercises = exercisesList,
        isAiGenerated = isAiGenerated,
        aiDescription = aiDescription,
        estimatedTimeMinutes = estimatedTimeMinutes
    )
}

fun WorkoutPlan.toEntity(userId: String = "default_user"): WorkoutPlanEntity {
    val jsonString = gson.toJson(exercises)
    return WorkoutPlanEntity(
        id = id,
        userId = userId,
        title = title,
        dayOfWeek = dayOfWeek,
        time = time,
        isAiGenerated = isAiGenerated,
        aiDescription = aiDescription,
        estimatedTimeMinutes = estimatedTimeMinutes,
        exercisesJson = jsonString
    )
}

fun CompletedWorkoutEntity.toModel(): CompletedWorkout {
    val setsType = object : TypeToken<List<LoggedSet>>() {}.type
    val setsList: List<LoggedSet> = try {
        gson.fromJson(loggedSetsJson, setsType) ?: emptyList()
    } catch (e: Exception) {
        emptyList()
    }

    return CompletedWorkout(
        id = id,
        title = title,
        dateText = dateText,
        durationMinutes = durationMinutes,
        volumeKg = volumeKg,
        distanceKm = distanceKm,
        loggedSets = setsList
    )
}

fun CompletedWorkout.toEntity(userId: String = "default_user"): CompletedWorkoutEntity {
    val jsonString = gson.toJson(loggedSets)
    return CompletedWorkoutEntity(
        id = id,
        userId = userId,
        title = title,
        dateText = dateText,
        durationMinutes = durationMinutes,
        volumeKg = volumeKg,
        distanceKm = distanceKm,
        loggedSetsJson = jsonString
    )
}
