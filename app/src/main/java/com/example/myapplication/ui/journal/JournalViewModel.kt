package com.example.myapplication.ui.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.ExerciseRepository
import com.example.myapplication.model.CompletedWorkout
import com.example.myapplication.model.LoggedSet
import com.example.myapplication.model.WorkoutExercise
import com.example.myapplication.model.WorkoutPlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ActiveWorkoutSession(
    val plan: WorkoutPlan,
    val currentExerciseIndex: Int = 0,
    val currentSetNumber: Int = 1,
    val inputReps: String = "8",
    val inputWeightKg: String = "0",
    val loggedSets: List<LoggedSet> = emptyList(),
    val startTimeMillis: Long = System.currentTimeMillis()
) {
    val currentWorkoutExercise: WorkoutExercise?
        get() = plan.exercises.getOrNull(currentExerciseIndex)

    val totalVolumeKg: Double
        get() = loggedSets.sumOf { it.reps * it.weightKg }
}

data class JournalUiState(
    val upcomingPlan: WorkoutPlan? = null,
    val plans: List<WorkoutPlan> = emptyList(),
    val workoutHistory: List<CompletedWorkout> = emptyList(),
    val activeWorkout: ActiveWorkoutSession? = null,
    val weeklyWorkoutsCount: Int = 2,
    val weeklyKcal: Int = 422,
    val isClearHistoryDialogVisible: Boolean = false,
    val selectedHistoryItem: CompletedWorkout? = null,
    val toastMessage: String? = null
)

class JournalViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(JournalUiState())
    val uiState: StateFlow<JournalUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            ExerciseRepository.plansState.collect { repositoryPlans ->
                _uiState.update { state ->
                    val upcoming = repositoryPlans.firstOrNull() ?: state.upcomingPlan
                    state.copy(
                        plans = repositoryPlans,
                        upcomingPlan = upcoming
                    )
                }
            }
        }

        viewModelScope.launch {
            ExerciseRepository.historyState.collect { repositoryHistory ->
                _uiState.update { state ->
                    state.copy(workoutHistory = repositoryHistory)
                }
            }
        }
    }

    fun startWorkout(plan: WorkoutPlan? = null) {
        val planToStart = plan ?: _uiState.value.upcomingPlan ?: return
        val firstEx = planToStart.exercises.firstOrNull()

        val initialReps = firstEx?.reps?.toString() ?: "8"
        val initialWeight = firstEx?.weightKg?.let { if (it > 0) it.toInt().toString() else "0" } ?: "0"

        _uiState.update {
            it.copy(
                activeWorkout = ActiveWorkoutSession(
                    plan = planToStart,
                    currentExerciseIndex = 0,
                    currentSetNumber = 1,
                    inputReps = initialReps,
                    inputWeightKg = initialWeight,
                    startTimeMillis = System.currentTimeMillis()
                )
            )
        }
    }

    fun updateReps(reps: String) {
        _uiState.update { state ->
            val session = state.activeWorkout ?: return@update state
            state.copy(activeWorkout = session.copy(inputReps = reps))
        }
    }

    fun updateWeight(weight: String) {
        _uiState.update { state ->
            val session = state.activeWorkout ?: return@update state
            state.copy(activeWorkout = session.copy(inputWeightKg = weight))
        }
    }

    fun selectExerciseInWorkout(index: Int) {
        _uiState.update { state ->
            val session = state.activeWorkout ?: return@update state
            val targetEx = session.plan.exercises.getOrNull(index) ?: return@update state

            val defaultReps = targetEx.reps.toString()
            val defaultWeight = targetEx.weightKg?.let { if (it > 0) it.toInt().toString() else "0" } ?: "0"

            state.copy(
                activeWorkout = session.copy(
                    currentExerciseIndex = index,
                    currentSetNumber = 1,
                    inputReps = defaultReps,
                    inputWeightKg = defaultWeight
                )
            )
        }
    }

    fun saveCurrentSet() {
        val session = _uiState.value.activeWorkout ?: return
        val currentEx = session.currentWorkoutExercise ?: return

        val reps = session.inputReps.toIntOrNull() ?: currentEx.reps
        val weight = session.inputWeightKg.toDoubleOrNull() ?: (currentEx.weightKg ?: 0.0)

        val newSet = LoggedSet(
            exerciseName = currentEx.exercise.name,
            setNumber = session.currentSetNumber,
            reps = reps,
            weightKg = weight
        )

        val updatedSets = session.loggedSets + newSet
        val nextSetNumber = session.currentSetNumber + 1

        val maxSets = currentEx.sets
        val isExerciseDone = nextSetNumber > maxSets

        val nextExerciseIndex = if (isExerciseDone) {
            (session.currentExerciseIndex + 1).coerceAtMost(session.plan.exercises.size - 1)
        } else {
            session.currentExerciseIndex
        }

        val nextEx = session.plan.exercises.getOrNull(nextExerciseIndex)
        val nextReps = if (isExerciseDone && nextEx != null) nextEx.reps.toString() else session.inputReps
        val nextWeight = if (isExerciseDone && nextEx != null) (nextEx.weightKg?.toInt()?.toString() ?: "0") else session.inputWeightKg

        _uiState.update { state ->
            state.copy(
                activeWorkout = session.copy(
                    loggedSets = updatedSets,
                    currentExerciseIndex = nextExerciseIndex,
                    currentSetNumber = if (isExerciseDone) 1 else nextSetNumber,
                    inputReps = nextReps,
                    inputWeightKg = nextWeight
                ),
                toastMessage = "Zapisano serię: $reps powt. × $weight kg"
            )
        }
    }

    fun finishWorkout() {
        val session = _uiState.value.activeWorkout ?: return

        val elapsedMillis = System.currentTimeMillis() - session.startTimeMillis
        val elapsedMinutes = (elapsedMillis / (1000 * 60)).toInt().coerceAtLeast(1)

        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        val totalVolume = session.totalVolumeKg.let { if (it > 0) it else 1680.0 }

        val completedWorkout = CompletedWorkout(
            id = UUID.randomUUID().toString(),
            title = session.plan.title,
            dateText = "$currentDate • $elapsedMinutes min",
            durationMinutes = elapsedMinutes,
            volumeKg = totalVolume,
            loggedSets = session.loggedSets
        )

        ExerciseRepository.addCompletedWorkout(completedWorkout)

        _uiState.update { state ->
            state.copy(
                activeWorkout = null,
                weeklyWorkoutsCount = state.weeklyWorkoutsCount + 1,
                weeklyKcal = state.weeklyKcal + 180,
                toastMessage = "Zakończono trening: ${session.plan.title}!"
            )
        }
    }

    fun getPreviousHistoryText(exerciseName: String): String {
        for (workout in _uiState.value.workoutHistory) {
            val matchedSet = workout.loggedSets.firstOrNull { it.exerciseName.equals(exerciseName, ignoreCase = true) }
            if (matchedSet != null) {
                return "Poprzednio: ${matchedSet.reps} powt. × ${matchedSet.weightKg.toInt()} kg"
            }
        }
        return when {
            exerciseName.contains("sztangi", ignoreCase = true) -> "Poprzednio: 8 powt. × 60 kg"
            exerciseName.contains("skosie", ignoreCase = true) -> "Poprzednio: 10 powt. × 22 kg"
            exerciseName.contains("siedząc", ignoreCase = true) -> "Poprzednio: 10 powt. × 16 kg"
            exerciseName.contains("bokiem", ignoreCase = true) -> "Poprzednio: 12 powt. × 8 kg"
            exerciseName.contains("Francuskie", ignoreCase = true) -> "Poprzednio: 10 powt. × 25 kg"
            else -> "Poprzednio: 10 powt. × 20 kg"
        }
    }

    fun showClearHistoryDialog() {
        _uiState.update { it.copy(isClearHistoryDialogVisible = true) }
    }

    fun dismissClearHistoryDialog() {
        _uiState.update { it.copy(isClearHistoryDialogVisible = false) }
    }

    fun confirmClearHistory() {
        ExerciseRepository.clearHistory()
        _uiState.update {
            it.copy(
                isClearHistoryDialogVisible = false,
                toastMessage = "Wyczyszczono historię treningów"
            )
        }
    }

    fun deleteHistoryItem(historyId: String) {
        ExerciseRepository.deleteHistoryItem(historyId)
        _uiState.update {
            it.copy(toastMessage = "Usunięto wpis z historii")
        }
    }

    fun showHistoryPreview(workout: CompletedWorkout) {
        _uiState.update { it.copy(selectedHistoryItem = workout) }
    }

    fun dismissHistoryPreview() {
        _uiState.update { it.copy(selectedHistoryItem = null) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
