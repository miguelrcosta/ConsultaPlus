package pt.ipp.estg.cmu_grupo7.data.remote

import pt.ipp.estg.cmu_grupo7.data.remote.dto.PacienteRequest
import pt.ipp.estg.cmu_grupo7.data.remote.dto.PacienteDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface PacienteApi {

    @POST("api/Pacientes")
    suspend fun criarPaciente(
        @Body paciente: PacienteRequest
    ): Response<PacienteDto>
}