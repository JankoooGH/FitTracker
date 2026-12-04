package pl.twojanazwa.fittracker.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.twojanazwa.fittracker.SecurityErrorScreen
import pl.twojanazwa.fittracker.data.AuthPreferences
import pl.twojanazwa.fittracker.ui.theme.FitTrackerTheme
import pl.twojanazwa.fittracker.ui.theme.PrimaryTeal

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import pl.twojanazwa.fittracker.R

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    var retryTrigger by remember { mutableIntStateOf(0) }
    var securityError by remember { mutableStateOf(false) }

    val authPrefs = remember(retryTrigger) {
        try {
            securityError = false
            val prefs = AuthPreferences(context)
            prefs.savedEmail // test read
            prefs
        } catch (e: Exception) {
            securityError = true
            null
        }
    }

    if (securityError || authPrefs == null) {
        SecurityErrorScreen(onRetry = { retryTrigger++ })
        return
    }

    var isLogin by rememberSaveable { mutableStateOf(true) }
    var email by rememberSaveable { mutableStateOf(authPrefs.savedEmail) }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var rememberMe by rememberSaveable { mutableStateOf(authPrefs.rememberMe) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val errInvalidEmail = stringResource(R.string.error_invalid_email)
    val errInvalidCredentials = stringResource(R.string.error_invalid_credentials)
    val errEmptyName = stringResource(R.string.error_empty_name)
    val errWeakPassword = stringResource(R.string.error_weak_password)
    val errPasswordsDontMatch = stringResource(R.string.error_passwords_dont_match)
    val errRegistrationFailed = stringResource(R.string.error_registration_failed)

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
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_email"),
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
                label = { Text(if (isLogin) "Hasło" else "Hasło (min. 8 znaków, cyfra i litera)") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_password"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryTeal,
                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            if (!isLogin) {
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; errorMessage = null },
                    label = { Text("Powtórz hasło") },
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
            }

            // Error Message Display
            if (errorMessage != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth().testTag("text_error_message"),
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
                        errorMessage = errInvalidEmail
                        return@Button
                    }

                    if (isLogin) {
                        val success = authPrefs.loginUser(email, password)
                        if (success) {
                            authPrefs.rememberMe = rememberMe
                            onAuthSuccess()
                        } else {
                            errorMessage = errInvalidCredentials
                        }
                    } else {
                        if (name.isBlank()) {
                            errorMessage = errEmptyName
                            return@Button
                        }
                        if (!authPrefs.validatePassword(password)) {
                            errorMessage = errWeakPassword
                            return@Button
                        }
                        if (password != confirmPassword) {
                            errorMessage = errPasswordsDontMatch
                            return@Button
                        }

                        val success = authPrefs.registerUser(email, password, name)
                        if (success) {
                            authPrefs.rememberMe = rememberMe
                            onAuthSuccess()
                        } else {
                            errorMessage = errRegistrationFailed
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_submit"),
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
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AuthScreenPreview() {
    FitTrackerTheme {
        AuthScreen(onAuthSuccess = {})
    }
}
