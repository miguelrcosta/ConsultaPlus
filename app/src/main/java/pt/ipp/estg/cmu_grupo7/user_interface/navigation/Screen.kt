package pt.ipp.estg.cmu_grupo7.user_interface.navigation

sealed class Screen(val route: String) {
    object Start : Screen("roleSelection")
    object Login : Screen("login/{role}")

    object Home : Screen("home")
    object MedicoHome : Screen("medicoHome")
    object StaffHome : Screen("staffHome")

    object BookAppointment : Screen("bookAppointment")
    object MyAppointments : Screen("myAppointments")

    object ForgotPassword : Screen("forgotPassword")
    object Profile : Screen("profile/{role}")

    object LuzMap : Screen("luzMap")

    object StaffEspecialidades : Screen("staff/especialidades")
    object StaffContas : Screen("staff/contas")
    object StaffUnidades : Screen("staff/unidades")
    object StaffPacientes : Screen("staff/pacientes")

    object StaffLegacy : Screen("staff")
}
