package pt.ipp.estg.cmu_grupo7.domain

enum class Estado {
    AGENDADA,
    CANCELADA,
    CONCLUIDA
}

data class Medico (
    val id: String,
    val nome: String,
    val especialidade: String
)

data class Consulta(
    val id: String,
    val medico: Medico,
    val data: String,
    val hora: String,
    val local: String,
    val estado: Estado
)
