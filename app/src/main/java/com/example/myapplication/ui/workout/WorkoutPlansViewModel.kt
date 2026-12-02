package com.example.myapplication.ui.workout

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AuthPreferences
import com.example.myapplication.data.ExerciseRepository
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.model.AiTrainerParams
import com.example.myapplication.model.BodyPartCategory
import com.example.myapplication.model.Exercise
import com.example.myapplication.model.FitnessLevel
import com.example.myapplication.model.WorkoutExercise
import com.example.myapplication.model.WorkoutPlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface WorkoutNavigationState {
    object PlanList : WorkoutNavigationState
    object EditPlan : WorkoutNavigationState
    object SelectBodyPart : WorkoutNavigationState
    data class SelectExercise(val bodyPart: BodyPartCategory) : WorkoutNavigationState
}

data class WorkoutPlansUiState(
    val plans: List<WorkoutPlan> = emptyList(),
    val isAiExpanded: Boolean = false,
    val aiParams: AiTrainerParams = AiTrainerParams(),
    val isGeneratingAi: Boolean = false,
    val navigationState: WorkoutNavigationState = WorkoutNavigationState.PlanList,

    // Edit Plan State
    val editingPlanId: String? = null,
    val editingPlanTitle: String = "",
    val editingPlanDay: String = "Wtorek",
    val editingPlanTime: String = "18:00",
    val editingPlanExercises: List<WorkoutExercise> = emptyList(),

    // Preview exercise detail dialog
    val previewExercise: Exercise? = null,

    // Custom exercise input field in SelectBodyPart
    val customExerciseName: String = "",

    // Notification message (e.g. "Dodano ćwiczenie!")
    val toastMessage: String? = null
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

class WorkoutPlansViewModel(
    application: Application,
    private val repository: ExerciseRepository = createDefaultRepository(application)
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(WorkoutPlansUiState())
    val uiState: StateFlow<WorkoutPlansUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.plansState.collect { repositoryPlans ->
                _uiState.update { it.copy(plans = repositoryPlans) }
            }
        }
    }

    fun toggleAiExpanded() {
        _uiState.update { it.copy(isAiExpanded = !it.isAiExpanded) }
    }

    fun updateAiLevel(level: FitnessLevel) {
        _uiState.update { it.copy(aiParams = it.aiParams.copy(level = level)) }
    }

    fun updateAiGoal(goal: String) {
        _uiState.update { it.copy(aiParams = it.aiParams.copy(goal = goal)) }
    }

    fun updateAiDays(days: Int) {
        _uiState.update { it.copy(aiParams = it.aiParams.copy(daysPerWeek = days)) }
    }

    fun updateAiEquipment(equipment: String) {
        _uiState.update { it.copy(aiParams = it.aiParams.copy(equipment = equipment)) }
    }

    fun updateAiNotes(notes: String) {
        _uiState.update { it.copy(aiParams = it.aiParams.copy(notes = notes)) }
    }

    fun generateAiPlan() {
        viewModelScope.launch {
            val newPlans = repository.generateAiPlan(_uiState.value.aiParams)
            _uiState.update {
                it.copy(
                    isAiExpanded = false,
                    toastMessage = "Wygenerowano ${newPlans.size} zróżnicowane plany z AI!"
                )
            }
        }
    }

    fun startNewPlan() {
        _uiState.update {
            it.copy(
                editingPlanId = null,
                editingPlanTitle = "",
                editingPlanDay = "Wtorek",
                editingPlanTime = "18:00",
                editingPlanExercises = emptyList(),
                navigationState = WorkoutNavigationState.EditPlan
            )
        }
    }

    fun editExistingPlan(plan: WorkoutPlan) {
        _uiState.update {
            it.copy(
                editingPlanId = plan.id,
                editingPlanTitle = plan.title,
                editingPlanDay = plan.dayOfWeek,
                editingPlanTime = plan.time,
                editingPlanExercises = plan.exercises,
                navigationState = WorkoutNavigationState.EditPlan
            )
        }
    }

    fun updateEditingTitle(title: String) {
        _uiState.update { it.copy(editingPlanTitle = title) }
    }

    fun updateEditingDay(day: String) {
        _uiState.update { it.copy(editingPlanDay = day) }
    }

    fun updateEditingTime(time: String) {
        _uiState.update { it.copy(editingPlanTime = time) }
    }

    fun addExerciseToEditingPlan(exercise: Exercise) {
        val workoutEx = WorkoutExercise(
            exercise = exercise,
            sets = exercise.defaultSets,
            reps = exercise.defaultReps,
            weightKg = exercise.defaultWeightKg
        )
        _uiState.update {
            it.copy(
                editingPlanExercises = it.editingPlanExercises + workoutEx,
                navigationState = WorkoutNavigationState.EditPlan,
                toastMessage = "Dodano: ${exercise.name}"
            )
        }
    }

    fun removeExerciseFromEditingPlan(workoutExerciseId: String) {
        _uiState.update {
            it.copy(
                editingPlanExercises = it.editingPlanExercises.filterNot { item -> item.id == workoutExerciseId }
            )
        }
    }

    fun updateWorkoutExerciseSets(workoutExerciseId: String, sets: Int) {
        _uiState.update { state ->
            val updated = state.editingPlanExercises.map { item ->
                if (item.id == workoutExerciseId) item.copy(sets = sets.coerceAtLeast(1)) else item
            }
            state.copy(editingPlanExercises = updated)
        }
    }

    fun updateWorkoutExerciseReps(workoutExerciseId: String, reps: Int) {
        _uiState.update { state ->
            val updated = state.editingPlanExercises.map { item ->
                if (item.id == workoutExerciseId) item.copy(reps = reps.coerceAtLeast(1)) else item
            }
            state.copy(editingPlanExercises = updated)
        }
    }

    fun saveCurrentPlan() {
        val currentState = _uiState.value
        val titleToSave = currentState.editingPlanTitle.trim()

        if (titleToSave.isBlank()) {
            _uiState.update { it.copy(toastMessage = "Błąd: Nazwa planu nie może być pusta!") }
            return
        }
        if (currentState.editingPlanExercises.isEmpty()) {
            _uiState.update { it.copy(toastMessage = "Błąd: Plan musi zawierać co najmniej 1 ćwiczenie!") }
            return
        }

        for (item in currentState.editingPlanExercises) {
            if (item.sets <= 0 || item.reps <= 0) {
                _uiState.update { it.copy(toastMessage = "Błąd: Serie i powtórzenia muszą być > 0 (${item.exercise.name})!") }
                return
            }
            if (item.weightKg != null && item.weightKg < 0.0) {
                _uiState.update { it.copy(toastMessage = "Błąd: Ciężar nie może być ujemny (${item.exercise.name})!") }
                return
            }
        }

        val planToSave = WorkoutPlan(
            id = currentState.editingPlanId ?: UUID.randomUUID().toString(),
            title = titleToSave,
            dayOfWeek = currentState.editingPlanDay,
            time = currentState.editingPlanTime,
            exercises = currentState.editingPlanExercises,
            isAiGenerated = false
        )

        viewModelScope.launch {
            repository.savePlan(planToSave)
            _uiState.update {
                it.copy(
                    navigationState = WorkoutNavigationState.PlanList,
                    toastMessage = if (currentState.editingPlanId != null) "Plan zaktualizowany" else "Zapisano nowy plan!"
                )
            }
        }
    }

    fun deletePlan(planId: String) {
        viewModelScope.launch {
            repository.deletePlan(planId)
            _uiState.update {
                it.copy(toastMessage = "Usunięto plan")
            }
        }
    }

    fun cancelEdit() {
        _uiState.update { it.copy(navigationState = WorkoutNavigationState.PlanList) }
    }

    fun openSelectBodyPart() {
        _uiState.update { it.copy(navigationState = WorkoutNavigationState.SelectBodyPart) }
    }

    fun openSelectExercise(bodyPart: BodyPartCategory) {
        _uiState.update { it.copy(navigationState = WorkoutNavigationState.SelectExercise(bodyPart)) }
    }

    fun updateCustomExerciseName(name: String) {
        _uiState.update { it.copy(customExerciseName = name) }
    }

    fun addCustomExercise() {
        val name = _uiState.value.customExerciseName.trim()
        if (name.isBlank()) return

        val customEx = Exercise(
            id = "custom_${UUID.randomUUID()}",
            name = name,
            bodyPartId = "custom",
            description = "Własne ćwiczenie użytkownika",
            equipmentRequired = "Własny sprzęt",
            imageResType = "custom"
        )
        addExerciseToEditingPlan(customEx)
        _uiState.update { it.copy(customExerciseName = "") }
    }

    fun showExercisePreview(exercise: Exercise) {
        _uiState.update { it.copy(previewExercise = exercise) }
    }

    fun dismissExercisePreview() {
        _uiState.update { it.copy(previewExercise = null) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
