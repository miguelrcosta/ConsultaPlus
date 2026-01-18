package pt.ipp.estg.cmu_grupo7.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import pt.ipp.estg.cmu_grupo7.domain.Consulta
import pt.ipp.estg.cmu_grupo7.domain.Estado
import pt.ipp.estg.cmu_grupo7.domain.Medico

@Entity(tableName = "consultas")
data class ConsultaEntity(
    @PrimaryKey var id: String = "",
    var medicoId: String = "",
    var medicoNome: String = "",
    var medicoEspecialidade: String = "",
    var data: String = "",
    var hora: String = "",
    var local: String = "",
    var estado: Estado = Estado.AGENDADA
)

/**
 * Converte da entidade de Room (e Firestore) para o modelo de domínio.
 */
fun ConsultaEntity.toDomain(): Consulta =
    Consulta(
        id = id,
        medico = Medico(
            id = medicoId,
            nome = medicoNome,
            especialidade = medicoEspecialidade
        ),
        data = data,
        hora = hora,
        local = local,
        estado = estado
    )

/**
 * Converte do modelo de domínio para a entidade usada em Room/Firestore.
 */
fun Consulta.toEntity(): ConsultaEntity =
    ConsultaEntity(
        id = id,
        medicoId = medico.id,
        medicoNome = medico.nome,
        medicoEspecialidade = medico.especialidade,
        data = data,
        hora = hora,
        local = local,
        estado = estado
    )
