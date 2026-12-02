package com.example.myapplication

import android.app.Application
import com.example.myapplication.data.ExerciseRepository
import com.example.myapplication.model.CompletedWorkout
import com.example.myapplication.ui.statistics.StatisticsViewModel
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
class StatisticsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private lateinit var application: Application
    private lateinit var repository: ExerciseRepository
    private lateinit var viewModel: StatisticsViewModel

    @Before
    fun setUp() {
        application = mockk(relaxed = true)
        val planDao = FakeWorkoutPlanDao()
        val historyDao = FakeCompletedWorkoutDao()
        repository = ExerciseRepository(planDao, historyDao, "test_user")
        viewModel = StatisticsViewModel(application, repository)
    }

    @Test
    fun initialUiState_emptyHistory_calculatesZeroTotals() = runTest(testDispatcher) {
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(0, state.totalWorkouts)
        assertEquals(0, state.totalHours)
        assertEquals(0.0, state.totalDistanceKm, 0.01)
    }

    @Test
    fun historyState_sampleWorkouts_calculatesTotalHoursAndDistance() = runTest(testDispatcher) {
        repository.addCompletedWorkout(
            CompletedWorkout(id = "w1", title = "Bieg Demo", dateText = "01.12", durationMinutes = 120, distanceKm = 10.5)
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.totalWorkouts)
        assertEquals(2, state.totalHours)
        assertEquals(10.5, state.totalDistanceKm, 0.01)
    }

    @Test
    fun toggleReminder_switchToggled_updatesState() = runTest(testDispatcher) {
        viewModel.toggleReminder(false)
        advanceUntilIdle()
        assertEquals(false, viewModel.uiState.value.isReminderEnabled)
    }
}
