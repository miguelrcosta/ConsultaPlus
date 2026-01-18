package pt.ipp.estg.cmu_grupo7.data.remote.api

import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(
    val nUtente: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val role: String? = null,
    val userId: Int? = null
)

interface AuthApi {

    @POST("api/Auth/login")
    suspend fun login(
        @Body body: LoginRequest
    ): LoginResponse
}
