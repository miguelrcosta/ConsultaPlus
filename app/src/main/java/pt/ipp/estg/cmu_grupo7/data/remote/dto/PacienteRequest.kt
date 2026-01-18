package pt.ipp.estg.cmu_grupo7.data.remote.dto

data class PacienteRequest(
    val dataNascimento: String,
    val email: String,
    val morada: String,
    val nUtente: String,
    val nif: String,
    val nomeCompleto: String,
    val password: String,
    val telemovel: String
)