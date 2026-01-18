package pt.ipp.estg.cmu_grupo7.data.remote

import pt.ipp.estg.cmu_grupo7.data.remote.dto.MedicoDto
import retrofit2.Response
import retrofit2.http.GET

interface MedicosApi {
    @GET("api/Medicos")
    suspend fun listarMedicos(): Response<List<MedicoDto>>
}
