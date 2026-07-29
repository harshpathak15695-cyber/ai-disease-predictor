package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assistant
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BentoBlueLight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.ChatbotScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryAndLibraryScreen
import com.example.ui.screens.ProfileAuthScreen
import com.example.ui.screens.ReportAnalysisScreen
import com.example.ui.screens.SymptomCheckerScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Home", Icons.Default.Dashboard)
    object SymptomChecker : Screen("symptom_checker", "Checker", Icons.Default.HealthAndSafety)
    object ReportAnalysis : Screen("report_analysis", "Reports", Icons.Default.Description)
    object Chatbot : Screen("chatbot", "AI Chat", Icons.Default.Assistant)
    object HistoryAndLibrary : Screen("history_library", "Library", Icons.Default.Book)
    object Admin : Screen("admin", "Admin", Icons.Default.AdminPanelSettings)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val isDarkMode by mainViewModel.isDarkMode.collectAsState()
            val userRole by mainViewModel.userRole.collectAsState()

            MyApplicationTheme(darkTheme = isDarkMode) {
                MainAppStructure(
                    viewModel = mainViewModel,
                    userRole = userRole
                )
            }
        }
    }
}

@Composable
fun MainAppStructure(
    viewModel: MainViewModel,
    userRole: String
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navigationItems = mutableListOf<Screen>(
        Screen.Dashboard,
        Screen.SymptomChecker,
        Screen.ReportAnalysis,
        Screen.Chatbot,
        Screen.HistoryAndLibrary,
        Screen.Profile
    )

    if (userRole == "admin") {
        navigationItems.add(5, Screen.Admin)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                modifier = Modifier.testTag("bottom_navigation_bar")
            ) {
                navigationItems.forEach { item ->
                    val isSelected = currentRoute == item.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title
                            )
                        },
                        label = {
                            Text(
                                text = item.title,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF001D36),
                            selectedTextColor = Color(0xFF001D36),
                            indicatorColor = BentoBlueLight,
                            unselectedIconColor = Color(0xFF64748B),
                            unselectedTextColor = Color(0xFF64748B)
                        ),
                        modifier = Modifier.testTag("nav_item_${item.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToSymptomChecker = { navController.navigate(Screen.SymptomChecker.route) },
                    onNavigateToReportAnalysis = { navController.navigate(Screen.ReportAnalysis.route) },
                    onNavigateToChatbot = { navController.navigate(Screen.Chatbot.route) },
                    onNavigateToHistory = { navController.navigate(Screen.HistoryAndLibrary.route) }
                )
            }

            composable(Screen.SymptomChecker.route) {
                SymptomCheckerScreen(
                    viewModel = viewModel,
                    onNavigateToChatbot = { navController.navigate(Screen.Chatbot.route) }
                )
            }

            composable(Screen.ReportAnalysis.route) {
                ReportAnalysisScreen(
                    viewModel = viewModel,
                    onNavigateToSymptomChecker = { navController.navigate(Screen.SymptomChecker.route) }
                )
            }

            composable(Screen.Chatbot.route) {
                ChatbotScreen(viewModel = viewModel)
            }

            composable(Screen.HistoryAndLibrary.route) {
                HistoryAndLibraryScreen(viewModel = viewModel)
            }

            composable(Screen.Admin.route) {
                AdminPanelScreen(viewModel = viewModel)
            }

            composable(Screen.Profile.route) {
                ProfileAuthScreen(viewModel = viewModel)
            }
        }
    }
}
