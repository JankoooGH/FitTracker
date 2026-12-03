package com.example.myapplication

import android.app.Application
import com.example.myapplication.data.ExerciseRepository
import com.example.myapplication.model.Exercise
import com.example.myapplication.ui.workout.WorkoutPlansViewModel
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutPlansViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private lateinit var application: Application
    private lateinit var repository: ExerciseRepository
    private lateinit var viewModel: WorkoutPlansViewModel

    @Before
    fun setUp() {
        application = mockk(relaxed = true)
        val planDao = FakeWorkoutPlanDao()
        val historyDao = FakeCompletedWorkoutDao()
        repository = ExerciseRepository(planDao, historyDao, "test_user")
        viewModel = WorkoutPlansViewModel(application, repository)
    }

    @Test
    fun saveCurrentPlan_emptyTitle_showsErrorToast() = runTest(testDispatcher) {
        viewModel.startNewPlan()
        viewModel.updateEditingTitle("")
        viewModel.addExerciseToEditingPlan(
            Exercise(id = "e1", name = "Pompki", bodyPartId = "klatka")
        )

        viewModel.saveCurrentPlan()
        advanceUntilIdle()

        val toast = viewModel.uiState.value.toastMessage
        assertNotNull(toast)
        assertTrue(toast!!.contains("Nie udało się"))
    }

    @Test
    fun saveCurrentPlan_validPlan_savesSuccessfully() = runTest(testDispatcher) {
        viewModel.startNewPlan()
        viewModel.updateEditingTitle("Nowy Plan Siłowy")
        viewModel.addExerciseToEditingPlan(
            Exercise(id = "e1", name = "Pompki", bodyPartId = "klatka")
        )

        viewModel.saveCurrentPlan()
        advanceUntilIdle()

        val toast = viewModel.uiState.value.toastMessage
        assertEquals("Zapisano nowy plan!", toast)
    }

    @Test
    fun deletePlan_existingPlan_triggersDeleteToast() = runTest(testDispatcher) {
        viewModel.deletePlan("plan_123")
        advanceUntilIdle()

        val toast = viewModel.uiState.value.toastMessage
        assertEquals("Usunięto plan", toast)
    }
}
