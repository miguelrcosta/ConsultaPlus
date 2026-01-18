package pt.ipp.estg.cmu_grupo7.user_interface.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.work.WorkManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import pt.ipp.estg.cmu_grupo7.R
import pt.ipp.estg.cmu_grupo7.data.notifications.ReminderScheduler
import pt.ipp.estg.cmu_grupo7.domain.Consulta
import pt.ipp.estg.cmu_grupo7.domain.Estado
import pt.ipp.estg.cmu_grupo7.domain.Medico
import pt.ipp.estg.cmu_grupo7.user_interface.components.AppScaffold
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarcarConsultaScreen(
    aoVoltar: () -> Unit,
    aoConfirmar: (Consulta) -> Unit
) {
    val context = LocalContext.current
    val workManager = remember { WorkManager.getInstance(context) }
    val firestore = remember { FirebaseFirestore.getInstance() }
    val scroll = rememberScrollState()

    val locaisFixos = listOf("Hospital Central", "Clínica Saúde+", "Hospital Universitário")
    val especialidadesDefault = listOf("Cardiologia", "Dermatologia", "Ortopedia", "Pediatria")
    var especialidades by remember { mutableStateOf(especialidadesDefault) }

    DisposableEffect(Unit) {
        val reg: ListenerRegistration =
            firestore.collection("especialidades_publicas")
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener

                    val nomes = snapshot.documents.mapNotNull { it.getString("nome")?.trim() }
                        .filter { it.isNotBlank() }
                        .distinct()
                        .sorted()

                    especialidades = if (nomes.isEmpty()) especialidadesDefault else nomes
                }
        onDispose { reg.remove() }
    }

    var especialidade by remember { mutableStateOf("") }
    var medicoNome by remember { mutableStateOf("") }
    var local by remember { mutableStateOf("") }
    var data by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }

    var especialidadeExpanded by remember { mutableStateOf(false) }
    var localExpanded by remember { mutableStateOf(false) }

    var especialidadeErro by remember { mutableStateOf<String?>(null) }
    var medicoErro by remember { mutableStateOf<String?>(null) }
    var localErro by remember { mutableStateOf<String?>(null) }
    var dataErro by remember { mutableStateOf<String?>(null) }
    var horaErro by remember { mutableStateOf<String?>(null) }

    var showSuccessDialog by remember { mutableStateOf(false) }

    val msgErroEspecialidade = stringResource(id = R.string.marcar_erro_especialidade)
    val msgErroMedico = stringResource(id = R.string.marcar_erro_medico)
    val msgErroLocal = stringResource(id = R.string.marcar_erro_local)
    val msgErroData = stringResource(id = R.string.marcar_erro_data)
    val msgErroHora = stringResource(id = R.string.marcar_erro_hora)

    AppScaffold(
        title = stringResource(id = R.string.marcar_title),
        onNavigateBack = aoVoltar
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scroll)
                .padding(16.dp)
                .fillMaxWidth()
                .widthIn(max = 700.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = "Nova marcação",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Preenche os campos e confirma. Enviamos lembrete 30 min antes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Card(shape = MaterialTheme.shapes.extraLarge) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FieldTitle(icon = { Icon(Icons.Default.LocalHospital, null) }, title = stringResource(id = R.string.marcar_especialidade))

                    ExposedDropdownMenuBox(
                        expanded = especialidadeExpanded,
                        onExpandedChange = { especialidadeExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = especialidade,
                            onValueChange = { },
                            readOnly = true,
                            label = { Text(stringResource(id = R.string.marcar_especialidade)) },
                            isError = especialidadeErro != null,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = especialidadeExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = especialidadeExpanded,
                            onDismissRequest = { especialidadeExpanded = false }
                        ) {
                            especialidades.forEach { esp ->
                                DropdownMenuItem(
                                    text = { Text(esp) },
                                    onClick = {
                                        especialidade = esp
                                        especialidadeErro = null
                                        especialidadeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    FieldError(especialidadeErro)
                }
            }

            Card(shape = MaterialTheme.shapes.extraLarge) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FieldTitle(icon = { Icon(Icons.Default.Person, null) }, title = "Médico e local")

                    OutlinedTextField(
                        value = medicoNome,
                        onValueChange = { medicoNome = it; medicoErro = null },
                        label = { Text(stringResource(id = R.string.marcar_medico)) },
                        placeholder = { Text(stringResource(id = R.string.marcar_medico_placeholder)) },
                        isError = medicoErro != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FieldError(medicoErro)

                    ExposedDropdownMenuBox(
                        expanded = localExpanded,
                        onExpandedChange = { localExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = local,
                            onValueChange = { },
                            readOnly = true,
                            label = { Text(stringResource(id = R.string.marcar_local)) },
                            isError = localErro != null,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = localExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = localExpanded,
                            onDismissRequest = { localExpanded = false }
                        ) {
                            locaisFixos.forEach { loc ->
                                DropdownMenuItem(
                                    text = { Text(loc) },
                                    onClick = {
                                        local = loc
                                        localErro = null
                                        localExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    FieldError(localErro)
                }
            }

            Card(shape = MaterialTheme.shapes.extraLarge) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FieldTitle(icon = { Icon(Icons.Default.Event, null) }, title = "Data e hora")

                    OutlinedTextField(
                        value = data,
                        onValueChange = { data = it; dataErro = null },
                        label = { Text(stringResource(id = R.string.marcar_data_label)) },
                        placeholder = { Text(stringResource(id = R.string.marcar_data_placeholder)) },
                        isError = dataErro != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    FieldError(dataErro)

                    OutlinedTextField(
                        value = hora,
                        onValueChange = { hora = it; horaErro = null },
                        label = { Text(stringResource(id = R.string.marcar_hora_label)) },
                        placeholder = { Text(stringResource(id = R.string.marcar_hora_placeholder)) },
                        isError = horaErro != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    FieldError(horaErro)
                }
            }

            val enabled =
                especialidade.isNotBlank() && medicoNome.isNotBlank() && local.isNotBlank() && data.isNotBlank() && hora.isNotBlank()

            Button(
                onClick = {
                    var valido = true

                    if (especialidade.isBlank()) { especialidadeErro = msgErroEspecialidade; valido = false }
                    if (medicoNome.isBlank()) { medicoErro = msgErroMedico; valido = false }
                    if (local.isBlank()) { localErro = msgErroLocal; valido = false }
                    if (!data.matches(Regex("""(0[1-9]|[12]\d|3[01])/(0[1-9]|1[0-2])/\d{4}"""))) {
                        dataErro = msgErroData; valido = false
                    }
                    if (!hora.matches(Regex("""([01]\d|2[0-3]):[0-5]\d"""))) {
                        horaErro = msgErroHora; valido = false
                    }

                    if (!valido) return@Button

                    val medico = Medico(
                        id = UUID.randomUUID().toString(),
                        nome = medicoNome.trim(),
                        especialidade = especialidade.trim()
                    )

                    val consulta = Consulta(
                        id = UUID.randomUUID().toString(),
                        medico = medico,
                        data = data,
                        hora = hora,
                        local = local,
                        estado = Estado.AGENDADA
                    )

                    aoConfirmar(consulta)

                    ReminderScheduler.schedule(
                        workManager = workManager,
                        consultaId = consulta.id,
                        data = consulta.data,
                        hora = consulta.hora,
                        minutosAntes = 1440
                    )

                    showSuccessDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled
            ) {
                Text(stringResource(id = R.string.marcar_confirmar))
            }

            Spacer(Modifier.height(6.dp))
        }

        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { showSuccessDialog = false },
                icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null) },
                title = { Text(stringResource(id = R.string.marcar_success_title)) },
                text = { Text(stringResource(id = R.string.marcar_success_message)) },
                confirmButton = {
                    TextButton(onClick = {
                        showSuccessDialog = false
                        aoVoltar()
                    }) { Text(stringResource(id = R.string.marcar_success_back)) }
                }
            )
        }
    }
}

@Composable
private fun FieldTitle(icon: @Composable () -> Unit, title: String) {
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.secondaryContainer) {
            Box(Modifier.padding(8.dp)) { icon() }
        }
        Spacer(Modifier.width(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun FieldError(msg: String?) {
    if (msg != null) {
        Text(msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
}
