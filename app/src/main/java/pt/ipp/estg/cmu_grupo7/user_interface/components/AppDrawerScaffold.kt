package pt.ipp.estg.cmu_grupo7.user_interface.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.foundation.layout.padding
import kotlinx.coroutines.launch
import pt.ipp.estg.cmu_grupo7.domain.UserRole
import pt.ipp.estg.cmu_grupo7.user_interface.navigation.Screen

data class DrawerItem(
    val label: String,
    val icon: @Composable () -> Unit,
    val route: String
)

private fun drawerItemsFor(role: UserRole): List<DrawerItem> = when (role) {
    UserRole.PACIENTE -> listOf(
        DrawerItem("Início", { Icon(Icons.Default.Home, null) }, Screen.Home.route),
        DrawerItem("Marcar consulta", { Icon(Icons.Default.AddCircle, null) }, Screen.BookAppointment.route),
        DrawerItem("As minhas consultas", { Icon(Icons.Default.Event, null) }, Screen.MyAppointments.route),
        DrawerItem("Mapa", { Icon(Icons.Default.Map, null) }, Screen.LuzMap.route),
        DrawerItem("Perfil", { Icon(Icons.Default.Person, null) }, Screen.Profile.route.replace("{role}", role.name))
    )
    UserRole.MEDICO -> listOf(
        DrawerItem("Consultas", { Icon(Icons.Default.Event, null) }, Screen.MedicoHome.route),
        DrawerItem("Perfil", { Icon(Icons.Default.Person, null) }, Screen.Profile.route.replace("{role}", role.name))
    )
    UserRole.STAFF -> listOf(
        DrawerItem("Gestão", { Icon(Icons.Default.Settings, null) }, Screen.StaffHome.route),
        DrawerItem("Perfil", { Icon(Icons.Default.Person, null) }, Screen.Profile.route.replace("{role}", role.name))
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDrawerScaffold(
    title: String,
    navController: NavHostController,
    role: UserRole,
    onLogout: () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    val items = remember(role) { drawerItemsFor(role) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val currentRoute = navController.currentBackStackEntry?.destination?.route

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Consulta+",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )

                items.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.label) },
                        icon = item.icon,
                        selected = currentRoute == item.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(item.route) {
                                launchSingleTop = true
                                restoreState = true
                                popUpTo(Screen.Home.route) { saveState = true }
                            }
                        }
                    )
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp))

                NavigationDrawerItem(
                    label = { Text("Logout") },
                    icon = { Icon(Icons.Default.Logout, null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onLogout()
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        }) { Icon(Icons.Default.Menu, contentDescription = null) }
                    }
                )
            }
        ) { padding ->
            content(Modifier.padding(padding))
        }
    }
}
