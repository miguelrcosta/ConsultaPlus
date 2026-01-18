package pt.ipp.estg.cmu_grupo7.data.remote.api

import okhttp3.Interceptor
import okhttp3.Response

object SessionManager {
    var token: String? = null
}

class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val builder = original.newBuilder()

        SessionManager.token?.let { token ->
            builder.addHeader("Authorization", "Bearer $token")
        }

        return chain.proceed(builder.build())
    }
}
