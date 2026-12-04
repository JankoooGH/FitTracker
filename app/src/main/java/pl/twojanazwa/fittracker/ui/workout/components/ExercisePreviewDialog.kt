package pl.twojanazwa.fittracker.ui.workout.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil3.compose.SubcomposeAsyncImage
import pl.twojanazwa.fittracker.model.Exercise
import pl.twojanazwa.fittracker.ui.theme.CardBorder
import pl.twojanazwa.fittracker.ui.theme.DarkSurface
import pl.twojanazwa.fittracker.ui.theme.DarkSurfaceVariant
import pl.twojanazwa.fittracker.ui.theme.PrimaryTeal
import pl.twojanazwa.fittracker.ui.theme.TextSecondary

@Composable
fun ExerciseThumbnail(
    imageResType: String,
    modifier: Modifier = Modifier.size(60.dp, 44.dp)
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF8B0000),
                        Color(0xFF3A0000)
                    )
                )
            )
            .border(1.dp, Color(0xFF4A1010), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val colorTeal = Color(0xFF10E7B6)
            val colorBody = Color(0xFFE0E0E0)
            val colorAccent = Color(0xFFFF9800)

            when (imageResType) {
                "plank" -> {
                    drawCircle(colorBody, radius = 4f, center = Offset(w * 0.2f, h * 0.4f))
                    drawLine(colorBody, start = Offset(w * 0.2f, h * 0.4f), end = Offset(w * 0.75f, h * 0.45f), strokeWidth = 5f)
                    drawLine(colorTeal, start = Offset(w * 0.25f, h * 0.42f), end = Offset(w * 0.28f, h * 0.65f), strokeWidth = 3f)
                    drawLine(colorTeal, start = Offset(w * 0.28f, h * 0.65f), end = Offset(w * 0.4f, h * 0.65f), strokeWidth = 3f)
                    drawLine(colorBody, start = Offset(w * 0.75f, h * 0.45f), end = Offset(w * 0.85f, h * 0.65f), strokeWidth = 4f)
                    drawLine(Color.Gray, start = Offset(w * 0.1f, h * 0.7f), end = Offset(w * 0.9f, h * 0.7f), strokeWidth = 2f)
                }
                "crunches" -> {
                    drawLine(Color.Gray, start = Offset(w * 0.1f, h * 0.75f), end = Offset(w * 0.9f, h * 0.75f), strokeWidth = 2f)
                    drawLine(colorBody, start = Offset(w * 0.25f, h * 0.6f), end = Offset(w * 0.5f, h * 0.73f), strokeWidth = 5f)
                    drawCircle(colorBody, radius = 4f, center = Offset(w * 0.2f, h * 0.5f))
                    drawLine(colorBody, start = Offset(w * 0.5f, h * 0.73f), end = Offset(w * 0.65f, h * 0.45f), strokeWidth = 4f)
                    drawLine(colorBody, start = Offset(w * 0.65f, h * 0.45f), end = Offset(w * 0.75f, h * 0.75f), strokeWidth = 4f)
                }
                "leg_raises" -> {
                    drawLine(Color.White, start = Offset(w * 0.2f, h * 0.15f), end = Offset(w * 0.8f, h * 0.15f), strokeWidth = 3f)
                    drawLine(colorBody, start = Offset(w * 0.4f, h * 0.15f), end = Offset(w * 0.5f, h * 0.35f), strokeWidth = 4f)
                    drawCircle(colorBody, radius = 4f, center = Offset(w * 0.5f, h * 0.38f))
                    drawLine(colorBody, start = Offset(w * 0.5f, h * 0.38f), end = Offset(w * 0.5f, h * 0.65f), strokeWidth = 5f)
                    drawLine(colorTeal, start = Offset(w * 0.5f, h * 0.65f), end = Offset(w * 0.85f, h * 0.65f), strokeWidth = 4f)
                }
                "russian_twist" -> {
                    drawCircle(colorBody, radius = 4f, center = Offset(w * 0.35f, h * 0.35f))
                    drawLine(colorBody, start = Offset(w * 0.35f, h * 0.35f), end = Offset(w * 0.5f, h * 0.7f), strokeWidth = 5f)
                    drawLine(colorBody, start = Offset(w * 0.5f, h * 0.7f), end = Offset(w * 0.75f, h * 0.5f), strokeWidth = 4f)
                    drawCircle(colorAccent, radius = 5f, center = Offset(w * 0.55f, h * 0.45f))
                }
                "bench_press" -> {
                    drawLine(Color.Gray, start = Offset(w * 0.15f, h * 0.65f), end = Offset(w * 0.85f, h * 0.65f), strokeWidth = 3f)
                    drawLine(colorBody, start = Offset(w * 0.2f, h * 0.6f), end = Offset(w * 0.7f, h * 0.6f), strokeWidth = 5f)
                    drawLine(Color.Yellow, start = Offset(w * 0.45f, h * 0.25f), end = Offset(w * 0.45f, h * 0.25f), strokeWidth = 2f)
                    drawCircle(Color.Yellow, radius = 5f, center = Offset(w * 0.45f, h * 0.25f))
                }
                "squat" -> {
                    drawCircle(colorBody, radius = 4f, center = Offset(w * 0.5f, h * 0.3f))
                    drawLine(Color.Yellow, start = Offset(w * 0.2f, h * 0.32f), end = Offset(w * 0.8f, h * 0.32f), strokeWidth = 4f)
                    val path = Path().apply {
                        moveTo(w * 0.5f, h * 0.35f)
                        lineTo(w * 0.35f, h * 0.55f)
                        lineTo(w * 0.5f, h * 0.8f)
                    }
                    drawPath(path, color = colorBody, style = Stroke(width = 4f))
                }
                else -> {
                    drawCircle(colorTeal, radius = 6f, center = Offset(w * 0.5f, h * 0.4f))
                    drawLine(colorBody, start = Offset(w * 0.25f, h * 0.7f), end = Offset(w * 0.75f, h * 0.7f), strokeWidth = 3f)
                }
            }
        }
    }
}

@Composable
fun ExercisePreviewDialog(
    exercise: Exercise,
    onDismiss: () -> Unit,
    onAddExercise: (Exercise) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = DarkSurface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = PrimaryTeal
                        )
                        Text(
                            text = "Podgląd ćwiczenia",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryTeal
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Zamknij",
                            tint = TextSecondary
                        )
                    }
                }

                // Illustration / Image Preview Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF15222D),
                                    Color(0xFF0B1218)
                                )
                            )
                        )
                        .border(1.dp, CardBorder, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (exercise.gifUrl != null) {
                        val context = LocalContext.current
                        val imageLoader = remember(context) {
                            coil3.ImageLoader.Builder(context)
                                .components {
                                    add(coil3.gif.AnimatedImageDecoder.Factory())
                                }
                                .build()
                        }
                        SubcomposeAsyncImage(
                            model = exercise.gifUrl,
                            imageLoader = imageLoader,
                            contentDescription = exercise.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            loading = {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = PrimaryTeal,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            },
                            error = {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Nie udało się wczytać obrazu",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        )
                    } else {
                        ExerciseThumbnail(
                            imageResType = exercise.imageResType,
                            modifier = Modifier.size(160.dp, 100.dp)
                        )
                    }
                }

                // Title & Subtitle
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = exercise.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${exercise.defaultSets} serie × ${exercise.defaultReps} powt." +
                                (if (exercise.defaultWeightKg != null) " (${exercise.defaultWeightKg} kg)" else ""),
                        fontSize = 14.sp,
                        color = PrimaryTeal,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Equipment Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .background(DarkSurfaceVariant, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Sprzęt: ${exercise.equipmentRequired}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                // Target Muscles
                if (exercise.targetMuscles.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Zaangażowane partie mięśniowe:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            exercise.targetMuscles.forEach { muscle ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PrimaryTeal.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = muscle,
                                        fontSize = 11.sp,
                                        color = PrimaryTeal,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Description
                if (exercise.description.isNotBlank()) {
                    Text(
                        text = exercise.description,
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }

                // Instructions Step-by-Step
                if (exercise.instructions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Instrukcja krok po kroku:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        exercise.instructions.forEachIndexed { index, step ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryTeal),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                }
                                Text(
                                    text = step,
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                    ) {
                        Text("Zamknij")
                    }

                    Button(
                        onClick = {
                            onAddExercise(exercise)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1.5f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Dodaj do planu",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
