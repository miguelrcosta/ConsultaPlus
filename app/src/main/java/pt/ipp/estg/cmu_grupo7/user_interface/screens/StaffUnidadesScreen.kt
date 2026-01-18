package pt.ipp.estg.cmu_grupo7.user_interface.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import pt.ipp.estg.cmu_grupo7.user_interface.components.AppScaffold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffUnidadesScreen(
    aoVoltar: () -> Unit
) {
    val firestore = remember { FirebaseFirestore.getInstance() }

    var unidadeNome by remember { mutableStateOf("") }
    var unidadeMorada by remember { mutableStateOf("") }
    var unidadeLat by remember { mutableStateOf("") }
    var unidadeLng by remember { mutableStateOf("") }

    var unidades by remember { mutableStateOf<List<Pair<String, Map<String, Any>>>>(emptyList()) }
    var unidadeParaApagarId by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val reg: ListenerRegistration =
            firestore.collection("luz_unidades")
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
        title = "Unidades (Mapa)",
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
                            leadingContent = { Icon(Icons.Default.LocalHospital, null) },
                            headlineContent = { Text("Unidades (Mapa)") },
                            supportingContent = { Text("Adicionar e remover unidades no Firestore.") }
                        )

                        if (unidades.isEmpty()) {
                            Text("Sem unidades no Firestore.")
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

                        Spacer(Modifier.height(8.dp))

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
                            Icon(Icons.Default.Add, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Adicionar unidade")
                        }
                    }
                }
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
