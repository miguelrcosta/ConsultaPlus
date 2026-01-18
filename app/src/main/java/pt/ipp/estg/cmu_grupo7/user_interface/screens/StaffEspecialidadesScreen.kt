package pt.ipp.estg.cmu_grupo7.user_interface.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import pt.ipp.estg.cmu_grupo7.R
import pt.ipp.estg.cmu_grupo7.user_interface.components.AppScaffold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffEspecialidadesScreen(
    aoVoltar: () -> Unit
) {
    val firestore = remember { FirebaseFirestore.getInstance() }

    var novaEspecialidade by remember { mutableStateOf("") }
    var especialidades by remember {
        mutableStateOf(listOf("Cardiologia", "Dermatologia", "Ortopedia", "Pediatria"))
    }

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

    AppScaffold(
        title = stringResource(id = R.string.staff_especialidades_title),
        onNavigateBack = aoVoltar
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ListItem(
                            leadingContent = { Icon(Icons.Default.MedicalServices, null) },
                            headlineContent = { Text(stringResource(id = R.string.staff_especialidades_title)) },
                            supportingContent = { Text("Adicionar/visualizar especialidades públicas (Firestore).") }
                        )

                        Surface(
                            tonalElevation = 2.dp,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (especialidades.isEmpty()) {
                                    Text("Ainda não existem especialidades.")
                                } else {
                                    especialidades.forEach { esp -> Text("• $esp") }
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
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(id = R.string.staff_especialidades_add_button))
                        }
                    }
                }
            }
        }
    }
}
