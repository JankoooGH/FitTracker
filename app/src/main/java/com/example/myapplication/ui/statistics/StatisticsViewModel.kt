package com.example.myapplication.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.ExerciseRepository
import com.example.myapplication.model.CompletedWorkout
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StatisticsUiState(
    val history: List<CompletedWorkout> = emptyList(),
    val totalWorkouts: Int = 13, // Default rich demo stats matching screenshot
    val totalHours: Int = 10,
    val totalDistanceKm: Double = 5.4,
    val selectedExercise: String = "Przysiad ze sztangą",
    val availableExercises: List<String> = listOf("Przysiad ze sztangą", "Wyciskanie sztangi", "Martwy ciąg", "Deska"),
    val weightProgression: List<Pair<String, Double>> = listOf(
        "1.11" to 60.0,
        "5.11" to 62.5,
        "10.11" to 65.0,
        "15.11" to 70.0,
        "20.11" to 75.0,
        "25.11" to 80.0
    ),
    val progressRangeText: String = "60 → 80 kg",
    val isReminderEnabled: Boolean = true
)

class StatisticsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            ExerciseRepository.historyState.collect { historyList ->
                val workoutsCount = 13 + historyList.size
                val durationMins = 600 + historyList.sumOf { it.durationMinutes }
                val hours = durationMins / 60
                val distance = 5.4 + historyList.sumOf { it.distanceKm ?: 0.0 }

                _uiState.update {
                    it.copy(
                        history = historyList,
                        totalWorkouts = workoutsCount,
                        totalHours = hours,
                        totalDistanceKm = String.format(java.util.Locale.US, "%.1f", distance).toDouble()
                    )
                }
            }
        }
    }

    fun setSelectedExercise(exercise: String) {
        val progression = when (exercise) {
            "Wyciskanie sztangi" -> listOf("1.11" to 50.0, "8.11" to 55.0, "16.11" to 60.0, "24.11" to 67.5)
            "Martwy ciąg" -> listOf("2.11" to 80.0, "9.11" to 90.0, "18.11" to 100.0, "26.11" to 110.0)
            "Deska" -> listOf("3.11" to 1.0, "10.11" to 1.5, "17.11" to 2.0, "24.11" to 3.0)
            else -> listOf("1.11" to 60.0, "5.11" to 62.5, "10.11" to 65.0, "15.11" to 70.0, "20.11" to 75.0, "25.11" to 80.0)
        }
        val first = progression.first().second.toInt()
        val last = progression.last().second.toInt()
        val rangeStr = "$first → $last kg"

        _uiState.update {
            it.copy(
                selectedExercise = exercise,
                weightProgression = progression,
                progressRangeText = rangeStr
            )
        }
    }

    fun toggleReminder(enabled: Boolean) {
        _uiState.update { it.copy(isReminderEnabled = enabled) }
    }
}
