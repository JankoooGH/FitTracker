package com.example.myapplication.ui.statistics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AuthPreferences
import com.example.myapplication.data.ExerciseRepository
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.model.CompletedWorkout
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class StatisticsUiState(
    val history: List<CompletedWorkout> = emptyList(),
    val totalWorkouts: Int = 0,
    val totalHours: Int = 0,
    val totalDistanceKm: Double = 0.0,
    val selectedExercise: String = "Wyciskanie sztangi na ławce płaskiej",
    val availableExercises: List<String> = emptyList(),
    val weightProgression: List<Pair<String, Double>> = emptyList(),
    val progressRangeText: String = "Brak danych",
    val isReminderEnabled: Boolean = true
)

private fun createDefaultRepository(application: Application): ExerciseRepository {
    val authPrefs = AuthPreferences(application)
    val userId = authPrefs.savedEmail.ifBlank { "default_user" }
    val appDb = AppDatabase.getInstance(application)
    return ExerciseRepository(
        planDao = appDb.workoutPlanDao(),
        historyDao = appDb.completedWorkoutDao(),
        userId = userId
    )
}

class StatisticsViewModel(
    application: Application,
    private val repository: ExerciseRepository = createDefaultRepository(application)
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.historyState.collect { historyList ->
                val workoutsCount = historyList.size
                val totalMins = historyList.sumOf { it.durationMinutes }
                val hours = totalMins / 60
                val distance = historyList.sumOf { it.distanceKm ?: 0.0 }

                val exercisesFromHistory = historyList.flatMap { it.loggedSets }
                    .map { it.exerciseName }
                    .distinct()

                val allAvailable = if (exercisesFromHistory.isNotEmpty()) {
                    exercisesFromHistory
                } else {
                    repository.exercisesDatabase.map { it.name }.take(6)
                }

                val currentSel = _uiState.value.selectedExercise.ifBlank { allAvailable.firstOrNull() ?: "Wyciskanie sztangi" }

                _uiState.update { state ->
                    state.copy(
                        history = historyList,
                        totalWorkouts = workoutsCount,
                        totalHours = hours,
                        totalDistanceKm = String.format(Locale.US, "%.1f", distance).toDouble(),
                        availableExercises = allAvailable,
                        selectedExercise = currentSel
                    )
                }

                computeProgressionForExercise(currentSel, historyList)
            }
        }
    }

    fun setSelectedExercise(exercise: String) {
        _uiState.update { it.copy(selectedExercise = exercise) }
        computeProgressionForExercise(exercise, _uiState.value.history)
    }

    private fun computeProgressionForExercise(exerciseName: String, history: List<CompletedWorkout>) {
        val points = mutableListOf<Pair<String, Double>>()

        for (workout in history) {
            val setsForEx = workout.loggedSets.filter { it.exerciseName.equals(exerciseName, ignoreCase = true) }
            if (setsForEx.isNotEmpty()) {
                val maxWeight = setsForEx.maxOf { it.weightKg }
                val dateLabel = workout.dateText.take(5)
                points.add(dateLabel to maxWeight)
            }
        }

        if (points.isNotEmpty()) {
            val firstWeight = points.first().second.toInt()
            val lastWeight = points.last().second.toInt()
            val rangeStr = if (firstWeight == lastWeight) "$lastWeight kg" else "$firstWeight → $lastWeight kg"

            _uiState.update {
                it.copy(
                    weightProgression = points,
                    progressRangeText = rangeStr
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    weightProgression = emptyList(),
                    progressRangeText = "Brak zapisów"
                )
            }
        }
    }

    fun toggleReminder(enabled: Boolean) {
        _uiState.update { it.copy(isReminderEnabled = enabled) }
    }
}
