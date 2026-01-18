package pt.ipp.estg.cmu_grupo7.data.remote.dto

data class MedicoDto(
    val id: Int,
    val nomeCompleto: String,
    val email: String? = null
)
