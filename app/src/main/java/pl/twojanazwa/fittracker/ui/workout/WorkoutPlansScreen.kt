package pl.twojanazwa.fittracker.ui.workout

import android.widget.Toast
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import android.app.Application
import pl.twojanazwa.fittracker.data.AuthPreferences
import pl.twojanazwa.fittracker.data.ExerciseCatalog
import pl.twojanazwa.fittracker.model.BodyPartCategory
import pl.twojanazwa.fittracker.model.Exercise
import pl.twojanazwa.fittracker.model.FitnessLevel
import pl.twojanazwa.fittracker.model.WorkoutExercise
import pl.twojanazwa.fittracker.model.WorkoutPlan
import pl.twojanazwa.fittracker.ui.FitTrackerViewModelFactory
import pl.twojanazwa.fittracker.ui.theme.CardBorder
import pl.twojanazwa.fittracker.ui.theme.DarkBackground
import pl.twojanazwa.fittracker.ui.theme.DarkSurface
import pl.twojanazwa.fittracker.ui.theme.DarkSurfaceVariant
import pl.twojanazwa.fittracker.ui.theme.FitTrackerTheme
import pl.twojanazwa.fittracker.ui.theme.PrimaryTeal
import pl.twojanazwa.fittracker.ui.theme.TextSecondary
import pl.twojanazwa.fittracker.ui.workout.components.ExercisePreviewDialog
import pl.twojanazwa.fittracker.ui.workout.components.ExerciseThumbnail

val OrangeBadgeColor = Color(0xFFFF5722)

@Composable
fun WorkoutPlansScreen(
    viewModel: WorkoutPlansViewModel = run {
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

    // Modal exercise preview dialog
    state.previewExercise?.let { exercise ->
        ExercisePreviewDialog(
            exercise = exercise,
            onDismiss = { viewModel.dismissExercisePreview() },
            onAddExercise = { ex ->
                viewModel.addExerciseToEditingPlan(ex)
            }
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
                .background(DarkBackground)
        ) {
            when (val nav = state.navigationState) {
                is WorkoutNavigationState.PlanList -> {
                    PlanListContent(
                        state = state,
                        onToggleAiExpanded = { viewModel.toggleAiExpanded() },
                        onSelectLevel = { viewModel.updateAiLevel(it) },
                        onGoalChange = { viewModel.updateAiGoal(it) },
                        onDaysChange = { viewModel.updateAiDays(it.toIntOrNull() ?: 3) },
                        onEquipmentChange = { viewModel.updateAiEquipment(it) },
                        onNotesChange = { viewModel.updateAiNotes(it) },
                        onGenerateAiPlan = { viewModel.generateAiPlan() },
                        onStartNewPlan = { viewModel.startNewPlan() },
                        onEditPlan = { viewModel.editExistingPlan(it) },
                        onDeletePlan = { viewModel.deletePlan(it.id) }
                    )
                }
                is WorkoutNavigationState.EditPlan -> {
                    EditPlanContent(
                        state = state,
                        onTitleChange = { viewModel.updateEditingTitle(it) },
                        onDayChange = { viewModel.updateEditingDay(it) },
                        onTimeChange = { viewModel.updateEditingTime(it) },
                        onOpenAddExercise = { viewModel.openSelectBodyPart() },
                        onRemoveExercise = { viewModel.removeExerciseFromEditingPlan(it) },
                        onSetsChange = { id, sets -> viewModel.updateWorkoutExerciseSets(id, sets) },
                        onRepsChange = { id, reps -> viewModel.updateWorkoutExerciseReps(id, reps) },
                        onSave = { viewModel.saveCurrentPlan() },
                        onCancel = { viewModel.cancelEdit() }
                    )
                }
                is WorkoutNavigationState.SelectBodyPart -> {
                    SelectBodyPartContent(
                        customExerciseName = state.customExerciseName,
                        onCustomNameChange = { viewModel.updateCustomExerciseName(it) },
                        onAddCustom = { viewModel.addCustomExercise() },
                        onSelectCategory = { bodyPart -> viewModel.openSelectExercise(bodyPart) },
                        onClose = { viewModel.cancelEdit() }
                    )
                }
                is WorkoutNavigationState.SelectExercise -> {
                    SelectExerciseContent(
                        bodyPart = nav.bodyPart,
                        onBack = { viewModel.openSelectBodyPart() },
                        onExerciseClick = { exercise -> viewModel.showExercisePreview(exercise) },
                        onAddExercise = { exercise -> viewModel.addExerciseToEditingPlan(exercise) }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------
// 1. MAIN PLAN LIST SCREEN
// ---------------------------------------------------------------------
@Composable
fun PlanListContent(
    state: WorkoutPlansUiState,
    onToggleAiExpanded: () -> Unit,
    onSelectLevel: (FitnessLevel) -> Unit,
    onGoalChange: (String) -> Unit,
    onDaysChange: (String) -> Unit,
    onEquipmentChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onGenerateAiPlan: () -> Unit,
    onStartNewPlan: () -> Unit,
    onEditPlan: (WorkoutPlan) -> Unit,
    onDeletePlan: (WorkoutPlan) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        WorkoutHeader()

        // Trener AI Card
        TrenerAiCard(
            isExpanded = state.isAiExpanded,
            params = state.aiParams,
            onToggleExpanded = onToggleAiExpanded,
            onSelectLevel = onSelectLevel,
            onGoalChange = onGoalChange,
            onDaysChange = onDaysChange,
            onEquipmentChange = onEquipmentChange,
            onNotesChange = onNotesChange,
            onGenerate = onGenerateAiPlan
        )

        // Button "+ Nowy plan"
        Button(
            onClick = onStartNewPlan,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_new_plan"),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
            shape = RoundedCornerShape(26.dp)
        ) {
            Text(
                text = "+ Nowy plan",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        // List of saved plans
        if (state.plans.isNotEmpty()) {
            Text(
                text = "Twoje plany (${state.plans.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )

            state.plans.forEach { plan ->
                SavedPlanCard(
                    plan = plan,
                    onEdit = { onEditPlan(plan) },
                    onDelete = { onDeletePlan(plan) }
                )
            }
        }
    }
}

@Composable
fun WorkoutHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = pl.twojanazwa.fittracker.util.DateUtils.getCurrentDateText(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryTeal,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Plany treningowe",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        // Avatar Initial Circle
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
fun TrenerAiCard(
    isExpanded: Boolean,
    params: pl.twojanazwa.fittracker.model.AiTrainerParams,
    onToggleExpanded: () -> Unit,
    onSelectLevel: (FitnessLevel) -> Unit,
    onGoalChange: (String) -> Unit,
    onDaysChange: (String) -> Unit,
    onEquipmentChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onGenerate: () -> Unit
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
            // Card Title Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "TRENER AI",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal,
                        letterSpacing = 1.sp
                    )

                    // Orange AI Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(OrangeBadgeColor)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "• AI",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Text(
                    text = if (isExpanded) "Zwiń" else "Rozwiń",
                    fontSize = 12.sp,
                    color = PrimaryTeal,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { onToggleExpanded() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            if (!isExpanded) {
                // Collapsed state (Image 5)
                Text(
                    text = "Nie wiesz od czego zacząć? AI ułoży plan pod Twój poziom i cel. Możesz go potem dowolnie zmienić.",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )

                Button(
                    onClick = onToggleExpanded,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Ułóż plan z AI",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            } else {
                // Expanded state (Image 1)
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {

                    // Level Selector Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FitnessLevel.entries.forEach { level ->
                            val isSelected = params.level == level
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        if (isSelected) PrimaryTeal.copy(alpha = 0.15f)
                                        else DarkSurfaceVariant
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) PrimaryTeal else CardBorder,
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable { onSelectLevel(level) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = level.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) PrimaryTeal else TextSecondary
                                )
                            }
                        }
                    }

                    // Field: CEL
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "CEL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        DarkInputField(
                            value = params.goal,
                            onValueChange = onGoalChange,
                            placeholder = "np. Ogólna sprawność, Masa, Siła"
                        )
                    }

                    // Row: DNI W TYGODNIU & SPRZĘT
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "DNI W TYGODNIU",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                            DarkInputField(
                                value = params.daysPerWeek.toString(),
                                onValueChange = onDaysChange,
                                placeholder = "3",
                                keyboardType = KeyboardType.Number
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "SPRZĘT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                            DarkInputField(
                                value = params.equipment,
                                onValueChange = onEquipmentChange,
                                placeholder = "Siłownia"
                            )
                        }
                    }

                    // Field: UWAGI (OPCJONALNIE)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "UWAGI (OPCJONALNIE)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        DarkInputField(
                            value = params.notes,
                            onValueChange = onNotesChange,
                            placeholder = "np. kontuzja kolana, max 45 min"
                        )
                    }

                    // Button "Generuj plan"
                    Button(
                        onClick = onGenerate,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.height(44.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Generuj plan",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DarkInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = TextSecondary.copy(alpha = 0.6f), fontSize = 13.sp) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = DarkSurfaceVariant,
            unfocusedContainerColor = DarkSurfaceVariant,
            focusedBorderColor = PrimaryTeal,
            unfocusedBorderColor = CardBorder,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        )
    )
}

@Composable
fun SavedPlanCard(
    plan: WorkoutPlan,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
        color = DarkSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = plan.title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (plan.isAiGenerated) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(OrangeBadgeColor)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("AI", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${plan.dayOfWeek} • ${plan.time} • ${plan.exercises.size} ćwiczeń",
                        fontSize = 12.sp,
                        color = PrimaryTeal
                    )
                }

                Row {
                    IconButton(onClick = onEdit) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edytuj", tint = TextSecondary)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Usuń", tint = Color(0xFFFF5252))
                    }
                }
            }

            if (plan.exercises.isNotEmpty()) {
                HorizontalDivider(color = CardBorder, thickness = 0.5.dp)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    plan.exercises.take(3).forEach { item ->
                        Text(
                            text = "• ${item.exercise.name} (${item.sets} × ${item.reps} powt.)",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    if (plan.exercises.size > 3) {
                        Text(
                            text = "+ jeszcze ${plan.exercises.size - 3} ćwiczeń...",
                            fontSize = 11.sp,
                            color = PrimaryTeal
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------
// 2. EDYCJA PLANU SCREEN (Image 2)
// ---------------------------------------------------------------------
@Composable
fun EditPlanContent(
    state: WorkoutPlansUiState,
    onTitleChange: (String) -> Unit,
    onDayChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    onOpenAddExercise: () -> Unit,
    onRemoveExercise: (String) -> Unit,
    onSetsChange: (String, Int) -> Unit,
    onRepsChange: (String, Int) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    var isDayDropdownExpanded by remember { mutableStateOf(false) }
    val daysList = listOf("Poniedziałek", "Wtorek", "Środa", "Czwartek", "Piątek", "Sobota", "Niedziela")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        WorkoutHeader()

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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header "EDYCJA PLANU"
                Text(
                    text = "EDYCJA PLANU",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryTeal,
                    letterSpacing = 1.sp
                )

                // Field: Nazwa planu
                DarkInputField(
                    value = state.editingPlanTitle,
                    onValueChange = onTitleChange,
                    placeholder = "Nazwa planu",
                    modifier = Modifier.testTag("input_plan_title")
                )

                // Row: Dzień & Godzina
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Day Selector Dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
                                .clickable { isDayDropdownExpanded = true },
                            color = DarkSurfaceVariant
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = state.editingPlanDay,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = isDayDropdownExpanded,
                            onDismissRequest = { isDayDropdownExpanded = false },
                            modifier = Modifier.background(DarkSurfaceVariant)
                        ) {
                            daysList.forEach { day ->
                                DropdownMenuItem(
                                    text = { Text(day, color = Color.White) },
                                    onClick = {
                                        onDayChange(day)
                                        isDayDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Time Picker Input Field
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = state.editingPlanTime,
                            onValueChange = onTimeChange,
                            placeholder = { Text("18:00", color = TextSecondary) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = DarkSurfaceVariant,
                                unfocusedContainerColor = DarkSurfaceVariant,
                                focusedBorderColor = PrimaryTeal,
                                unfocusedBorderColor = CardBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }
                }

                // Exercises List inside Plan
                if (state.editingPlanExercises.isNotEmpty()) {
                    Text(
                        text = "Ćwiczenia w planie:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    state.editingPlanExercises.forEach { item ->
                        ExerciseRowItem(
                            item = item,
                            onRemove = { onRemoveExercise(item.id) },
                            onSetsChange = { sets -> onSetsChange(item.id, sets) },
                            onRepsChange = { reps -> onRepsChange(item.id, reps) }
                        )
                    }
                }

                // Button "+ Dodaj ćwiczenie"
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
                        .clickable { onOpenAddExercise() },
                    color = DarkSurfaceVariant
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "+ Dodaj ćwiczenie",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Action Buttons: Zapisz plan & Anuluj
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onSave,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("btn_save_plan")
                    ) {
                        Text(
                            text = "Zapisz plan",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }

                    Button(
                        onClick = onCancel,
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text(
                            text = "Anuluj",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseRowItem(
    item: WorkoutExercise,
    onRemove: () -> Unit,
    onSetsChange: (Int) -> Unit,
    onRepsChange: (Int) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
        color = DarkSurfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.exercise.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sets Counter
                    CounterControl(
                        label = "Serie",
                        value = item.sets,
                        onDecrement = { onSetsChange(item.sets - 1) },
                        onIncrement = { onSetsChange(item.sets + 1) }
                    )

                    // Reps Counter
                    CounterControl(
                        label = "Powt.",
                        value = item.reps,
                        onDecrement = { onRepsChange(item.reps - 1) },
                        onIncrement = { onRepsChange(item.reps + 1) }
                    )
                }
            }

            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Usuń ćwiczenie",
                    tint = Color(0xFFFF5252)
                )
            }
        }
    }
}

@Composable
fun CounterControl(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = "$label:", fontSize = 11.sp, color = TextSecondary)
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(DarkSurface)
                .clickable { onDecrement() }
                .minimumInteractiveComponentSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.Remove, contentDescription = "Zmniejsz wartość", tint = Color.White, modifier = Modifier.size(14.dp))
        }
        Text(text = "$value", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal)
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(DarkSurface)
                .clickable { onIncrement() }
                .minimumInteractiveComponentSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Zwiększ wartość", tint = Color.White, modifier = Modifier.size(14.dp))
        }
    }
}

// ---------------------------------------------------------------------
// 3. WYBIERZ PARTIĘ SCREEN (Image 3)
// ---------------------------------------------------------------------
@Composable
fun SelectBodyPartContent(
    customExerciseName: String,
    onCustomNameChange: (String) -> Unit,
    onAddCustom: () -> Unit,
    onSelectCategory: (BodyPartCategory) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header Row (Zamknij on left, Wybierz partię in middle)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = "Zamknij",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryTeal,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clickable { onClose() }
            )

            Text(
                text = "Wybierz partię",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 2-Column Grid of Body Part Categories
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(ExerciseCatalog.bodyParts) { category ->
                BodyPartCard(
                    category = category,
                    onClick = { onSelectCategory(category) }
                )
            }
        }

        // Bottom section: ALBO WPISZ WŁASNE
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Text(
                text = "ALBO WPISZ WŁASNE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customExerciseName,
                    onValueChange = onCustomNameChange,
                    placeholder = { Text("Nazwa ćwiczenia", color = TextSecondary, fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DarkSurface,
                        unfocusedContainerColor = DarkSurface,
                        focusedBorderColor = PrimaryTeal,
                        unfocusedBorderColor = CardBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Button(
                    onClick = onAddCustom,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = "Dodaj",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun BodyPartCard(
    category: BodyPartCategory,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = DarkSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = category.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${category.exerciseCount} ćwiczeń",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}

// ---------------------------------------------------------------------
// 4. WYBIERZ ĆWICZENIE Z PARTII SCREEN (Image 4)
// ---------------------------------------------------------------------
@Composable
fun SelectExerciseContent(
    bodyPart: BodyPartCategory,
    onBack: () -> Unit,
    onExerciseClick: (Exercise) -> Unit,
    onAddExercise: (Exercise) -> Unit
) {
    val exercises = remember(bodyPart) {
        ExerciseCatalog.getExercisesForBodyPart(bodyPart.id)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header (← Partie on left, Body Part name in middle)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clickable { onBack() }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Cofnij",
                    tint = PrimaryTeal,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Partie",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryTeal
                )
            }

            Text(
                text = bodyPart.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // List of exercises
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(exercises) { exercise ->
                ExerciseSelectionCard(
                    exercise = exercise,
                    onCardClick = { onExerciseClick(exercise) },
                    onAddClick = { onAddExercise(exercise) }
                )
            }
        }
    }
}

@Composable
fun ExerciseSelectionCard(
    exercise: Exercise,
    onCardClick: () -> Unit,
    onAddClick: () -> Unit
) {
    var isAdded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
            .clickable { onCardClick() },
        color = DarkSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Image Thumbnail (crimson gym background with custom canvas graphic)
                ExerciseThumbnail(imageResType = exercise.imageResType)

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = exercise.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${exercise.defaultSets} serie × ${exercise.defaultReps} powt.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            // Plus icon button on right
            IconButton(
                onClick = {
                    onAddClick()
                    isAdded = true
                }
            ) {
                Icon(
                    imageVector = if (isAdded) Icons.Default.Check else Icons.Default.Add,
                    contentDescription = "Dodaj ćwiczenie",
                    tint = if (isAdded) PrimaryTeal else TextSecondary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WorkoutPlansScreenPreview() {
    FitTrackerTheme {
        WorkoutPlansScreen()
    }
}
