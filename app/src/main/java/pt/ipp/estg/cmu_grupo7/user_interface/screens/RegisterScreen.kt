@file:OptIn(ExperimentalMaterial3Api::class)

package pt.ipp.estg.cmu_grupo7.presentation.auth

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import pt.ipp.estg.cmu_grupo7.user_interface.navigation.Screen
import pt.ipp.estg.cmu_grupo7.user_interface.state.AuthViewModel

@Composable
fun RegisterScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val context = LocalContext.current
    val scroll = rememberScrollState()

    var nomeCompleto by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var nif by remember { mutableStateOf("") }
    var nUtente by remember { mutableStateOf("") }
    var morada by remember { mutableStateOf("") }
    var telemovel by remember { mutableStateOf("") }
    var dataNascimento by remember { mutableStateOf("") }

    var showPassword by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    var errNome by remember { mutableStateOf<String?>(null) }
    var errEmail by remember { mutableStateOf<String?>(null) }
    var errPass by remember { mutableStateOf<String?>(null) }
    var errNif by remember { mutableStateOf<String?>(null) }
    var errNUtente by remember { mutableStateOf<String?>(null) }
    var errTelemovel by remember { mutableStateOf<String?>(null) }
    var errData by remember { mutableStateOf<String?>(null) }

    fun validar(): Boolean {
        errNome = null; errEmail = null; errPass = null; errNif = null
        errNUtente = null; errTelemovel = null; errData = null

        var ok = true

        if (nomeCompleto.trim().length < 3) { errNome = "Indica o nome completo."; ok = false }
        if (!email.trim().matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))) { errEmail = "Email inválido."; ok = false }
        if (password.length < 6) { errPass = "Mínimo 6 caracteres."; ok = false }

        if (!nif.matches(Regex("^\\d{9}$"))) { errNif = "NIF deve ter 9 dígitos."; ok = false }
        if (!nUtente.matches(Regex("^\\d{9,}$"))) { errNUtente = "Nº utente inválido."; ok = false }
        if (!telemovel.matches(Regex("^\\d{9}$"))) { errTelemovel = "Telemóvel deve ter 9 dígitos."; ok = false }

        if (!dataNascimento.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) { errData = "Formato: AAAA-MM-DD"; ok = false }

        return ok
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Criar conta") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar")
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
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = "Registo de Paciente",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Preenche os teus dados para criares a conta e acederes à app.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            SectionCard(title = "Conta") {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errEmail = null },
                    label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Filled.Email, null) },
                    isError = errEmail != null,
                    supportingText = { errEmail?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errPass = null },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Filled.Lock, null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    isError = errPass != null,
                    supportingText = { errPass?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true
                )
            }

            SectionCard(title = "Identificação") {
                OutlinedTextField(
                    value = nomeCompleto,
                    onValueChange = { nomeCompleto = it; errNome = null },
                    label = { Text("Nome completo") },
                    leadingIcon = { Icon(Icons.Filled.Person, null) },
                    isError = errNome != null,
                    supportingText = { errNome?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nif,
                        onValueChange = { nif = it.filter(Char::isDigit); errNif = null },
                        label = { Text("NIF") },
                        leadingIcon = { Icon(Icons.Filled.Badge, null) },
                        isError = errNif != null,
                        supportingText = { errNif?.let { Text(it) } },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = nUtente,
                        onValueChange = { nUtente = it.filter(Char::isDigit); errNUtente = null },
                        label = { Text("Nº Utente") },
                        leadingIcon = { Icon(Icons.Filled.Badge, null) },
                        isError = errNUtente != null,
                        supportingText = { errNUtente?.let { Text(it) } },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true
                    )
                }
            }

            SectionCard(title = "Contacto") {
                OutlinedTextField(
                    value = morada,
                    onValueChange = { morada = it },
                    label = { Text("Morada") },
                    leadingIcon = { Icon(Icons.Filled.Home, null) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = telemovel,
                    onValueChange = { telemovel = it.filter(Char::isDigit); errTelemovel = null },
                    label = { Text("Telemóvel") },
                    leadingIcon = { Icon(Icons.Filled.Phone, null) },
                    isError = errTelemovel != null,
                    supportingText = { errTelemovel?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true
                )
            }

            SectionCard(title = "Nascimento") {
                OutlinedTextField(
                    value = dataNascimento,
                    onValueChange = { dataNascimento = it.trim(); errData = null },
                    label = { Text("Data de nascimento") },
                    placeholder = { Text("AAAA-MM-DD") },
                    leadingIcon = { Icon(Icons.Filled.Cake, null) },
                    isError = errData != null,
                    supportingText = { errData?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    singleLine = true
                )
            }

            Spacer(Modifier.height(6.dp))

            Button(
                onClick = {
                    if (!validar()) {
                        Toast.makeText(context, "Revê os campos assinalados.", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isLoading = true

                    val dataBackend = "${dataNascimento}T00:00:00Z"

                    authViewModel.criarContaPaciente(
                        email = email.trim(),
                        password = password,
                        nomeCompleto = nomeCompleto.trim(),
                        nif = nif.trim(),
                        nUtente = nUtente.trim(),
                        morada = morada.trim(),
                        telemovel = telemovel.trim(),
                        dataNascimento = dataBackend,
                        onSuccess = {
                            isLoading = false
                            Toast.makeText(context, "Conta criada com sucesso!", Toast.LENGTH_SHORT).show()
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Start.route) { inclusive = true }
                            }
                        },
                        onError = { msg ->
                            isLoading = false
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    )
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.large
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("A criar conta…")
                } else {
                    Text("Criar conta")
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}
