package pt.ipp.estg.cmu_grupo7.data.remote.dto

data class ConsultaDto(
    val id: Int,
    val pacienteId: Int,
    val medicoId: Int,
    val especialidadeId: Int,
    val dataConsulta: String
)
