package com.example.myapplication

import com.example.myapplication.data.ExerciseRepository
import com.example.myapplication.data.local.CompletedWorkoutDao
import com.example.myapplication.data.local.CompletedWorkoutEntity
import com.example.myapplication.data.local.WorkoutPlanDao
import com.example.myapplication.data.local.WorkoutPlanEntity
import com.example.myapplication.model.AiTrainerParams
import com.example.myapplication.model.FitnessLevel
import com.example.myapplication.model.WorkoutPlan
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class FakeWorkoutPlanDao : WorkoutPlanDao {
    private val plans = mutableMapOf<String, WorkoutPlanEntity>()
    private val _flow = MutableStateFlow<List<WorkoutPlanEntity>>(emptyList())

    override suspend fun insertPlan(plan: WorkoutPlanEntity): Long {
        plans[plan.id] = plan
        _flow.value = plans.values.toList()
        return 1L
    }

    override suspend fun insertPlans(plansList: List<WorkoutPlanEntity>): List<Long> {
        plansList.forEach { plans[it.id] = it }
        _flow.value = plans.values.toList()
        return plansList.map { 1L }
    }

    override suspend fun deletePlanById(id: String, userId: String): Int {
        val plan = plans[id]
        return if (plan != null && plan.userId == userId) {
            plans.remove(id)
            _flow.value = plans.values.toList()
            1
        } else 0
    }

    override fun getAllPlans(userId: String): Flow<List<WorkoutPlanEntity>> {
        return _flow.map { list -> list.filter { it.userId == userId } }
    }
}

class FakeCompletedWorkoutDao : CompletedWorkoutDao {
    private val workouts = mutableMapOf<String, CompletedWorkoutEntity>()
    private val _flow = MutableStateFlow<List<CompletedWorkoutEntity>>(emptyList())

    override suspend fun insertCompletedWorkout(workout: CompletedWorkoutEntity): Long {
        workouts[workout.id] = workout
        _flow.value = workouts.values.toList()
        return 1L
    }

    override suspend fun deleteWorkoutById(id: String, userId: String): Int {
        val workout = workouts[id]
        return if (workout != null && workout.userId == userId) {
            workouts.remove(id)
            _flow.value = workouts.values.toList()
            1
        } else 0
    }

    override suspend fun deleteAllHistory(userId: String): Int {
        val toRemove = workouts.values.filter { it.userId == userId }.map { it.id }
        toRemove.forEach { workouts.remove(it) }
        _flow.value = workouts.values.toList()
        return toRemove.size
    }

    override fun getAllHistory(userId: String): Flow<List<CompletedWorkoutEntity>> {
        return _flow.map { list -> list.filter { it.userId == userId } }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ExerciseRepositoryTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var planDao: FakeWorkoutPlanDao
    private lateinit var historyDao: FakeCompletedWorkoutDao
    private lateinit var repository: ExerciseRepository
    private val testUserId = "test_user@fittracker.pl"

    @Before
    fun setUp() {
        planDao = FakeWorkoutPlanDao()
        historyDao = FakeCompletedWorkoutDao()
        repository = ExerciseRepository(planDao, historyDao, testUserId)
    }

    @Test
    fun generateAiPlan_daysParam3_returns3Plans() = runTest {
        val params = AiTrainerParams(level = FitnessLevel.BEGINNER, daysPerWeek = 3)
        val generated = repository.generateAiPlan(params)

        assertEquals(3, generated.size)
        val storedPlans = repository.plansState.first()
        assertEquals(3, storedPlans.size)
    }

    @Test
    fun generateAiPlan_daysParam7_returns7Plans() = runTest {
        val params = AiTrainerParams(level = FitnessLevel.ADVANCED, daysPerWeek = 7)
        val generated = repository.generateAiPlan(params)

        assertEquals(7, generated.size)
    }

    @Test
    fun savePlan_validPlan_persistsInRepository() = runTest {
        val plan = WorkoutPlan(id = "p1", title = "Mój Plan")
        repository.savePlan(plan)

        val storedPlans = repository.plansState.first()
        assertEquals(1, storedPlans.size)
        assertEquals("Mój Plan", storedPlans[0].title)
    }

    @Test
    fun deletePlan_existingPlan_removesFromRepository() = runTest {
        val plan = WorkoutPlan(id = "p1", title = "Do usunięcia")
        repository.savePlan(plan)
        repository.deletePlan("p1")

        val storedPlans = repository.plansState.first()
        assertTrue(storedPlans.isEmpty())
    }
}
