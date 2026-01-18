package pt.ipp.estg.cmu_grupo7.user_interface.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import pt.ipp.estg.cmu_grupo7.R
import pt.ipp.estg.cmu_grupo7.user_interface.components.FormTextField
import pt.ipp.estg.cmu_grupo7.user_interface.components.PrimaryButton
import pt.ipp.estg.cmu_grupo7.user_interface.state.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    aoVoltar: () -> Unit,
    authViewModel: AuthViewModel
) {
    var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showSuccess by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = {
                showSuccess = false
                aoVoltar()
            },
            icon = { Icon(Icons.Default.MarkEmailRead, contentDescription = null) },
            title = { Text(stringResource(id = R.string.forgot_password_success_title)) },
            text = { Text(stringResource(id = R.string.forgot_password_success_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showSuccess = false
                    aoVoltar()
                }) { Text(stringResource(id = R.string.common_confirm)) }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.forgot_password_title)) },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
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
                .padding(16.dp)
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(id = R.string.forgot_password_description),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Card(shape = MaterialTheme.shapes.extraLarge, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FormTextField(
                        value = email,
                        onValueChange = { email = it; error = null },
                        label = stringResource(id = R.string.login_email_label),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = error != null,
                        errorText = error
                    )

                    PrimaryButton(
                        text = stringResource(id = R.string.forgot_password_button),
                        onClick = {
                            isLoading = true
                            error = null
                            authViewModel.sendPasswordReset(email.trim()) { success, errorMsg ->
                                isLoading = false
                                if (success) showSuccess = true else error = errorMsg
                            }
                        },
                        enabled = !isLoading && email.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = aoVoltar,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Voltar ao login")
                    }
                }
            }
        }
    }
}
