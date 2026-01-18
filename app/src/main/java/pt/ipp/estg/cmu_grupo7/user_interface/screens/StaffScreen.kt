package pt.ipp.estg.cmu_grupo7.user_interface.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.cmu_grupo7.R
import pt.ipp.estg.cmu_grupo7.user_interface.components.AppScaffold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffScreen(
    aoVoltar: () -> Unit
) {
    val firestore = remember { FirebaseFirestore.getInstance() }
    val auth = remember { FirebaseAuth.getInstance() }
    val scope = rememberCoroutineScope()

    var novaEspecialidade by remember { mutableStateOf("") }

    var especialidades by remember {
        mutableStateOf(listOf("Cardiologia", "Dermatologia", "Ortopedia", "Pediatria"))
    }

    var unidadeNome by remember { mutableStateOf("") }
    var unidadeMorada by remember { mutableStateOf("") }
    var unidadeLat by remember { mutableStateOf("") }
    var unidadeLng by remember { mutableStateOf("") }

    var unidades by remember { mutableStateOf<List<Pair<String, Map<String, Any>>>>(emptyList()) }
    var unidadeParaApagarId by remember { mutableStateOf<String?>(null) }

    var medicoEmail by remember { mutableStateOf("") }
    var medicoPassword by remember { mutableStateOf("") }
    var medicoMensagem by remember { mutableStateOf<String?>(null) }

    var staffEmail by remember { mutableStateOf("") }
    var staffPassword by remember { mutableStateOf("") }
    var staffMensagem by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val registration: ListenerRegistration =
            firestore.collection("especialidades_publicas")
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener

                    val nomes = snapshot.documents.mapNotNull { doc ->
                        doc.getString("nome")?.trim()
                    }.filter { it.isNotBlank() }

                    especialidades = if (nomes.isEmpty()) {
                        listOf("Cardiologia", "Dermatologia", "Ortopedia", "Pediatria")
                    } else {
                        nomes.distinct().sorted()
                    }
                }

        onDispose { registration.remove() }
    }

    DisposableEffect(Unit) {
        val reg = firestore.collection("luz_unidades")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                unidades = snapshot.documents.mapNotNull { doc ->
                    val nome = doc.getString("nome")?.trim().orEmpty()
                    val morada = doc.getString("morada")?.trim().orEmpty()
                    val lat = doc.getDouble("lat")
                    val lng = doc.getDouble("lng")

                    if (nome.isBlank() || lat == null || lng == null) return@mapNotNull null

                    doc.id to mapOf(
                        "nome" to nome,
                        "morada" to morada,
                        "lat" to lat,
                        "lng" to lng
                    )
                }.sortedBy { it.second["nome"] as String }
            }

        onDispose { reg.remove() }
    }

    AppScaffold(
        title = "Gestão de staff",
        onNavigateBack = aoVoltar
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxWidth()
                .widthIn(max = 700.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(id = R.string.staff_description),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Gestão em tempo real via Firestore • foco em especialidades, unidades e contas de acesso.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ListItem(
                            leadingContent = { Icon(Icons.Default.MedicalServices, null) },
                            headlineContent = { Text(stringResource(id = R.string.staff_especialidades_title)) },
                            supportingContent = { Text("Adicionar/visualizar especialidades públicas.") }
                        )

                        Surface(
                            tonalElevation = 2.dp,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (especialidades.isEmpty()) {
                                    Text(
                                        text = "Ainda não existem especialidades.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                } else {
                                    especialidades.forEach { esp ->
                                        Text("• $esp", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = novaEspecialidade,
                            onValueChange = { novaEspecialidade = it },
                            label = { Text(stringResource(id = R.string.staff_especialidades_add_label)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        FilledTonalButton(
                            onClick = {
                                val nome = novaEspecialidade.trim()
                                if (nome.isNotBlank()) {
                                    firestore.collection("especialidades_publicas")
                                        .add(mapOf("nome" to nome))
                                    novaEspecialidade = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.padding(4.dp))
                            Text(stringResource(id = R.string.staff_especialidades_add_button))
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ListItem(
                            leadingContent = { Icon(Icons.Default.Person, null) },
                            headlineContent = { Text(stringResource(id = R.string.staff_medicos_title)) },
                            supportingContent = { Text("Gestão de médicos e criação de contas de acesso.") }
                        )

                        Surface(
                            tonalElevation = 1.dp,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(
                                    text = "Aqui podes criar credenciais para médicos e staff. As contas ficam guardadas no Firebase Auth e na coleção 'users' com o respetivo role.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Criar conta de Médico",
                            style = MaterialTheme.typography.titleMedium
                        )

                        OutlinedTextField(
                            value = medicoEmail,
                            onValueChange = { medicoEmail = it },
                            label = { Text("Email do médico") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = medicoPassword,
                            onValueChange = { medicoPassword = it },
                            label = { Text("Password do médico") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        FilledTonalButton(
                            onClick = {
                                val email = medicoEmail.trim()
                                val password = medicoPassword.trim()

                                medicoMensagem = null

                                if (email.isBlank() || password.length < 6) {
                                    medicoMensagem = "Indica um email válido e password com pelo menos 6 caracteres."
                                    return@FilledTonalButton
                                }

                                scope.launch {
                                    try {
                                        val result = auth.createUserWithEmailAndPassword(email, password).await()
                                        val uid = result.user?.uid

                                        if (uid != null) {
                                            firestore.collection("users").document(uid).set(
                                                mapOf(
                                                    "email" to email,
                                                    "role" to "MEDICO"
                                                )
                                            ).await()
                                            medicoMensagem = "Conta de médico criada com sucesso."
                                            medicoEmail = ""
                                            medicoPassword = ""
                                        } else {
                                            medicoMensagem = "Erro ao obter utilizador criado."
                                        }
                                    } catch (e: Exception) {
                                        medicoMensagem = "Erro ao criar conta de médico: ${e.message}"
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.padding(4.dp))
                            Text("Criar conta de Médico")
                        }

                        if (medicoMensagem != null) {
                            Text(
                                text = medicoMensagem!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Criar conta de Staff",
                            style = MaterialTheme.typography.titleMedium
                        )

                        OutlinedTextField(
                            value = staffEmail,
                            onValueChange = { staffEmail = it },
                            label = { Text("Email do staff") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = staffPassword,
                            onValueChange = { staffPassword = it },
                            label = { Text("Password do staff") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        FilledTonalButton(
                            onClick = {
                                val email = staffEmail.trim()
                                val password = staffPassword.trim()

                                staffMensagem = null

                                if (email.isBlank() || password.length < 6) {
                                    staffMensagem = "Indica um email válido e password com pelo menos 6 caracteres."
                                    return@FilledTonalButton
                                }

                                scope.launch {
                                    try {
                                        val result = auth.createUserWithEmailAndPassword(email, password).await()
                                        val uid = result.user?.uid

                                        if (uid != null) {
                                            firestore.collection("users").document(uid).set(
                                                mapOf(
                                                    "email" to email,
                                                    "role" to "STAFF"
                                                )
                                            ).await()
                                            staffMensagem = "Conta de staff criada com sucesso."
                                            staffEmail = ""
                                            staffPassword = ""
                                        } else {
                                            staffMensagem = "Erro ao obter utilizador criado."
                                        }
                                    } catch (e: Exception) {
                                        staffMensagem = "Erro ao criar conta de staff: ${e.message}"
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.padding(4.dp))
                            Text("Criar conta de Staff")
                        }

                        if (staffMensagem != null) {
                            Text(
                                text = staffMensagem!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ListItem(
                            leadingContent = { Icon(Icons.Default.Groups, null) },
                            headlineContent = { Text(stringResource(id = R.string.staff_pacientes_title)) },
                            supportingContent = { Text("Gestão de pacientes (evolução futura).") }
                        )

                        Surface(
                            tonalElevation = 1.dp,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(
                                    text = "Os pacientes são criados através da app de paciente. Aqui podes depois adicionar filtros, bloqueios e auditoria.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ListItem(
                            leadingContent = { Icon(Icons.Default.LocalHospital, null) },
                            headlineContent = { Text("Unidades (Mapa)") },
                            supportingContent = { Text("Gerir pins do mapa: adicionar e remover unidades.") }
                        )

                        if (unidades.isEmpty()) {
                            Surface(
                                tonalElevation = 1.dp,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Sem unidades no Firestore.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "Adiciona uma unidade abaixo para aparecer no mapa.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            Surface(
                                tonalElevation = 2.dp,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(8.dp)) {
                                    unidades.forEach { (docId, data) ->
                                        val nome = data["nome"] as String
                                        val morada = data["morada"] as String
                                        val lat = data["lat"] as Double
                                        val lng = data["lng"] as Double

                                        ListItem(
                                            headlineContent = { Text(nome) },
                                            supportingContent = { Text("$morada • $lat, $lng") },
                                            trailingContent = {
                                                IconButton(onClick = { unidadeParaApagarId = docId }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Apagar")
                                                }
                                            }
                                        )
                                        Divider()
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        OutlinedTextField(
                            value = unidadeNome,
                            onValueChange = { unidadeNome = it },
                            label = { Text("Nome da unidade") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = unidadeMorada,
                            onValueChange = { unidadeMorada = it },
                            label = { Text("Morada") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = unidadeLat,
                                onValueChange = { unidadeLat = it },
                                label = { Text("Latitude") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = unidadeLng,
                                onValueChange = { unidadeLng = it },
                                label = { Text("Longitude") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                val nome = unidadeNome.trim()
                                val morada = unidadeMorada.trim()
                                val lat = unidadeLat.trim().replace(",", ".").toDoubleOrNull()
                                val lng = unidadeLng.trim().replace(",", ".").toDoubleOrNull()
                                if (nome.isBlank() || lat == null || lng == null) return@FilledTonalButton

                                firestore.collection("luz_unidades").add(
                                    mapOf(
                                        "nome" to nome,
                                        "morada" to morada,
                                        "lat" to lat,
                                        "lng" to lng,
                                        "tipo" to "Hospital"
                                    )
                                )

                                unidadeNome = ""
                                unidadeMorada = ""
                                unidadeLat = ""
                                unidadeLng = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.padding(4.dp))
                            Text("Adicionar unidade")
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Consulta+ • área de staff",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (unidadeParaApagarId != null) {
        AlertDialog(
            onDismissRequest = { unidadeParaApagarId = null },
            title = { Text("Apagar unidade") },
            text = { Text("Tens a certeza que queres apagar esta unidade do mapa?") },
            confirmButton = {
                TextButton(onClick = {
                    val id = unidadeParaApagarId!!
                    firestore.collection("luz_unidades").document(id).delete()
                    unidadeParaApagarId = null
                }) { Text("Apagar") }
            },
            dismissButton = {
                TextButton(onClick = { unidadeParaApagarId = null }) { Text("Cancelar") }
            }
        )
    }
}