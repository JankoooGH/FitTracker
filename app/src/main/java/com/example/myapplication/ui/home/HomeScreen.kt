package com.example.myapplication.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.activity.ActivityScreen
import com.example.myapplication.ui.journal.JournalScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.PrimaryTeal
import com.example.myapplication.ui.workout.WorkoutPlansScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dziennik : Screen("dziennik", "Dziennik", Icons.Default.List)
    object Plany : Screen("plany", "Plany", Icons.Default.CalendarToday)
    object Aktywnosc : Screen("aktywnosc", "Aktywność", Icons.Default.LocalActivity)
    object Statystyki : Screen("statystyki", "Statystyki", Icons.Default.Timeline)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onLogout: () -> Unit = {}) {
    var selectedScreen by remember { mutableStateOf<Screen>(Screen.Dziennik) }
    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            if (selectedScreen != Screen.Dziennik && selectedScreen != Screen.Plany && selectedScreen != Screen.Aktywnosc) {
                TopAppBar(
                    title = { Text(selectedScreen.title) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    actions = {
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "Profil",
                                    tint = PrimaryTeal,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Wyloguj się") },
                                    onClick = {
                                        showMenu = false
                                        onLogout()
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.ExitToApp,
                                            contentDescription = null
                                        )
                                    }
                                )
                            }
                        }
                    }
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                val items = listOf(
                    Screen.Dziennik,
                    Screen.Plany,
                    Screen.Aktywnosc,
                    Screen.Statystyki
                )
                items.forEach { screen ->
                    val selected = selectedScreen == screen
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = selected,
                        onClick = { selectedScreen = screen },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryTeal,
                            selectedTextColor = PrimaryTeal,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedScreen) {
                is Screen.Dziennik -> JournalScreen()
                is Screen.Plany -> WorkoutPlansScreen()
                is Screen.Aktywnosc -> ActivityScreen()
                is Screen.Statystyki -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { PlaceholderScreen("Statystyki") }
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Text(
        text = title,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MyApplicationTheme {
        HomeScreen(onLogout = {})
    }
}
