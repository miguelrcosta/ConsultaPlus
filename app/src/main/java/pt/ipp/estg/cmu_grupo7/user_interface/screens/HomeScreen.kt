package pt.ipp.estg.cmu_grupo7.user_interface.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import pt.ipp.estg.cmu_grupo7.R
import pt.ipp.estg.cmu_grupo7.domain.UserRole
import pt.ipp.estg.cmu_grupo7.user_interface.components.AppDrawerScaffold
import pt.ipp.estg.cmu_grupo7.user_interface.navigation.Screen
import pt.ipp.estg.cmu_grupo7.user_interface.state.AuthViewModel
import androidx.compose.material.icons.filled.CameraAlt

@Composable
private fun HomeActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        ListItem(
            leadingContent = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            headlineContent = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            supportingContent = {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingContent = {
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        )
    }
}

@Composable
fun HomeScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    onLogoutNavigateToStart: () -> Unit
) {
    AppDrawerScaffold(
        title = stringResource(id = R.string.home_title),
        navController = navController,
        role = UserRole.PACIENTE,
        onLogout = {
            authViewModel.logout()
            onLogoutNavigateToStart()
        }
    ) { modifier ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.home_welcome),
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Acede rapidamente às tuas funcionalidades.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HomeActionCard(
                title = stringResource(id = R.string.home_book),
                subtitle = "Marca uma consulta por especialidade e horário.",
                icon = Icons.Filled.CalendarMonth,
                onClick = { navController.navigate(Screen.BookAppointment.route) }
            )

            HomeActionCard(
                title = stringResource(id = R.string.home_my_appointments),
                subtitle = "Vê, remarca ou cancela as tuas consultas.",
                icon = Icons.Filled.ListAlt,
                onClick = { navController.navigate(Screen.MyAppointments.route) }
            )

            HomeActionCard(
                title = "Mapa (Hospitais da Luz)",
                subtitle = "Ver unidades e pedir direções.",
                icon = Icons.Filled.Map,
                onClick = { navController.navigate(Screen.LuzMap.route) }
            )

            HomeActionCard(
                title = "Ler QR para marcar consulta",
                subtitle = "Usar código QR do hospital para agendar.",
                icon = Icons.Filled.QrCodeScanner,
                onClick = { navController.navigate("qr") }
            )

            HomeActionCard(
                title = "Digitalizar documento",
                subtitle = "Fotografa relatórios, receitas ou exames.",
                icon = Icons.Filled.CameraAlt,
                onClick = { navController.navigate("photo") }
            )
        }
    }
}

@Composable
fun MedicoHomeScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    onLogoutNavigateToStart: () -> Unit
) {
    AppDrawerScaffold(
        title = stringResource(id = R.string.doctor_consultas_title),
        navController = navController,
        role = UserRole.MEDICO,
        onLogout = {
            authViewModel.logout()
            onLogoutNavigateToStart()
        }
    ) { modifier ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.doctor_consultas_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HomeActionCard(
                title = stringResource(id = R.string.consultas_title),
                subtitle = "Gerir consultas: cancelar e acompanhar estado.",
                icon = Icons.Filled.MedicalServices,
                onClick = { navController.navigate("medicoConsultas") }
            )
        }
    }
}

@Composable
fun StaffHomeScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    onLogoutNavigateToStart: () -> Unit
) {
    AppDrawerScaffold(
        title = stringResource(id = R.string.staff_title),
        navController = navController,
        role = UserRole.STAFF,
        onLogout = {
            authViewModel.logout()
            onLogoutNavigateToStart()
        }
    ) { modifier ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.staff_description),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HomeActionCard(
                title = stringResource(id = R.string.staff_especialidades_title),
                subtitle = "Gerir especialidades, médicos e unidades.",
                icon = Icons.Filled.Settings,
                onClick = { navController.navigate("staff") }
            )
        }
    }
}
