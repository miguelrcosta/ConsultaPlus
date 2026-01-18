package pt.ipp.estg.cmu_grupo7.user_interface.components.consultas

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pt.ipp.estg.cmu_grupo7.domain.Consulta
import pt.ipp.estg.cmu_grupo7.user_interface.components.EmptyState

@Composable
fun ConsultaList(
    consultas: List<Consulta>,
    onCancelar: (Consulta) -> Unit,
    onRemarcar: (Consulta) -> Unit,
    modifier: Modifier = Modifier
) {
    if (consultas.isEmpty()) {
        EmptyState(
            message = "Ainda não tem consultas marcadas.",
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 8.dp)
    ) {
        items(consultas, key = { it.id }) { consulta ->
            ConsultaCard(
                consulta = consulta,
                onCancelar = onCancelar,
                onRemarcar = onRemarcar
            )
        }
    }
}
