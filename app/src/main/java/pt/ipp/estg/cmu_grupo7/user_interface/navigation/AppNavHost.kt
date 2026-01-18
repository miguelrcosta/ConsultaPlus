package pt.ipp.estg.cmu_grupo7.user_interface.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import pt.ipp.estg.cmu_grupo7.data.sync.ConsultasForegroundService
import pt.ipp.estg.cmu_grupo7.domain.UserRole
import pt.ipp.estg.cmu_grupo7.presentation.auth.RegisterScreen
import pt.ipp.estg.cmu_grupo7.ui.screens.QrScanScreen
import pt.ipp.estg.cmu_grupo7.user_interface.screens.*
import pt.ipp.estg.cmu_grupo7.user_interface.state.AuthViewModel
import pt.ipp.estg.cmu_grupo7.user_interface.state.ConsultasViewModel
import pt.ipp.estg.cmu_grupo7.user_interface.screens.PhotoCaptureScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    consultasViewModel: ConsultasViewModel,
    authViewModel: AuthViewModel,
    isDarkTheme: Boolean = false,
    onThemeChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    NavHost(
        navController = navController,
        startDestination = Screen.Start.route
    ) {
        composable(Screen.Start.route) {
            RoleSelectionScreen(
                onChoosePaciente = {
                    val route = Screen.Login.route.replace(
                        oldValue = "{role}",
                        newValue = UserRole.PACIENTE.name
                    )
                    navController.navigate(route)
                },
                onChooseMedico = {
                    val route = Screen.Login.route.replace(
                        oldValue = "{role}",
                        newValue = UserRole.MEDICO.name
                    )
                    navController.navigate(route)
                },
                onChooseStaff = {
                    val route = Screen.Login.route.replace(
                        oldValue = "{role}",
                        newValue = UserRole.STAFF.name
                    )
                    navController.navigate(route)
                }
            )
        }

        composable(
            route = Screen.Login.route,
            arguments = listOf(
                navArgument("role") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val roleName = backStackEntry.arguments?.getString("role") ?: UserRole.PACIENTE.name
            val role = UserRole.valueOf(roleName)

            LoginScreen(
                viewModel = authViewModel,
                userRole = role,
                onLoginSuccess = {
                    ConsultasForegroundService.start(context)

                    when (role) {
                        UserRole.PACIENTE -> navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Start.route) { inclusive = true }
                        }
                        UserRole.MEDICO -> navController.navigate(Screen.MedicoHome.route) {
                            popUpTo(Screen.Start.route) { inclusive = true }
                        }
                        UserRole.STAFF -> navController.navigate(Screen.StaffHome.route) {
                            popUpTo(Screen.Start.route) { inclusive = true }
                        }
                    }
                },
                onForgotPassword = { navController.navigate(Screen.ForgotPassword.route) },
                onRegisterClick = {
                    if (role == UserRole.PACIENTE) {
                        navController.navigate("register")
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                navController = navController,
                authViewModel = authViewModel,
                onLogoutNavigateToStart = {
                    ConsultasForegroundService.stop(context)
                    navController.navigate(Screen.Start.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.MedicoHome.route) {
            MedicoHomeScreen(
                navController = navController,
                authViewModel = authViewModel,
                onLogoutNavigateToStart = {
                    ConsultasForegroundService.stop(context)
                    navController.navigate(Screen.Start.route) {
                        popUpTo(Screen.MedicoHome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.StaffHome.route) {
            StaffHomeScreen(
                navController = navController,
                authViewModel = authViewModel,
                onLogoutNavigateToStart = {
                    ConsultasForegroundService.stop(context)
                    navController.navigate(Screen.Start.route) {
                        popUpTo(Screen.StaffHome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.BookAppointment.route) {
            MarcarConsultaScreen(
                aoVoltar = { navController.popBackStack() },
                aoConfirmar = { consulta ->
                    consultasViewModel.adicionarConsulta(consulta)
                }
            )
        }

        composable(Screen.MyAppointments.route) {
            ConsultasScreen(
                aoVoltar = { navController.popBackStack() },
                viewModel = consultasViewModel
            )
        }

        composable("medicoConsultas") {
            MedicoConsultasScreen(
                aoVoltar = { navController.popBackStack() },
                viewModel = consultasViewModel
            )
        }


        composable(
            route = Screen.Profile.route,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val roleName = backStackEntry.arguments?.getString("role") ?: UserRole.PACIENTE.name
            val role = UserRole.valueOf(roleName)

            ProfileScreen(
                aoVoltar = { navController.popBackStack() },
                authViewModel = authViewModel,
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange,
                userRole = role
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                aoVoltar = { navController.popBackStack() },
                authViewModel = authViewModel
            )
        }

        composable("register") {
            RegisterScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }

        composable(Screen.LuzMap.route) {
            LuzMapScreen(aoVoltar = { navController.popBackStack() })
        }

        composable("qr") {
            QrScanScreen(navController)
        }

        composable("photo") {
            PhotoCaptureScreen(navController)
        }

        composable(Screen.StaffHome.route) {
            StaffHomeScreen(
                onGoToEspecialidades = { navController.navigate(Screen.StaffEspecialidades.route) },
                onGoToContas = { navController.navigate(Screen.StaffContas.route) },
                onGoToUnidades = { navController.navigate(Screen.StaffUnidades.route) },
                onGoToPacientes = { navController.navigate(Screen.StaffPacientes.route) },
                onGoToProfile = {
                    navController.navigate(Screen.Profile.route.replace("{role}", UserRole.STAFF.name))
                },
                onLogout = {
                    ConsultasForegroundService.stop(context)
                    navController.navigate(Screen.Start.route) {
                        popUpTo(Screen.StaffHome.route) { inclusive = true }
                    }
                },
                authViewModel = authViewModel
            )
        }

        composable(Screen.StaffEspecialidades.route) {
            StaffEspecialidadesScreen(aoVoltar = { navController.popBackStack() })
        }

        composable(Screen.StaffContas.route) {
            StaffContasScreen(aoVoltar = { navController.popBackStack() })
        }

        composable(Screen.StaffUnidades.route) {
            StaffUnidadesScreen(aoVoltar = { navController.popBackStack() })
        }
    }
}
