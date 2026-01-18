package pt.ipp.estg.cmu_grupo7.user_interface.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import pt.ipp.estg.cmu_grupo7.R
import pt.ipp.estg.cmu_grupo7.domain.UserRole
import pt.ipp.estg.cmu_grupo7.user_interface.components.AppDrawerScaffold
import pt.ipp.estg.cmu_grupo7.user_interface.state.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicoDashboardScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    onLogoutNavigateToStart: () -> Unit
) {
    var search by remember { mutableStateOf("") }

    val stats = remember {
        listOf(
            "Hoje" to "8",
            "Esta semana" to "26",
            "Canceladas" to "2"
        )
    }

    val quickTips = remember {
        listOf(
            "Confirma cancelamentos" to "Evita faltas e otimiza a agenda.",
            "Consulta próxima" to "Revê o histórico do paciente antes da chamada.",
            "Notificações" to "Ativa lembretes para reduzir no-shows."
        )
    }

    AppDrawerScaffold(
        title = stringResource(id = R.string.doctor_consultas_title),
        navController = navController,
        role = UserRole.MEDICO,
        onLogout = {
            authViewModel.logout()
            onLogoutNavigateToStart()
        }
    ) { modifier ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(id = R.string.doctor_consultas_subtitle),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            item {
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.MedicalServices, contentDescription = null)
                            Column {
                                Text(
                                    text = "Painel do médico",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Resumo rápido + atalhos para gerir consultas.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            stats.forEach { (label, value) ->
                                Surface(
                                    tonalElevation = 2.dp,
                                    shape = MaterialTheme.shapes.large,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(value, style = MaterialTheme.typography.headlineSmall)
                                        Text(label, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(
                                onClick = { navController.navigate("medicoConsultas") },
                                label = { Text("Minhas consultas") },
                                leadingIcon = { Icon(Icons.Default.Event, null) }
                            )
                            AssistChip(
                                onClick = { /* futuro: notificações */ },
                                label = { Text("Alertas") },
                                leadingIcon = { Icon(Icons.Default.Notifications, null) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Pesquisar", style = MaterialTheme.typography.titleMedium)

                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Search, null) },
                            label = { Text("Paciente / data / especialidade") },
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                imeAction = ImeAction.Search
                            )
                        )

                        Text(
                            text = "Dica: quando ligares a VM, filtra a lista do ecrã de consultas por este campo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ListItem(
                            leadingContent = { Icon(Icons.Default.CalendarMonth, null) },
                            headlineContent = { Text("Abrir lista de consultas") },
                            supportingContent = { Text("Ver, cancelar e acompanhar estado.") },
                            trailingContent = {
                                TextButton(onClick = { navController.navigate("medicoConsultas") }) {
                                    Text("Abrir")
                                }
                            }
                        )
                    }
                }
            }

            item {
                Text("Sugestões rápidas", style = MaterialTheme.typography.titleMedium)
            }

            items(quickTips) { (title, desc) ->
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(title, style = MaterialTheme.typography.titleSmall)
                        Text(desc, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.padding(bottom = 6.dp))
                Divider()
                Text(
                    text = "Consulta+ • área do médico",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
