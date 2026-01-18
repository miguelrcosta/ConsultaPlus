package pt.ipp.estg.cmu_grupo7.data.remote.medicos

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object MedicosApi {

    private const val BASE_URL = "https://exemplo.seuservidor.com/api/"

    val service: MedicosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MedicosApiService::class.java)
    }
}
