package com.example.myapplication.ui.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.theme.CardBorder
import com.example.myapplication.ui.theme.DarkBackground
import android.app.Application
import androidx.compose.ui.platform.LocalContext
import com.example.myapplication.data.AuthPreferences
import com.example.myapplication.ui.FitTrackerViewModelFactory
import com.example.myapplication.ui.theme.DarkSurface
import com.example.myapplication.ui.theme.DarkSurfaceVariant
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.PrimaryTeal
import com.example.myapplication.ui.theme.TextSecondary
import com.example.myapplication.util.DateUtils

@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel = run {
        val context = LocalContext.current
        val application = context.applicationContext as Application
        val authPrefs = remember { AuthPreferences(context) }
        val userId = authPrefs.currentUserId ?: "anonymous"
        val factory = remember(userId) { FitTrackerViewModelFactory(application) }
        viewModel(key = userId, factory = factory)
    }
) {
    val state by viewModel.uiState.collectAsState()
    var isDropdownExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = DateUtils.getCurrentDateText(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryTeal,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Statystyki",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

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

        // 1. SECTION: POSTĘP OBCIĄŻENIA (Line chart & dropdown matching screenshot)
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
                // Top Row: Title & Range
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "POSTĘP OBCIĄŻENIA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = state.progressRangeText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal
                    )
                }

                // Exercise Dropdown Selector
                Box {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                            .clickable { isDropdownExpanded = true },
                        color = DarkSurfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = state.selectedExercise,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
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
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false },
                        modifier = Modifier.background(DarkSurfaceVariant)
                    ) {
                        state.availableExercises.forEach { ex ->
                            DropdownMenuItem(
                                text = { Text(ex, color = Color.White) },
                                onClick = {
                                    viewModel.setSelectedExercise(ex)
                                    isDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Canvas Line Chart Box matching screenshot
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkSurfaceVariant)
                        .border(1.dp, CardBorder, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)) {
                        val w = size.width
                        val h = size.height

                        // Draw 3 horizontal grid lines
                        val gridColor = Color(0xFF23374A)
                        drawLine(gridColor, Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 1f)
                        drawLine(gridColor, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 1f)
                        drawLine(gridColor, Offset(0f, h * 0.75f), Offset(w, h * 0.75f), strokeWidth = 1f)

                        val points = state.weightProgression
                        if (points.isNotEmpty()) {
                            val minVal = points.minOf { it.second } * 0.9
                            val maxVal = points.maxOf { it.second } * 1.1
                            val valRange = (maxVal - minVal).coerceAtLeast(1.0)

                            val path = Path()
                            val coords = points.mapIndexed { idx, pair ->
                                val x = (idx.toFloat() / (points.size - 1).coerceAtLeast(1)) * w
                                val y = h - ((pair.second - minVal) / valRange * h).toFloat()
                                Offset(x, y)
                            }

                            coords.forEachIndexed { idx, pt ->
                                if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                            }

                            // Draw line path
                            drawPath(path, color = PrimaryTeal, style = Stroke(width = 3f))

                            // Draw data points (glowing teal circles)
                            coords.forEach { pt ->
                                drawCircle(PrimaryTeal, radius = 5f, center = pt)
                                drawCircle(Color.White, radius = 2f, center = pt)
                            }
                        }
                    }
                }
            }
        }

        // 2. SECTION: ŁĄCZNIE (13 TRENINGI, 10 GODZINY, 5.4 KM) matching screenshot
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "ŁĄCZNIE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TotalMetricBox(
                        value = "${state.totalWorkouts}",
                        label = "TRENINGI",
                        modifier = Modifier.weight(1f)
                    )
                    TotalMetricBox(
                        value = "${state.totalHours}",
                        label = "GODZINY",
                        modifier = Modifier.weight(1f)
                    )
                    TotalMetricBox(
                        value = "${state.totalDistanceKm}",
                        label = "KM",
                        isHighlight = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. SECTION: PRZYPOMNIENIA (Switch toggle matching screenshot)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, CardBorder, RoundedCornerShape(20.dp)),
            color = DarkSurface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "PRZYPOMNIENIA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Powiadomienie 30 min przed treningiem z planu.",
                        fontSize = 13.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Wt 18:00 • Cz 18:30",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                Switch(
                    checked = state.isReminderEnabled,
                    onCheckedChange = { viewModel.toggleReminder(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = PrimaryTeal,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = DarkSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
fun TotalMetricBox(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    isHighlight: Boolean = false
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (isHighlight) 1.5.dp else 1.dp,
                color = if (isHighlight) PrimaryTeal else CardBorder,
                shape = RoundedCornerShape(16.dp)
            ),
        color = if (isHighlight) PrimaryTeal.copy(alpha = 0.12f) else DarkSurfaceVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (isHighlight) PrimaryTeal else Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StatisticsScreenPreview() {
    MyApplicationTheme {
        StatisticsScreen()
    }
}
