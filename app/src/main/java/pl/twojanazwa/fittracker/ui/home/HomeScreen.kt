package pl.twojanazwa.fittracker.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import pl.twojanazwa.fittracker.ui.activity.ActivityScreen
import pl.twojanazwa.fittracker.ui.journal.JournalScreen
import pl.twojanazwa.fittracker.ui.statistics.StatisticsScreen
import pl.twojanazwa.fittracker.ui.theme.FitTrackerTheme
import pl.twojanazwa.fittracker.ui.theme.PrimaryTeal
import pl.twojanazwa.fittracker.ui.workout.WorkoutPlansScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dziennik : Screen("dziennik", "Dziennik", Icons.Default.List)
    object Plany : Screen("plany", "Plany", Icons.Default.CalendarToday)
    object Aktywnosc : Screen("aktywnosc", "Aktywność", Icons.Default.LocalActivity)
    object Statystyki : Screen("statystyki", "Statystyki", Icons.Default.Timeline)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onLogout: () -> Unit = {}) {
    CompositionLocalProvider(LocalOnLogout provides onLogout) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val adaptiveInfo = currentWindowAdaptiveInfo()
        val isWideScreen = adaptiveInfo.windowSizeClass.isWidthAtLeastBreakpoint(600)

        val items = listOf(
            Screen.Dziennik,
            Screen.Plany,
            Screen.Aktywnosc,
            Screen.Statystyki
        )

        if (isWideScreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Spacer(modifier = Modifier.height(24.dp))
                    items.forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationRailItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = selected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            modifier = Modifier
                                .testTag("nav_tab_${screen.route}")
                                .minimumInteractiveComponentSize(),
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = PrimaryTeal,
                                selectedTextColor = PrimaryTeal,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .widthIn(max = 800.dp)
                        .fillMaxHeight()
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Dziennik.route,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(Screen.Dziennik.route) { JournalScreen() }
                        composable(Screen.Plany.route) { WorkoutPlansScreen() }
                        composable(Screen.Aktywnosc.route) { ActivityScreen() }
                        composable(Screen.Statystyki.route) { StatisticsScreen() }
                    }
                }
            }
        } else {
            Scaffold(
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        items.forEach { screen ->
                            val selected = currentRoute == screen.route
                            NavigationBarItem(
                                icon = { Icon(screen.icon, contentDescription = screen.title) },
                                label = { Text(screen.title) },
                                selected = selected,
                                onClick = {
                                    if (currentRoute != screen.route) {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .testTag("nav_tab_${screen.route}")
                                    .minimumInteractiveComponentSize(),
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
                        .widthIn(max = 600.dp)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Dziennik.route,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(Screen.Dziennik.route) { JournalScreen() }
                        composable(Screen.Plany.route) { WorkoutPlansScreen() }
                        composable(Screen.Aktywnosc.route) { ActivityScreen() }
                        composable(Screen.Statystyki.route) { StatisticsScreen() }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    FitTrackerTheme {
        HomeScreen(onLogout = {})
    }
}
