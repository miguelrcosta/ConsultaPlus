package pt.ipp.estg.cmu_grupo7.user_interface.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.cmu_grupo7.user_interface.components.AppScaffold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffContasScreen(
    aoVoltar: () -> Unit
) {
    val firestore = remember { FirebaseFirestore.getInstance() }
    val auth = remember { FirebaseAuth.getInstance() }
    val scope = rememberCoroutineScope()

    var medicoEmail by remember { mutableStateOf("") }
    var medicoPassword by remember { mutableStateOf("") }
    var medicoMensagem by remember { mutableStateOf<String?>(null) }

    var staffEmail by remember { mutableStateOf("") }
    var staffPassword by remember { mutableStateOf("") }
    var staffMensagem by remember { mutableStateOf<String?>(null) }

    AppScaffold(
        title = "Contas (Médicos / Staff)",
        onNavigateBack = aoVoltar
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ListItem(
                        leadingContent = { Icon(Icons.Default.ManageAccounts, null) },
                        headlineContent = { Text("Criação de contas") },
                        supportingContent = { Text("Cria contas no Firebase Auth e guarda o role na coleção 'users'.") }
                    )

                    Divider()

                    Text("Criar conta de Médico", style = MaterialTheme.typography.titleMedium)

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
                                            mapOf("email" to email, "role" to "MEDICO")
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
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Criar conta de Médico")
                    }

                    medicoMensagem?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(Modifier.height(10.dp))
                    Divider()
                    Spacer(Modifier.height(10.dp))

                    Text("Criar conta de Staff", style = MaterialTheme.typography.titleMedium)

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
                                            mapOf("email" to email, "role" to "STAFF")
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
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Criar conta de Staff")
                    }

                    staffMensagem?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
