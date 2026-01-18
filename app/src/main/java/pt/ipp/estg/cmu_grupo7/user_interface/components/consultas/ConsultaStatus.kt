package pt.ipp.estg.cmu_grupo7.user_interface.components.consultas

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pt.ipp.estg.cmu_grupo7.core.design.theme.CMU_Grupo7Theme
import pt.ipp.estg.cmu_grupo7.domain.Estado

@Composable
fun ConsultaStatus(
    estado: Estado,
    modifier: Modifier = Modifier
) {
    val (texto, corFundo) = when (estado) {
        Estado.AGENDADA -> "Agendada" to MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        Estado.CANCELADA -> "Cancelada" to MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
        Estado.CONCLUIDA -> "Concluída" to MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
    }

    Surface(
        color = corFundo,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ConsultaStatusPreview() {
    CMU_Grupo7Theme {
        ConsultaStatus(estado = Estado.AGENDADA)
    }
}
