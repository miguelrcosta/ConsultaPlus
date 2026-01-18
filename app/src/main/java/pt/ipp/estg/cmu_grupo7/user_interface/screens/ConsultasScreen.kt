package pt.ipp.estg.cmu_grupo7.user_interface.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventNote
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
fun ConsultasScreen(
    aoVoltar: () -> Unit,
    viewModel: ConsultasViewModel
) {
    LaunchedEffect(Unit) { viewModel.ensureSyncStarted() }

    val context = LocalContext.current
    val workManager = remember { WorkManager.getInstance(context) }

    val consultas by viewModel.consultas.collectAsState()

    var consultaParaRemarcar by remember { mutableStateOf<Consulta?>(null) }
    var novaData by remember { mutableStateOf("") }
    var novaHora by remember { mutableStateOf("") }

    var consultaParaCancelar by remember { mutableStateOf<Consulta?>(null) }

    AppScaffold(
        title = stringResource(id = R.string.consultas_title),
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
            if (consultas.isEmpty()) {
                Card(shape = MaterialTheme.shapes.extraLarge) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.EventNote, contentDescription = null)
                        Spacer(Modifier.height(10.dp))
                        Text("Ainda não tens consultas.", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text("Marca uma consulta e ela aparece aqui.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                ConsultaList(
                    consultas = consultas,
                    onCancelar = { consultaParaCancelar = it },
                    onRemarcar = { selecionada ->
                        consultaParaRemarcar = selecionada
                        novaData = selecionada.data
                        novaHora = selecionada.hora
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    consultaParaRemarcar?.let { c ->
        AlertDialog(
            onDismissRequest = { consultaParaRemarcar = null },
            title = { Text("Remarcar consulta") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = novaData,
                        onValueChange = { novaData = it },
                        label = { Text("Nova data") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = novaHora,
                        onValueChange = { novaHora = it },
                        label = { Text("Nova hora") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Vamos manter um lembrete 24h antes.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.remarcarConsulta(c.id, novaData, novaHora)

                    ReminderScheduler.cancel(workManager, c.id)
                    ReminderScheduler.schedule(
                        workManager = workManager,
                        consultaId = c.id,
                        data = novaData,
                        hora = novaHora,
                        minutosAntes = 1440
                    )

                    consultaParaRemarcar = null
                }) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { consultaParaRemarcar = null }) { Text("Cancelar") }
            }
        )
    }

    consultaParaCancelar?.let { c ->
        AlertDialog(
            onDismissRequest = { consultaParaCancelar = null },
            title = { Text("Cancelar consulta") },
            text = { Text("Tens a certeza de que pretendes cancelar a consulta?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.cancelarConsulta(c.id)
                    ReminderScheduler.cancel(workManager, c.id)
                    consultaParaCancelar = null
                }) { Text("Sim, cancelar") }
            },
            dismissButton = {
                TextButton(onClick = { consultaParaCancelar = null }) { Text("Não") }
            }
        )
    }
}
