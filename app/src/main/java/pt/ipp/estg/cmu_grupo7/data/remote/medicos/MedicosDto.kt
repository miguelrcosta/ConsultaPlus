package pt.ipp.estg.cmu_grupo7.data.remote.medicos

import pt.ipp.estg.cmu_grupo7.domain.Medico

data class MedicoDto(
    val id: String,
    val nome: String,
    val especialidade: String
)

fun MedicoDto.toDomain(): Medico =
    Medico(
        id = id,
        nome = nome,
        especialidade = especialidade
    )
