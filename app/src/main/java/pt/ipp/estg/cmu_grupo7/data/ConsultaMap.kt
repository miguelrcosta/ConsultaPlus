package pt.ipp.estg.cmu_grupo7.data

import com.google.firebase.firestore.DocumentSnapshot
import pt.ipp.estg.cmu_grupo7.domain.Consulta
import pt.ipp.estg.cmu_grupo7.domain.Estado
import pt.ipp.estg.cmu_grupo7.domain.Medico

fun Consulta.toRemoteMap(patientId: String) = hashMapOf(
    "id" to id,
    "patientId" to patientId,
    "doctorId" to medico.id,
    "doctorName" to medico.nome,
    "especialidade" to medico.especialidade,
    "data" to data,
    "hora" to hora,
    "local" to local,
    "estado" to estado.name
)

fun DocumentSnapshot.toConsultaOrNull(): Consulta? {
    val id = getString("id") ?: id
    val doctorId = getString("doctorId") ?: return null
    val doctorName = getString("doctorName") ?: return null
    val especialidade = getString("especialidade") ?: return null
    val data = getString("data") ?: return null
    val hora = getString("hora") ?: return null
    val local = getString("local") ?: return null
    val estadoStr = getString("estado") ?: return null

    val estado = try {
        Estado.valueOf(estadoStr)
    } catch (_: IllegalArgumentException) {
        Estado.AGENDADA
    }

    return Consulta(
        id = id,
        medico = Medico(
            id = doctorId,
            nome = doctorName,
            especialidade = especialidade
        ),
        data = data,
        hora = hora,
        local = local,
        estado = estado
    )
}
