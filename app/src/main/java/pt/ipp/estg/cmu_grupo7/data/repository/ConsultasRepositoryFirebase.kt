package pt.ipp.estg.cmu_grupo7.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.cmu_grupo7.data.local.ConsultasDao
import pt.ipp.estg.cmu_grupo7.data.local.ConsultaEntity
import pt.ipp.estg.cmu_grupo7.data.local.toEntity
import pt.ipp.estg.cmu_grupo7.data.toRemoteMap
import pt.ipp.estg.cmu_grupo7.data.toConsultaOrNull
import pt.ipp.estg.cmu_grupo7.domain.Consulta

class ConsultasRepositoryFirebase(
    private val dao: ConsultasDao,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private var registration: ListenerRegistration? = null

    private fun uid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("User não autenticado")

    private fun colUserConsultas() =
        firestore.collection("users").document(uid()).collection("consultas")

    fun getAll(): Flow<List<ConsultaEntity>> = dao.getAllFlow()

    suspend fun addOrUpdate(consulta: Consulta) {
        dao.upsert(consulta.toEntity())
        colUserConsultas().document(consulta.id)
            .set(consulta.toRemoteMap(patientId = uid()))
            .await()
    }

    suspend fun delete(id: String) {
        dao.deleteById(id)
        colUserConsultas().document(id).delete().await()
    }

    fun startSync(scope: CoroutineScope) {
        registration?.remove()
        registration = colUserConsultas()
            .addSnapshotListener { snaps, err ->
                if (err != null || snaps == null) return@addSnapshotListener
                scope.launch(Dispatchers.IO) {
                    for (dc in snaps.documentChanges) {
                        when (dc.type) {
                            DocumentChange.Type.ADDED,
                            DocumentChange.Type.MODIFIED -> {
                                val consulta = dc.document.toConsultaOrNull() ?: continue
                                dao.upsert(consulta.toEntity())
                            }
                            DocumentChange.Type.REMOVED -> {
                                dao.deleteById(dc.document.id)
                            }
                        }
                    }
                }
            }
    }

    fun stopSync() {
        registration?.remove()
        registration = null
    }
}
