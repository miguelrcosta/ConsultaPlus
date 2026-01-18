package pt.ipp.estg.cmu_grupo7.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

class AuthRemoteDataSource(
    private val auth: FirebaseAuth = Firebase.auth
) {
    val currentUser get() = auth.currentUser

    fun isLoggedIn() = auth.currentUser != null

    suspend fun loginAnonymously(): String? {
        val result = auth.signInAnonymously().await()
        return result.user?.uid
    }

    fun logout() {
        auth.signOut()
    }
}
