package com.example.myapplication

import android.app.Application
import com.example.myapplication.data.ExerciseRepository
import com.example.myapplication.data.local.AppDatabase

class FitTrackerApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    private var activeRepository: ExerciseRepository? = null
    private var activeUserId: String? = null

    @Synchronized
    fun getRepositoryForUser(userId: String): ExerciseRepository {
        if (activeRepository == null || activeUserId != userId) {
            activeUserId = userId
            activeRepository = ExerciseRepository(
                planDao = database.workoutPlanDao(),
                historyDao = database.completedWorkoutDao(),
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
