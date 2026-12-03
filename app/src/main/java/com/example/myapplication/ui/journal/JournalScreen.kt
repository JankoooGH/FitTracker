package com.example.myapplication.ui.journal

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.model.CompletedWorkout
import com.example.myapplication.model.WorkoutPlan
import com.example.myapplication.ui.journal.components.CompletedWorkoutPreviewDialog
import com.example.myapplication.ui.theme.CardBorder
import com.example.myapplication.ui.theme.DarkBackground
import com.example.myapplication.ui.theme.DarkSurface
import com.example.myapplication.ui.theme.DarkSurfaceVariant
import com.example.myapplication.ui.theme.MyApplicationTheme
import android.app.Application
import com.example.myapplication.data.AuthPreferences
import com.example.myapplication.ui.FitTrackerViewModelFactory
import com.example.myapplication.ui.theme.PrimaryTeal
import com.example.myapplication.ui.theme.TextSecondary
import com.example.myapplication.ui.workout.OrangeBadgeColor

@Composable
fun JournalScreen(
    viewModel: JournalViewModel = run {
        val context = LocalContext.current
        val application = context.applicationContext as Application
        val authPrefs = remember { AuthPreferences(context) }
        val userId = authPrefs.currentUserId ?: "anonymous"
        val factory = remember(userId) { FitTrackerViewModelFactory(application) }
        viewModel(key = userId, factory = factory)
    }
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    // Confirmation AlertDialog for Clearing History
    if (state.isClearHistoryDialogVisible) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissClearHistoryDialog() },
            title = {
                Text(
                    text = "Wyczyścić historię?",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Text(
                    text = "Czy na pewno chcesz usunąć całą historię odbytych treningów? Tej operacji nie można cofnąć.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmClearHistory() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
                ) {
                    Text("Wyczyść", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissClearHistoryDialog() }) {
                    Text("Anuluj", color = TextSecondary)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Completed Workout Preview Dialog
    state.selectedHistoryItem?.let { completedWorkout ->
        CompletedWorkoutPreviewDialog(
            workout = completedWorkout,
            onDismiss = { viewModel.dismissHistoryPreview() }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DarkBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val activeSession = state.activeWorkout
            if (activeSession != null) {
                // FULL SCREEN DEDICATED ACTIVE WORKOUT SUBPAGE
                ActiveWorkoutScreen(
                    session = activeSession,
                    getPreviousHistory = { exName -> viewModel.getPreviousHistoryText(exName) },
                    onRepsChange = { viewModel.updateReps(it) },
                    onWeightChange = { viewModel.updateWeight(it) },
                    onSelectExerciseChip = { index -> viewModel.selectExerciseInWorkout(index) },
                    onSaveSet = { viewModel.saveCurrentSet() },
                    onFinishWorkout = { viewModel.finishWorkout() },
                    onMinimize = { /* Active workout stays running */ }
                )
            } else {
                // DEFAULT DASHBOARD VIEW
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkBackground)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    JournalHeader()

                    UpcomingWorkoutCard(
                        plan = state.upcomingPlan,
                        onStartWorkout = { viewModel.startWorkout(it) }
                    )

                    WeeklyStatsCard(
                        workoutsCount = state.weeklyWorkoutsCount,
                        kcal = state.weeklyKcal
                    )

                    WorkoutHistorySection(
                        historyList = state.workoutHistory,
                        onClearHistory = { viewModel.showClearHistoryDialog() },
                        onDeleteHistoryItem = { viewModel.deleteHistoryItem(it) },
                        onPreviewHistoryItem = { viewModel.showHistoryPreview(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun JournalHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = com.example.myapplication.util.DateUtils.getCurrentDateText(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryTeal,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Dzień dobry",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        // Avatar Initials Circle "JK"
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(DarkSurfaceVariant)
                .border(2.dp, PrimaryTeal, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "JK",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryTeal
            )
        }
    }
}

@Composable
fun UpcomingWorkoutCard(
    plan: WorkoutPlan?,
    onStartWorkout: (WorkoutPlan?) -> Unit
) {
    if (plan == null) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, CardBorder, RoundedCornerShape(20.dp)),
            color = DarkSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Brak zaplanowanych treningów",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Utwórz własny plan lub skorzystaj z Trenera AI w zakładce Plany.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }
        return
    }

    val displayPlan = plan
    val firstExercise = displayPlan.exercises.firstOrNull()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(20.dp)),
        color = DarkSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${displayPlan.dayOfWeek.uppercase()} • ${displayPlan.time}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryTeal,
                    letterSpacing = 1.sp
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(OrangeBadgeColor)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "• Trening za 18 h",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = displayPlan.title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "${displayPlan.exercises.size.coerceAtLeast(5)} ćwiczeń • ok. ${displayPlan.estimatedTimeMinutes} min",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp)),
                color = DarkSurfaceVariant
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = firstExercise?.exercise?.name ?: "Wyciskanie sztangi na ławce płaskiej",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricBox(
                            label = "SERIE",
                            value = "${firstExercise?.sets ?: 4}",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            label = "POWT.",
                            value = "${firstExercise?.reps ?: 8}",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            label = "KG",
                            value = "${firstExercise?.weightKg?.toInt() ?: 0}",
                            isHighlight = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Button(
                onClick = { onStartWorkout(displayPlan) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.height(44.dp),
                contentPadding = PaddingValues(horizontal = 20.dp)
            ) {
                Text(
                    text = "Rozpocznij trening",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }
    }
}

@Composable
fun MetricBox(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    isHighlight: Boolean = false
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 1.dp,
                color = if (isHighlight) PrimaryTeal else CardBorder,
                shape = RoundedCornerShape(12.dp)
            ),
        color = if (isHighlight) PrimaryTeal.copy(alpha = 0.12f) else DarkSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isHighlight) PrimaryTeal else Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun WeeklyStatsCard(
    workoutsCount: Int,
    kcal: Int
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(20.dp)),
        color = DarkSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TEN TYDZIEŃ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                Text(
                    text = "$workoutsCount treningów",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryTeal
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val days = listOf("P", "W", "Ś", "C", "P", "S", "N")
                    val calendarDay = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK)
                    val activeDayIndex = when (calendarDay) {
                        java.util.Calendar.MONDAY -> 0
                        java.util.Calendar.TUESDAY -> 1
                        java.util.Calendar.WEDNESDAY -> 2
                        java.util.Calendar.THURSDAY -> 3
                        java.util.Calendar.FRIDAY -> 4
                        java.util.Calendar.SATURDAY -> 5
                        java.util.Calendar.SUNDAY -> 6
                        else -> 0
                    }
                    days.forEachIndexed { index, day ->
                        val isActive = index == activeDayIndex
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (isActive) PrimaryTeal else DarkSurfaceVariant)
                            )
                            Text(
                                text = day,
                                fontSize = 11.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                color = if (isActive) Color.White else TextSecondary
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$kcal",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "KCAL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun WorkoutHistorySection(
    historyList: List<CompletedWorkout>,
    onClearHistory: () -> Unit,
    onDeleteHistoryItem: (String) -> Unit,
    onPreviewHistoryItem: (CompletedWorkout) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HISTORIA",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp
            )

            if (historyList.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { onClearHistory() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Wyczyść historię",
                        tint = Color(0xFFFF5252),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Wyczyść",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF5252)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, CardBorder, RoundedCornerShape(20.dp)),
            color = DarkSurface
        ) {
            if (historyList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Brak historii treningów",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    historyList.forEachIndexed { index, item ->
                        WorkoutHistoryRow(
                            item = item,
                            onPreview = { onPreviewHistoryItem(item) },
                            onDelete = { onDeleteHistoryItem(item.id) }
                        )
                        if (index < historyList.size - 1) {
                            HorizontalDivider(color = CardBorder, thickness = 0.5.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkoutHistoryRow(
    item: CompletedWorkout,
    onPreview: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPreview() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = item.dateText,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val statText = when {
                item.distanceKm != null -> "${item.distanceKm} km"
                item.volumeKg != null -> "${item.volumeKg.toInt()} kg"
                else -> ""
            }

            Text(
                text = statText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryTeal
            )

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Usuń z historii",
                    tint = TextSecondary.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun JournalScreenPreview() {
    MyApplicationTheme {
        JournalScreen()
    }
}
