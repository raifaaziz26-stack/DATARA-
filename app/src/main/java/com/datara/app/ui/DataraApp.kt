package com.datara.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.datara.app.di.AppContainer
import com.datara.app.ui.components.ErrorState
import com.datara.app.ui.components.LoadingState
import com.datara.app.ui.navigation.MainShell
import com.datara.app.ui.navigation.Routes
import com.datara.app.ui.screens.consent.ConsentScreen
import com.datara.app.ui.screens.examination.ExaminationScreen
import com.datara.app.ui.screens.login.LoginScreen
import com.datara.app.ui.screens.nakesvisits.NakesVisitsScreen
import com.datara.app.ui.screens.register.RegisterScreen
import com.datara.app.ui.screens.splash.SplashScreen
import com.datara.app.ui.screens.visitdetail.VisitDetailScreen
import com.datara.app.ui.screens.visitform.VisitFormScreen
import com.datara.app.viewmodel.ConsentViewModel
import com.datara.app.viewmodel.ExaminationViewModel
import com.datara.app.viewmodel.LoginViewModel
import com.datara.app.viewmodel.NakesVisitsViewModel
import com.datara.app.viewmodel.RegisterViewModel
import com.datara.app.viewmodel.SessionState
import com.datara.app.viewmodel.SessionViewModel
import com.datara.app.viewmodel.VisitDetailViewModel
import com.datara.app.viewmodel.VisitFormMode
import com.datara.app.viewmodel.VisitFormViewModel

@Composable
fun DataraApp(container: AppContainer) {
    val navController = rememberNavController()
    val sessionViewModel: SessionViewModel =
        viewModel(
            factory = SessionViewModel.factory(
                container.repository,
                container.sessionPreferences
            )
        )
    val sessionState by sessionViewModel.state.collectAsStateWithLifecycle()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    var splashElapsed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(splashElapsed, sessionState, currentRoute) {
        if (splashElapsed && currentRoute == Routes.SPLASH) {
            val destination = when (sessionState) {
                SessionState.Loading -> null
                SessionState.LoggedOut -> Routes.LOGIN
                is SessionState.LoggedIn -> Routes.MAIN
            }
            if (destination != null) {
                splashElapsed = false
                navController.navigate(destination) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = { splashElapsed = true }
            )
        }
        composable(Routes.LOGIN) {
            val loginViewModel: LoginViewModel =
                viewModel(factory = LoginViewModel.factory(container.repository))
            LoginScreen(
                viewModel = loginViewModel,
                onLogin = { user ->
                    sessionViewModel.onLoggedIn(user)
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onRegisterClick = {
                    navController.navigate(Routes.REGISTER) {
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Routes.REGISTER) {
            val registerViewModel: RegisterViewModel =
                viewModel(factory = RegisterViewModel.factory(container.repository))
            RegisterScreen(
                viewModel = registerViewModel,
                onRegistered = { navController.popBackStack() },
                onBackToLogin = { navController.popBackStack() }
            )
        }
        composable(Routes.MAIN) {
            val user = (sessionState as? SessionState.LoggedIn)?.user
            if (user != null) {
                MainShell(
                    container = container,
                    user = user,
                    onLogout = {
                        sessionViewModel.onLoggedOut()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.MAIN) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onVisitSelected = { visitId ->
                        navController.navigate(Routes.visitDetail(visitId))
                    },
                    onOpenConsent = {
                        navController.navigate(Routes.CONSENT) {
                            launchSingleTop = true
                        }
                    },
                    onOpenNakesVisits = { patientId, facilityId ->
                        navController.navigate(Routes.nakesVisits(patientId, facilityId))
                    },
                    onAddVisit = { patientId, facilityId ->
                        navController.navigate(Routes.addVisit(patientId, facilityId))
                    },
                    onOpenExamination = { patientId, facilityId ->
                        navController.navigate(Routes.examination(patientId, facilityId))
                    }
                )
            } else {
                LoadingState()
            }
        }
        composable(Routes.CONSENT) {
            val user = (sessionState as? SessionState.LoggedIn)?.user
            if (user != null) {
                val consentViewModel: ConsentViewModel = viewModel(
                    factory = ConsentViewModel.factory(container.repository, user.userId)
                )
                ConsentScreen(
                    viewModel = consentViewModel,
                    onBack = { navController.popBackStack() }
                )
            } else {
                LoadingState()
            }
        }
        composable(Routes.VISIT_DETAIL) { entry ->
            val visitId = entry.arguments?.getString("visitId").orEmpty()
            val user = (sessionState as? SessionState.LoggedIn)?.user
            if (user != null) {
                val visitDetailViewModel: VisitDetailViewModel = viewModel(
                    factory = VisitDetailViewModel.factory(
                        container.repository,
                        user.userId,
                        visitId
                    )
                )
                VisitDetailScreen(
                    viewModel = visitDetailViewModel,
                    onBack = { navController.popBackStack() },
                    onEdit = { id ->
                        navController.navigate(Routes.editVisit(id))
                    },
                    onDeleted = { navController.popBackStack() }
                )
            } else {
                LoadingState()
            }
        }
        composable(Routes.NAKES_VISITS) { entry ->
            val patientId = entry.arguments?.getString("patientId").orEmpty()
            val facilityId = entry.arguments?.getString("facilityId").orEmpty()
            val user = (sessionState as? SessionState.LoggedIn)?.user
            if (user != null && user.role == "NAKES") {
                val nakesVisitsViewModel: NakesVisitsViewModel = viewModel(
                    factory = NakesVisitsViewModel.factory(
                        container.repository,
                        user.userId,
                        patientId,
                        facilityId
                    )
                )
                NakesVisitsScreen(
                    viewModel = nakesVisitsViewModel,
                    onBack = { navController.popBackStack() },
                    onVisitClick = { visitId ->
                        navController.navigate(Routes.visitDetail(visitId))
                    },
                    onAddVisit = { selectedPatientId, selectedFacilityId ->
                        navController.navigate(
                            Routes.addVisit(selectedPatientId, selectedFacilityId)
                        )
                    }
                )
            } else {
                ErrorState(
                    message = "Halaman ini hanya untuk tenaga kesehatan.",
                    onRetry = { navController.popBackStack() }
                )
            }
        }
        composable(Routes.ADD_VISIT) { entry ->
            val patientId = entry.arguments?.getString("patientId").orEmpty()
            val facilityId = entry.arguments?.getString("facilityId").orEmpty()
            val user = (sessionState as? SessionState.LoggedIn)?.user
            if (user != null && user.role == "NAKES") {
                val visitFormViewModel: VisitFormViewModel = viewModel(
                    factory = VisitFormViewModel.factory(
                        container.repository,
                        user.userId,
                        VisitFormMode.Add(patientId, facilityId)
                    )
                )
                VisitFormScreen(
                    viewModel = visitFormViewModel,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            } else {
                ErrorState(
                    message = "Halaman ini hanya untuk tenaga kesehatan.",
                    onRetry = { navController.popBackStack() }
                )
            }
        }
        composable(Routes.EXAMINATION) { entry ->
            val patientId = entry.arguments?.getString("patientId").orEmpty()
            val facilityId = entry.arguments?.getString("facilityId").orEmpty()
            val user = (sessionState as? SessionState.LoggedIn)?.user
            if (user != null && user.role == "NAKES") {
                val examinationViewModel: ExaminationViewModel = viewModel(
                    factory = ExaminationViewModel.factory(
                        container.repository,
                        user.userId,
                        patientId,
                        facilityId
                    )
                )
                ExaminationScreen(
                    viewModel = examinationViewModel,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            } else {
                ErrorState(
                    message = "Halaman ini hanya untuk tenaga kesehatan.",
                    onRetry = { navController.popBackStack() }
                )
            }
        }
        composable(Routes.EDIT_VISIT) { entry ->
            val visitId = entry.arguments?.getString("visitId").orEmpty()
            val user = (sessionState as? SessionState.LoggedIn)?.user
            if (user != null && user.role == "NAKES") {
                val visitFormViewModel: VisitFormViewModel = viewModel(
                    factory = VisitFormViewModel.factory(
                        container.repository,
                        user.userId,
                        VisitFormMode.Edit(visitId)
                    )
                )
                VisitFormScreen(
                    viewModel = visitFormViewModel,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            } else {
                ErrorState(
                    message = "Halaman ini hanya untuk tenaga kesehatan.",
                    onRetry = { navController.popBackStack() }
                )
            }
        }
    }
}
