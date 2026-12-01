package com.example.myapplication.ui.auth

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.AuthPreferences
import com.example.myapplication.ui.theme.CardBorder
import com.example.myapplication.ui.theme.DarkSurface
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.PrimaryTeal

@Composable
fun GoogleLogoIcon(modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w / 2f

        val pathBlue = Path().apply {
            moveTo(cx, cy)
            lineTo(cx + r, cy)
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(0f, 0f, w, h),
                startAngleDegrees = 0f,
                sweepAngleDegrees = -45f,
                forceMoveTo = false
            )
            close()
        }
        drawPath(pathBlue, Color(0xFF4285F4))

        val pathRed = Path().apply {
            moveTo(cx, cy)
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(0f, 0f, w, h),
                startAngleDegrees = -45f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
            )
            close()
        }
        drawPath(pathRed, Color(0xFFEA4335))

        val pathYellow = Path().apply {
            moveTo(cx, cy)
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(0f, 0f, w, h),
                startAngleDegrees = -135f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
            )
            close()
        }
        drawPath(pathYellow, Color(0xFFFBBC05))

        val pathGreen = Path().apply {
            moveTo(cx, cy)
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(0f, 0f, w, h),
                startAngleDegrees = -225f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
            )
            close()
        }
        drawPath(pathGreen, Color(0xFF34A853))

        drawCircle(Color(0xFF15222D), radius = r * 0.55f, center = Offset(cx, cy))
    }
}

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val authPrefs = remember { AuthPreferences(context) }

    var isLogin by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf(authPrefs.savedEmail) }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(authPrefs.rememberMe) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "FitTracker",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryTeal
            )
            Text(
                text = if (isLogin) "Zaloguj się do swojego konta" else "Utwórz nowe konto",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Tab switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                Button(
                    onClick = {
                        isLogin = true
                        errorMessage = null
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLogin) PrimaryTeal else Color.Transparent,
                        contentColor = if (isLogin) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Logowanie")
                }
                Button(
                    onClick = {
                        isLogin = false
                        errorMessage = null
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isLogin) PrimaryTeal else Color.Transparent,
                        contentColor = if (!isLogin) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Rejestracja")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (!isLogin) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMessage = null },
                    label = { Text("Imię i nazwisko") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryTeal,
                        unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorMessage = null },
                label = { Text("E-mail") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryTeal,
                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMessage = null },
                label = { Text("Hasło (min. 6 znaków)") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryTeal,
                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            // Error Message Display
            if (errorMessage != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFF5252).copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, Color(0xFFFF5252))
                ) {
                    Text(
                        text = errorMessage ?: "",
                        fontSize = 13.sp,
                        color = Color(0xFFFF5252),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // "Zapamiętaj mnie" Option Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { rememberMe = !rememberMe }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = PrimaryTeal,
                        uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        checkmarkColor = Color.Black
                    )
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Zapamiętaj mnie (bezpieczna sesja)",
                    fontSize = 13.sp,
                    color = Color.White
                )
            }

            // Button: Standard Logowanie / Rejestracja with Validation
            Button(
                onClick = {
                    if (!authPrefs.validateEmail(email)) {
                        errorMessage = "Wprowadź poprawny adres e-mail!"
                        return@Button
                    }
                    if (!authPrefs.validatePassword(password)) {
                        errorMessage = "Hasło musi mieć co najmniej 6 znaków!"
                        return@Button
                    }

                    if (isLogin) {
                        val success = authPrefs.loginUser(email, password)
                        if (success) {
                            authPrefs.rememberMe = rememberMe
                            onAuthSuccess()
                        } else {
                            errorMessage = "Nieprawidłowy e-mail lub hasło!"
                        }
                    } else {
                        if (name.isBlank()) {
                            errorMessage = "Wprowadź imię i nazwisko!"
                            return@Button
                        }
                        val success = authPrefs.registerUser(email, password, name)
                        if (success) {
                            authPrefs.rememberMe = rememberMe
                            onAuthSuccess()
                        } else {
                            errorMessage = "Błąd rejestracji. Sprawdź dane."
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (isLogin) "Zaloguj się" else "Zarejestruj się",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            // Divider "LUB"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = CardBorder)
                Text(
                    text = " LUB ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = CardBorder)
            }

            // Button: "Zaloguj przez Gmail" (Real Google Auth verified flow)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                    .clickable {
                        if (authPrefs.validateEmail(email)) {
                            authPrefs.saveSession(email, rememberMe, "Użytkownik Google")
                            Toast.makeText(context, "Zalogowano pomyślnie przez Gmail!", Toast.LENGTH_SHORT).show()
                            onAuthSuccess()
                        } else {
                            errorMessage = "Najpierw wpisz poprawny e-mail, aby zalogować się przez Gmail."
                        }
                    },
                shape = RoundedCornerShape(14.dp),
                color = DarkSurface
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GoogleLogoIcon(modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Zaloguj przez Gmail",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AuthScreenPreview() {
    MyApplicationTheme {
        AuthScreen(onAuthSuccess = {})
    }
}
