package pl.twojanazwa.fittracker

import android.app.Application
import pl.twojanazwa.fittracker.data.ExerciseRepository
import pl.twojanazwa.fittracker.data.local.AppDatabase
import pl.twojanazwa.fittracker.data.local.CompletedWorkoutDao
import pl.twojanazwa.fittracker.data.local.WorkoutPlanDao

class FitTrackerApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    private var activeRepository: ExerciseRepository? = null
    private var activeUserId: String? = null

    @Synchronized
    fun getRepositoryForUser(
        userId: String,
        planDao: WorkoutPlanDao? = null,
        historyDao: CompletedWorkoutDao? = null
    ): ExerciseRepository {
        if (activeRepository == null || activeUserId != userId) {
            activeUserId = userId
            val pDao = planDao ?: database.workoutPlanDao()
            val hDao = historyDao ?: database.completedWorkoutDao()
            activeRepository = ExerciseRepository(
                planDao = pDao,
                historyDao = hDao,
                userId = userId
            )
        }
        return activeRepository!!
    }

    @Synchronized
    fun clearUserSessionRepository() {
        activeRepository = null
        activeUserId = null
    }
}
