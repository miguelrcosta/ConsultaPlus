package pt.ipp.estg.cmu_grupo7.user_interface.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.cmu_grupo7.data.remote.dto.PacienteRequest
import pt.ipp.estg.cmu_grupo7.data.repository.PacienteRepository
import pt.ipp.estg.cmu_grupo7.domain.UserRole

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(
    private val auth: FirebaseAuth
) : ViewModel() {

    private val pacienteRepository = PacienteRepository()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    private val _pacienteId = MutableStateFlow<Int?>(null)
    val pacienteId: StateFlow<Int?> = _pacienteId

    private val _userRole = MutableStateFlow<String?>(null)
    val userRole: StateFlow<String?> = _userRole

    fun onEmailChange(newEmail: String) {
        _uiState.update { it.copy(email = newEmail, error = null) }
    }

    fun onPasswordChange(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, error = null) }
    }

    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun logout() {
        auth.signOut()
        _pacienteId.value = null
        _userRole.value = null
        _uiState.value = AuthUiState()
    }

    private fun uidOrThrow(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Sem utilizador autenticado")

    private suspend fun ensureUserDoc(email: String, role: UserRole) {
        val uid = uidOrThrow()
        val userRef = firestore.collection("users").document(uid)
        val snap = userRef.get().await()

        if (!snap.exists()) {
            userRef.set(
                mapOf(
                    "role" to role.name,
                    "email" to email.trim()
                )
            ).await()
        } else {
            val existingEmail = snap.getString("email")
            if (existingEmail != email.trim()) {
                userRef.update("email", email.trim()).await()
            }

            val existingRole = snap.getString("role")
            if (existingRole == null) {
                userRef.update("role", role.name).await()
            }
        }
    }

    private suspend fun getRoleFromFirestore(): String? {
        val uid = uidOrThrow()
        val snap = firestore.collection("users").document(uid).get().await()
        return snap.getString("role")
    }

    fun loginWithGuard(selectedRole: String, onSuccess: () -> Unit) {
        val (email, password) = _uiState.value

        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "Preencha email e palavra-passe.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                auth.signInWithEmailAndPassword(email.trim(), password).await()

                val selectedRoleEnum = try {
                    UserRole.valueOf(selectedRole)
                } catch (e: IllegalArgumentException) {
                    UserRole.PACIENTE
                }

                ensureUserDoc(email = email, role = selectedRoleEnum)

                val roleReal = getRoleFromFirestore()
                if (roleReal == null) {
                    auth.signOut()
                    _userRole.value = null
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Esta conta ainda não tem tipo definido. Contacte o suporte."
                        )
                    }
                    return@launch
                }

                _userRole.value = roleReal

                if (roleReal != selectedRoleEnum.name) {
                    auth.signOut()
                    _userRole.value = null
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Esta conta é do tipo $roleReal. Não pode entrar como $selectedRole."
                        )
                    }
                    return@launch
                }

                _uiState.update { it.copy(isLoading = false) }
                onSuccess()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Falha ao autenticar."
                    )
                }
            }
        }
    }

    fun criarContaPaciente(
        email: String,
        password: String,
        nomeCompleto: String,
        nif: String,
        nUtente: String,
        morada: String,
        telemovel: String,
        dataNascimento: String,
        onSuccess: (() -> Unit)? = null,
        onError: ((String) -> Unit)? = null
    ) {
        viewModelScope.launch {
            try {
                auth.createUserWithEmailAndPassword(email.trim(), password).await()

                ensureUserDoc(email = email, role = UserRole.PACIENTE)

                val pacienteRequest = PacienteRequest(
                    nUtente = nUtente,
                    password = password,
                    nomeCompleto = nomeCompleto,
                    nif = nif,
                    telemovel = telemovel,
                    morada = morada,
                    email = email.trim(),
                    dataNascimento = dataNascimento
                )

                val result = pacienteRepository.criarPaciente(pacienteRequest)

                result.onSuccess { pacienteDto ->
                    _pacienteId.value = pacienteDto.id
                    Log.d("AuthViewModel", "pacienteId guardado: ${pacienteDto.id}")
                    onSuccess?.invoke()
                }.onFailure { e ->
                    Log.e("AuthViewModel", "Erro ao criar paciente no backend", e)
                    onError?.invoke(e.message ?: "Erro ao criar paciente no backend.")
                }

            } catch (e: Exception) {
                Log.e("AuthViewModel", "Erro ao criar conta", e)
                onError?.invoke(e.message ?: "Falha ao criar conta.")
            }
        }
    }

    fun sendPasswordReset(
        email: String,
        onResult: (success: Boolean, errorMessage: String?) -> Unit
    ) {
        if (email.isBlank()) {
            onResult(false, "Introduza um email válido.")
            return
        }

        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(email.trim()).await()
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.message ?: "Falha ao enviar email de recuperação.")
            }
        }
    }
}

class AuthViewModelFactory(
    private val auth: FirebaseAuth
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(auth) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}