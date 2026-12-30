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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.datara.app.data.model.User
import com.datara.app.di.AppContainer
import com.datara.app.ui.screens.dashboard.DashboardScreen
import com.datara.app.ui.screens.dashboard.NakesDashboardScreen
import com.datara.app.ui.screens.history.MedicalHistoryScreen
import com.datara.app.ui.screens.profile.ProfileScreen
import com.datara.app.ui.screens.restricted.RoleRestrictedScreen
import com.datara.app.viewmodel.DashboardViewModel
import com.datara.app.viewmodel.MedicalHistoryViewModel
import com.datara.app.viewmodel.NakesDashboardViewModel
import com.datara.app.viewmodel.ProfileViewModel

@Composable
fun MainShell(
    container: AppContainer,
    user: User,
    onLogout: () -> Unit,
    onVisitSelected: (String) -> Unit,
    onOpenConsent: () -> Unit,
    onOpenNakesVisits: (patientId: String, facilityId: String) -> Unit,
    onAddVisit: (patientId: String, facilityId: String) -> Unit,
    onOpenExamination: (patientId: String, facilityId: String) -> Unit
) {
    when (user.role) {
        "PASIEN" -> PatientShell(
            container = container,
            user = user,
            onLogout = onLogout,
            onVisitSelected = onVisitSelected,
            onOpenConsent = onOpenConsent
        )
        "NAKES" -> NakesShell(
            container = container,
            user = user,
            onLogout = onLogout,
            onVisitSelected = onVisitSelected,
            onOpenNakesVisits = onOpenNakesVisits,
            onAddVisit = onAddVisit,
            onOpenExamination = onOpenExamination
        )
        else -> RoleRestrictedScreen(user = user, onLogout = onLogout)
    }
}

@Composable
private fun PatientShell(
    container: AppContainer,
    user: User,
    onLogout: () -> Unit,
    onVisitSelected: (String) -> Unit,
    onOpenConsent: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val bottomItems = listOf(
        BottomItem(Routes.DASHBOARD, "Beranda", Icons.Filled.Home),
        BottomItem(Routes.HISTORY, "Riwayat", Icons.Filled.History),
        BottomItem(Routes.PROFILE, "Profil", Icons.Filled.Person)
    )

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
                val dashboardViewModel: DashboardViewModel =
                    viewModel(factory = DashboardViewModel.factory(container.repository, user.userId))
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onVisitClick = onVisitSelected,
                    onOpenHistory = {
                        navController.navigate(Routes.HISTORY) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Routes.HISTORY) {
                val historyViewModel: MedicalHistoryViewModel =
                    viewModel(factory = MedicalHistoryViewModel.factory(container.repository, user.userId))
                MedicalHistoryScreen(
                    viewModel = historyViewModel,
                    onVisitClick = onVisitSelected
                )
            }
            composable(Routes.PROFILE) {
                val profileViewModel: ProfileViewModel =
                    viewModel(factory = ProfileViewModel.factory(container.repository, user.userId))
                ProfileScreen(
                    viewModel = profileViewModel,
                    onLogout = onLogout,
                    onOpenConsent = onOpenConsent
                )
            }
        }
    }
}

@Composable
private fun NakesShell(
    container: AppContainer,
    user: User,
    onLogout: () -> Unit,
    onVisitSelected: (String) -> Unit,
    onOpenNakesVisits: (patientId: String, facilityId: String) -> Unit,
    onAddVisit: (patientId: String, facilityId: String) -> Unit,
    onOpenExamination: (patientId: String, facilityId: String) -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val bottomItems = listOf(
        BottomItem(Routes.NAKES_DASHBOARD, "Pasien", Icons.Filled.Home),
        BottomItem(Routes.PROFILE, "Profil", Icons.Filled.Person)
    )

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
            startDestination = Routes.NAKES_DASHBOARD,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.NAKES_DASHBOARD) {
                val nakesDashboardViewModel: NakesDashboardViewModel = viewModel(
                    factory = NakesDashboardViewModel.factory(container.repository, user.userId)
                )
                NakesDashboardScreen(
                    viewModel = nakesDashboardViewModel,
                    onVisitClick = onVisitSelected,
                    onOpenVisits = onOpenNakesVisits,
                    onAddVisit = onAddVisit,
                    onExamineClick = onOpenExamination
                )
            }
            composable(Routes.PROFILE) {
                val profileViewModel: ProfileViewModel =
                    viewModel(factory = ProfileViewModel.factory(container.repository, user.userId))
                ProfileScreen(
                    viewModel = profileViewModel,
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
