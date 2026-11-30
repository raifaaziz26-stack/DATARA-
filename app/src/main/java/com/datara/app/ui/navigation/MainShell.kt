package com.datara.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.datara.app.data.sample.SampleData
import com.datara.app.ui.screens.dashboard.DashboardScreen
import com.datara.app.ui.screens.history.MedicalHistoryScreen
import com.datara.app.ui.screens.profile.ProfileScreen

@Composable
fun MainShell(
    onLogout: () -> Unit,
    onVisitSelected: (String) -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    user = SampleData.user,
                    patient = SampleData.patient,
                    visits = SampleData.visitSummaries,
                    onVisitClick = onVisitSelected,
                    onOpenHistory = {
                        navController.navigate(Routes.HISTORY) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Routes.HISTORY) {
                MedicalHistoryScreen(
                    visits = SampleData.visitSummaries,
                    onVisitClick = onVisitSelected
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    user = SampleData.user,
                    patient = SampleData.patient,
                    onLogout = onLogout
                )
            }
        }
    }
}

private data class BottomItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomItems = listOf(
    BottomItem(Routes.DASHBOARD, "Beranda", Icons.Filled.Home),
    BottomItem(Routes.HISTORY, "Riwayat", Icons.Filled.History),
    BottomItem(Routes.PROFILE, "Profil", Icons.Filled.Person)
)
