package com.example.rk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import androidx.work.*
import com.example.rk.data.datastore.PreferencesManager
import com.example.rk.data.db.NearMissReport
import com.example.rk.data.db.QuizResult
import com.example.rk.data.db.RakshaKavachDatabase
import com.example.rk.navigation.Screen
import com.example.rk.ui.screens.*
import com.example.rk.ui.theme.AmbientAmber
import com.example.rk.ui.theme.RakshaKavachTheme
import com.example.rk.viewmodel.*
import com.example.rk.worker.SafetyReminderWorker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        scheduleNotification()
        
        setContent {
            RakshaKavachTheme {
                val navController = rememberNavController()
                RakshaKavachApp(navController)
            }
        }
    }

    private fun scheduleNotification() {
        val workRequest = PeriodicWorkRequestBuilder<SafetyReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(calculateDelayUntil7AM(), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "safety_reminder", ExistingPeriodicWorkPolicy.KEEP, workRequest
        )
    }

    private fun calculateDelayUntil7AM(): Long {
        val calendar = java.util.Calendar.getInstance()
        val now = calendar.timeInMillis
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 7)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        if (calendar.timeInMillis <= now) {
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis - now
    }
}

@Composable
fun RakshaKavachApp(navController: NavHostController) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val database = remember { RakshaKavachDatabase.getDatabase(context) }
    val preferencesManager = remember { PreferencesManager(context) }

    val factory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return when {
                    modelClass.isAssignableFrom(DashboardViewModel::class.java) -> 
                        DashboardViewModel(preferencesManager, database.nearMissDao()) as T
                    modelClass.isAssignableFrom(ChecklistViewModel::class.java) -> 
                        ChecklistViewModel(preferencesManager) as T
                    modelClass.isAssignableFrom(QuizViewModel::class.java) -> 
                        QuizViewModel(preferencesManager, database.quizResultDao()) as T
                    modelClass.isAssignableFrom(IncidentViewModel::class.java) -> 
                        IncidentViewModel(database.nearMissDao()) as T
                    modelClass.isAssignableFrom(SettingsViewModel::class.java) -> 
                        SettingsViewModel(preferencesManager) as T
                    modelClass.isAssignableFrom(SafetyScoreViewModel::class.java) -> 
                        SafetyScoreViewModel(preferencesManager, database.quizResultDao()) as T
                    else -> throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        }
    }

    // Seed Data logic
    LaunchedEffect(Unit) {
        if (preferencesManager.isFirstLaunch.first()) {
            val nearMissDao = database.nearMissDao()
            val quizResultDao = database.quizResultDao()
            
            nearMissDao.insert(NearMissReport(task="Welding", location="Block A, 2nd Floor", date="2025-06-01",
                hazardType="Fire", description="Welding sparks near flammable material", severity="High"))
            nearMissDao.insert(NearMissReport(task="Height Work", location="Roof Level 3", date="2025-06-02",
                hazardType="Fall", description="Loose scaffolding plank noticed in time", severity="Critical"))
            quizResultDao.insert(QuizResult(date="2025-06-01", score=4, totalQuestions=5))
            
            preferencesManager.updateIsFirstLaunch(false)
        }
    }

    val screensWithBottomNav = listOf(
        Screen.Dashboard, Screen.Checklist, Screen.Quiz, Screen.IncidentLog
    )
    val backstackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backstackEntry?.destination?.route
    
    Scaffold(
        bottomBar = {
            if (currentRoute in screensWithBottomNav.map { it.route }) {
                BottomNavigationBar(navController, currentRoute)
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = Screen.Splash.route, modifier = Modifier.padding(padding)) {
            composable(Screen.Splash.route) { SplashScreen(navController) }
            composable(Screen.Dashboard.route) { DashboardScreen(navController, viewModel(factory = factory)) }
            composable(Screen.TaskSelector.route) { TaskSelectorScreen(navController, viewModel(factory = factory)) }
            composable(Screen.Checklist.route) { ChecklistScreen(navController, viewModel(factory = factory)) }
            composable(Screen.RiskMeter.route) { RiskMeterScreen(navController, viewModel(factory = factory)) }
            composable(Screen.AvatarView.route) { AvatarViewScreen(navController, viewModel(factory = factory)) }
            composable(Screen.Quiz.route) { QuizScreen(navController, viewModel(factory = factory)) }
            composable(Screen.IncidentLog.route) { IncidentLogScreen(navController, viewModel(factory = factory)) }
            composable(Screen.NewIncident.route) { NewIncidentScreen(navController, viewModel(factory = factory)) }
            composable(Screen.SafetyScore.route) { SafetyScoreScreen(navController, viewModel(factory = factory)) }
            composable(Screen.Settings.route) { SettingsScreen(navController, viewModel(factory = factory)) }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController, currentRoute: String?) {
    val items = listOf(
        BottomNavItem("Home", Screen.Dashboard.route, Icons.Default.Home),
        BottomNavItem("Check", Screen.Checklist.route, Icons.Default.Checklist),
        BottomNavItem("Quiz", Screen.Quiz.route, Icons.Default.Lightbulb),
        BottomNavItem("Log", Screen.IncidentLog.route, Icons.Default.ListAlt)
    )

    NavigationBar(containerColor = com.example.rk.ui.theme.SurfaceDark) {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(Screen.Dashboard.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AmbientAmber,
                    selectedTextColor = AmbientAmber,
                    indicatorColor = com.example.rk.ui.theme.DarkNavy,
                    unselectedIconColor = com.example.rk.ui.theme.SubtleGray,
                    unselectedTextColor = com.example.rk.ui.theme.SubtleGray
                )
            )
        }
    }
}

data class BottomNavItem(val label: String, val route: String, val icon: ImageVector)
