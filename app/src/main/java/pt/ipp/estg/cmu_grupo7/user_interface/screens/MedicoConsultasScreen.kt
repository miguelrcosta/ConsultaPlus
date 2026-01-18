package pt.ipp.estg.cmu_grupo7.user_interface.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.work.WorkManager
import pt.ipp.estg.cmu_grupo7.R
import pt.ipp.estg.cmu_grupo7.data.notifications.ReminderScheduler
import pt.ipp.estg.cmu_grupo7.domain.Consulta
import pt.ipp.estg.cmu_grupo7.user_interface.components.AppScaffold
import pt.ipp.estg.cmu_grupo7.user_interface.components.consultas.ConsultaList
import pt.ipp.estg.cmu_grupo7.user_interface.state.ConsultasViewModel

@Composable
fun MedicoConsultasScreen(
    aoVoltar: () -> Unit,
    viewModel: ConsultasViewModel
) {
    LaunchedEffect(Unit) { viewModel.ensureSyncStarted() }

    val context = LocalContext.current
    val workManager = remember { WorkManager.getInstance(context) }

    val consultas by viewModel.consultas.collectAsState()
    var consultaParaCancelar by remember { mutableStateOf<Consulta?>(null) }

    AppScaffold(
        title = stringResource(id = R.string.doctor_consultas_title),
        onNavigateBack = aoVoltar
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth()
                .widthIn(max = 700.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(id = R.string.doctor_consultas_subtitle),
                style = MaterialTheme.typography.bodyLarge
            )

            if (consultas.isEmpty()) {
                Card(shape = MaterialTheme.shapes.extraLarge) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.EventBusy, contentDescription = null)
                        Spacer(Modifier.height(10.dp))
                        Text("Sem consultas para mostrar.", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text("Quando houver marcações, vão aparecer aqui.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                ConsultaList(
                    consultas = consultas,
                    onCancelar = { consultaParaCancelar = it },
                    onRemarcar = { /* médico não remarca */ },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    consultaParaCancelar?.let { c ->
        AlertDialog(
            onDismissRequest = { consultaParaCancelar = null },
            title = { Text(stringResource(id = R.string.doctor_cancel_title)) },
            text = { Text(stringResource(id = R.string.doctor_cancel_message)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.cancelarConsulta(c.id)
                    ReminderScheduler.cancel(workManager, c.id)
                    consultaParaCancelar = null
                }) { Text(stringResource(id = R.string.doctor_cancel_confirm_button)) }
            },
            dismissButton = {
                TextButton(onClick = { consultaParaCancelar = null }) {
                    Text(stringResource(id = R.string.doctor_cancel_dismiss_button))
                }
            }
        )
    }
}
