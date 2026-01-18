package pt.ipp.estg.cmu_grupo7.data.remote

import pt.ipp.estg.cmu_grupo7.data.remote.dto.ConsultaDto
import pt.ipp.estg.cmu_grupo7.data.remote.dto.ConsultaRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ConsultasApi {

    @GET("api/Consultas/paciente/{pacienteId}")
    suspend fun listarPorPaciente(
        @Path("pacienteId") pacienteId: Int
    ): Response<List<ConsultaDto>>

    @POST("api/Consultas")
    suspend fun criarConsulta(
        @Body body: ConsultaRequest
    ): Response<Unit>
}
