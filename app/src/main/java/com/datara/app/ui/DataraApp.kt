package com.datara.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.datara.app.ui.navigation.MainShell
import com.datara.app.ui.navigation.Routes
import com.datara.app.ui.screens.login.LoginScreen
import com.datara.app.ui.screens.splash.SplashScreen
import com.datara.app.ui.screens.visitdetail.VisitDetailScreen

@Composable
fun DataraApp() {
    val navController = rememberNavController()
    var loggedIn by rememberSaveable { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = {
                    val destination = if (loggedIn) Routes.MAIN else Routes.LOGIN
                    navController.navigate(destination) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onLogin = {
                    loggedIn = true
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Routes.MAIN) {
            MainShell(
                onLogout = {
                    loggedIn = false
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.MAIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onVisitSelected = { visitId ->
                    navController.navigate(Routes.visitDetail(visitId))
                }
            )
        }
        composable(Routes.VISIT_DETAIL) { entry ->
            VisitDetailScreen(
                visitId = entry.arguments?.getString("visitId").orEmpty(),
                onBack = { navController.popBackStack() }
            )
        }
    }
}
