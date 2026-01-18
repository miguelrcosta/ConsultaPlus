package pt.ipp.estg.cmu_grupo7.user_interface.screens

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import pt.ipp.estg.cmu_grupo7.R
import pt.ipp.estg.cmu_grupo7.domain.UserRole
import pt.ipp.estg.cmu_grupo7.user_interface.components.ErrorText
import pt.ipp.estg.cmu_grupo7.user_interface.components.FormTextField
import pt.ipp.estg.cmu_grupo7.user_interface.components.PrimaryButton
import pt.ipp.estg.cmu_grupo7.user_interface.components.SecondaryButton
import pt.ipp.estg.cmu_grupo7.user_interface.state.AuthViewModel
import java.util.Locale

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    userRole: UserRole,
    onLoginSuccess: () -> Unit,
    onForgotPassword: () -> Unit,
    onRegisterClick: (() -> Unit)? = null
) {
    val state by viewModel.uiState.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }
    val isLoading = state.isLoading

    val context = LocalContext.current

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val recognizedText = results?.firstOrNull()

            if (!recognizedText.isNullOrBlank()) {
                viewModel.onEmailChange(recognizedText)
            }
        } else {
            Toast.makeText(
                context,
                "Leitura de voz cancelada.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val roleLabel = when (userRole) {
        UserRole.PACIENTE -> stringResource(id = R.string.role_patient)
        UserRole.MEDICO -> stringResource(id = R.string.role_doctor)
        UserRole.STAFF -> stringResource(id = R.string.role_staff)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.login_title),
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "A entrar como: $roleLabel",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(24.dp))

            FormTextField(
                value = state.email,
                onValueChange = { if (!isLoading) viewModel.onEmailChange(it) },
                label = stringResource(id = R.string.login_email_label),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            if (isLoading) return@IconButton

                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                )
                                putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE,
                                    Locale.getDefault()
                                )
                                putExtra(
                                    RecognizerIntent.EXTRA_PROMPT,
                                    "Diz o teu email"
                                )
                            }

                            try {
                                speechLauncher.launch(intent)
                            } catch (e: ActivityNotFoundException) {
                                Toast.makeText(
                                    context,
                                    "Reconhecimento de voz não suportado neste dispositivo.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        enabled = !isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = "Inserir email por voz"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            FormTextField(
                value = state.password,
                onValueChange = { if (!isLoading) viewModel.onPasswordChange(it) },
                label = stringResource(id = R.string.login_password_label),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(
                        onClick = { passwordVisible = !passwordVisible },
                        enabled = !isLoading
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (passwordVisible) "Esconder palavra-passe" else "Mostrar palavra-passe"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (state.error != null) {
                Spacer(modifier = Modifier.height(8.dp))
                ErrorText(text = state.error!!)
            }

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = if (isLoading) "A entrar..." else stringResource(id = R.string.login_button),
                onClick = { viewModel.loginWithGuard(userRole.name, onLoginSuccess) },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            if (isLoading) {
                Spacer(modifier = Modifier.height(12.dp))
                CircularProgressIndicator()
            }

            if (userRole == UserRole.PACIENTE && onRegisterClick != null) {
                Spacer(modifier = Modifier.height(12.dp))
                SecondaryButton(
                    text = stringResource(id = R.string.login_register_button),
                    onClick = onRegisterClick,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = onForgotPassword,
                enabled = !isLoading
            ) {
                Text(text = stringResource(id = R.string.login_forgot_password))
            }
        }
    }
}
