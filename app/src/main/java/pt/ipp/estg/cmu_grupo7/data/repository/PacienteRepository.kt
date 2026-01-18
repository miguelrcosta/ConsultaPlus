package pt.ipp.estg.cmu_grupo7.data.repository

import android.util.Log
import pt.ipp.estg.cmu_grupo7.data.remote.dto.PacienteDto
import pt.ipp.estg.cmu_grupo7.data.remote.api.RetrofitClient
import pt.ipp.estg.cmu_grupo7.data.remote.dto.PacienteRequest


class PacienteRepository {
    private val api = RetrofitClient.pacienteApi

    suspend fun criarPaciente(paciente: PacienteRequest): Result<PacienteDto> {
        return try {
            val response = api.criarPaciente(paciente)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Backend não devolveu o paciente (body null)."))
                }
            } else {
                val errorText = response.errorBody()?.string()
                Result.failure(Exception("Erro ${response.code()}: ${errorText ?: response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}