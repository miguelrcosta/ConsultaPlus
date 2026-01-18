package pt.ipp.estg.cmu_grupo7.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.cmu_grupo7.data.local.ConsultaEntity

class ConsultasRemoteDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val collection = firestore.collection("consultas")

    fun subscribeToConsultas(onChange: (List<ConsultaEntity>) -> Unit): ListenerRegistration {
        return collection.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            val list = snapshot.toObjects(ConsultaEntity::class.java)
            onChange(list)
        }
    }

    suspend fun upsertConsulta(consulta: ConsultaEntity) {
        collection.document(consulta.id).set(consulta).await()
    }

    suspend fun deleteConsulta(id: String) {
        collection.document(id).delete().await()
    }

    suspend fun getAllOnce(): List<ConsultaEntity> {
        val snapshot = collection.get().await()
        return snapshot.toObjects(ConsultaEntity::class.java)
    }
}
