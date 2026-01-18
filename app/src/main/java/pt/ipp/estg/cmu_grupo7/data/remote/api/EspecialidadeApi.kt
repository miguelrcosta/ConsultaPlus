package pt.ipp.estg.cmu_grupo7.data.remote

import pt.ipp.estg.cmu_grupo7.data.remote.dto.EspecialidadeDto
import retrofit2.Response
import retrofit2.http.GET

interface EspecialidadeApi {
    @GET("api/Especialidade")
    suspend fun listarEspecialidades(): Response<List<EspecialidadeDto>>
}
