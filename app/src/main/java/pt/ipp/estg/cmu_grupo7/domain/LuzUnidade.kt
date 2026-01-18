package pt.ipp.estg.cmu_grupo7.domain

data class LuzUnidade(
    val nome: String = "",
    val morada: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val tipo: String = "Hospital"
)
