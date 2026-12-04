package pl.twojanazwa.fittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.twojanazwa.fittracker.data.AuthPreferences
import pl.twojanazwa.fittracker.ui.auth.AuthScreen
import pl.twojanazwa.fittracker.ui.home.HomeScreen
import pl.twojanazwa.fittracker.ui.theme.DarkBackground
import pl.twojanazwa.fittracker.ui.theme.FitTrackerTheme
import pl.twojanazwa.fittracker.ui.theme.PrimaryTeal

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitTrackerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val context = LocalContext.current
                    var securityError by remember { mutableStateOf(false) }
                    var retryTrigger by remember { mutableIntStateOf(0) }

                    val authPrefs = remember(retryTrigger) {
                        try {
                            securityError = false
                            val prefs = AuthPreferences(context)
                            prefs.isAutoLoginActive() // test read
                            prefs
                        } catch (e: Exception) {
                            securityError = true
                            null
                        }
                    }

                    if (securityError || authPrefs == null) {
                        SecurityErrorScreen(onRetry = { retryTrigger++ })
                    } else {
                        var isLoggedIn by rememberSaveable { mutableStateOf(authPrefs.isAutoLoginActive()) }

                        if (!isLoggedIn) {
                            AuthScreen(
                                onAuthSuccess = {
                                    isLoggedIn = true
                                }
                            )
                        } else {
                            HomeScreen(
                                onLogout = {
                                    authPrefs.clearSession()
                                    (context.applicationContext as? FitTrackerApp)?.clearUserSessionRepository()
                                    isLoggedIn = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SecurityErrorScreen(onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = Color(0xFFFF5252),
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "Nie można bezpiecznie odczytać danych logowania na tym urządzeniu",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Spróbuj ponownie", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}
