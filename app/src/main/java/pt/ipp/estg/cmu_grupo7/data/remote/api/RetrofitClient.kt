package pt.ipp.estg.cmu_grupo7.data.remote.api

import pt.ipp.estg.cmu_grupo7.data.remote.ConsultasApi
import pt.ipp.estg.cmu_grupo7.data.remote.EspecialidadeApi
import pt.ipp.estg.cmu_grupo7.data.remote.MedicosApi
import pt.ipp.estg.cmu_grupo7.data.remote.PacienteApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2:5058/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val pacienteApi: PacienteApi by lazy { retrofit.create(PacienteApi::class.java) }
    val especialidadeApi: EspecialidadeApi by lazy { retrofit.create(EspecialidadeApi::class.java) }
    val medicosApi: MedicosApi by lazy { retrofit.create(MedicosApi::class.java) }
    val consultasApi: ConsultasApi by lazy { retrofit.create(ConsultasApi::class.java) }
}
