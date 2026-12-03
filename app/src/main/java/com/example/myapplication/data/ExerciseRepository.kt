package com.example.myapplication.data

import com.example.myapplication.data.local.CompletedWorkoutDao
import com.example.myapplication.data.local.WorkoutPlanDao
import com.example.myapplication.data.local.toEntity
import com.example.myapplication.data.local.toModel
import com.example.myapplication.model.AiTrainerParams
import com.example.myapplication.model.BodyPartCategory
import com.example.myapplication.model.CompletedWorkout
import com.example.myapplication.model.Exercise
import com.example.myapplication.model.WorkoutExercise
import com.example.myapplication.model.WorkoutPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class ExerciseRepository(
    private val planDao: WorkoutPlanDao,
    private val historyDao: CompletedWorkoutDao,
    private val userId: String
) {

    val bodyParts: List<BodyPartCategory>
        get() = ExerciseCatalog.bodyParts

    val exercisesDatabase: List<Exercise>
        get() = ExerciseCatalog.exercisesDatabase

    val plansState: Flow<List<WorkoutPlan>> =
        planDao.getAllPlans(userId).map { list -> list.map { it.toModel() } }

    val historyState: Flow<List<CompletedWorkout>> =
        historyDao.getAllHistory(userId).map { list -> list.map { it.toModel() } }

    fun getExercisesForBodyPart(bodyPartId: String): List<Exercise> {
        return ExerciseCatalog.getExercisesForBodyPart(bodyPartId)
    }

    suspend fun savePlan(plan: WorkoutPlan) {
        planDao.insertPlan(plan.toEntity(userId))
    }

    suspend fun deletePlan(planId: String) {
        planDao.deletePlanById(planId, userId)
    }

    suspend fun addCompletedWorkout(workout: CompletedWorkout) {
        historyDao.insertCompletedWorkout(workout.toEntity(userId))
    }

    suspend fun deleteHistoryItem(historyId: String) {
        historyDao.deleteWorkoutById(historyId, userId)
    }

    suspend fun clearHistory() {
        historyDao.deleteAllHistory(userId)
    }

    // Comprehensive AI Trainer Plan Generator
    suspend fun generateAiPlan(params: AiTrainerParams): List<WorkoutPlan> {
        val levelText = params.level.label.replaceFirstChar { it.uppercase() }
        val goal = params.goal
        val days = params.daysPerWeek.coerceIn(1, 7)
        val equipment = params.equipment

        val generatedPlans = mutableListOf<WorkoutPlan>()
        val daysOfWeekList = listOf("Poniedziałek", "Środa", "Piątek", "Wtorek", "Czwartek", "Sobota", "Niedziela")

        val catalog = ExerciseCatalog.exercisesDatabase

        for (i in 0 until days) {
            val dayName = daysOfWeekList.getOrElse(i) { "Dzień ${i + 1}" }
            val planTitle = when (i % 3) {
                0 -> "AI Trening A: Siła & Bazowe (FBW)"
                1 -> "AI Trening B: Hypertrofia & Core"
                else -> "AI Trening C: Wytrzymałość & Całe Ciało"
            }

            val exercisesForDay = when (i % 3) {
                0 -> listOf(
                    WorkoutExercise(exercise = catalog.first { it.id == "nogi_1" }, sets = 4, reps = 8, weightKg = 60.0),
                    WorkoutExercise(exercise = catalog.first { it.id == "klatka_1" }, sets = 4, reps = 8, weightKg = 60.0),
                    WorkoutExercise(exercise = catalog.first { it.id == "plecy_1" }, sets = 3, reps = 8),
                    WorkoutExercise(exercise = catalog.first { it.id == "barki_4" }, sets = 3, reps = 10, weightKg = 16.0),
                    WorkoutExercise(exercise = catalog.first { it.id == "brzuch_1" }, sets = 3, reps = 1)
                )
                1 -> listOf(
                    WorkoutExercise(exercise = catalog.first { it.id == "nogi_2" }, sets = 3, reps = 12),
                    WorkoutExercise(exercise = catalog.first { it.id == "klatka_2" }, sets = 3, reps = 10, weightKg = 22.0),
                    WorkoutExercise(exercise = catalog.first { it.id == "plecy_2" }, sets = 4, reps = 10, weightKg = 50.0),
                    WorkoutExercise(exercise = catalog.first { it.id == "barki_2" }, sets = 4, reps = 12, weightKg = 8.0),
                    WorkoutExercise(exercise = catalog.first { it.id == "ramiona_1" }, sets = 3, reps = 10, weightKg = 25.0),
                    WorkoutExercise(exercise = catalog.first { it.id == "brzuch_2" }, sets = 3, reps = 20)
                )
                else -> listOf(
                    WorkoutExercise(exercise = catalog.first { it.id == "nogi_3" }, sets = 3, reps = 12, weightKg = 14.0),
                    WorkoutExercise(exercise = catalog.first { it.id == "posladki_1" }, sets = 4, reps = 12, weightKg = 50.0),
                    WorkoutExercise(exercise = catalog.first { it.id == "plecy_4" }, sets = 3, reps = 12),
                    WorkoutExercise(exercise = catalog.first { it.id == "klatka_4" }, sets = 3, reps = 15),
                    WorkoutExercise(exercise = catalog.first { it.id == "ramiona_5" }, sets = 3, reps = 10, weightKg = 25.0),
                    WorkoutExercise(exercise = catalog.firstOrNull { it.id == "brzuch_3" } ?: catalog[0], sets = 3, reps = 12)
                )
            }

            val aiPlan = WorkoutPlan(
                id = UUID.randomUUID().toString(),
                title = planTitle,
                dayOfWeek = dayName,
                time = "18:00",
                estimatedTimeMinutes = 70,
                isAiGenerated = true,
                aiDescription = "Dzień ${i + 1}/$days • Poziom: $levelText • Cel: $goal • Sprzęt: $equipment",
                exercises = exercisesForDay
            )
            generatedPlans.add(aiPlan)
        }

        val entities = generatedPlans.map { it.toEntity(userId) }
        planDao.insertPlans(entities)
        return generatedPlans
    }
}
