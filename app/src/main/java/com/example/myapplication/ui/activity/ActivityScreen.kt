package com.example.myapplication.ui.activity

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.theme.CardBorder
import com.example.myapplication.ui.theme.DarkBackground
import com.example.myapplication.ui.theme.DarkSurface
import com.example.myapplication.ui.theme.DarkSurfaceVariant
import android.app.Application
import com.example.myapplication.data.AuthPreferences
import com.example.myapplication.ui.FitTrackerViewModelFactory
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.PrimaryTeal
import com.example.myapplication.ui.theme.TextSecondary

@Composable
fun ActivityScreen(
    viewModel: ActivityViewModel = run {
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
    val context = LocalContext.current

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    // Location Permission Launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startTracking(context, isPermissionGranted = true)
        } else {
            Toast.makeText(context, "Odmowa uprawnień GPS. Uruchomiono tryb demonstracyjny.", Toast.LENGTH_LONG).show()
            viewModel.startTracking(context, isPermissionGranted = false)
        }
    }

    val formatTime = remember(state.elapsedSeconds) {
        val mins = state.elapsedSeconds / 60
        val secs = state.elapsedSeconds % 60
        String.format(java.util.Locale.getDefault(), "%d:%02d", mins, secs)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBackground)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // Header ("PIĄTEK, 27.11 / Aktywność / JA")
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
                    text = "Aktywność",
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
                    text = "JA",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryTeal
                )
            }
        }

        // Activity Type Switcher (Bieg / Rower)
        if (!state.isTracking) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface, RoundedCornerShape(16.dp))
                    .padding(4.dp)
            ) {
                listOf("Bieg", "Rower").forEach { type ->
                    val isSelected = state.activityType == type
                    Button(
                        onClick = { viewModel.setActivityType(type) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) PrimaryTeal else Color.Transparent,
                            contentColor = if (isSelected) Color.Black else TextSecondary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (type == "Bieg") Icons.Default.DirectionsRun else Icons.Default.DirectionsBike,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(type, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Main Activity Card (ŚLEDZENIE AKTYWNOŚCI) matching screenshot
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "ŚLEDZENIE AKTYWNOŚCI (${state.activityType.uppercase()})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryTeal,
                    letterSpacing = 1.sp
                )

                // Big Distance Display
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = String.format(java.util.Locale.getDefault(), "%.2f", state.distanceKm),
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "km",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryTeal,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }

                // 3 Metric Cards Row (CZAS, TEMPO, KCAL)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricCard(
                        label = "CZAS",
                        value = formatTime,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "TEMPO",
                        value = state.paceText,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "KCAL",
                        value = "${state.kcalBurned}",
                        isHighlight = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Map Route Preview Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkSurfaceVariant)
                        .border(1.dp, CardBorder, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!state.isTracking) {
                        Text(
                            text = "Trasa pojawi się po starcie",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    } else {
                        // Live Canvas Route Simulator / Drawing
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            // Draw grid lines
                            drawLine(Color.DarkGray, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 1f)
                            drawLine(Color.DarkGray, Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), strokeWidth = 1f)

                            // Draw simulated GPS route path
                            val path = Path().apply {
                                moveTo(w * 0.2f, h * 0.8f)
                                cubicTo(w * 0.4f, h * 0.2f, w * 0.6f, h * 0.9f, w * 0.8f + (state.distanceKm * 10f).toFloat(), h * 0.3f)
                            }
                            drawPath(path, color = PrimaryTeal, style = Stroke(width = 4f))

                            // Draw current location pulsing dot
                            drawCircle(PrimaryTeal, radius = 8f, center = Offset(w * 0.8f + (state.distanceKm * 10f).toFloat(), h * 0.3f))
                            drawCircle(Color.White, radius = 4f, center = Offset(w * 0.8f + (state.distanceKm * 10f).toFloat(), h * 0.3f))
                        }
                    }
                }

                // Action Buttons (Start GPS / Zakończ / Anuluj)
                if (!state.isTracking) {
                    Button(
                        onClick = {
                            val permCheck = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            )
                            if (permCheck == PackageManager.PERMISSION_GRANTED) {
                                viewModel.startTracking(context, isPermissionGranted = true)
                            } else {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = "Start GPS",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.stopAndSaveTracking() },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .height(52.dp)
                        ) {
                            Text(
                                text = "Zakończ i Zapisz",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }

                        Button(
                            onClick = { viewModel.cancelTracking() },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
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
}
}

@Composable
fun MetricCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    isHighlight: Boolean = false
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = 1.dp,
                color = if (isHighlight) PrimaryTeal else CardBorder,
                shape = RoundedCornerShape(14.dp)
            ),
        color = if (isHighlight) PrimaryTeal.copy(alpha = 0.12f) else DarkSurfaceVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = 16.sp,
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

@Preview(showBackground = true)
@Composable
fun ActivityScreenPreview() {
    MyApplicationTheme {
        ActivityScreen()
    }
}
