package pt.ipp.estg.cmu_grupo7.user_interface.components.consultas

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pt.ipp.estg.cmu_grupo7.core.design.theme.CMU_Grupo7Theme
import pt.ipp.estg.cmu_grupo7.domain.Estado

@Composable
fun ConsultaFilterBar(
    estadoSelecionado: Estado?,
    onEstadoChange: (Estado?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        FilterChipSimple(
            text = "Todas",
            selected = estadoSelecionado == null,
            onClick = { onEstadoChange(null) }
        )
        FilterChipSimple(
            text = "Agendadas",
            selected = estadoSelecionado == Estado.AGENDADA,
            onClick = { onEstadoChange(Estado.AGENDADA) }
        )
        FilterChipSimple(
            text = "Concluídas",
            selected = estadoSelecionado == Estado.CONCLUIDA,
            onClick = { onEstadoChange(Estado.CONCLUIDA) }
        )
        FilterChipSimple(
            text = "Canceladas",
            selected = estadoSelecionado == Estado.CANCELADA,
            onClick = { onEstadoChange(Estado.CANCELADA) }
        )
    }
}

@Composable
private fun FilterChipSimple(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    AssistChip(
        onClick = onClick,
        label = { Text(text) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            else
                MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.padding(end = 8.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun ConsultaFilterBarPreview() {
    CMU_Grupo7Theme {
        ConsultaFilterBar(
            estadoSelecionado = Estado.AGENDADA,
            onEstadoChange = {}
        )
    }
}
