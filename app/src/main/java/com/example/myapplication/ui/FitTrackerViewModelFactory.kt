package com.example.myapplication.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.FitTrackerApp
import com.example.myapplication.data.AuthPreferences
import com.example.myapplication.ui.activity.ActivityViewModel
import com.example.myapplication.ui.journal.JournalViewModel
import com.example.myapplication.ui.statistics.StatisticsViewModel
import com.example.myapplication.ui.workout.WorkoutPlansViewModel

class FitTrackerViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val app = application as FitTrackerApp
        val authPrefs = AuthPreferences(application)
        val userId = authPrefs.currentUserId ?: throw IllegalStateException("Brak zalogowanego użytkownika!")
        val repository = app.getRepositoryForUser(userId)

        return when {
            modelClass.isAssignableFrom(WorkoutPlansViewModel::class.java) -> {
                WorkoutPlansViewModel(application, repository) as T
            }
            modelClass.isAssignableFrom(JournalViewModel::class.java) -> {
                JournalViewModel(application, repository) as T
            }
            modelClass.isAssignableFrom(ActivityViewModel::class.java) -> {
                ActivityViewModel(application, repository) as T
            }
            modelClass.isAssignableFrom(StatisticsViewModel::class.java) -> {
                StatisticsViewModel(application, repository) as T
            }
            else -> throw IllegalArgumentException("Nieznana klasa ViewModel: ${modelClass.name}")
        }
    }
}
