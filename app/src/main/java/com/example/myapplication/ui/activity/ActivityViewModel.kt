package com.example.myapplication.ui.activity

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AuthPreferences
import com.example.myapplication.data.ExerciseRepository
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.model.CompletedWorkout
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ActivityUiState(
    val isTracking: Boolean = false,
    val isDemoMode: Boolean = false,
    val activityType: String = "Bieg", // Bieg / Rower
    val distanceKm: Double = 0.0,
    val elapsedSeconds: Long = 0L,
    val paceText: String = "- min/km",
    val kcalBurned: Int = 0,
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

class ActivityViewModel(
    application: Application,
    private val repository: ExerciseRepository = createDefaultRepository(application)
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ActivityUiState())
    val uiState: StateFlow<ActivityUiState> = _uiState.asStateFlow()

    private var trackingJob: Job? = null
    private var locationManager: LocationManager? = null
    private var locationListener: LocationListener? = null
    private var lastLocation: Location? = null

    fun setActivityType(type: String) {
        _uiState.update { it.copy(activityType = type) }
    }

    fun setDemoMode(isDemo: Boolean) {
        _uiState.update { it.copy(isDemoMode = isDemo) }
    }

    @SuppressLint("MissingPermission")
    fun startTracking(context: Context, isPermissionGranted: Boolean) {
        if (_uiState.value.isTracking) return

        val useDemo = !isPermissionGranted || _uiState.value.isDemoMode

        _uiState.update {
            it.copy(
                isTracking = true,
                isDemoMode = useDemo,
                distanceKm = 0.0,
                elapsedSeconds = 0L,
                paceText = "- min/km",
                kcalBurned = 0,
                toastMessage = if (useDemo) "Tryb demonstracyjny: Aktywność $it.activityType" else "GPS Aktywny: Śledzenie $it.activityType"
            )
        }

        if (!useDemo) {
            // Setup Real GPS LocationManager
            try {
                locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                locationListener = object : LocationListener {
                    override fun onLocationChanged(loc: Location) {
                        lastLocation?.let { prev ->
                            val results = FloatArray(1)
                            Location.distanceBetween(prev.latitude, prev.longitude, loc.latitude, loc.longitude, results)
                            val distMeters = results[0]
                            if (distMeters > 0.5) { // Filter tiny GPS jitter
                                val distKm = distMeters / 1000.0
                                _uiState.update { state ->
                                    val updatedDist = state.distanceKm + distKm
                                    val newKcal = (updatedDist * 65).toInt()
                                    state.copy(
                                        distanceKm = updatedDist,
                                        kcalBurned = newKcal
                                    )
                                }
                            }
                        }
                        lastLocation = loc
                    }
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }

                locationManager?.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    1000L,
                    1f,
                    locationListener!!
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(isDemoMode = true) }
            }
        }

        // Timer and ticker coroutine
        trackingJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    val newSec = state.elapsedSeconds + 1
                    val newDist = if (state.isDemoMode) {
                        val speed = if (state.activityType == "Bieg") 0.0035 else 0.0075
                        state.distanceKm + speed
                    } else {
                        state.distanceKm
                    }

                    val newKcal = (newDist * 65).toInt()
                    val pace = if (newDist > 0.02) {
                        val totalMins = newSec / 60.0
                        val paceMin = (totalMins / newDist).toInt()
                        val paceSec = ((totalMins / newDist - paceMin) * 60).toInt().coerceIn(0, 59)
                        String.format(Locale.US, "%d:%02d min/km", paceMin, paceSec)
                    } else {
                        "- min/km"
                    }

                    state.copy(
                        elapsedSeconds = newSec,
                        distanceKm = newDist,
                        kcalBurned = newKcal,
                        paceText = pace
                    )
                }
            }
        }
    }

    fun stopAndSaveTracking() {
        trackingJob?.cancel()
        stopGpsUpdates()

        val state = _uiState.value
        val dist = state.distanceKm

        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val currentDate = dateFormat.format(Date())
        val durationMins = (state.elapsedSeconds / 60).toInt().coerceAtLeast(1)

        val completedWorkout = CompletedWorkout(
            id = UUID.randomUUID().toString(),
            title = if (state.isDemoMode) "${state.activityType} (Demo)" else state.activityType,
            dateText = "$currentDate • $durationMins min",
            durationMinutes = durationMins,
            distanceKm = String.format(Locale.US, "%.2f", dist).toDouble()
        )

        viewModelScope.launch {
            repository.addCompletedWorkout(completedWorkout)
            _uiState.update {
                ActivityUiState(
                    toastMessage = "Zapisano aktywność: ${completedWorkout.title} (${String.format(Locale.US, "%.2f", dist)} km)!"
                )
            }
        }
    }

    fun cancelTracking() {
        trackingJob?.cancel()
        stopGpsUpdates()
        _uiState.update {
            ActivityUiState(
                toastMessage = "Anulowano aktywność"
            )
        }
    }

    private fun stopGpsUpdates() {
        try {
            locationListener?.let {
                locationManager?.removeUpdates(it)
            }
        } catch (e: Exception) {
            // Ignore
        }
        locationManager = null
        locationListener = null
        lastLocation = null
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
