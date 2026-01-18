package pt.ipp.estg.cmu_grupo7.user_interface.components.consultas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import pt.ipp.estg.cmu_grupo7.domain.Medico

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicoSelector(
    especialidadeSelecionada: String,
    medicosDisponiveis: List<Medico>,
    medicoSelecionado: Medico?,
    onMedicoSelecionado: (Medico) -> Unit,
    isError: Boolean,
    placeholder: String,
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            if (especialidadeSelecionada.isNotBlank()) onExpandedChange(!expanded)
        },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = medicoSelecionado?.nome ?: "",
            onValueChange = { },
            readOnly = true,
            label = { Text("Médico") },
            placeholder = { if (especialidadeSelecionada.isBlank()) Text(placeholder) },
            isError = isError,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
                .clickable(enabled = especialidadeSelecionada.isNotBlank()) {
                    onExpandedChange(true)
                },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            medicosDisponiveis.forEach { medico ->
                DropdownMenuItem(
                    text = { Text(medico.nome) },
                    onClick = {
                        onMedicoSelecionado(medico)
                        onExpandedChange(false)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalSelector(
    locais: List<String>,
    localSelecionado: String,
    onLocalSelecionado: (String) -> Unit,
    isError: Boolean,
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { onExpandedChange(!expanded) },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = localSelecionado,
            onValueChange = { },
            readOnly = true,
            label = { Text("Local") },
            isError = isError,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
                .clickable { onExpandedChange(true) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            locais.forEach { loc ->
                DropdownMenuItem(
                    text = { Text(loc) },
                    onClick = {
                        onLocalSelecionado(loc)
                        onExpandedChange(false)
                    }
                )
            }
        }
    }
}
