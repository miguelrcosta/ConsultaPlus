package pt.ipp.estg.cmu_grupo7.user_interface.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import pt.ipp.estg.cmu_grupo7.R
import pt.ipp.estg.cmu_grupo7.user_interface.state.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffHomeScreen(
    onGoToEspecialidades: () -> Unit,
    onGoToContas: () -> Unit,
    onGoToUnidades: () -> Unit,
    onGoToPacientes: () -> Unit,
    onGoToProfile: () -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel
) {
    val currentUser = authViewModel.isLoggedIn()
    val scroll = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.staff_title)) },
                actions = {
                    IconButton(onClick = onGoToProfile) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = stringResource(id = R.string.home_profile_cd)
                        )
                    }
                    if (currentUser) {
                        TextButton(onClick = {
                            authViewModel.logout()
                            onLogout()
                        }) {
                            Text(text = stringResource(id = R.string.home_logout))
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scroll)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            modifier = Modifier.padding(10.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.staff_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(id = R.string.staff_description),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            ActionCard(
                icon = { Icon(Icons.Filled.MedicalServices, null) },
                title = stringResource(id = R.string.staff_especialidades_title),
                subtitle = "Adicionar/visualizar especialidades públicas.",
                onClick = onGoToEspecialidades
            )

            ActionCard(
                icon = { Icon(Icons.Filled.ManageAccounts, null) },
                title = "Contas (Médicos / Staff)",
                subtitle = "Criar contas no Firebase Auth + guardar role.",
                onClick = onGoToContas
            )

            ActionCard(
                icon = { Icon(Icons.Filled.LocationOn, null) },
                title = "Unidades (Mapa)",
                subtitle = "Adicionar e remover unidades no mapa.",
                onClick = onGoToUnidades
            )
        }
    }
}

@Composable
private fun ActionCard(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Card(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        ListItem(
            leadingContent = {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Box(Modifier.padding(10.dp)) { icon() }
                }
            },
            headlineContent = { Text(title, style = MaterialTheme.typography.titleMedium) },
            supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodyMedium) }
        )
    }
}
