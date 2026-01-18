package pt.ipp.estg.cmu_grupo7.data.remote.medicos

import retrofit2.http.GET

interface MedicosApiService {

    @GET("medicos")
    suspend fun getMedicos(): List<MedicoDto>
}
