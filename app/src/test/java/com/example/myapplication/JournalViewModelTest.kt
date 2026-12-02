package com.example.myapplication

import android.app.Application
import com.example.myapplication.data.ExerciseRepository
import com.example.myapplication.model.CompletedWorkout
import com.example.myapplication.ui.journal.JournalViewModel
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class JournalViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private lateinit var application: Application
    private lateinit var repository: ExerciseRepository
    private lateinit var historyDao: FakeCompletedWorkoutDao
    private lateinit var viewModel: JournalViewModel

    @Before
    fun setUp() {
        application = mockk(relaxed = true)
        val planDao = FakeWorkoutPlanDao()
        historyDao = FakeCompletedWorkoutDao()
        repository = ExerciseRepository(planDao, historyDao, "test_user")
        viewModel = JournalViewModel(application, repository)
    }

    @Test
    fun initialUiState_emptyHistory_containsZeroWorkouts() = runTest(testDispatcher) {
        advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.weeklyWorkoutsCount)
    }

    @Test
    fun workoutHistory_sampleData_calculatesWeeklyStats() = runTest(testDispatcher) {
        repository.addCompletedWorkout(
            CompletedWorkout(id = "w1", title = "Trening 1", dateText = "01.12", durationMinutes = 45, volumeKg = 1000.0)
        )
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.weeklyWorkoutsCount)
    }
}
