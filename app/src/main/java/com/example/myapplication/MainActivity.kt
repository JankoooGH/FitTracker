package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.myapplication.data.AuthPreferences
import com.example.myapplication.ui.auth.AuthScreen
import com.example.myapplication.ui.home.HomeScreen
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val context = LocalContext.current
                    val authPrefs = remember { AuthPreferences(context) }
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
