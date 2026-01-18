package pt.ipp.estg.cmu_grupo7.user_interface.components.consultas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pt.ipp.estg.cmu_grupo7.domain.Consulta
import pt.ipp.estg.cmu_grupo7.domain.Estado
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun ConsultaCard(
    consulta: Consulta,
    onCancelar: (Consulta) -> Unit,
    onRemarcar: (Consulta) -> Unit,
    modifier: Modifier = Modifier
) {
    val podeCancelar = runCatching {
        if (consulta.estado != Estado.AGENDADA) return@runCatching false
        val dt = LocalDateTime.parse(
            "${consulta.data} ${consulta.hora}",
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
        )
        dt.isAfter(LocalDateTime.now().plusHours(24))
    }.getOrElse { false }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(text = consulta.medico.nome, style = MaterialTheme.typography.titleMedium)
            Text(text = consulta.medico.especialidade, style = MaterialTheme.typography.bodyMedium)
            Text(text = "${consulta.data} • ${consulta.hora}", style = MaterialTheme.typography.bodyMedium)
            Text(text = consulta.local, style = MaterialTheme.typography.bodyMedium)
            Text(text = "Estado: ${consulta.estado}", style = MaterialTheme.typography.bodySmall)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { onRemarcar(consulta) },
                    enabled = podeCancelar
                ) {
                    Text(if (podeCancelar) "Remarcar" else "Remarcar indisponível")
                }

                TextButton(
                    onClick = { onCancelar(consulta) },
                    enabled = podeCancelar
                ) {
                    Text(if (podeCancelar) "Cancelar" else "Cancelar indisponível")
                }
            }
        }
    }
}
