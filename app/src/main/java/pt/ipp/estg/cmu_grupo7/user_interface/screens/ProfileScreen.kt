package pt.ipp.estg.cmu_grupo7.user_interface.screens

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import pt.ipp.estg.cmu_grupo7.data.SensorsPrefs
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.work.WorkManager
import pt.ipp.estg.cmu_grupo7.R
import pt.ipp.estg.cmu_grupo7.core.design.theme.CMU_Grupo7Theme
import pt.ipp.estg.cmu_grupo7.data.NotificationsPrefs
import pt.ipp.estg.cmu_grupo7.data.notifications.ReminderScheduler
import pt.ipp.estg.cmu_grupo7.data.sensors.ShakeDetector
import pt.ipp.estg.cmu_grupo7.domain.UserRole
import pt.ipp.estg.cmu_grupo7.user_interface.components.AppScaffold
import pt.ipp.estg.cmu_grupo7.user_interface.components.SettingsSectionTitle
import pt.ipp.estg.cmu_grupo7.user_interface.components.SettingsSwitchItem
import pt.ipp.estg.cmu_grupo7.user_interface.state.AuthViewModel

private fun ligarParaNumero(context: Context, numero: String) {
    val intent = Intent(Intent.ACTION_DIAL).apply {
        data = Uri.parse("tel:$numero")
    }
    context.startActivity(intent)
}

@Composable
fun ProfileScreen(
    aoVoltar: () -> Unit,
    authViewModel: AuthViewModel,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    userRole: UserRole
) {
    val loggedIn = authViewModel.isLoggedIn()
    ProfileContent(
        aoVoltar = aoVoltar,
        loggedIn = loggedIn,
        isDarkTheme = isDarkTheme,
        onThemeChange = onThemeChange,
        userRole = userRole
    )
}

@Composable
private fun ProfileContent(
    aoVoltar: () -> Unit,
    loggedIn: Boolean,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    userRole: UserRole
) {
    val context = LocalContext.current
    val workManager = remember { WorkManager.getInstance(context) }

    var notificationsEnabled by remember {
        mutableStateOf(NotificationsPrefs.isEnabled(context))
    }

    var sensorsEnabled by remember {
        mutableStateOf(SensorsPrefs.isEnabled(context))
    }

    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val hasAccelerometer = accelerometer != null

    val shakeDetector = remember {
        ShakeDetector {
            ligarParaNumero(context, "808242424")
        }
    }

    DisposableEffect(sensorsEnabled, accelerometer) {
        if (sensorsEnabled && accelerometer != null) {
            sensorManager.registerListener(
                shakeDetector,
                accelerometer,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        onDispose {
            sensorManager.unregisterListener(shakeDetector)
        }
    }

    val languageOptions = listOf(
        stringResource(id = R.string.lang_portuguese) to "pt",
        stringResource(id = R.string.lang_english) to "en-GB",
        stringResource(id = R.string.lang_spanish) to "es-ES",
        stringResource(id = R.string.lang_german) to "de-DE",
        stringResource(id = R.string.lang_italian) to "it-IT",
        stringResource(id = R.string.lang_russian) to "ru-RU"
    )

    var languageMenuExpanded by remember { mutableStateOf(false) }
    var selectedLanguageIndex by remember { mutableStateOf(0) }

    AppScaffold(
        title = stringResource(id = R.string.profile_title),
        onNavigateBack = aoVoltar
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.profile_account_title),
                    style = MaterialTheme.typography.headlineLarge
                )

                Spacer(modifier = Modifier.height(4.dp))

                val roleLabel = when (userRole) {
                    UserRole.PACIENTE -> stringResource(id = R.string.role_patient)
                    UserRole.MEDICO -> stringResource(id = R.string.role_doctor)
                    UserRole.STAFF -> stringResource(id = R.string.role_staff)
                }

                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                SettingsSectionTitle(text = stringResource(id = R.string.profile_section_appearance))

                SettingsSwitchItem(
                    title = stringResource(id = R.string.profile_dark_mode),
                    subtitle = stringResource(id = R.string.profile_dark_mode_desc),
                    checked = isDarkTheme,
                    onCheckedChange = onThemeChange
                )

                SettingsSectionTitle(text = stringResource(id = R.string.profile_section_language))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clickable { languageMenuExpanded = true }
                ) {
                    OutlinedTextField(
                        value = languageOptions[selectedLanguageIndex].first,
                        onValueChange = { /* readOnly */ },
                        readOnly = true,
                        label = { Text(text = stringResource(id = R.string.profile_language_label)) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    DropdownMenu(
                        expanded = languageMenuExpanded,
                        onDismissRequest = { languageMenuExpanded = false }
                    ) {
                        languageOptions.forEachIndexed { index, (label, tag) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    selectedLanguageIndex = index
                                    languageMenuExpanded = false
                                    val appLocale = LocaleListCompat.forLanguageTags(tag)
                                    AppCompatDelegate.setApplicationLocales(appLocale)
                                }
                            )
                        }
                    }
                }

                SettingsSectionTitle(text = stringResource(id = R.string.profile_section_notifications))

                SettingsSwitchItem(
                    title = stringResource(id = R.string.profile_notifications),
                    subtitle = stringResource(id = R.string.profile_notifications_desc),
                    checked = notificationsEnabled,
                    onCheckedChange = { enabled ->
                        notificationsEnabled = enabled
                        NotificationsPrefs.setEnabled(context, enabled)

                        if (!enabled) {
                            ReminderScheduler.cancelAll(workManager)
                        }
                    }
                )

                SettingsSectionTitle(text = stringResource(id = R.string.profile_section_sensors))

                SettingsSwitchItem(
                    title = stringResource(id = R.string.profile_sensors),
                    subtitle = if (hasAccelerometer) {
                        stringResource(id = R.string.profile_sensors_desc)
                    } else {
                        stringResource(id = R.string.profile_sensors_desc) + " (indisponível neste dispositivo)"
                    },
                    checked = sensorsEnabled,
                    onCheckedChange = { enabled ->
                        val novoEstado = enabled && hasAccelerometer
                        sensorsEnabled = novoEstado
                        SensorsPrefs.setEnabled(context, novoEstado)
                    }

                )

                SettingsSectionTitle(text = stringResource(id = R.string.profile_section_contacts))

                Button(
                    onClick = { ligarParaNumero(context, "808242424") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(text = stringResource(id = R.string.profile_call_health_line))
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ProfileScreenPreview() {
    CMU_Grupo7Theme {
        ProfileContent(
            aoVoltar = {},
            loggedIn = true,
            isDarkTheme = true,
            onThemeChange = {},
            userRole = UserRole.PACIENTE
        )
    }
}
