package com.example.myapplication.ui.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.ExerciseRepository
import com.example.myapplication.model.CompletedWorkout
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ActivityUiState(
    val isTracking: Boolean = false,
    val activityType: String = "Bieg", // Bieg / Rower
    val distanceKm: Double = 0.0,
    val elapsedSeconds: Long = 0L,
    val paceText: String = "- min/km",
    val kcalBurned: Int = 0,
    val toastMessage: String? = null
)

class ActivityViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ActivityUiState())
    val uiState: StateFlow<ActivityUiState> = _uiState.asStateFlow()

    private var trackingJob: Job? = null

    fun setActivityType(type: String) {
        _uiState.update { it.copy(activityType = type) }
    }

    fun startTracking() {
        if (_uiState.value.isTracking) return

        _uiState.update {
            it.copy(
                isTracking = true,
                distanceKm = 0.0,
                elapsedSeconds = 0L,
                paceText = "5:15 min/km",
                kcalBurned = 0,
                toastMessage = "Rozpoczęto śledzenie GPS dla: ${it.activityType}"
            )
        }

        trackingJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    val newSec = state.elapsedSeconds + 1
                    val speedKmPerSec = if (state.activityType == "Bieg") 0.0035 else 0.0075
                    val newDist = state.distanceKm + speedKmPerSec
                    val newKcal = (newDist * 65).toInt()

                    val pace = if (newDist > 0.05) {
                        val totalMins = newSec / 60.0
                        val paceMin = (totalMins / newDist).toInt()
                        val paceSec = ((totalMins / newDist - paceMin) * 60).toInt()
                        String.format(Locale.US, "%d:%02d min/km", paceMin, paceSec)
                    } else {
                        "5:15 min/km"
                    }

                    state.copy(
                        elapsedSeconds = newSec,
                        distanceKm = newDist, // stored strictly as Double, no parsing
                        kcalBurned = newKcal,
                        paceText = pace
                    )
                }
            }
        }
    }

    fun stopAndSaveTracking() {
        trackingJob?.cancel()
        val state = _uiState.value
        val dist = if (state.distanceKm > 0.05) state.distanceKm else 1.25

        val dateFormat = SimpleFormattedDate("dd.MM.yyyy")
        val currentDate = dateFormat.format(Date())
        val durationMins = (state.elapsedSeconds / 60).toInt().coerceAtLeast(1)

        val completedWorkout = CompletedWorkout(
            id = UUID.randomUUID().toString(),
            title = state.activityType,
            dateText = "$currentDate • $durationMins min",
            durationMinutes = durationMins,
            distanceKm = String.format(Locale.US, "%.2f", dist).toDouble()
        )

        ExerciseRepository.addCompletedWorkout(completedWorkout)

        _uiState.update {
            ActivityUiState(
                toastMessage = "Zapisano aktywność: ${state.activityType} (${String.format(Locale.US, "%.2f", dist)} km)!"
            )
        }
    }

    fun cancelTracking() {
        trackingJob?.cancel()
        _uiState.update {
            ActivityUiState(
                toastMessage = "Anulowano aktywność"
            )
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}

// Helper class for date format to avoid naming collision
private fun SimpleFormattedDate(pattern: String) = SimpleDateFormat(pattern, Locale.getDefault())
