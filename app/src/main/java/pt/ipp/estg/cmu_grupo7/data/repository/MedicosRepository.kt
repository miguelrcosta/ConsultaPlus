package pt.ipp.estg.cmu_grupo7.data.repository

import pt.ipp.estg.cmu_grupo7.data.remote.medicos.MedicosApi
import pt.ipp.estg.cmu_grupo7.data.remote.medicos.MedicosApiService
import pt.ipp.estg.cmu_grupo7.data.remote.medicos.toDomain
import pt.ipp.estg.cmu_grupo7.domain.Medico

class MedicosRepository(
    private val api: MedicosApiService = MedicosApi.service
) {
    suspend fun getMedicos(): List<Medico> =
        api.getMedicos().map { it.toDomain() }
}
