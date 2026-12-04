package pl.twojanazwa.fittracker.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pl.twojanazwa.fittracker.FitTrackerApp
import pl.twojanazwa.fittracker.data.AuthPreferences
import pl.twojanazwa.fittracker.ui.activity.ActivityViewModel
import pl.twojanazwa.fittracker.ui.journal.JournalViewModel
import pl.twojanazwa.fittracker.ui.statistics.StatisticsViewModel
import pl.twojanazwa.fittracker.ui.workout.WorkoutPlansViewModel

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
