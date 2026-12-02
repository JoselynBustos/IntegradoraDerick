package mx.edu.utez.focusflip.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import mx.edu.utez.focusflip.AppContainer
import mx.edu.utez.focusflip.ui.screens.CreateSessionScreen
import mx.edu.utez.focusflip.ui.screens.DashboardScreen
import mx.edu.utez.focusflip.ui.screens.HistoryScreen
import mx.edu.utez.focusflip.ui.screens.LoginScreen
import mx.edu.utez.focusflip.ui.screens.OledFocusScreen
import mx.edu.utez.focusflip.ui.screens.ProfileScreen
import mx.edu.utez.focusflip.ui.screens.RegisterScreen
import mx.edu.utez.focusflip.ui.theme.DarkSurface
import mx.edu.utez.focusflip.ui.viewmodels.AuthViewModel
import mx.edu.utez.focusflip.ui.viewmodels.FocusViewModel
import mx.edu.utez.focusflip.ui.viewmodels.SensorViewModel

@Composable
fun AppNavGraph(appContainer: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val authViewModel: AuthViewModel = viewModel(factory = simpleFactory {
        AuthViewModel(appContainer.authRepository)
    })
    val focusViewModel: FocusViewModel = viewModel(factory = simpleFactory {
        FocusViewModel(appContainer.focusRepository, appContainer.userPreferencesRepository)
    })
    val sensorViewModel: SensorViewModel = viewModel()

    val session by authViewModel.sessionState.collectAsStateWithLifecycle()

    fun navigateTo(route: String) {
        if (currentRoute != route) {
            navController.navigate(route) { launchSingleTop = true }
        }
    }

    val showBottomBar = session.isLoggedIn && currentRoute !in listOf(
        AppRoutes.Login.route,
        AppRoutes.Register.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = DarkSurface) {
                    NavigationBarItem(
                        selected = currentRoute == AppRoutes.Dashboard.route,
                        onClick = { navigateTo(AppRoutes.Dashboard.route) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                        label = { Text("Inicio") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == AppRoutes.OledFocus.route,
                        onClick = { navigateTo(AppRoutes.OledFocus.route) },
                        icon = { Icon(Icons.Default.Timer, contentDescription = "Enfoque") },
                        label = { Text("Enfoque") }
                    )
                    NavigationBarItem(
                        selected = currentRoute in listOf(AppRoutes.History.route, AppRoutes.CreateSession.route),
                        onClick = { navigateTo(AppRoutes.History.route) },
                        icon = { Icon(Icons.Default.BarChart, contentDescription = "Bitácora") },
                        label = { Text("Bitácora") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == AppRoutes.Profile.route,
                        onClick = { navigateTo(AppRoutes.Profile.route) },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                        label = { Text("Perfil") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.Login.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(AppRoutes.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = {
                        authViewModel.clearMessages()
                        navController.navigate(AppRoutes.Register.route)
                    },
                    onLoginSuccess = {
                        navController.navigate(AppRoutes.Dashboard.route) {
                            popUpTo(AppRoutes.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(AppRoutes.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onNavigateBack = {
                        authViewModel.clearMessages()
                        navController.popBackStack()
                    },
                    onRegisterSuccess = {
                        navController.navigate(AppRoutes.Dashboard.route) {
                            popUpTo(AppRoutes.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(AppRoutes.Dashboard.route) {
                DashboardScreen(
                    focusViewModel = focusViewModel,
                    sensorViewModel = sensorViewModel,
                    onNavigateToOledFocus = { navigateTo(AppRoutes.OledFocus.route) }
                )
            }

            composable(AppRoutes.OledFocus.route) {
                OledFocusScreen(
                    focusViewModel = focusViewModel,
                    sensorViewModel = sensorViewModel,
                    onNavigateToCreateSession = { navigateTo(AppRoutes.CreateSession.route) }
                )
            }

            composable(AppRoutes.CreateSession.route) {
                CreateSessionScreen(
                    focusViewModel = focusViewModel,
                    sensorViewModel = sensorViewModel,
                    onCancel = { navigateTo(AppRoutes.Dashboard.route) },
                    onSavedSuccess = { navigateTo(AppRoutes.History.route) }
                )
            }

            composable(AppRoutes.History.route) {
                HistoryScreen(focusViewModel = focusViewModel)
            }

            composable(AppRoutes.Profile.route) {
                ProfileScreen(
                    authViewModel = authViewModel,
                    focusViewModel = focusViewModel,
                    onLoggedOut = {
                        navController.navigate(AppRoutes.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

private inline fun <reified T : ViewModel> simpleFactory(
    crossinline creator: () -> T
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = creator() as VM
}
