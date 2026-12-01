package com.example.myapplication.model

import java.util.UUID

enum class FitnessLevel(val label: String) {
    BEGINNER("początkujący"),
    INTERMEDIATE("średniozaawansowany"),
    ADVANCED("zaawansowany")
}

data class Exercise(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val bodyPartId: String,
    val defaultSets: Int = 3,
    val defaultReps: Int = 10,
    val defaultWeightKg: Double? = null,
    val description: String = "",
    val instructions: List<String> = emptyList(),
    val targetMuscles: List<String> = emptyList(),
    val equipmentRequired: String = "Brak / Siłownia",
    val imageResType: String = "abs", // used for custom graphical preview illustrations
    val gifUrl: String? = null // Visualization GIF / image URL
)

data class WorkoutExercise(
    val id: String = UUID.randomUUID().toString(),
    val exercise: Exercise,
    val sets: Int = 3,
    val reps: Int = 10,
    val weightKg: Double? = null
)

data class WorkoutPlan(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val dayOfWeek: String = "Środa",
    val time: String = "18:00",
    val exercises: List<WorkoutExercise> = emptyList(),
    val isAiGenerated: Boolean = false,
    val aiDescription: String? = null,
    val estimatedTimeMinutes: Int = 75
)

data class BodyPartCategory(
    val id: String,
    val name: String,
    val exerciseCount: Int,
    val iconName: String = ""
)

data class AiTrainerParams(
    val level: FitnessLevel = FitnessLevel.BEGINNER,
    val goal: String = "Ogólna sprawność",
    val daysPerWeek: Int = 3,
    val equipment: String = "Siłownia",
    val notes: String = ""
)

data class CompletedWorkout(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val dateText: String,
    val durationMinutes: Int,
    val volumeKg: Double? = null,
    val distanceKm: Double? = null,
    val loggedSets: List<LoggedSet> = emptyList()
)

data class LoggedSet(
    val exerciseName: String,
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double
)
